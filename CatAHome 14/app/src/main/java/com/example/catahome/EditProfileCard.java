package com.example.catahome;

import android.app.Activity;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.example.catahome.Model.User;
import com.example.catahome.Utils.AndroidUtils;
import com.github.dhaval2404.imagepicker.ImagePicker;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.Date;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;

public class EditProfileCard extends AppCompatActivity {

    private EditText editUsername, editEmail, editPassword, editBio;
    private Button saveButton;
    ImageView togglePasswordVisibility;
    ImageView profilePic;
    ImageView arrowIcon;

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private StorageReference storageRef;

    ActivityResultLauncher<Intent> imagePickLauncher;
    Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile_card);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        editUsername = findViewById(R.id.editUsername);
        editBio = findViewById(R.id.editBio);
        editPassword = findViewById(R.id.editPassword);

        saveButton = findViewById(R.id.saveButton);
        togglePasswordVisibility = findViewById(R.id.togglePasswordVisibility);

        profilePic = findViewById(R.id.profileImage);
        arrowIcon = findViewById(R.id.arrow_icon);
        storage = FirebaseStorage.getInstance();
        storageRef = storage.getReference();

        // Set the default image with a color tint
        profilePic.setImageResource(R.drawable.profile_icon);
        profilePic.setColorFilter(ContextCompat.getColor(this, R.color.coffee), PorterDuff.Mode.SRC_IN);

        imagePickLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null && data.getData() != null) {
                            selectedImageUri = data.getData();

                            // Remove the color filter when a new image is uploaded
                            profilePic.clearColorFilter();

                            // Load the new image into the ImageView
                            AndroidUtils.setProfilePic(this, selectedImageUri, profilePic);
                        }
                    }
                });

        profilePic.setOnClickListener(v -> {
            ImagePicker.with(this).cropSquare().compress(512).maxResultSize(512, 512)
                    .createIntent(new Function1<Intent, Unit>(){
                        @Override
                        public Unit invoke(Intent intent){
                            imagePickLauncher.launch(intent);
                            return null;
                        }
                    });
        });

        saveButton.setOnClickListener(view -> {
            String username = editUsername.getText().toString().trim();
            String password = editPassword.getText().toString().trim();
            String bio = editBio.getText().toString().trim();

            if (username.isEmpty()) {
                editUsername.setError("Username cannot be empty");
            } else if (bio.isEmpty()) {
                editBio.setError("Bio cannot be empty");
            } else if (password.isEmpty()) {
                editPassword.setError("Password cannot be empty");
            } else {
                FirebaseUser currentUser = auth.getCurrentUser();
                if (currentUser == null) {
                    Toast.makeText(EditProfileCard.this, "User not logged in", Toast.LENGTH_SHORT).show();
                    return;
                }
                String userId = currentUser.getUid();

                // If a profile image is selected, upload it to Firebase Storage
                if (selectedImageUri != null) {
                    StorageReference profileImageRef = storageRef.child("profile_pics/" + userId + ".jpg");

                    profileImageRef.putFile(selectedImageUri)
                            .addOnSuccessListener(taskSnapshot -> {
                                profileImageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                                    String profileImageUrl = uri.toString();

                                    // Update password in Firebase Authentication
                                    currentUser.updatePassword(password).addOnCompleteListener(passwordTask -> {
                                        if (passwordTask.isSuccessful()) {
                                            // Retrieve the current user document from Firestore
                                            db.collection("user").document(userId).get().addOnCompleteListener(task -> {
                                                if (task.isSuccessful() && task.getResult() != null) {
                                                    // Get the existing user data
                                                    DocumentSnapshot document = task.getResult();
                                                    String existingEmail = document.getString("email");
                                                    String existingRole = document.getString("role");
                                                    Timestamp timestamp = document.getTimestamp("dateCreated");
                                                    Date dateCreated = timestamp != null ? timestamp.toDate() : null;

                                                    // Create an updated User object with the new password and profile image URL
                                                    User updatedUser = new User(userId, username, existingEmail, existingRole, password, dateCreated, bio, profileImageUrl);

                                                    // Update Firestore with the new User object
                                                    db.collection("user").document(userId).set(updatedUser).addOnCompleteListener(saveTask -> {
                                                        if (saveTask.isSuccessful()) {
                                                            Toast.makeText(EditProfileCard.this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                                                        } else {
                                                            String errorMessage = saveTask.getException() != null ? saveTask.getException().getMessage() : "Unknown error";
                                                            Log.e("Firestore", "Error updating Firestore: " + errorMessage);
                                                            Toast.makeText(EditProfileCard.this, "Failed to update profile in Firestore", Toast.LENGTH_SHORT).show();
                                                        }
                                                    });
                                                } else {
                                                    Toast.makeText(EditProfileCard.this, "Failed to retrieve user data from Firestore", Toast.LENGTH_SHORT).show();
                                                }
                                            });
                                        } else {
                                            String errorMessage = passwordTask.getException() != null ? passwordTask.getException().getMessage() : "Unknown error";
                                            Log.e("Auth", "Error updating password: " + errorMessage);
                                            Toast.makeText(EditProfileCard.this, "Failed to update password in Authentication: " + errorMessage, Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                });
                            })
                            .addOnFailureListener(e -> {
                                Log.e("Firebase", "Error uploading profile image: " + e.getMessage());
                                Toast.makeText(EditProfileCard.this, "Failed to upload profile image", Toast.LENGTH_SHORT).show();
                            });
                } else {
                    // If no image is selected, just update the user's data without changing the image
                    String profileImageUrl = "";  // Or use the previous value from Firestore

                    // Continue with the password and bio update logic here without uploading an image.
                    // (same as previous code block)
                }
            }
        });

        togglePasswordVisibility.setOnClickListener(view -> {
            int cursorPosition = editPassword.getSelectionStart();
            if (editPassword.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                editPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                togglePasswordVisibility.setImageResource(R.drawable.eye_icon);
            } else {
                editPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                togglePasswordVisibility.setImageResource(R.drawable.eye_icon);
            }
            editPassword.setSelection(cursorPosition);
        });

        arrowIcon.setOnClickListener(v -> startActivity(new Intent(EditProfileCard.this, ProfilePage.class)));
    }

}