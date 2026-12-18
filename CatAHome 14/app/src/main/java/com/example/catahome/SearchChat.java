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
import android.widget.Toast;

import com.example.catahome.Model.User;
import com.example.catahome.adapter.UserAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class SearchChat extends AppCompatActivity {

    EditText searchInput;
    ImageButton searchButton;
    ImageButton backButton;
    private RecyclerView recyclerView;
    private UserAdapter userAdapter;

    private List<User> userList;
    private List<User> filteredUserList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_chat);

        searchInput = findViewById(R.id.search_input);
        searchButton = findViewById(R.id.search_chat_button);
        backButton = findViewById(R.id.back_button);
        recyclerView = findViewById(R.id.recyclerview_searchchat);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        userList = new ArrayList<>();
        filteredUserList = new ArrayList<>();
        userAdapter = new UserAdapter(filteredUserList);  // Set filtered list to the adapter
        recyclerView.setAdapter(userAdapter);

        // Set the adapter for user click listener
        userAdapter = new UserAdapter(filteredUserList, user -> {
            Intent intent = new Intent(SearchChat.this, ChatLog.class);
            intent.putExtra("uid", user.getUserId());
            intent.putExtra("userName", user.getUsername());
            intent.putExtra("profileImage", user.getProfileImageURL());
            intent.putExtra("isBadged", user.isBadged()); // Send isBadged to ChatLog
            startActivity(intent);
        });

        recyclerView.setAdapter(userAdapter);

        // Back button logic
        backButton.setOnClickListener(v -> finish());

        // Search functionality
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                filterUsers(charSequence.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable editable) {}
        });

        // Fetch all users
        fetchUsers();

        // Handle the search button click
        searchButton.setOnClickListener(v -> filterUsers(searchInput.getText().toString().trim()));
    }

    private void fetchUsers() {
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        firestore.collection("user")
                .whereIn("role", List.of("user", "badge")) // Only include users with role "user" or "badge"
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
                                String profileImageURL = document.getString("profileImage");
                                String uid = document.getString("uid");

                                // Skip the current user
                                if (uid != null && !uid.equals(currentUserId)) {
                                    boolean isBadged = "badge".equals(document.getString("role")); // Check if role is 'badge'
                                    User user = new User(email, username, profileImageURL, uid, isBadged);
                                    userList.add(user);
                                    filteredUserList.add(user);

                                }

                            }
                            userAdapter.notifyDataSetChanged(); // Update the adapter with the new data
                        }
                    } else {
                        Toast.makeText(SearchChat.this, "Failed to load users.", Toast.LENGTH_SHORT).show();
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
        userAdapter.notifyDataSetChanged();  // Notify the adapter to update the RecyclerView
    }
}
