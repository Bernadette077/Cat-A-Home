package com.example.catahome;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;

import com.example.catahome.Model.User;
import com.example.catahome.Utils.AndroidUtils;
import com.example.catahome.Utils.FirebaseUtil;

public class SplashPage extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_page);

        if (FirebaseUtil.isLoggedIn() && getIntent().getExtras() != null) {
            String userId = getIntent().getExtras().getString("uid");
            if (userId != null) {
                FirebaseUtil.allUserCollectionReference().document(userId).get()
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                User model = task.getResult().toObject(User.class);

                                Intent mainIntent = new Intent(this, MainPage.class);
                                mainIntent.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                                startActivity(mainIntent);

                                Intent intent = new Intent(this, ChatLog.class);
                                AndroidUtils.passUserModelAsIntent(intent, model);
                                intent.putExtra("uid", userId); // Ensure UID is passed here
                                intent.putExtra("profileImage", model.getProfileImageURL()); // Ensure UID is passed here
                                intent.putExtra("username", model.getUsername()); // Ensure UID is passed here
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(intent);
                            } else {
                                Log.e("Notification", "User data fetch failed", task.getException());
                            }
                        });
            }
        }
        else{
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    startActivity(new Intent(SplashPage.this,Login.class));
                    finish();
                }
            }, 3000);
        }

    }
}