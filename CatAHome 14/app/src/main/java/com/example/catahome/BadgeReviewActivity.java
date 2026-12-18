package com.example.catahome;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.widget.ImageView;
import android.widget.Toast;
import android.widget.TextView;
import android.widget.Button;

import com.example.catahome.Model.BadgeModel;
import com.example.catahome.adapter.BadgeFormAdapter;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class BadgeReviewActivity extends AppCompatActivity {

    private RecyclerView recyclerViewBadgeForms;
    private BadgeFormAdapter adapter;
    private List<BadgeModel> badgeFormList;
    private ImageView arrowIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_badge_review);

        recyclerViewBadgeForms = findViewById(R.id.recyclerViewBadgeForms);
        arrowIcon = findViewById((R.id.arrow_icon));

        // Initialize the list and adapter
        badgeFormList = new ArrayList<>();
        adapter = new BadgeFormAdapter(badgeFormList, this);

        // Set up RecyclerView
        recyclerViewBadgeForms.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewBadgeForms.setAdapter(adapter);

        // Set up the arrow icon to go back to the previous page
        arrowIcon.setOnClickListener(v -> onBackPressed());

        // Fetch badge applications
        fetchBadgeApplications();
    }
    private void fetchBadgeApplications() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("badge")
                .whereEqualTo("status", "pending") // Query to fetch only "pending" badges
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    badgeFormList.clear();
                    badgeFormList.addAll(queryDocumentSnapshots.toObjects(BadgeModel.class));
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error fetching badge forms: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}

