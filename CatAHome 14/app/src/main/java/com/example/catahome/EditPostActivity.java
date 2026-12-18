package com.example.catahome;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.Manifest;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.catahome.Model.CategoryIdHolder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;

public class EditPostActivity extends AppCompatActivity {

    private EditText editTitle, editDescription;
    FirebaseAuth firebaseAuth;

    private Button saveButton, changeImageButton;
    private ImageView postImageView;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private String postId;
    private Uri imageUri = null;
    //permission
    private static final int CAMERA_REQUEST_CODE = 100;
    private static final int STORAGE_REQUEST_CODE = 200;
    private static final int IMAGE_PICK_CAMERA_CODE = 300;
    private static final int IMAGE_PICK_STORAGE_CODE = 400;

    ImageButton backButton;
    //permission array
    String[] camPermission;
    String[] galPermission;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_post);

        editTitle = findViewById(R.id.edit_title);
        editDescription = findViewById(R.id.edit_description);
        saveButton = findViewById(R.id.btn_save);
        postImageView = findViewById(R.id.post_image_view);
        changeImageButton = findViewById(R.id.change_image_button);
        backButton = findViewById(R.id.back_button);

        backButton.setOnClickListener(v -> finish());

        // Get the post ID and the existing post details
        postId = getIntent().getStringExtra("POST_ID");
        String currentTitle = getIntent().getStringExtra("POST_TITLE");
        String currentDescription = getIntent().getStringExtra("POST_DESCRIPTION");
        String currentImage = getIntent().getStringExtra("POST_IMAGE"); // Get current image URL

        // Set existing values into EditText fields
        editTitle.setText(currentTitle);
        editDescription.setText(currentDescription);
        if (!TextUtils.isEmpty(currentImage) && !currentImage.equals("noImage")) {
            imageUri = Uri.parse(currentImage);
            postImageView.setImageURI(imageUri); // Set current image in ImageView
        }

        // Handle change image button click
        changeImageButton.setOnClickListener(v -> showImagePickDialog());

        // Handle save button click
        saveButton.setOnClickListener(v -> updatePost());
    }

    private void showImagePickDialog() {
        String[] options = {"Camera", "Gallery"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Choose Image from")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        // Camera selected
                        if (!checkCameraPermission()) {
                            requestCameraPermission();
                        } else {
                            pickFromCamera();
                        }
                    } else {
                        // Gallery selected
                        if (!checkStoragePermission()) {
                            requestStoragePermission();
                        } else {
                            pickFromGallery();
                        }
                    }
                })
                .show();
    }

    private void pickFromGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, IMAGE_PICK_STORAGE_CODE);
    }

    private void pickFromCamera() {
        ContentValues cv = new ContentValues();
        cv.put(MediaStore.Images.Media.TITLE, "Temp Pick");
        cv.put(MediaStore.Images.Media.DESCRIPTION, "Temp Desc");
        imageUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
        startActivityForResult(intent, IMAGE_PICK_CAMERA_CODE);
    }

    private boolean checkStoragePermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestStoragePermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, STORAGE_REQUEST_CODE);
    }

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        switch (requestCode) {
            case STORAGE_REQUEST_CODE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    pickFromGallery();
                } else {
                    Toast.makeText(this, "Storage permission is required to access the gallery", Toast.LENGTH_SHORT).show();
                }
                break;

            case CAMERA_REQUEST_CODE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    pickFromCamera();
                } else {
                    Toast.makeText(this, "Camera permission is required to take pictures", Toast.LENGTH_SHORT).show();
                }
                break;
        }
    }



    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == IMAGE_PICK_STORAGE_CODE) {
                imageUri = data.getData();
                postImageView.setImageURI(imageUri);
            } else if (requestCode == IMAGE_PICK_CAMERA_CODE) {
                postImageView.setImageURI(imageUri);
            }
        }
    }

    private void updatePost() {
        String newTitle = editTitle.getText().toString().trim();
        String newDescription = editDescription.getText().toString().trim();

        if (TextUtils.isEmpty(newTitle) || TextUtils.isEmpty(newDescription)) {
            Toast.makeText(this, "Both fields are required.", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> updateData = new HashMap<>();
        updateData.put("postTitle", newTitle);
        updateData.put("postDescription", newDescription);
        updateData.put("postTime", FieldValue.serverTimestamp());

        if (imageUri != null) {
            uploadImageToStorage(updateData);
        } else {
            updateFirestore(updateData);
        }
    }

    private void uploadImageToStorage(Map<String, Object> updateData) {
        String filePath = "Posts/" + postId + ".jpg"; // Unique file path for the post image
        StorageReference storageReference = FirebaseStorage.getInstance().getReference(filePath);

        storageReference.putFile(imageUri).addOnSuccessListener(taskSnapshot -> storageReference.getDownloadUrl().addOnSuccessListener(uri -> {
            updateData.put("postImage", uri.toString());  // Add image URL to the update map
            updateFirestore(updateData); // Update Firestore with new data
        })).addOnFailureListener(e -> {
            Toast.makeText(EditPostActivity.this, "Image upload failed", Toast.LENGTH_SHORT).show();
        });
    }

    private void updateFirestore(Map<String, Object> updateData) {
        db.collection("forum")
                .document(CategoryIdHolder.getCategoryId())  // Ensure the right category ID
                .collection("posts")
                .document(postId)
                .update(updateData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(EditPostActivity.this, "Post updated successfully", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(EditPostActivity.this, "Error updating post", Toast.LENGTH_SHORT).show();
                });
    }
}