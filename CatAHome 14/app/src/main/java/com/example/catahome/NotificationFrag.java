package com.example.catahome;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.example.catahome.Model.NotificationModel;
import com.example.catahome.adapter.NotificationAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class NotificationFrag extends Fragment {

    private RecyclerView recyclerView;
    private NotificationAdapter notificationAdapter; // Create adapter for notifications
    private List<NotificationModel> notifications = new ArrayList<>(); // List to hold notifications

    public NotificationFrag() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notification, container, false);
        recyclerView = view.findViewById(R.id.recyclerview_notifications); // Make sure you have a RecyclerView in the layout file

        notificationAdapter = new NotificationAdapter(notifications);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(notificationAdapter);

        loadNotifications(); // Call method to load notifications

        return view;
    }

    private void loadNotifications() {
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("user").document(currentUserId).collection("notifications")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e("NotificationFrag", "Error fetching notifications", error);
                        return;
                    }
                    notifications.clear();
                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            Log.d("NotificationFrag", "Document data: " + doc.getData()); // Log the document data
                            // Retrieve the isBadged field
                            Boolean isBadged = doc.getBoolean("isBadged");

                            NotificationModel notification = doc.toObject(NotificationModel.class);
                            if (notification != null && isBadged != null) {
                                notification.setBadged(isBadged); // Assume you have a setBadged boolean method in NotificationModel
                            }

                            notifications.add(notification);
                        }
                        notificationAdapter.notifyDataSetChanged();
                    }
                });
    }
}