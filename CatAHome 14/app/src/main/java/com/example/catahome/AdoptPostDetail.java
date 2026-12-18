package com.example.catahome;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.catahome.R;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AdoptPostDetail extends AppCompatActivity {

    private ImageView btnBack;
    private EditText catName, catType, catBreed, catAge;
    private Button btnNext, btnMale, btnFemale, btnUnknown, btnPrevious;
    private String selectedGender = "Unknown";
    private FirebaseFirestore firestore;
    private String postId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adopt_post_detail);

        firestore = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btn_back);
        catName = findViewById(R.id.cat_name);
        catType = findViewById(R.id.cat_type);
        catBreed = findViewById(R.id.cat_breed);
        catAge = findViewById(R.id.cat_age);
        btnNext = findViewById(R.id.btn_next);
        btnMale = findViewById(R.id.cat_gender_male);
        btnFemale = findViewById(R.id.cat_gender_female);
        btnUnknown = findViewById(R.id.cat_gender_unknown);
        btnPrevious = findViewById(R.id.btn_previous);

        postId = getIntent().getStringExtra("postId");

        btnBack.setOnClickListener(v -> finish());
        btnPrevious.setOnClickListener(v -> finish());

        btnMale.setOnClickListener(v -> {
            selectedGender = "Male";
            updateButtonColors();
        });

        btnFemale.setOnClickListener(v -> {
            selectedGender = "Female";
            updateButtonColors();
        });

        btnUnknown.setOnClickListener(v -> {
            selectedGender = "Unknown";
            updateButtonColors();
        });

        btnNext.setOnClickListener(v -> {
            if (isValidCatInfo()) {
                saveCatDetails();
                if (postId != null) {
                    Intent intent = new Intent(this, AdoptPostDetail2.class);
                    intent.putExtra("postId", postId);
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "Post ID is missing!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Please fill in all fields!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveCatDetails() {
        String name = catName.getText().toString().trim();
        String breed = catBreed.getText().toString().trim();
        String type = catType.getText().toString().trim();
        String age = catAge.getText().toString().trim();

        Map<String, Object> catDetails = new HashMap<>();
        catDetails.put("catName", name);
        catDetails.put("catBreed", breed);
        catDetails.put("catType", type);
        catDetails.put("catAge", age);
        catDetails.put("catGender", selectedGender);
        catDetails.put("postId", postId);  // Save the postId as well

        // Update Firestore document
        firestore.collection("cat_details").document(postId)
                .update(catDetails)
                .addOnSuccessListener(aVoid -> {
                    Log.d("CatApp", "Cat details updated successfully!");
                    Toast.makeText(this, "Cat details updated successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.e("CatApp", "Failed to update cat details: " + e.getMessage());
                    Toast.makeText(this, "Failed to update cat details: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private boolean isValidCatInfo() {
        return !catName.getText().toString().isEmpty() &&
                !catType.getText().toString().isEmpty() &&
                !catBreed.getText().toString().isEmpty() &&
                !catAge.getText().toString().isEmpty();
    }

    private void updateButtonColors() {
        btnMale.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.cream));
        btnFemale.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.cream));
        btnUnknown.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.cream));

        if (selectedGender.equals("Male")) {
            btnMale.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.macaroni));
        } else if (selectedGender.equals("Female")) {
            btnFemale.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.macaroni));
        } else {
            btnUnknown.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.macaroni));
        }
    }
}