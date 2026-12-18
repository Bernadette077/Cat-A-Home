package com.example.catahome;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.catahome.ml.Model;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.google.firebase.Timestamp;

import org.tensorflow.lite.DataType;
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.Map;

public class AdoptAddPhoto extends AppCompatActivity {

    private ImageView btnBack, chosenImage;
    private TextView btnUploadPhoto, btnNext, result;
    private Button btnCamera, btnGallery;
    private Bitmap originalImage;
    private Bitmap classifiedImage;
    private boolean isPhotoUploaded = false;
    private String postId;
    int imageSizeForClassification = 32; // Resize dimension for classification
    private FirebaseStorage firebaseStorage;
    private StorageReference storageReference;
    private FirebaseFirestore firestore;

    @RequiresApi(api = Build.VERSION_CODES.O)
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adopt_add_photo);

        firebaseStorage = FirebaseStorage.getInstance();
        storageReference = firebaseStorage.getReference();
        firestore = FirebaseFirestore.getInstance();

        btnCamera = findViewById(R.id.cameraButton);
        btnGallery = findViewById(R.id.galleryButton);
        btnBack = findViewById(R.id.btn_back);
        chosenImage = findViewById(R.id.chosenImage);
        btnUploadPhoto = findViewById(R.id.btn_upload_photo);
        btnNext = findViewById(R.id.btn_next);
        result = findViewById(R.id.result);

        btnBack.setOnClickListener(v -> finish());

        btnCamera.setOnClickListener(view -> {
            if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                startActivityForResult(cameraIntent, 2);
            } else {
                requestPermissions(new String[]{Manifest.permission.CAMERA}, 100);
            }
        });

        btnGallery.setOnClickListener(view -> {
            Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(galleryIntent, 4);
        });

        btnUploadPhoto.setOnClickListener(v -> {
            if (classifiedImage != null) {
                checkPhotoValidity(classifiedImage); // Use the pixelated version for validity check
            } else {
                Toast.makeText(this, "Please choose a photo of the cat.", Toast.LENGTH_SHORT).show();
            }
        });

        btnNext.setOnClickListener(v -> {
            if (isPhotoUploaded) {
                Intent intent = new Intent(AdoptAddPhoto.this, AdoptPostDetail.class);
                intent.putExtra("postId", postId);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Please upload a valid photo first.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data); // Always call this first!

        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == 2) {
                // Camera image selection
                originalImage = (Bitmap) data.getExtras().get("data");
            } else if (requestCode == 4) {
                // Gallery image selection
                Uri selectedImageUri = data.getData();
                if (selectedImageUri != null) {
                    try {
                        originalImage = MediaStore.Images.Media.getBitmap(this.getContentResolver(), selectedImageUri);
                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Failed to select photo.", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            if (originalImage != null) {
                chosenImage.setImageBitmap(originalImage); // Set the original image for preview
                classifiedImage = Bitmap.createScaledBitmap(originalImage, imageSizeForClassification, imageSizeForClassification, false); // Pixelate for classification
                Toast.makeText(this, "Photo selected successfully!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void uploadPhotoToFirebase(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
        byte[] data = baos.toByteArray();

        String classifiedCatPath = "cat_images/classify/" + System.currentTimeMillis() + "_class.jpg";
        String previewCatPath = "cat_images/preview/" + System.currentTimeMillis() + "_preview.jpg";

        StorageReference classifyCatRef = storageReference.child(classifiedCatPath);
        StorageReference previewCatRef = storageReference.child(previewCatPath);

        UploadTask classificationUploadTask = classifyCatRef.putBytes(data);
        classificationUploadTask.addOnSuccessListener(taskSnapshot -> {
            classifyCatRef.getDownloadUrl().addOnSuccessListener(uri -> {
                String classificationUrl = uri.toString();

                ByteArrayOutputStream baosOriginal = new ByteArrayOutputStream();
                originalImage.compress(Bitmap.CompressFormat.JPEG, 100, baosOriginal);
                byte[] originalData = baosOriginal.toByteArray();

                UploadTask previewUploadTask = previewCatRef.putBytes(originalData);
                previewUploadTask.addOnSuccessListener(previewTaskSnapshot -> {
                    previewCatRef.getDownloadUrl().addOnSuccessListener(previewUri -> {
                        String previewUrl = previewUri.toString();
                        saveMetadataToFirestore(classificationUrl, previewUrl);
                        Toast.makeText(this, "Photos uploaded successfully!", Toast.LENGTH_SHORT).show();
                        isPhotoUploaded = true;
                    });
                }).addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to upload preview photo: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            });
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to upload classification photo: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void saveMetadataToFirestore(String classificationUrl, String previewUrl) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("imageUrl", previewUrl);

        firestore.collection("cat_details")
                .add(metadata)
                .addOnSuccessListener(documentReference -> {
                    String postId = documentReference.getId();
                    Log.d("CatApp", "Metadata saved successfully! Post ID: " + postId);
                    this.postId = postId; // Set postId here
                    Toast.makeText(this, "Metadata saved successfully!", Toast.LENGTH_SHORT).show();
                    isPhotoUploaded = true;
                })
                .addOnFailureListener(e -> {
                    Log.d("CatApp", "Failed to save metadata: " + e.getMessage());
                    Toast.makeText(this, "Failed to save metadata: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
    //    private void checkPhotoValidity(Bitmap photoBitmap) {
//        int classificationResult = classifyImage(photoBitmap);
//        if (classificationResult == 0) { // 0 means it is a cat
//            uploadPhotoToFirebase(photoBitmap); // Use the pixelated image for upload
//            Toast.makeText(this, "Photo accepted!", Toast.LENGTH_SHORT).show();
//        } else {
//            showWarningDialog(); // This only shows if classificationResult is not 0
//        }
//    }
    private void checkPhotoValidity(Bitmap photoBitmap) {
        classifyImage(photoBitmap); // Run classification, and set result TextView

        // Get the text from the result TextView
        String classificationResult = result.getText().toString();

        if (classificationResult.equals("cat")) {
            Toast.makeText(this, "Photo accepted!", Toast.LENGTH_SHORT).show();
            uploadPhotoToFirebase(photoBitmap);
        } else {
            showWarningDialog();
        }
    }
    private void showWarningDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Invalid Photo")
                .setMessage("The uploaded photo does not appear to contain a cat. Please upload a valid photo.")
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }

//    public int classifyImage(Bitmap image) {
//        try {
//            Model model = Model.newInstance(getApplicationContext());
//            TensorBuffer inputFeature0 = TensorBuffer.createFixedSize(new int[]{1, imageSizeForClassification, imageSizeForClassification, 3}, DataType.FLOAT32);
//            ByteBuffer byteBuffer = ByteBuffer.allocateDirect(4 * imageSizeForClassification * imageSizeForClassification * 3);
//            byteBuffer.order(ByteOrder.nativeOrder());
//
//            int[] intValues = new int[imageSizeForClassification * imageSizeForClassification];
//            image.getPixels(intValues, 0, image.getWidth(), 0, 0, image.getWidth(), image.getHeight());
//
//            int pixel = 0;
//            for (int i = 0; i < imageSizeForClassification; i++) {
//                for (int j = 0; j < imageSizeForClassification; j++) {
//                    int val = intValues[pixel++]; // RGB
//                    byteBuffer.putFloat(((val >> 16) & 0xFF) * (1.f / 255)); // Normalize to [0,1]
//                    byteBuffer.putFloat(((val >> 8) & 0xFF) * (1.f / 255));  // Normalize to [0,1]
//                    byteBuffer.putFloat((val & 0xFF) * (1.f / 255));          // Normalize to [0,1]
//                }
//            }
//
//            inputFeature0.loadBuffer(byteBuffer);
//
//            // Runs model inference and gets result.
//            Model.Outputs outputs = model.process(inputFeature0);
//            TensorBuffer outputFeature0 = outputs.getOutputFeature0AsTensorBuffer();
//
//            float[] confidence = outputFeature0.getFloatArray();
//            int maxPos = 0;
//            float maxConfidence = 0;
//
//            for (int i = 0; i < confidence.length; i++) {
//                if (confidence[i] > maxConfidence) {
//                    maxConfidence = confidence[i];
//                    maxPos = i;
//                }
//            }
//
//            String[] classes = {"cat", "notcat"};
//            result.setText(classes[maxPos]);
//
//            // Use confidence to determine the result
//            if (maxConfidence < 0.5) { // You can adjust this threshold
//                return 1; // Not a cat
//            } else {
//                return maxPos; // Return 0 for cat or 1 for not cat based on maxPos
//            }
//        } catch (IOException e) {
//            e.printStackTrace();
//            Toast.makeText(this, "Error loading AI model", Toast.LENGTH_SHORT).show();
//            return -1; // In case of an error
//        }
//    }

    public int classifyImage(Bitmap image) {
        try {
            Model model = Model.newInstance(getApplicationContext());
            TensorBuffer inputFeature0 = TensorBuffer.createFixedSize(new int[]{1, imageSizeForClassification, imageSizeForClassification, 3}, DataType.FLOAT32);
            ByteBuffer byteBuffer = ByteBuffer.allocateDirect(4 * imageSizeForClassification * imageSizeForClassification * 3);
            byteBuffer.order(ByteOrder.nativeOrder());

            int[] intValues = new int[imageSizeForClassification * imageSizeForClassification];
            image.getPixels(intValues, 0, image.getWidth(), 0 ,0, image.getWidth(), image.getHeight());

            int pixel = 0;
            for (int i=0; i<imageSizeForClassification; i++) {
                for (int j=0; j<imageSizeForClassification; j++) {
                    int val = intValues[pixel++]; // RGB
                    byteBuffer.putFloat(((val >> 16) & 0xFF) * (1.f / 1));
                    byteBuffer.putFloat(((val >> 8) & 0xFF) * (1.f / 1));
                    byteBuffer.putFloat((val & 0xFF) * (1.f / 1));
                }
            }

            inputFeature0.loadBuffer(byteBuffer);

            // Runs model inference and gets result.
            Model.Outputs outputs = model.process(inputFeature0);
            TensorBuffer outputFeature0 = outputs.getOutputFeature0AsTensorBuffer();

            float[] confidence = outputFeature0.getFloatArray();
            int maxPos = 0;
            float maxConfidence = 0;
            for (int i=0; i<confidence.length; i++) {
                if (confidence[i] > maxConfidence) {
                    maxConfidence = confidence[i];
                    maxPos = i;
                }
            }
            String[] classes = {"cat", "notcat"};
            result.setText(classes[maxPos]);

            return maxConfidence < 0.3 ? 1 : maxPos;
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading AI model", Toast.LENGTH_SHORT).show();
        }
        return -1;
    }
}