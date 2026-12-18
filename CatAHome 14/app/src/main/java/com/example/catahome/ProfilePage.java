package com.example.catahome;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfilePage extends AppCompatActivity {

    CardView forumCard;
    CardView adoptCard;
    CardView badgeCard;
    CardView chatCard;
    CardView favouriteCard;
    CardView editProfileCard;
    private Button signoutbutton, deleteAccount;
//    DrawerLayout drawerLayout = findViewById(R.id.drawer_layout);

    private TextView profileUsername, profileBio;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private FirebaseUser profileUser;
    ImageView backIcon, profilePic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_page);

        // Initialize Firebase Auth and Firestore
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        profileUser = auth.getCurrentUser();

        profilePic = findViewById(R.id.profileImage);
        forumCard = findViewById(R.id.forumCard);
        adoptCard = findViewById(R.id.adoptCard);
        badgeCard = findViewById(R.id.badgeCard);
        chatCard = findViewById(R.id.helpCard);
        favouriteCard = findViewById(R.id.favouriteCard);
        editProfileCard = findViewById(R.id.editProfileCard);
        signoutbutton = findViewById(R.id.signout_btn);
        profileUsername = findViewById(R.id.userName);
        profileBio = findViewById(R.id.userBio);

        backIcon = findViewById(R.id.back_icon);
        backIcon.setOnClickListener(v -> startActivity(new Intent(ProfilePage.this, NormalUserPage.class)));

        deleteAccount = findViewById(R.id.deleteAccount_btn);
        deleteAccount.setOnClickListener(view -> {
            showDeleteConfirmationDialog();
        });

//        settingIcon.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));


        // Check if user is logged in
        if (profileUser == null) {
            // Redirect to login if no user is logged in
            startActivity(new Intent(ProfilePage.this, Login.class));
            finish();
            return;
        }

        //Fetch username from Firestore
        String userId = profileUser.getUid();
        db.collection("user").document(userId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document != null && document.exists()) {
                    String username = document.getString("username");
                    if (username != null) {
                        profileUsername.setText("Welcome, " + username + "!");
                    } else {
                        profileUsername.setText("Welcome, User!");
                    }

                    String role = document.getString("role");
                    // Hide or show the badge symbol based on the role
                    if (role != null && role.equals("badge")) {
                        profileUsername.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.badged_checkmark, 0); // Show the badge icon
                    } else {
                        profileUsername.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0); // Hide the badge icon
                    }


                } else {
                    profileUsername.setText("Welcome, User!");
                    Toast.makeText(ProfilePage.this, "User data not found.", Toast.LENGTH_SHORT).show();
                }
            } else {
                profileUsername.setText("Welcome, User!");
                Toast.makeText(ProfilePage.this, "Error fetching user data: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

//        // Fetch user data from Firestore
//        String userId = profileUser.getUid();
//        db.collection("user").document(userId).get().addOnCompleteListener(task -> {
//            if (task.isSuccessful()) {
//                DocumentSnapshot document = task.getResult();
//                if (document != null && document.exists()) {
//                    String role = document.getString("role");  // Get the user role
//
//                    if ("badge".equals(role)) {
//                        // Fetch the shelter name if the user is a "badge" user
//                        db.collection("badge").document(userId).get().addOnCompleteListener(shelterTask -> {
//                            if (shelterTask.isSuccessful()) {
//                                DocumentSnapshot shelterDocument = shelterTask.getResult();
//                                if (shelterDocument != null && shelterDocument.exists()) {
//                                    String shelterName = shelterDocument.getString("shelterName");
//                                    profileUsername.setText(shelterName != null ? shelterName : "Unknown Shelter");
//                                } else {
//                                    profileUsername.setText("Unknown Shelter");
//                                    Toast.makeText(ProfilePage.this, "Shelter data not found.", Toast.LENGTH_SHORT).show();
//                                }
//
//                                // Show the badge icon for badge users
//                                profileUsername.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.badge_user, 0);
//                            } else {
//                                profileUsername.setText("Unknown Shelter");
//                                Toast.makeText(ProfilePage.this, "Error fetching shelter data: " + shelterTask.getException().getMessage(), Toast.LENGTH_SHORT).show();
//                            }
//                        });
//                    } else {
//                        // Display the regular username for normal users
//                        String username = document.getString("username");
//                        profileUsername.setText(username != null ? "Welcome, " + username + "!" : "Welcome, User!");
//
//                        // Hide the badge icon for normal users
//                        profileUsername.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
//                    }
//                } else {
//                    profileUsername.setText("Welcome, User!");
//                    Toast.makeText(ProfilePage.this, "User data not found.", Toast.LENGTH_SHORT).show();
//                }
//            } else {
//                profileUsername.setText("Welcome, User!");
//                Toast.makeText(ProfilePage.this, "Error fetching user data: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
//            }
//        });

        // Fetch bio
        db.collection("user").document(userId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document != null && document.exists()) {
                    String bio = document.getString("bio");
                    if (bio != null) {
                        profileBio.setText(bio);
                    } else {
                        profileBio.setText("No caption");
                    }
                } else {
                    profileBio.setText("N0 CAPtion");
                    Toast.makeText(ProfilePage.this, "User data not found.", Toast.LENGTH_SHORT).show();
                }
            } else {
                profileBio.setText("NO CAPTION");
                Toast.makeText(ProfilePage.this, "Error fetching user data: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // Fetch and display profile image from Firestore
        db.collection("user").document(userId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document != null && document.exists()) {
                    String profileImage = document.getString("profileImage");
                    if (profileImage != null) {
                        // Use Glide to load the profile image from the URL
                        Glide.with(ProfilePage.this)
                                .load(profileImage)  // Load the profile image URL from Firestore
                                .apply(RequestOptions.circleCropTransform())  // Apply circular crop for profile picture
                                .placeholder(R.drawable.profile_icon)
                                .into(profilePic);  // Set the image into the ImageView
//
//                                .error(R.drawable.profile_icon)

                    } else {
                        // Set a default image if profileImage is not available
                        profilePic.setImageResource(R.drawable.profile_icon); // Replace with your default image resource
                    }
                } else {
                    // Set a default image if no document is found
                    profilePic.setImageResource(R.drawable.profile_icon); // Replace with your default image resource
                    Toast.makeText(ProfilePage.this, "User data not found.", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Set a default image in case of an error fetching the data
                profilePic.setImageResource(R.drawable.profile_icon); // Replace with your default image resource
                Toast.makeText(ProfilePage.this, "Error fetching user data: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        forumCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfilePage.this, ForumCard.class);
                startActivity(intent);
            }
        });

        adoptCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfilePage.this, AdoptCard.class);
                startActivity(intent);
            }
        });

        badgeCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfilePage.this, BadgeCard.class);
                startActivity(intent);
            }
        });

        chatCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfilePage.this, HelpCard.class);
                startActivity(intent);
            }
        });

        favouriteCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfilePage.this, FavouriteCard.class);
                startActivity(intent);
            }
        });

        editProfileCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfilePage.this, EditProfileCard.class);
                startActivity(intent);
            }
        });

//        signoutbutton.setOnClickListener(v -> startActivity(new Intent(ProfilePage.this, Login.class)));

        signoutbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(getApplicationContext(), Login.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void showDeleteConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(ProfilePage.this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_delete_account, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        dialogView.findViewById(R.id.btnDelete).setOnClickListener(view -> {
            dialog.dismiss();
            deleteUserAccount();
        });

        dialogView.findViewById(R.id.btnCancel).setOnClickListener(view -> dialog.dismiss());

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        }
        dialog.show();
    }

    private void deleteUserAccount() {
        if (profileUser != null) {
            String userUid = profileUser.getUid();

            // Delete user data from Firestore
            db.collection("user")
                    .document(userUid)
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        Log.d("Firestore", "User data deleted successfully from Firestore.");

                        // Delete the user from Firebase Authentication
                        profileUser.delete()
                                .addOnCompleteListener(task -> {
                                    if (task.isSuccessful()) {
                                        Log.d("Auth", "User account deleted successfully.");
                                        Toast.makeText(ProfilePage.this, "Account deleted successfully.", Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(ProfilePage.this, Login.class));
                                        finish();
                                    } else {
                                        Log.e("Auth", "Failed to delete user account.", task.getException());
                                        Toast.makeText(ProfilePage.this, "Failed to delete account. Try again.", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    })
                    .addOnFailureListener(e -> {
                        Log.e("Firestore", "Failed to delete user data from Firestore.", e);
                        Toast.makeText(ProfilePage.this, "Failed to delete data. Try again.", Toast.LENGTH_SHORT).show();
                    });
        }
    }
}


