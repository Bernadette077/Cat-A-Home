package com.example.catahome;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.catahome.Model.User;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.BreakIterator;
import java.util.Date;

public class Register extends AppCompatActivity {
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private EditText signupUsername, signupEmail, signupPassword, signupConfirmPassword;
    private Button signupButton;
    private TextView loginRedirectText;
    ImageView togglePasswordVisibility1, togglePasswordVisibility2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        signupUsername = findViewById(R.id.register_username);
        signupEmail = findViewById(R.id.register_email);
        signupPassword = findViewById(R.id.register_password);
        signupButton = findViewById(R.id.register_button);
        loginRedirectText = findViewById(R.id.loginRedirectText);
        signupConfirmPassword = findViewById(R.id.register_confirmpassword);
        togglePasswordVisibility1 = findViewById(R.id.togglePasswordVisibility1);
        togglePasswordVisibility2 = findViewById(R.id.togglePasswordVisibility2);

        togglePasswordVisibility1.setOnClickListener(view -> {
            // Get the current cursor position
            int cursorPosition = signupPassword.getSelectionStart();

            if(signupPassword.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)){
                //Show password
                signupPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                togglePasswordVisibility1.setImageResource(R.drawable.eye_icon);
            } else{
                //Hide password
                signupPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                togglePasswordVisibility1.setImageResource(R.drawable.eye_icon);
            }

            // Reset the cursor position
            signupPassword.setSelection(cursorPosition);
        });

        togglePasswordVisibility2.setOnClickListener(view -> {
            // Get the current cursor position
            int cursorPosition = signupConfirmPassword.getSelectionStart();

            if(signupConfirmPassword.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)){
                //Show password
                signupConfirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                togglePasswordVisibility2.setImageResource(R.drawable.eye_icon);
            } else{
                //Hide password
                signupConfirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                togglePasswordVisibility2.setImageResource(R.drawable.eye_icon);
            }

            // Reset the cursor position
            signupConfirmPassword.setSelection(cursorPosition);
        });

        signupButton.setOnClickListener(view -> {

            String username = signupUsername.getText().toString().trim();
            String email = signupEmail.getText().toString().trim();
            String pass = signupPassword.getText().toString().trim();
            String confirmpass = signupConfirmPassword.getText().toString().trim();

            if (username.isEmpty()) {
                signupUsername.setError("Username cannot be empty");
            } else if (email.isEmpty()) {
                signupEmail.setError("Email cannot be empty");
            } else if (pass.isEmpty()) {
                signupPassword.setError("Password cannot be empty");
            } else if (confirmpass.isEmpty()) {
                signupConfirmPassword.setError("Confirm Password cannot be empty");
            } else if (!pass.equals(confirmpass)) {
                signupPassword.setError("Passwords do not match");
                signupConfirmPassword.setError("Passwords do not match");
            } else {
                auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Get the user ID
                        String userId = auth.getCurrentUser().getUid();
                        String bio = "Cat Lover <3";
                        String profileImage ="noImage";

                        // Create a User object with the current timestamp
                        Date dateCreated = new Date(); // Use current time for the timestamp
                        User newUser = new User(userId, username, email, "user", pass, dateCreated, bio, profileImage);

                        // Save the User object to Firestore
                        db.collection("user").document(userId).set(newUser).addOnCompleteListener(saveTask -> {
                            if (saveTask.isSuccessful()) {
                                String role = newUser.getRole();

                                if ("admin".equals(role)) {
                                    Toast.makeText(Register.this, "Admin - Register Successful", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(Register.this, MainPage.class));
                                } else if ("badge".equals(role)) {
                                    Toast.makeText(Register.this, "Badge User - Register Successful", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(Register.this, NormalUserPage.class));
                                } else {
                                    Toast.makeText(Register.this, "Normal User - Register Successful", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(Register.this, NormalUserPage.class));
                                }
                                finish();
                            } else {
                                Toast.makeText(Register.this, "Failed to save user data: " + saveTask.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        Toast.makeText(Register.this, "Register Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        loginRedirectText.setOnClickListener(v -> startActivity(new Intent(Register.this, Login.class)));
    }
}
