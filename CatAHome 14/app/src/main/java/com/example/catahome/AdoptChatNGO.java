package com.example.catahome;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.catahome.ChatLog;
import com.example.catahome.Model.User;
import com.example.catahome.R;
import com.example.catahome.adapter.AdoptNGOChatAdapter;
import com.example.catahome.adapter.UserAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdoptChatNGO extends AppCompatActivity {

    ImageView backButton;
    private RecyclerView recyclerView;
    private AdoptNGOChatAdapter adapter;

    private List<User> userList;
    private List<User> filteredUserList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adopt_chat_ngo);

        backButton = findViewById(R.id.btn_back);
        recyclerView = findViewById(R.id.recycler_view_chat_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        userList = new ArrayList<>();
        filteredUserList = new ArrayList<>();
        adapter = new AdoptNGOChatAdapter(filteredUserList);  // Set filtered list to the adapter
        recyclerView.setAdapter(adapter);

        // Set the adapter for user click listener
        adapter = new AdoptNGOChatAdapter(filteredUserList, user -> {
            Intent intent = new Intent(this, ChatLog.class);
            intent.putExtra("uid", user.getUserId());
            intent.putExtra("userName", user.getUsername());
            intent.putExtra("profileImage", user.getProfileImageURL());
            intent.putExtra("isBadged", user.isBadged()); // Send isBadged to ChatLog
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        // Back button logic
        backButton.setOnClickListener(v -> finish());

        // Fetch all users
        fetchUsers();
    }

    private void fetchUsers() {
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        firestore.collection("user")
                .whereIn("role", List.of("badge"))
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        if (querySnapshot != null) {
                            String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid(); // Get current user ID

                            userList.clear(); // Clear the previous user list
                            filteredUserList.clear(); // Clear the filtered list

                            for (DocumentSnapshot document : querySnapshot) {
                                String email = document.getString("email");
                                String username = document.getString("username");
                                String profileImage = document.getString("profileImage");
                                String uid = document.getString("uid");

                                // Skip the current user
                                if (uid != null && !uid.equals(currentUserId)) {
                                    boolean isBadged = "badge".equals(document.getString("role")); // Check if role is 'badge'
                                    User user = new User(email, username, profileImage, uid, isBadged);
                                    userList.add(user);
                                    filteredUserList.add(user);

                                }

                            }
                            adapter.notifyDataSetChanged(); // Update the adapter with the new data
                        }
                    } else {
                        Toast.makeText(this, "Failed to load users.", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void filterUsers(String query) {
        filteredUserList.clear();  // Clear the current filtered list

        if (query.isEmpty()) {
            filteredUserList.addAll(userList);  // If the search query is empty, show all users
        } else {
            for (User user : userList) {
                // Check if the username or email contains the query (case insensitive)
                if (user.getUsername().toLowerCase().contains(query.toLowerCase()) ||
                        user.getEmail().toLowerCase().contains(query.toLowerCase())) {
                    filteredUserList.add(user);  // Add to the filtered list
                }
            }
        }
        adapter.notifyDataSetChanged();  // Notify the adapter to update the RecyclerView
    }
}