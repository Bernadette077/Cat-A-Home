package com.example.catahome;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HelpCard extends AppCompatActivity {

    private TextView qus1, qus2, qus3, qus4, qus5, qus6, qus7, qus8;
    private TextView ans1, ans2, ans3, ans4, ans5, ans6, ans7, ans8;
    private ImageView icon1, icon2, icon3, icon4, icon5, icon6, icon7, icon8;
    private TextView currentlyVisibleAnswer = null;
    private ImageView currentlyVisibleIcon = null;
    ImageView arrowIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.card_help);

        // Initialize the views
        qus1 = findViewById(R.id.qus1);
        ans1 = findViewById(R.id.ans1);
        icon1 = findViewById(R.id.icon1);
        qus2 = findViewById(R.id.qus2);
        ans2 = findViewById(R.id.ans2);
        icon2 = findViewById(R.id.icon2);
        qus3 = findViewById(R.id.qus3);
        ans3 = findViewById(R.id.ans3);
        icon3 = findViewById(R.id.icon3);
        qus4 = findViewById(R.id.qus4);
        ans4 = findViewById(R.id.ans4);
        icon4 = findViewById(R.id.icon4);

        qus5 = findViewById(R.id.qus5);
        ans5 = findViewById(R.id.ans5);
        icon5 = findViewById(R.id.icon5);

        qus6 = findViewById(R.id.qus6);
        ans6 = findViewById(R.id.ans6);
        icon6 = findViewById(R.id.icon6);

        qus7 = findViewById(R.id.qus7);
        ans7 = findViewById(R.id.ans7);
        icon7 = findViewById(R.id.icon7);

        qus7 = findViewById(R.id.qus7);
        ans7 = findViewById(R.id.ans7);
        icon7 = findViewById(R.id.icon7);

        qus8 = findViewById(R.id.qus8);
        ans8 = findViewById(R.id.ans8);
        icon8 = findViewById(R.id.icon8);

        arrowIcon = findViewById(R.id.arrow_icon);
        arrowIcon.setOnClickListener(v -> startActivity(new Intent(HelpCard.this, ProfilePage.class)));

        // Set click listeners
        qus1.setOnClickListener(v -> toggleAnswer(ans1, icon1));
        qus2.setOnClickListener(v -> toggleAnswer(ans2, icon2));
        qus3.setOnClickListener(v -> toggleAnswer(ans3, icon3));
        qus4.setOnClickListener(v -> toggleAnswer(ans4, icon4));
        qus5.setOnClickListener(v -> toggleAnswer(ans5, icon5));
        qus6.setOnClickListener(v -> toggleAnswer(ans6, icon6));
        qus7.setOnClickListener(v -> toggleAnswer(ans7, icon7));
        qus8.setOnClickListener(v -> toggleAnswer(ans8, icon8));
    }

    // Method to toggle the visibility of the selected answer and icon
    private void toggleAnswer(TextView answerToToggle, ImageView iconToToggle) {
        if (currentlyVisibleAnswer == answerToToggle) {
            currentlyVisibleAnswer.setVisibility(View.GONE);
            currentlyVisibleIcon.setImageResource(R.drawable.add_icon);
            currentlyVisibleAnswer = null;
            currentlyVisibleIcon = null;
        } else {
            if (currentlyVisibleAnswer != null) {
                currentlyVisibleAnswer.setVisibility(View.GONE);
                currentlyVisibleIcon.setImageResource(R.drawable.add_icon);
            }
            answerToToggle.setVisibility(View.VISIBLE);
            iconToToggle.setImageResource(R.drawable.remove_icon);
            currentlyVisibleAnswer = answerToToggle;
            currentlyVisibleIcon = iconToToggle;
        }
    }
}

//public class HelpCard extends AppCompatActivity {
//
//    ImageView arrowIcon;
//    private TextView qus1, qus2, qus3;
//    private TextView ans1, ans2, ans3;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.card_help);
//
//        // Initialize the views
//        qus1 = findViewById(R.id.qus1);
//        ans1 = findViewById(R.id.ans1);
//        qus2 = findViewById(R.id.qus2);
//        ans2 = findViewById(R.id.ans2);
//        qus3 = findViewById(R.id.qus3);
//        ans3 = findViewById(R.id.ans3);
//
//        // Set click listeners
//        qus1.setOnClickListener(v -> showAnswer(ans1));
//        qus2.setOnClickListener(v -> showAnswer(ans2));
//        qus3.setOnClickListener(v -> showAnswer(ans3));
//
//        arrowIcon = findViewById(R.id.arrow_icon);
//        arrowIcon.setOnClickListener(v -> startActivity(new Intent(HelpCard.this, ProfilePage.class)));
//    }
//
//    // Method to show the selected answer and hide the others
//    private void showAnswer(TextView answerToShow) {
//        ans1.setVisibility(View.GONE);
//        ans2.setVisibility(View.GONE);
//        ans3.setVisibility(View.GONE);
//        answerToShow.setVisibility(View.VISIBLE);
//    }
//}