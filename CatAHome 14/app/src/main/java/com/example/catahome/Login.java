package com.example.catahome;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.catahome.Model.User;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.Date;

public class Login extends AppCompatActivity {

    EditText editTextEmail, editTextPassword;
    Button loginBtn;
    FirebaseAuth mAuth;
    ProgressBar progressBar;
    TextView textView;
    TextView forgotPassword;
    ImageView togglePasswordVisibility;

    @Override
    public void onStart() {
        super.onStart();
        // Check if user is signed in (non-null) and update UI accordingly.
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            navigateBasedOnRole(currentUser.getUid());
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        editTextEmail = findViewById(R.id.login_email);
        editTextPassword = findViewById(R.id.login_password);
        forgotPassword = findViewById(R.id.forgot_password);
        loginBtn = findViewById(R.id.login_button);
        progressBar = findViewById(R.id.progBar);
        textView = findViewById(R.id.registerRedirectText);
        togglePasswordVisibility = findViewById(R.id.togglePasswordVisibility);

        textView.setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), Register.class);
            startActivity(intent);
            finish();
        });

        togglePasswordVisibility.setOnClickListener(view -> {
            // Get the current cursor position
            int cursorPosition = editTextPassword.getSelectionStart();

            if(editTextPassword.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)){
                //Show password
                editTextPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                togglePasswordVisibility.setImageResource(R.drawable.eye_icon);
            } else{
                //Hide password
                editTextPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                togglePasswordVisibility.setImageResource(R.drawable.eye_icon);
            }

            // Reset the cursor position
            editTextPassword.setSelection(cursorPosition);
        });

        forgotPassword.setOnClickListener(view -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(Login.this);
            View dialogView = getLayoutInflater().inflate(R.layout.dialog_forgot, null);
            EditText emailBox = dialogView.findViewById(R.id.emailBox);
            builder.setView(dialogView);
            AlertDialog dialog = builder.create();

            dialogView.findViewById(R.id.btnReset).setOnClickListener(view1 -> {
                String userEmail = emailBox.getText().toString();

                if (TextUtils.isEmpty(userEmail) || !Patterns.EMAIL_ADDRESS.matcher(userEmail).matches()) {
                    Toast.makeText(Login.this, "Enter your registered email id", Toast.LENGTH_SHORT).show();
                    return;
                }
                mAuth.sendPasswordResetEmail(userEmail).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(Login.this, "Check your email", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    } else {
                        Toast.makeText(Login.this, "Unable to send, failed", Toast.LENGTH_SHORT).show();
                    }
                });
            });
            dialogView.findViewById(R.id.btnCancel).setOnClickListener(view12 -> dialog.dismiss());
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
            }
            dialog.show();
        });

//        loginBtn.setOnClickListener(v -> {
//            progressBar.setVisibility(View.GONE);
//            String email = editTextEmail.getText().toString().trim();
//            String pass = editTextPassword.getText().toString().trim();
//
//            if (!email.isEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
//                if (!pass.isEmpty()) {
//                    mAuth.signInWithEmailAndPassword(email, pass).addOnSuccessListener(authResult -> {
//                        navigateBasedOnRole(mAuth.getCurrentUser().getUid());
//                    }).addOnFailureListener(e -> {
//                        Toast.makeText(Login.this, "Login Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//                    });
//                } else {
//                    editTextPassword.setError("Password cannot be empty");
//                }
//            } else if (email.isEmpty()) {
//                editTextEmail.setError("Email cannot be empty");
//            } else {
//                editTextEmail.setError("Please enter a valid email");
//            }
//        });
//    }

        loginBtn.setOnClickListener(v -> {
            progressBar.setVisibility(View.GONE);
            String email = editTextEmail.getText().toString().trim();
            String pass = editTextPassword.getText().toString().trim();

            if (!email.isEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                if (!pass.isEmpty()) {
                    mAuth.signInWithEmailAndPassword(email, pass).addOnSuccessListener(authResult -> {
                        String userId = mAuth.getCurrentUser().getUid();
                        FirebaseFirestore db = FirebaseFirestore.getInstance();

                        // Fetch the user document from Firestore
                        db.collection("user").document(userId).get().addOnCompleteListener(task -> {
                            if (task.isSuccessful() && task.getResult() != null) {
                                DocumentSnapshot document = task.getResult();
                                String username = document.getString("username");
                                String role = document.getString("role");
                                Timestamp timestamp = document.getTimestamp("dateCreated");
                                Date dateCreated = timestamp != null ? timestamp.toDate() : null;
                                String profileImage = document.getString("profileImage");
                                String bio = document.getString("bio");

                                // Create an updated User object with the current password
                                User updatedUser = new User(userId, username, email, role, pass, dateCreated, bio, profileImage);

                                // Update the Firestore document with the new User object
                                db.collection("user").document(userId).set(updatedUser).addOnCompleteListener(saveTask -> {
                                    if (saveTask.isSuccessful()) {
                                        Toast.makeText(Login.this, "Password updated in Firestore!", Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(Login.this, "Failed to update password in Firestore", Toast.LENGTH_SHORT).show();
                                    }
                                });

                            } else {
                                Toast.makeText(Login.this, "Failed to retrieve user data", Toast.LENGTH_SHORT).show();
                            }
                        });
                        // Navigate based on user role
                        navigateBasedOnRole(mAuth.getCurrentUser().getUid());
                    }).addOnFailureListener(e -> {
                        Toast.makeText(Login.this, "Login Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                } else {
                    editTextPassword.setError("Password cannot be empty");
                }
            } else if (email.isEmpty()) {
                editTextEmail.setError("Email cannot be empty");
            } else {
                editTextEmail.setError("Please enter a valid email");
            }
        });
    }

    private void navigateBasedOnRole(String uid) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("user").document(uid).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String role = documentSnapshot.getString("role");

                if ("admin".equals(role)) {
                    Toast.makeText(Login.this, "Admin - Login Successful", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(Login.this, MainPage.class));
                    finish();
                } else if ("badge".equals(role)) {
                    Toast.makeText(Login.this, "Badge User - Login Successful", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(Login.this, NormalUserPage.class));
                    finish();
                } else {
                    Toast.makeText(Login.this, "Normal User - Login Successful", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(Login.this, NormalUserPage.class));
                    finish();
                }
            } else {
                Toast.makeText(Login.this, "Role not found. Contact support.", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(Login.this, "Failed to fetch role: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}

