package com.example.catahome;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.example.catahome.Utils.FirebaseUtil;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

public class NormalUserPage extends AppCompatActivity {

    FirebaseAuth auth;
    ImageView profileButton;
    private FirebaseFirestore db;
    Button logoutbutton;
    private TextView normal_userDetails;
    private FirebaseUser normal_user;
    BottomNavigationView normal_bottomNavigation;
    ForumFrag forumFrag;
    AdoptFrag adoptionFrag;
    NotificationFrag notificationFrag;
    ChatFrag chatFrag;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_normal_user_page);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
//        logoutbutton = findViewById(R.id.logout_btn);
        profileButton = findViewById(R.id.profile_btn);
        normal_userDetails = findViewById(R.id.normal_userDetail);
        normal_user = auth.getCurrentUser();
        normal_bottomNavigation = findViewById(R.id.normal_bottomNav);
        forumFrag = new ForumFrag();
        adoptionFrag = new AdoptFrag();
        notificationFrag = new NotificationFrag();
        chatFrag = new ChatFrag();

        // Check if user is logged in
        if (normal_user == null) {
            Intent intent = new Intent(getApplicationContext(), Login.class);
            startActivity(intent);
            finish();
        } else {
            // Fetch username from Firestore
            String userId = normal_user.getUid();
            db.collection("user").document(userId).get().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {
                        String username = document.getString("username");
                        normal_userDetails.setText("Welcome, " + username + "!");
                    } else {
                        normal_userDetails.setText("Welcome, User!");
                        Toast.makeText(NormalUserPage.this, "User data not found.", Toast.LENGTH_SHORT).show();
                    }

                    String role = document.getString("role");
                    // Hide or show the badge symbol based on the role
                    if (role != null && role.equals("badge")) {
                        normal_userDetails.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.badged_checkmark, 0); // Show the badge icon
                    } else {
                        normal_userDetails.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0); // Hide the badge icon
                    }
                } else {
                    normal_userDetails.setText("Welcome, User!");
                    Toast.makeText(NormalUserPage.this, "Error fetching user data: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

            //            // Fetch user data from Firestore
//            String userId = normal_user.getUid();
//            db.collection("user").document(userId).get().addOnCompleteListener(task -> {
//                if (task.isSuccessful()) {
//                    DocumentSnapshot document = task.getResult();
//                    if (document != null && document.exists()) {
//                        String role = document.getString("role");  // Get the user role
//
//                        if ("badge".equals(role)) {
//                            // Fetch the shelter name if the user is a "badge" user
//                            db.collection("badge").document(userId).get().addOnCompleteListener(shelterTask -> {
//                                if (shelterTask.isSuccessful()) {
//                                    DocumentSnapshot shelterDocument = shelterTask.getResult();
//                                    if (shelterDocument != null && shelterDocument.exists()) {
//                                        String shelterName = shelterDocument.getString("shelterName");
//                                        normal_userDetails.setText(shelterName != null ? shelterName : "Unknown Shelter");
//                                    } else {
//                                        normal_userDetails.setText("Unknown Shelter");
//                                        Toast.makeText(NormalUserPage.this, "Shelter data not found.", Toast.LENGTH_SHORT).show();
//                                    }
//
//                                    // Show the badge icon for badge users
//                                    normal_userDetails.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.badge_user, 0);
//                                } else {
//                                    normal_userDetails.setText("Unknown Shelter");
//                                    Toast.makeText(NormalUserPage.this, "Error fetching shelter data: " + shelterTask.getException().getMessage(), Toast.LENGTH_SHORT).show();
//                                }
//                            });
//                        } else {
//                            // Display the regular username for normal users
//                            String username = document.getString("username");
//                            normal_userDetails.setText(username != null ? "Welcome, \n" + username + "!" : "Welcome, User!");
//
//                            // Hide the badge icon for normal users
//                            normal_userDetails.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
//                        }
//                    } else {
//                        normal_userDetails.setText("Welcome, User!");
//                        Toast.makeText(NormalUserPage.this, "User data not found.", Toast.LENGTH_SHORT).show();
//                    }
//                } else {
//                    normal_userDetails.setText("Welcome, User!");
//                    Toast.makeText(NormalUserPage.this, "Error fetching user data: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
//                }
//            });
        }

        profileButton.setOnClickListener(v -> startActivity(new Intent(NormalUserPage.this, ProfilePage.class)));

        // Fetch username from Firestore
        String userId = normal_user.getUid();

        // Fetch and display profile image from Firestore
        db.collection("user").document(userId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document != null && document.exists()) {
                    String profileImage = document.getString("profileImage");
                    if (profileImage != null) {
                        // Use Glide to load the profile image from the URL
                        Glide.with(NormalUserPage.this)
                                .load(profileImage)  // Load the profile image URL from Firestore
                                .apply(RequestOptions.circleCropTransform())  // Apply circular crop for profile picture
                                .placeholder(R.drawable.profile_icon)
                                .into(profileButton);  // Set the image into the ImageView
//
//                                .error(R.drawable.profile_icon)

                    } else {
                        // Set a default image if profileImage is not available
                        profileButton.setImageResource(R.drawable.profile_icon); // Replace with your default image resource
                    }
                } else {
                    // Set a default image if no document is found
                    profileButton.setImageResource(R.drawable.profile_icon); // Replace with your default image resource
                    Toast.makeText(NormalUserPage.this, "User data not found.", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Set a default image in case of an error fetching the data
                profileButton.setImageResource(R.drawable.profile_icon); // Replace with your default image resource
                Toast.makeText(NormalUserPage.this, "Error fetching user data: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        normal_bottomNavigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                if(item.getItemId()== R.id.menu_adoption){
                    if (adoptionFrag.isVisible()) {
                        adoptionFrag.refreshPosts();
                    } else {
                        getSupportFragmentManager().beginTransaction().replace(R.id.normal_content_section, adoptionFrag).commit();
                    }
                }if(item.getItemId()== R.id.menu_forum)
                    getSupportFragmentManager().beginTransaction().replace(R.id.normal_content_section, forumFrag).commit();
                if(item.getItemId()== R.id.menu_notification)
                    getSupportFragmentManager().beginTransaction().replace(R.id.normal_content_section, notificationFrag).commit();
                if(item.getItemId()== R.id.menu_chat)
                    getSupportFragmentManager().beginTransaction().replace(R.id.normal_content_section, chatFrag).commit();
                return true;
            }
        });
        normal_bottomNavigation.setSelectedItemId(R.id.menu_adoption);

//        logoutbutton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                FirebaseAuth.getInstance().signOut();
//                Intent intent = new Intent(getApplicationContext(), Login.class);
//                startActivity(intent);
//                finish();
//            }
//        });
    }

    private void getFCMToken() {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String token = task.getResult();
                if (token != null && !token.isEmpty()) {
                    FirebaseUtil.currentUserDetails().update("fcmToken", token)
                            .addOnCompleteListener(updateTask -> {
                                if (updateTask.isSuccessful()) {
                                    Log.d("FCM", "Token updated successfully");
                                } else {
                                    Log.e("FCM", "Failed to update token", updateTask.getException());
                                }
                            });
                }
            } else {
                Log.e("FCM", "Failed to fetch token", task.getException());
            }
        });
    }
}

