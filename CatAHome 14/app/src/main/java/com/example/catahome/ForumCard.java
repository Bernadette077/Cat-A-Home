package com.example.catahome;


import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;


import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.example.catahome.Model.ForumModel;
import com.example.catahome.adapter.ForumCardAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;


import java.util.ArrayList;
import java.util.Date;
import java.util.List;


public class ForumCard extends AppCompatActivity {


    private RecyclerView forumRecyclerView;
    private ForumCardAdapter adapter;
    private FirebaseFirestore db;
    private List<ForumModel> forumList = new ArrayList<>();
    private ImageView backIcon;
    private FirebaseStorage storage;
    private StorageReference storageReference;


    String currentUserId;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.card_forum);


        backIcon = findViewById(R.id.back_icon);
        backIcon.setOnClickListener(v -> startActivity(new Intent(ForumCard.this, ProfilePage.class)));


        //Initialized RecyclerView
        forumRecyclerView = findViewById(R.id.CardForum_recycleview);
        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 1);
        forumRecyclerView.setLayoutManager(gridLayoutManager);


        // Initialize Firebase instances
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        storageReference = storage.getReference();


        //Set up adapter for RecyclerView
        adapter = new ForumCardAdapter(forumList);
        forumRecyclerView.setAdapter(adapter);




        loadPosts();
    }


    private void loadPosts() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();  // Get the logged-in user ID


        // Clear the existing forumList to prevent duplications
        forumList.clear();


        // Get all documents in the "forum" collection
        db.collection("forum")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult() != null) {
                            // Iterate through each forum document
                            for (DocumentSnapshot forumDocument : task.getResult()) {
                                // Access posts within each forum
                                db.collection("forum")
                                        .document(forumDocument.getId())
                                        .collection("posts")
                                        .whereEqualTo("uid", userId) // Filter posts by uid
                                        .get()
                                        .addOnCompleteListener(postsTask -> {
                                            if (postsTask.isSuccessful()) {
                                                for (DocumentSnapshot postDocument : postsTask.getResult()) {
                                                    // Retrieve the post data
                                                    String postId = postDocument.getString("postId"); // Assuming there's a field for postId
                                                    Date timestamp = postDocument.getDate("postTime");
                                                    String postTitle = postDocument.getString("postTitle");
                                                    String postCaption = postDocument.getString("postDescription");
                                                    String postImage = postDocument.getString("postImage");
                                                    String posterUid = postDocument.getString("uid");  // This is the uid of the user who posted


                                                    // Fetch the user details based on the posterUid (uid in the user collection)
                                                    db.collection("user")
                                                            .whereEqualTo("uid", posterUid)  // Query the "user" collection where uid matches posterUid
                                                            .get()
                                                            .addOnCompleteListener(userTask -> {
                                                                if (userTask.isSuccessful()) {
                                                                    // Check if any user document was found
                                                                    if (!userTask.getResult().isEmpty()) {
                                                                        // Retrieve the first document in the result (we assume there's only one match)
                                                                        DocumentSnapshot userDocument = userTask.getResult().getDocuments().get(0);


                                                                        String username = userDocument.getString("username");
                                                                        String profileImage = userDocument.getString("profileImage");


                                                                        // Create a ForumModel object and add it to the list
                                                                        forumList.add(new ForumModel(profileImage, username, posterUid, timestamp,
                                                                                postTitle, postId, postCaption, postImage));


                                                                        // Notify the adapter that the data has changed
                                                                        adapter.notifyDataSetChanged();
                                                                    } else {
                                                                        Log.w("ForumCard", "No user document found for posterUid: " + posterUid);
                                                                    }
                                                                } else {
                                                                    Log.w("ForumCard", "Error fetching user data: ", userTask.getException());
                                                                }
                                                            });
                                                }
                                            } else {
                                                Log.w("ForumCard", "Error getting posts from forum: ", postsTask.getException());
                                            }
                                        });
                            }
                        } else {
                            Log.d("ForumCard", "No forums found.");
                        }
                    } else {
                        Log.w("ForumCard", "Error getting forums: ", task.getException());
                    }
                });
    }


//package com.example.catahome;
//
//import android.content.Intent;
//import android.os.Bundle;
//import android.util.Log;
//import android.widget.ImageView;
//
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.recyclerview.widget.GridLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.example.catahome.Model.ForumModel;
//import com.example.catahome.adapter.ForumCardAdapter;
//import com.google.firebase.auth.FirebaseAuth;
//import com.google.firebase.firestore.DocumentSnapshot;
//import com.google.firebase.firestore.FirebaseFirestore;
//import com.google.firebase.storage.FirebaseStorage;
//import com.google.firebase.storage.StorageReference;
//
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.List;
//
//public class ForumCard extends AppCompatActivity {
//
//    private RecyclerView forumRecyclerView;
//    private ForumCardAdapter adapter;
//    private FirebaseFirestore db;
//    private List<ForumModel> forumList = new ArrayList<>();
//    private ImageView backIcon;
//    private FirebaseStorage storage;
//    private StorageReference storageReference;
//
//    String currentUserId;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.card_forum);
//
//        backIcon = findViewById(R.id.back_icon);
//        backIcon.setOnClickListener(v -> startActivity(new Intent(ForumCard.this, ProfilePage.class)));
//
//        //Initialized RecyclerView
//        forumRecyclerView = findViewById(R.id.CardForum_recycleview);
//        GridLayoutManager gridLayoutManager = new GridLayoutManager(this,1);
//        forumRecyclerView.setLayoutManager(gridLayoutManager);
//
//        // Initialize Firebase instances
//        db = FirebaseFirestore.getInstance();
//        storage = FirebaseStorage.getInstance();
//        storageReference = storage.getReference();
//
//        //Set up adapter for RecyclerView
//        adapter = new ForumCardAdapter(forumList);
//        forumRecyclerView.setAdapter(adapter);
//
//
//        loadPosts();
//    }
//
//    private void loadPosts() {
//        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();  // Get the logged-in user ID
//
//        // Clear the existing forumList to prevent duplications
//        forumList.clear();
//
//        // Get all documents in the "forum" collection
//        db.collection("forum")
//                .get()
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful()) {
//                        if (task.getResult() != null) {
//                            // Iterate through each forum document
//                            for (DocumentSnapshot forumDocument : task.getResult()) {
//                                // Access posts within each forum
//                                db.collection("forum")
//                                        .document(forumDocument.getId())
//                                        .collection("posts")
//                                        .whereEqualTo("uid", userId) // Filter posts by uid
//                                        .get()
//                                        .addOnCompleteListener(postsTask -> {
//                                            if (postsTask.isSuccessful()) {
//                                                for (DocumentSnapshot postDocument : postsTask.getResult()) {
//                                                    // Retrieve the post data
//                                                    String profileImage = postDocument.getString("profileImage");
//                                                    String username = postDocument.getString("username");
//                                                    String postId = postDocument.getString("postId"); // Assuming there's a field for postId
//                                                    Date timestamp = postDocument.getDate("postTime");
//                                                    String postTitle = postDocument.getString("postTitle");
//                                                    String postCaption = postDocument.getString("postDescription");
//                                                    String postImage = postDocument.getString("postImage");
//
//                                                    // Create a ForumModel object and add it to the list
//                                                    forumList.add(new ForumModel(profileImage, username, userId, timestamp,
//                                                            postTitle, postId, postCaption, postImage));
//                                                }
//
//                                                // Notify the adapter that the data has changed
//                                                adapter.notifyDataSetChanged();
//                                            } else {
//                                                Log.w("ForumCard", "Error getting posts from forum: ", postsTask.getException());
//                                            }
//                                        });
//                            }
//                        } else {
//                            Log.d("ForumCard", "No forums found.");
//                        }
//                    } else {
//                        Log.w("ForumCard", "Error getting forums: ", task.getException());
//                    }
//                });
//    }


//    private void loadPosts() {
//        FirebaseFirestore db = FirebaseFirestore.getInstance();
//
//        db.collection("forum")
//                .get()
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful()) {
//                        forumList.clear();
//                        for (QueryDocumentSnapshot forumDocument : task.getResult()) {
//                            String titleId = forumDocument.getId();
//
//                            db.collection("forum")
//                                    .document(titleId)
//                                    .collection("posts")
//                                    .get()
//                                    .addOnCompleteListener(postTask -> {
//                                        if (postTask.isSuccessful()) {
//                                            for (QueryDocumentSnapshot postDocument : postTask.getResult()) {
//                                                String profileImage = postDocument.getString("profileImageURL");
//                                                String posterUsername = postDocument.getString("username");
//                                                String userId = postDocument.getString("uid");
//                                                String datePosted = postDocument.getString("postTime");
//                                                String titlePost = postDocument.getString("postTitle");
//                                                String captionPost = postDocument.getString("postDescription");
//                                                String imagePost = postDocument.getString("postImage") != null ? postDocument.getString("postImage") : "";
//                                                String postId = postDocument.getId();
//
//                                                forumList.add(new ForumModel(profileImage, posterUsername, userId,
//                                                        datePosted, titlePost, postId, captionPost, imagePost));
//                                            }
//                                            adapter.notifyDataSetChanged();
//                                        } else {
//                                            Toast.makeText(ForumCard.this, "Failed to load posts from forum: " + titleId, Toast.LENGTH_SHORT).show();
//                                        }
//                                    });
//                        }
//                    } else {
//                        Toast.makeText(ForumCard.this, "Failed to load forums.", Toast.LENGTH_SHORT).show();
//                    }
//                });
//    }

//    private void loadPosts() {
//        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
//
//        FirebaseFirestore db = FirebaseFirestore.getInstance();
//        db.collection("forum")
//                .get()
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful()) {
//                        forumList.clear();
//                        for (QueryDocumentSnapshot forumDocument : task.getResult()) {
//                            String titleId = forumDocument.getId(); // Get the document ID of the forum
//
//                            // Now get the posts subcollection for this forum document
//                            db.collection("forum")
//                                    .document(titleId)
//                                    .collection("posts")
//                                    .get()
//                                    .addOnCompleteListener(postTask -> {
//                                        if (postTask.isSuccessful()) {
//                                            for (QueryDocumentSnapshot postDocument : postTask.getResult()) {
////                                                String titleId = postDocument.getString("titleId"); // Get the titleId
//                                                String profileImage = postDocument.getString("profileImageURL") != null ? postDocument.getString("profileImage") : "";
//                                                String posterUsername = postDocument.getString("username");
//                                                String datePosted = postDocument.getString("postTime"); // Format the timestamp as needed
//                                                String titlePost = postDocument.getString("postTitle");
//                                                String captionPost = postDocument.getString("postDescription");
//                                                String imagePost = postDocument.getString("postImage") != null ? postDocument.getString("profileImage") : "";
//
//                                                forumList.add(new ForumModel(profileImage, posterUsername, currentUserId,
//                                                        datePosted, titlePost, postId, captionPost, imagePost));
//                                            }
//                                            adapter.notifyDataSetChanged();
//                                        } else {
//                                            Toast.makeText(ForumCard.this, "Failed to load posts from forum: " + titleId, Toast.LENGTH_SHORT).show();
//                                        }
//                                    });
//                        }
//                    } else {
//                        Toast.makeText(ForumCard.this, "Failed to load forums.", Toast.LENGTH_SHORT).show();
//                    }
//                });
//    }

//    private void loadPosts() {
//        FirebaseFirestore db = FirebaseFirestore.getInstance();
//        db.collection("forum")
//                .document(titleId)
//                .collection("posts")
//                .get()
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful()) {
//                        items.clear();
//                        for (QueryDocumentSnapshot document : task.getResult()) {
//                            String profileImage = document.getString("profileImageURL") != null ? document.getString("profileImageURL") : "";
//                            String username = document.getString("username");
//                            String datePosted = document.getString("postTime"); // Format the timestamp as needed
//                            String titlePost = document.getString("postTitle");
//                            String captionPost = document.getString("postDescription");
//                            String imagePost = document.getString("postImage");
//
//                            items.add(new Item(profileImage, username, datePosted, titlePost, captionPost, imagePost));
//                        }
//                        adapter.notifyDataSetChanged();
//                    } else {
//                        Toast.makeText(ForumCard.this, "Failed to load posts.", Toast.LENGTH_SHORT).show();
//                    }
//                });
//    }
}
