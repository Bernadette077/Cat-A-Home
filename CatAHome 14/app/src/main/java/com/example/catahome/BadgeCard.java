package com.example.catahome;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.catahome.Model.BadgeModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class BadgeCard extends AppCompatActivity {

    ImageView arrowIcon;
    EditText shelterName, picName, email, contactNo, websiteUrl, location;
    Button submitButton;

    private FirebaseAuth auth;
    private FirebaseFirestore db;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_badge_card);

        // Initialize Firebase Auth and Firestore
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        arrowIcon = findViewById(R.id.arrow_icon);
        shelterName = findViewById(R.id.shelterName);
        picName = findViewById(R.id.picName);
        email = findViewById(R.id.email);
        contactNo = findViewById(R.id.contactNo);
        websiteUrl = findViewById(R.id.website);
        location = findViewById(R.id.location);
        submitButton = findViewById(R.id.submitButton);

        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            // Retrieve the existing data for the current user
            db.collection("badge").document(userId).get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    // Deserialize the document to a Badge object
                    BadgeModel badgeModelUser = documentSnapshot.toObject(BadgeModel.class);
                    if (badgeModelUser != null) {
                        // Populate the fields with the retrieved data
                        shelterName.setText(badgeModelUser.getShelterName());
                        picName.setText(badgeModelUser.getPicName());
                        email.setText(badgeModelUser.getEmail());
                        contactNo.setText(badgeModelUser.getContactNo());
                        websiteUrl.setText(badgeModelUser.getWebsiteUrl());
                        location.setText(badgeModelUser.getLocation());
                    }
                } else {
                    Toast.makeText(BadgeCard.this, "No existing data found for user", Toast.LENGTH_SHORT).show();
                }
            }).addOnFailureListener(e -> {
                Toast.makeText(BadgeCard.this, "Failed to retrieve data from Firestore", Toast.LENGTH_SHORT).show();
                Log.e("Firestore", "Error retrieving data: ", e);
            });
        }

        submitButton.setOnClickListener(view -> {
            String Sheltername = shelterName.getText().toString().trim();
            String Picname = picName.getText().toString().trim();
            String Emails = email.getText().toString().trim();
            String Contact = contactNo.getText().toString().trim();
            String Website = websiteUrl.getText().toString().trim();
            String Location = location.getText().toString().trim();

            if (Sheltername.isEmpty()) {
                shelterName.setError("Shelter name cannot be empty");
            } else if (Picname.isEmpty()) {
                picName.setError("PIC name cannot be empty");
            } else if (Emails.isEmpty()) {
                email.setError("Email cannot be empty");
            } else if (Contact.isEmpty()) {
                contactNo.setError("Contact no. cannot be empty");
            } else if (Website.isEmpty()) {
                websiteUrl.setError("Website cannot be empty");
            } else if (Location.isEmpty()) {
                location.setError("Location cannot be empty");
            } else {
                if (currentUser == null) {
                    Toast.makeText(BadgeCard.this, "User not logged in", Toast.LENGTH_SHORT).show();
                    return;
                }
                String userId = currentUser.getUid();

                // Create Badge object with the provided information
                BadgeModel badgeModelUser = new BadgeModel(userId, Sheltername, Picname, Emails, Contact, Website, Location);

                // Save the Badge object to Firestore
                db.collection("badge").document(userId).set(badgeModelUser)
                        .addOnCompleteListener(saveTask -> {
                            if (saveTask.isSuccessful()) {
                                Toast.makeText(BadgeCard.this, "Application submitted!", Toast.LENGTH_SHORT).show();
                            } else {
                                String errorMessage = saveTask.getException() != null ? saveTask.getException().getMessage() : "Unknown error";
                                Log.e("Firestore", "Error updating Firestore: " + errorMessage);
                                Toast.makeText(BadgeCard.this, "Failed to submit application in Firestore", Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });

        arrowIcon.setOnClickListener(v -> startActivity(new Intent(BadgeCard.this, ProfilePage.class)));
    }
}