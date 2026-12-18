package com.example.catahome;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AdoptBookCatPost extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private FirebaseAuth auth;
    private String postId;
    private String userUid;
    private ImageView postUserProfile, postCatPhoto, btnBack;
    private TextView postUsername, postTimeDate, postTitle, postLocation, postCatGender, postCatType,
            postCatBreed, postCatAge, postCatFerocious, postCatInjuries, postCatIllness, postDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adopt_book_cat_post);

        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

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
        btnBack = findViewById(R.id.btn_back);

        postId = getIntent().getStringExtra("postId");
        userUid = getIntent().getStringExtra("userUid");
        if (postId == null) {
            Toast.makeText(this, "Error: No post ID provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadPostDetails();

        btnBack.setOnClickListener(v -> finish());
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

                            postUsername.setText(username);

                            String profileImage = document.getString("profileImage");
                            postUserProfile.setTag(profileImage);

                            Drawable placeholderDrawable = ContextCompat.getDrawable(postUserProfile.getContext(), R.drawable.person_icon);

                            // Apply the coffee color tint to the drawable
                            int coffeeColor = ContextCompat.getColor(postUserProfile.getContext(), R.color.coffee);
                            if (placeholderDrawable != null) {
                                placeholderDrawable.setColorFilter(coffeeColor, PorterDuff.Mode.SRC_IN);
                            }

                            if (profileImage != null && !profileImage.isEmpty()) {
                                Glide.with(this)
                                        .load(profileImage)
                                        .placeholder(placeholderDrawable)
                                        .error(R.drawable.error_image)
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
}