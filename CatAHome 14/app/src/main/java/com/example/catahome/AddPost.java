package com.example.catahome;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.Manifest;
import android.app.ProgressDialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import com.google.firebase.Timestamp;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.HashMap;

public class AddPost extends AppCompatActivity {

    FirebaseAuth firebaseAuth;
    FirebaseFirestore firestore; // Changed to Firestore

    //permission
    private static final int CAMERA_REQUEST_CODE = 100;
    private static final int STORAGE_REQUEST_CODE = 200;
    //image pick
    private static final int IMAGE_PICK_CAMERA_CODE = 300;
    private static final int IMAGE_PICK_STORAGE_CODE = 400;

    //permission array
    String[] camPermission;
    String[] galPermission;

    //init
    EditText titleInp, descInp;
    ImageView addPhoto, backButton;
    Button upload;
    boolean isBadged = false;

    //user info
    String name, email, uid, dp, forumTitleId;

    Uri image_rui = null;
    ProgressDialog pd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_post);

        //init permission array
        camPermission = new String[]{Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE};
        galPermission = new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE};
        forumTitleId = getIntent().getStringExtra("CATEGORY_ID");
        String forumTitleText = getIntent().getStringExtra("CATEGORY_TITLE");

        backButton = findViewById(R.id.back_button);

        backButton.setOnClickListener(v -> finish());


        pd = new ProgressDialog(this);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance(); // Initialize Firestore

        checkUserStatus();

        //get current user info to include in post
        // Fetch user data from Firestore
        CollectionReference usersCollection = firestore.collection("user"); // Firestore collection reference
        usersCollection.whereEqualTo("email", email).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                for (DocumentSnapshot document : task.getResult()) {
                    name = document.getString("username");
                    email = document.getString("email");
                    dp = document.getString("profileImage");
                    isBadged = "badge".equals(document.getString("role")); // Check if role is 'badge'
                    Log.d("AddPost", "User data fetched successfully");

                }
            } else {
                Toast.makeText(AddPost.this, "Failed to retrieve user info.", Toast.LENGTH_SHORT).show();
                Log.e("AddPost", "No matching user found");

            }
        })
                .addOnFailureListener(e -> Log.e("AddPost", "Error fetching user data", e));


        titleInp = findViewById(R.id.title_input);
        descInp = findViewById(R.id.description_input);
        addPhoto = findViewById(R.id.add_photo);
        upload = findViewById(R.id.upload_post);

        //get img from gallery/camera
        addPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showImagePickDialog();
            }
        });

        //upload button
        upload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //get data like title and desc from edit text
                String title = titleInp.getText().toString().trim();
                String desc = descInp.getText().toString().trim();

                if(TextUtils.isEmpty(title)){
                    Toast.makeText(AddPost.this, "Enter title...", Toast.LENGTH_SHORT).show();
                    return;
                }
                if(TextUtils.isEmpty(desc)){
                    Toast.makeText(AddPost.this, "Enter description...", Toast.LENGTH_SHORT).show();
                    return;
                }
                if(image_rui==null){
                    //post without img
                    uploadData(title, desc, "noImage");
                } else{
                    //post with img
                    uploadData(title, desc, String.valueOf(image_rui));
                }
            }
        });

    }

    private void uploadData(String title, String description, String uri) {
        pd.setMessage("Publishing post...");
        pd.show();

        // Generate unique IDs for postId and postTime
        String postId = String.valueOf(System.currentTimeMillis());
        String postTime = String.valueOf(System.currentTimeMillis());

        String filePathandName = "Posts/" + "post_" + postId;

        if (!uri.equals("noImage")) {
            // Post with image
            StorageReference ref = FirebaseStorage.getInstance().getReference().child(filePathandName);
            ref.putFile(Uri.parse(uri))
                    .addOnSuccessListener(taskSnapshot -> {
                        // Image uploaded, get its URI
                        Task<Uri> uriTask = taskSnapshot.getStorage().getDownloadUrl();
                        while (!uriTask.isSuccessful());
                        String downloadUri = uriTask.getResult().toString();

                        if (uriTask.isSuccessful()) {
                            uploadPostToFirestore(title, description, downloadUri, postId, postTime);
                        }
                    })
                    .addOnFailureListener(e -> {
                        pd.dismiss();
                        Toast.makeText(AddPost.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            // Post without image
            uploadPostToFirestore(title, description, "noImage", postId, postTime);
        }
    }

    private void uploadPostToFirestore(String title, String description, String imageUrl, String postId, String postTime) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Create a HashMap for post data
        HashMap<String, Object> hashMap = new HashMap<>();
        hashMap.put("uid", uid);
        hashMap.put("username", name);
        hashMap.put("email", email);
        hashMap.put("profileImage", dp);
        hashMap.put("isBadged", isBadged);
        hashMap.put("postId", postId);
        hashMap.put("postTitle", title);
        hashMap.put("postDescription", description);
        hashMap.put("postImage", imageUrl);
        hashMap.put("postTime", Timestamp.now());
        hashMap.put("titleId", forumTitleId); // Add titleId to the HashMap


        // Store post data in Firestore
        db.collection("forum")
                .document(forumTitleId)
                .collection("posts")
                .document(postId)
                .set(hashMap)
                .addOnSuccessListener(unused -> {
                    pd.dismiss();
                    Toast.makeText(AddPost.this, "Post published", Toast.LENGTH_SHORT).show();

                    // Reset views
                    titleInp.setText("");
                    descInp.setText("");
                    addPhoto.setImageURI(null);
                    image_rui = null;

                    Intent intent = new Intent(AddPost.this, Forum.class); // Replace ForumActivity with your actual forum activity class
                    intent.putExtra("CATEGORY_ID", forumTitleId); // Add forumTitleId to the Intent
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    pd.dismiss();
                    Toast.makeText(AddPost.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }


    private void showImagePickDialog() {
        String[] options = {"Camera", "Gallery"};

        //dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Choose Image from");

        //option to dialog
        builder.setItems(options, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                //item click handle
                if(which == 0) {
                    if(!checkCameraPermission()) {
                        requestCameraPermission();
                    } else {
                        pickFromCamera();
                    }
                }
                if(which == 1) {
                    if(!checkStoragePermission()) {
                        requestStoragePermission();
                    } else {
                        pickFromGallery();
                    }
                }
            }
        });

        // Show the dialog
        builder.show();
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
        image_rui = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, image_rui);
        startActivityForResult(intent, IMAGE_PICK_CAMERA_CODE);
    }

    private boolean checkStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED;
        } else {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }
    }


    private void requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                    STORAGE_REQUEST_CODE);
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    STORAGE_REQUEST_CODE);
        }
    }


    private boolean checkCameraPermission() {
        //check if storage permission enabled or not
        //true if enabled
        boolean result = ContextCompat.checkSelfPermission(this,
                Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this,
                        Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;


        return result;
    }

    private void requestCameraPermission(){
        ActivityCompat.requestPermissions(this, camPermission, CAMERA_REQUEST_CODE);
    }

    @Override
    protected  void onStart(){
        super.onStart();
        checkUserStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkUserStatus();
    }

    private void checkUserStatus(){
        //get current user
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if(user!=null){
            //user is signed in stay here
            // set email of logged in user
            email = user.getEmail();
            uid = user.getUid();
        } else{
            //user not signed in, go to login page
            startActivity(new Intent(this, Login.class));
            finish();
        }
    }

    //handle permission result
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        switch (requestCode) {
            case STORAGE_REQUEST_CODE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Storage permission granted
                    pickFromGallery();
                } else {
                    // Storage permission denied
                    Toast.makeText(this, "Storage permission is required to access the gallery", Toast.LENGTH_SHORT).show();
                }
                break;

            case CAMERA_REQUEST_CODE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Camera permission granted
                    pickFromCamera();
                } else {
                    // Camera permission denied
                    Toast.makeText(this, "Camera permission is required to take pictures", Toast.LENGTH_SHORT).show();
                }
                break;

            default:
                // Handle other permissions if needed
                break;
        }
    }



    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        //method is called after picking img from cam/gallery
        if(resultCode==RESULT_OK){
            if(requestCode==IMAGE_PICK_STORAGE_CODE){
                //img picked from gallery, get uri of img
                image_rui = data.getData();
                //set to imgview
                addPhoto.setImageURI(image_rui);
            }
            else if(requestCode==IMAGE_PICK_CAMERA_CODE){
                //img picked from camera, get uri of img
                addPhoto.setImageURI(image_rui);
            }
        }
        super.onActivityResult(requestCode, resultCode, data);
    }
}