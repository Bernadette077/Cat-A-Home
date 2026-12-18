package com.example.catahome;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.catahome.Model.CategoryIdHolder;
import com.example.catahome.Model.ForumPost;
import com.example.catahome.Model.TitleCategory;
import com.example.catahome.adapter.ForumAdapter;
import com.example.catahome.adapter.ForumPostAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class Forum extends AppCompatActivity {

    FirebaseAuth auth;
    FirebaseFirestore fb;
    public static final int EDIT_POST_REQUEST_CODE = 1001; // You can use any unique integer
    public static final int ADD_POST_REQUEST_CODE = 1001; // Use an appropriate unique integer
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ForumPostAdapter postAdapter;
    private List<ForumPost> forumPost = new ArrayList<>();
    private List<ForumPost> filteredPosts = new ArrayList<>();
    private String forumTitleId;
    TextView forumTitle;
    FloatingActionButton createButton;
    ImageButton backButton, searchButton;
    ImageView searchFilter;
    EditText searchBar;
    boolean filterNewest = true; // Flag to track filter choice

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forum);



        auth = FirebaseAuth.getInstance();
        fb = FirebaseFirestore.getInstance();

        recyclerView = findViewById(R.id.recyclerview_forum_post);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        searchButton = findViewById(R.id.search_button);
        searchBar = findViewById(R.id.search_bar);
        searchFilter = findViewById(R.id.filter_forum);
        backButton = findViewById(R.id.back_button);
        forumTitle = findViewById(R.id.title_forum);
        forumTitleId = getIntent().getStringExtra("CATEGORY_ID");
        String forumTitleText = getIntent().getStringExtra("CATEGORY_TITLE");

        postAdapter = new ForumPostAdapter(this, forumPost);
        recyclerView.setAdapter(postAdapter);

        backButton.setOnClickListener(v -> finish());

        createButton = findViewById(R.id.create_post_button);
        createButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddPost.class);
            intent.putExtra("CATEGORY_ID", forumTitleId);
            intent.putExtra("CATEGORY_TITLE", forumTitleText);
            startActivityForResult(intent, ADD_POST_REQUEST_CODE); // Use startActivityForResult
        });

        CategoryIdHolder.setCategoryId(forumTitleId);

        // Set the title to the TextView
        if (forumTitleText != null) {
            forumTitle.setText(forumTitleText);
        } else {
            forumTitle.setText("Forum"); // Fallback title
        }

        // Search button click listener
        searchButton.setOnClickListener(v -> {
            searchPosts(); // Call searchPosts to handle filtering based on the search query
        });

        // Filter button click listener
        searchFilter.setOnClickListener(v -> toggleFilter());

        loadPosts(forumTitleId, "");

        // Set up SwipeRefreshLayout
        swipeRefreshLayout.setOnRefreshListener(() -> {
            // Reload the posts
            loadPosts(forumTitleId, "");

            // Stop the refreshing animation after loading is done
            swipeRefreshLayout.setRefreshing(false);
        });

        loadPosts(forumTitleId, "");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == EDIT_POST_REQUEST_CODE && resultCode == RESULT_OK) {
            loadPosts(forumTitleId, ""); // Reload posts after editing
        }
        // For the case when returning from AddPost
        if (requestCode == ADD_POST_REQUEST_CODE && resultCode == RESULT_OK) { // Define ADD_POST_REQUEST_CODE if needed
            String returnedCategoryId = data.getStringExtra("CATEGORY_ID");
            loadPosts(returnedCategoryId, ""); // Reload posts with the returned forumTitleId
        }
    }

    private void loadPosts(String categoryId, String searchQuery) {
        if (categoryId == null) {
            Toast.makeText(this, "Invalid category ID.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        swipeRefreshLayout.setRefreshing(true); // Show refresh animation while loading

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("forum")
                .document(categoryId)
                .collection("posts")
                .get()
                .addOnCompleteListener(task -> {
                    swipeRefreshLayout.setRefreshing(false);
                    if (task.isSuccessful()) {
                        forumPost.clear(); // Clear the list to avoid duplicates
                        boolean isFound = false; // To check if any post matches the search query

                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String postTitle = document.getString("postTitle");
                            String postDescription = document.getString("postDescription");
                            if (postTitle == null || postDescription == null) {
                                continue; // Skip this post if any required field is missing
                            }

                            // Check if the post matches the search query
                            if ((postTitle.toLowerCase().contains(searchQuery.toLowerCase())) ||
                                    (postDescription.toLowerCase().contains(searchQuery.toLowerCase())) ||
                                    (document.getString("username").toLowerCase().contains(searchQuery.toLowerCase()))) {

                                String uid = document.getString("uid");
                                String email = document.getString("email");
                                String username = document.getString("username");
                                String profileImageURL = document.getString("profileImage");
                                String postId = document.getId();
                                String postImage = document.getString("postImage");
                                String titleId = document.getString("categoryId");

                                Timestamp timestamp = document.getTimestamp("postTime");
                                if (timestamp == null) {
                                    Log.e("Forum", "Timestamp is null for post ID: " + postId);
                                    continue;
                                }
                                boolean isBadged = document.getBoolean("isBadged") != null && document.getBoolean("isBadged");

                                ForumPost post = new ForumPost();
                                post.setUid(uid);
                                post.setEmail(email);
                                post.setUsername(username);
                                post.setProfileImageURL(profileImageURL);
                                post.setPostId(postId);
                                post.setPostTitle(postTitle);
                                post.setPostDescription(postDescription);
                                post.setPostImage(postImage != null ? postImage : "noImage");
                                post.setPostTime(timestamp);
                                post.setTitleId(titleId);
                                post.setBadged(isBadged);  // Set isBadged in the post object

                                // Fetch like count for this post
                                db.collection("forum")
                                        .document(categoryId)
                                        .collection("posts")
                                        .document(postId)
                                        .collection("likes")
                                        .get()
                                        .addOnCompleteListener(likesTask -> {
                                            if (likesTask.isSuccessful()) {
                                                int likeCount = likesTask.getResult().size();
                                                post.setPostLikes(likeCount);
                                                postAdapter.notifyDataSetChanged(); // Refresh adapter
                                            }
                                        });

                                forumPost.add(post);
                                isFound = true; // At least one post matches the search
                            }
                        }
                        if (isFound) {
                            postAdapter.notifyDataSetChanged();
                            applyFilterOrSearch(); // Apply the filter or search immediately after loading posts
                        } else {
                            Toast.makeText(Forum.this, "No posts found matching your search.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.e("Forum", "Error loading posts", task.getException());
                        Toast.makeText(Forum.this, "Failed to load posts.", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    // Function to handle search
    private void searchPosts() {
        String query = searchBar.getText().toString().toLowerCase().trim(); // Get the query in lowercase and trimmed
        filteredPosts.clear(); // Clear previous filtered posts

        // Make sure to only add posts that match the search query
        for (ForumPost post : forumPost) {
            boolean titleMatch = post.getPostTitle().toLowerCase().contains(query); // Match the title
            boolean descriptionMatch = post.getPostDescription().toLowerCase().contains(query); // Match the description
            boolean usernameMatch = post.getUsername().toLowerCase().contains(query); // Match the description


            // Check if the query matches either title, description, or username
            if (titleMatch || descriptionMatch || usernameMatch) {
                filteredPosts.add(post);
            }
        }

        if (filteredPosts.isEmpty()) {
            Toast.makeText(Forum.this, "No posts found matching your search.", Toast.LENGTH_SHORT).show();
        }

        // Apply filter (sorting by newest/oldest) after searching
        applyFilterOrSearch();
    }


    // Function to toggle filter (popup dialog for sorting)
    private void toggleFilter() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Sort Posts")
                .setMessage("Choose how to sort the posts:")
                .setPositiveButton("Newest First", (dialog, id) -> {
                    filterNewest = true;
                    applyFilterOrSearch();
                })
                .setNegativeButton("Oldest First", (dialog, id) -> {
                    filterNewest = false;
                    applyFilterOrSearch();
                })
                .setNeutralButton("Reset Filter", (dialog, id) -> {
                    filterNewest = true; // Reset to default sorting
                    filteredPosts.clear(); // Reset search results as well
                    applyFilterOrSearch();
                })
                .create()
                .show();
    }

    // Function to update the adapter with filtered posts
    private void applyFilterOrSearch() {
        // Apply filter logic
        if (filterNewest) {
            filteredPosts.sort((post1, post2) -> post2.getPostTime().compareTo(post1.getPostTime())); // Newest first
        } else {
            filteredPosts.sort((post1, post2) -> post1.getPostTime().compareTo(post2.getPostTime())); // Oldest first
        }

        postAdapter = new ForumPostAdapter(this, filteredPosts.isEmpty() ? forumPost : filteredPosts);
        recyclerView.setAdapter(postAdapter);
        postAdapter.notifyDataSetChanged();
    }
}