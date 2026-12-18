package com.example.catahome;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.catahome.AdoptAddPhoto;
import com.example.catahome.R;

public class AdoptCreatePost extends AppCompatActivity {

    private ImageView btnBack;
    private Button btnContactNGO, btnAddPost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adopt_create_post);

        btnBack = findViewById(R.id.btn_back);
        btnContactNGO = findViewById(R.id.btn_contact_ngo);
        btnAddPost = findViewById(R.id.btn_add_post);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnContactNGO.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Intent intent = new Intent(AdoptCreatePost.this, AdoptChatNGO.class);
                    startActivity(intent);
                } catch (Exception e) {
                    Log.e("AdoptCreatePost", "Error starting adopt_chat_ngo", e);
                }
            }
        });

        btnAddPost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent;
                intent = new Intent(AdoptCreatePost.this, AdoptAddPhoto.class);
                startActivity(intent);
            }
        });
    }
}