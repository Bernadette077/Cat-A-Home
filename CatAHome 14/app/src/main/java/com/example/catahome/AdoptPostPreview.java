package com.example.catahome;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.example.catahome.AdoptFrag;
import com.example.catahome.R;
import com.example.catahome.adapter.AdoptPostAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.squareup.picasso.Picasso;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AdoptPostPreview extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private FirebaseAuth auth;
    private String postId;
    private String userUid;

    private ImageView postUserProfile, postCatPhoto, btnBack;
    private TextView postUsername, postTimeDate, postTitle, postLocation, postCatGender, postCatType,
            postCatBreed, postCatAge, postCatFerocious, postCatInjuries, postCatIllness, postDescription;
    private Button btnPrevious, btnPost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adopt_post_preview);

        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // Initialize views
        postUserProfile = findViewById(R.id.post_user_profile);
        postCatPhoto = findViewById(R.id.post_cat_photo);
        postUsername = findViewById(R.id.post_username);
        postTimeDate = findViewById(R.id.post_time_date);
        postTitle = findViewById(R.id.post_title);
        postLocation = findViewById(R.id.post_location);
        postCatGender = findViewById(R.id.post_cat_gender);
        postCatType = findViewById(R.id.post_cat_type);
        postCatBreed = findViewById(R.id.post_cat_breed);
        postCatAge = findViewById(R.id.post_cat_age);
        postCatFerocious = findViewById(R.id.post_cat_ferocious);
        postCatInjuries = findViewById(R.id.post_cat_injuries);
        postCatIllness = findViewById(R.id.post_cat_illness);
        postDescription = findViewById(R.id.post_description);
        btnPrevious = findViewById(R.id.btn_previous);
        btnPost = findViewById(R.id.btn_post);
        btnBack = findViewById(R.id.btn_back);

        // Retrieve postId from Intent
        postId = getIntent().getStringExtra("postId");
        if (postId == null) {
            Toast.makeText(this, "Error: No post ID provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null) {
            userUid = currentUser.getUid(); // Get current user's UID
        } else {
            Toast.makeText(this, "Error: User is not authenticated", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadPostDetails();

        // Set onClick listeners for buttons
        btnBack.setOnClickListener(v -> finish());
        btnPrevious.setOnClickListener(v -> finish());
        btnPost.setOnClickListener(v -> submitPost());
    }

    private void loadPostDetails() {
        firestore.collection("cat_details").document(postId).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        DocumentSnapshot document = task.getResult();

                        if (document != null && document.exists()) {
                            fetchUserData(userUid); // Load user data

                            // Set post details in TextViews
                            postTitle.setText(document.getString("catName"));
                            postLocation.setText(document.getString("catLocation"));
                            postCatGender.setText("Gender: " + document.getString("catGender"));
                            postCatType.setText("Type: " + document.getString("catType"));
                            postCatBreed.setText("Breed: " + document.getString("catBreed"));
                            postCatAge.setText("Age: " + document.getString("catAge"));
                            postCatFerocious.setText("Ferocious: " + document.getString("catFerocious"));
                            postCatInjuries.setText("Injuries: " + document.getString("catInjuries"));
                            postCatIllness.setText("Illness: " + document.getString("catIllness"));
                            postDescription.setText(document.getString("catDescription"));

                            // Load cat photo using Glide
                            String imageUrl = document.getString("imageUrl");
                            postCatPhoto.setTag(imageUrl);  // Set the URL as a tag
                            if (imageUrl != null && !imageUrl.isEmpty()) {
                                Glide.with(this)
                                        .load(imageUrl)
                                        .placeholder(R.drawable.placeholder_image)
                                        .error(R.drawable.error_image)
                                        .into(postCatPhoto);
                            } else {
                                postCatPhoto.setImageResource(R.drawable.placeholder_image);
                            }
                        } else {
                            Toast.makeText(this, "Post does not exist", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Failed to load post details", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchUserData(String userUid) {
        firestore.collection("user")
                .whereEqualTo("uid", userUid)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String username = document.getString("username");
                            String profileImage = document.getString("profileImage");

                            postUsername.setText(username);

                            if (profileImage != null) {
                                postUserProfile.setTag(profileImage);
                                Glide.with(this).load(profileImage)
                                        .placeholder(R.drawable.profile_icon)
                                        .into(postUserProfile);
                            } else {
                                postUserProfile.setImageResource(R.drawable.error_image);
                            }

                            // Set the current date and time formatted
                            String currentDateTime = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                                    .format(Calendar.getInstance().getTime());
                            postTimeDate.setText(currentDateTime);
                        }
                    } else {
                        postUsername.setText("Unknown User");
                        postUserProfile.setImageResource(R.drawable.error_image);
                        Toast.makeText(this, "Failed to load user details", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void submitPost() {
        // Ensure userUid is valid
        if (userUid == null) {
            Toast.makeText(this, "Error: User UID is null.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Prepare the post data
        Map<String, Object> post = new HashMap<>();
        post.put("postId", postId);
        post.put("userUid", userUid);
        post.put("username", postUsername.getText().toString());
        String profileImage = postUserProfile.getTag() != null ? postUserProfile.getTag().toString() : null;
        post.put("profileImage", profileImage);
        post.put("timestamp", com.google.firebase.Timestamp.now());
        post.put("catName", postTitle.getText().toString());
        post.put("catLocation", postLocation.getText().toString());
        post.put("catGender", postCatGender.getText().toString().replace("Gender: ", "")); // Adjust as necessary
        post.put("catType", postCatType.getText().toString().replace("Type: ", "")); // Adjust as necessary
        post.put("catBreed", postCatBreed.getText().toString().replace("Breed: ", "")); // Adjust as necessary
        post.put("catAge", postCatAge.getText().toString().replace("Age: ", "")); // Adjust as necessary
        post.put("catFerocious", postCatFerocious.getText().toString().replace("Ferocious: ", "")); // Adjust as necessary
        post.put("catInjuries", postCatInjuries.getText().toString().replace("Injuries: ", "")); // Adjust as necessary
        post.put("catIllness", postCatIllness.getText().toString().replace("Illness: ", "")); // Adjust as necessary
        post.put("catDescription", postDescription.getText().toString());
        String imageUrl = postCatPhoto.getTag() != null ? postCatPhoto.getTag().toString() : null;
        post.put("imageUrl", imageUrl);
        post.put("isBook", false);
        post.put("isComplete", false);

        // Update Firestore with complete post data
        firestore.collection("cat_details").document(postId).set(post)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Post submitted successfully", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(AdoptPostPreview.this, NormalUserPage.class);
                        intent.putExtra("showAdoptFrag", true);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to submit post", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}

//package com.example.catahome;
//
//import android.content.Intent;
//import android.os.Bundle;
//import android.util.Log;
//import android.widget.Button;
//import android.widget.ImageView;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.fragment.app.Fragment;
//import androidx.fragment.app.FragmentTransaction;
//
//import com.bumptech.glide.Glide;
//import com.example.catahome.AdoptFrag;
//import com.example.catahome.R;
//import com.example.catahome.adapter.AdoptPostAdapter;
//import com.google.firebase.auth.FirebaseAuth;
//import com.google.firebase.auth.FirebaseUser;
//import com.google.firebase.firestore.DocumentSnapshot;
//import com.google.firebase.firestore.FirebaseFirestore;
//import com.google.firebase.firestore.QueryDocumentSnapshot;
//import com.squareup.picasso.Picasso;
//
//import java.text.SimpleDateFormat;
//import java.util.Calendar;
//import java.util.HashMap;
//import java.util.Locale;
//import java.util.Map;
//
//public class AdoptPostPreview extends AppCompatActivity {
//
//    private FirebaseFirestore firestore;
//    private FirebaseAuth auth;
//    private String postId;
//    private String userUid;
//
//    private ImageView postUserProfile, postCatPhoto, btnBack;
//    private TextView postUsername, postTimeDate, postTitle, postLocation, postCatGender, postCatType,
//            postCatBreed, postCatAge, postCatFerocious, postCatInjuries, postCatIllness, postDescription;
//    private Button btnPrevious, btnPost;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_adopt_post_preview);
//
//        firestore = FirebaseFirestore.getInstance();
//        auth = FirebaseAuth.getInstance();
//
//        // Initialize views
//        postUserProfile = findViewById(R.id.post_user_profile);
//        postCatPhoto = findViewById(R.id.post_cat_photo);
//        postUsername = findViewById(R.id.post_username);
//        postTimeDate = findViewById(R.id.post_time_date);
//        postTitle = findViewById(R.id.post_title);
//        postLocation = findViewById(R.id.post_location);
//        postCatGender = findViewById(R.id.post_cat_gender);
//        postCatType = findViewById(R.id.post_cat_type);
//        postCatBreed = findViewById(R.id.post_cat_breed);
//        postCatAge = findViewById(R.id.post_cat_age);
//        postCatFerocious = findViewById(R.id.post_cat_ferocious);
//        postCatInjuries = findViewById(R.id.post_cat_injuries);
//        postCatIllness = findViewById(R.id.post_cat_illness);
//        postDescription = findViewById(R.id.post_description);
//        btnPrevious = findViewById(R.id.btn_previous);
//        btnPost = findViewById(R.id.btn_post);
//        btnBack = findViewById(R.id.btn_back);
//
//        // Retrieve postId from Intent
//        postId = getIntent().getStringExtra("postId");
//        if (postId == null) {
//            Toast.makeText(this, "Error: No post ID provided", Toast.LENGTH_SHORT).show();
//            finish();
//            return;
//        }
//
//        FirebaseUser currentUser = auth.getCurrentUser();
//        if (currentUser != null) {
//            userUid = currentUser.getUid(); // Get current user's UID
//        } else {
//            Toast.makeText(this, "Error: User is not authenticated", Toast.LENGTH_SHORT).show();
//            finish();
//            return;
//        }
//
//        loadPostDetails();
//
//        // Set onClick listeners for buttons
//        btnBack.setOnClickListener(v -> finish());
//        btnPrevious.setOnClickListener(v -> finish());
//        btnPost.setOnClickListener(v -> submitPost());
//    }
//
//    private void loadPostDetails() {
//        firestore.collection("cat_details").document(postId).get()
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful() && task.getResult() != null) {
//                        DocumentSnapshot document = task.getResult();
//
//                        if (document != null && document.exists()) {
//                            fetchUserData(userUid); // Load user data
//
//                            // Set post details in TextViews
//                            postTitle.setText(document.getString("catName"));
//                            postLocation.setText(document.getString("catLocation"));
//                            postCatGender.setText("Gender: " + document.getString("catGender"));
//                            postCatType.setText("Type: " + document.getString("catType"));
//                            postCatBreed.setText("Breed: " + document.getString("catBreed"));
//                            postCatAge.setText("Age: " + document.getString("catAge"));
//                            postCatFerocious.setText("Ferocious: " + document.getString("catFerocious"));
//                            postCatInjuries.setText("Injuries: " + document.getString("catInjuries"));
//                            postCatIllness.setText("Illness: " + document.getString("catIllness"));
//                            postDescription.setText(document.getString("catDescription"));
//
//                            // Load cat photo using Glide
//                            String imageUrl = document.getString("imageUrl");
//                            postCatPhoto.setTag(imageUrl);  // Set the URL as a tag
//                            if (imageUrl != null && !imageUrl.isEmpty()) {
//                                Glide.with(this)
//                                        .load(imageUrl)
//                                        .placeholder(R.drawable.placeholder_image)
//                                        .error(R.drawable.error_image)
//                                        .into(postCatPhoto);
//                            } else {
//                                postCatPhoto.setImageResource(R.drawable.placeholder_image);
//                            }
//                        } else {
//                            Toast.makeText(this, "Post does not exist", Toast.LENGTH_SHORT).show();
//                        }
//                    } else {
//                        Toast.makeText(this, "Failed to load post details", Toast.LENGTH_SHORT).show();
//                    }
//                });
//    }
//
//    private void fetchUserData(String userUid) {
//        firestore.collection("user")
//                .whereEqualTo("uid", userUid)
//                .get()
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful()) {
//                        for (QueryDocumentSnapshot document : task.getResult()) {
//                            String username = document.getString("username");
//                            String profileImage = document.getString("profileImage");
//
//                            postUsername.setText(username);
//
//                            if (profileImage != null) {
//                                postUserProfile.setTag(profileImage);
//                                Glide.with(this).load(profileImage)
//                                        .placeholder(R.drawable.profile_icon)
//                                        .into(postUserProfile);
//                            } else {
//                                postUserProfile.setImageResource(R.drawable.error_image);
//                            }
//
//                            // Set the current date and time formatted
//                            String currentDateTime = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
//                                    .format(Calendar.getInstance().getTime());
//                            postTimeDate.setText(currentDateTime);
//                        }
//                    } else {
//                        postUsername.setText("Unknown User");
//                        postUserProfile.setImageResource(R.drawable.error_image);
//                        Toast.makeText(this, "Failed to load user details", Toast.LENGTH_SHORT).show();
//                    }
//                });
//    }
//
//    private void submitPost() {
//        // Ensure userUid is valid
//        if (userUid == null) {
//            Toast.makeText(this, "Error: User UID is null.", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        // Prepare the post data
//        Map<String, Object> post = new HashMap<>();
//        post.put("postId", postId);
//        post.put("userUid", userUid);
//        post.put("username", postUsername.getText().toString());
//        String profileImage = postUserProfile.getTag() != null ? postUserProfile.getTag().toString() : null;
//        post.put("profileImage", profileImage);
//        post.put("timestamp", com.google.firebase.Timestamp.now());
//        post.put("catName", postTitle.getText().toString());
//        post.put("catLocation", postLocation.getText().toString());
//        post.put("catGender", postCatGender.getText().toString().replace("Gender: ", "")); // Adjust as necessary
//        post.put("catType", postCatType.getText().toString().replace("Type: ", "")); // Adjust as necessary
//        post.put("catBreed", postCatBreed.getText().toString().replace("Breed: ", "")); // Adjust as necessary
//        post.put("catAge", postCatAge.getText().toString().replace("Age: ", "")); // Adjust as necessary
//        post.put("catFerocious", postCatFerocious.getText().toString().replace("Ferocious: ", "")); // Adjust as necessary
//        post.put("catInjuries", postCatInjuries.getText().toString().replace("Injuries: ", "")); // Adjust as necessary
//        post.put("catIllness", postCatIllness.getText().toString().replace("Illness: ", "")); // Adjust as necessary
//        post.put("catDescription", postDescription.getText().toString());
//        String imageUrl = postCatPhoto.getTag() != null ? postCatPhoto.getTag().toString() : null;
//        post.put("imageUrl", imageUrl);
//        post.put("isBook", false);
//        post.put("isComplete", false);
//
//        // Update Firestore with complete post data
//        firestore.collection("cat_details").document(postId).set(post)
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful()) {
//                        Toast.makeText(this, "Post submitted successfully", Toast.LENGTH_SHORT).show();
//
//                        Intent intent = new Intent(AdoptPostPreview.this, MainPage.class);
//                        intent.putExtra("showAdoptFrag", true);
//                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
//                        startActivity(intent);
//                        finish(); // Optional: Finish the current activity
//                    } else {
//                        Toast.makeText(this, "Failed to submit post", Toast.LENGTH_SHORT).show();
//                    }
//                });
//    }
//}