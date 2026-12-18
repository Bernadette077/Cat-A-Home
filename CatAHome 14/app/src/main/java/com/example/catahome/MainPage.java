package com.example.catahome;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainPage extends AppCompatActivity {

    FirebaseAuth auth;
    Button button;
    TextView textView;
    FirebaseUser user;
    BottomNavigationView bottomNavigationView;
    AdminReviewFrag reviewFrag;
    AdminUserFrag userFrag;
    AdminHomeFrag homeFrag;
    AdminAdoptFrag adoptFrag;

    private FirebaseFirestore db;
    private TextView admin_userDetails;
    private FirebaseUser admin_user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_page);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        button = findViewById(R.id.logout);
        textView = findViewById(R.id.userDetail);
        user = auth.getCurrentUser();
        reviewFrag = new AdminReviewFrag();
        userFrag = new AdminUserFrag();
        homeFrag = new AdminHomeFrag();
        adoptFrag = new AdminAdoptFrag();
        bottomNavigationView = findViewById(R.id.bottomNav);

        bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                if(item.getItemId()==R.id.menu_home)
                    getSupportFragmentManager().beginTransaction().replace(R.id.main_frame_layout, homeFrag).commit();
                if(item.getItemId()==R.id.menu_user)
                    getSupportFragmentManager().beginTransaction().replace(R.id.main_frame_layout, userFrag).commit();
                if(item.getItemId()==R.id.menu_review)
                    getSupportFragmentManager().beginTransaction().replace(R.id.main_frame_layout, reviewFrag).commit();
                if(item.getItemId()==R.id.menu_adoption)
                    getSupportFragmentManager().beginTransaction().replace(R.id.main_frame_layout, adoptFrag).commit();
                return true;
            }
        });
        bottomNavigationView.setSelectedItemId(R.id.menu_home);

        if (user == null){
            Intent intent = new Intent(getApplicationContext(), Login.class);
            startActivity(intent);
            finish();
        } else {
            // Fetch username from Firestore
            String userId = user.getUid();
            db.collection("user").document(userId).get().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {
                        String username = document.getString("username");
                        textView.setText("Welcome, \n" + username + "!");
                    } else {
                        textView.setText("Welcome, User!");
                        Toast.makeText(MainPage.this, "User data not found.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    textView.setText("Welcome, User!");
                    Toast.makeText(MainPage.this, "Error fetching user data: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }

        button.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(getApplicationContext(), Login.class);
            startActivity(intent);
            finish();
        });

        // Handle settings icon click
        ImageView settingsIcon = findViewById(R.id.logout_icon);
        settingsIcon.setOnClickListener(v -> showLogoutDialog());
    }

    // Method to show the logout dialog
    private void showLogoutDialog() {
        Dialog dialog = new Dialog(MainPage.this);
        dialog.setContentView(R.layout.dialog_logout);

        // Ensure dialog size is wrapped properly to content
        dialog.getWindow().setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);

        Button btnCancel = dialog.findViewById(R.id.btnCancel);
        Button btnLogout = dialog.findViewById(R.id.btnLogout);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(getApplicationContext(), Login.class);
            startActivity(intent);
            finish();
            dialog.dismiss();
        });

        dialog.show();
    }

//    private void showLogoutDialog() {
//        // Create a dialog and set its view to the dialog layout
//        Dialog dialog = new Dialog(MainPage.this);
//        dialog.setContentView(R.layout.dialog_logout);
//
//        // Get references to the buttons in the dialog
//        Button btnCancel = dialog.findViewById(R.id.btnCancel);
//        Button btnLogout = dialog.findViewById(R.id.btnLogout);
//
//        // Set the Cancel button action to dismiss the dialog
//        btnCancel.setOnClickListener(v -> dialog.dismiss());
//
//        // Set the Logout button action to log out the user
//        btnLogout.setOnClickListener(v -> {
//            FirebaseAuth.getInstance().signOut();
//            Intent intent = new Intent(getApplicationContext(), Login.class);
//            startActivity(intent);
//            finish();
//            dialog.dismiss();  // Close the dialog after logout
//        });
//
//        // Show the dialog
//        dialog.show();
//    }
}


//public class MainPage extends AppCompatActivity {
//
//    FirebaseAuth auth;
//    Button button;
//    TextView textView;
//    FirebaseUser user;
//    BottomNavigationView bottomNavigationView;
//    AdminReviewFrag reviewFrag; // forum -> review
//    AdminUserFrag userFrag; // noti -> user
//    AdminHomeFrag homeFrag;
//    AdminAdoptFrag adoptFrag;
//
//    private FirebaseFirestore db;
//    private TextView admin_userDetails;
//    private FirebaseUser admin_user;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_main_page);
//
//        db = FirebaseFirestore.getInstance();
//        auth = FirebaseAuth.getInstance();
//        button = findViewById(R.id.logout);
//        textView = findViewById(R.id.userDetail);
//        user = auth.getCurrentUser();
//        reviewFrag = new AdminReviewFrag();
//        userFrag = new AdminUserFrag();
//        homeFrag = new AdminHomeFrag();
//        adoptFrag = new AdminAdoptFrag();
//        bottomNavigationView = findViewById(R.id.bottomNav);
//        // add search later
//
//        bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
//            @Override
//            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
//                if(item.getItemId()==R.id.menu_home)
//                    getSupportFragmentManager().beginTransaction().replace(R.id.main_frame_layout,homeFrag).commit();
//                if(item.getItemId()==R.id.menu_user)
//                    getSupportFragmentManager().beginTransaction().replace(R.id.main_frame_layout,userFrag).commit();
//                if(item.getItemId()==R.id.menu_review)
//                    getSupportFragmentManager().beginTransaction().replace(R.id.main_frame_layout,reviewFrag).commit();
//                if(item.getItemId()==R.id.menu_adoption)
//                    getSupportFragmentManager().beginTransaction().replace(R.id.main_frame_layout,adoptFrag).commit();
//                return true;
//            }
//        });
//        bottomNavigationView.setSelectedItemId(R.id.menu_home);
//
//        if (user == null){
//            Intent intent = new Intent(getApplicationContext(), Login.class);
//            startActivity(intent);
//            finish();
//        }
//        else {
//            // Fetch username from Firestore
//            String userId = user.getUid();
//            db.collection("user").document(userId).get().addOnCompleteListener(task -> {
//                if (task.isSuccessful()) {
//                    DocumentSnapshot document = task.getResult();
//                    if (document.exists()) {
//                        String username = document.getString("username");
//                        textView.setText("Welcome, \n" + username + "!");
//                    } else {
//                        textView.setText("Welcome, User!");
//                        Toast.makeText(MainPage.this, "User data not found.", Toast.LENGTH_SHORT).show();
//                    }
//                } else {
//                    textView.setText("Welcome, User!");
//                    Toast.makeText(MainPage.this, "Error fetching user data: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
//                }
//            });
//        }
//
//        button.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                FirebaseAuth.getInstance().signOut();
//                Intent intent = new Intent(getApplicationContext(), Login.class);
//                startActivity(intent);
//                finish();
//            }
//        });
//    }
//
//}