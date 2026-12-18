package com.example.catahome;


import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;


import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.example.catahome.Model.FavouriteModel;
import com.example.catahome.adapter.FavouriteAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;


import java.util.ArrayList;
import java.util.Date;
import java.util.List;


public class FavouriteCard extends AppCompatActivity {


    private RecyclerView favouriteRecyclerView;
    private FavouriteAdapter adapter;
    private FirebaseFirestore db;
    private List<FavouriteModel> favouriteList = new ArrayList<>();
    private ImageView arrowIcon;
    private FirebaseStorage storage;
    private StorageReference storageReference;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.card_favourite);


        arrowIcon = findViewById(R.id.arrow_icon);
        arrowIcon.setOnClickListener(v -> startActivity(new Intent(FavouriteCard.this, ProfilePage.class)));


        //Initialized RecyclerView
        favouriteRecyclerView = findViewById(R.id.favourite_recycle_view);
        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 1);
        favouriteRecyclerView.setLayoutManager(gridLayoutManager);


        //Initialize Firebase instances
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        storageReference = storage.getReference();


        // Set up adapter for RecyclerView without edit functionality
        adapter = new FavouriteAdapter(favouriteList);
        favouriteRecyclerView.setAdapter(adapter);


        // Load data from Firestore or elsewhere and populate favouriteList
        loadFavouriteData();
    }




    private void loadFavouriteData() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();  // Get the logged-in user ID


        db.collection("user")
                .document(userId)
                .collection("bookmarks")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult() != null) {
                            favouriteList.clear(); // Clear the list before adding new items
                            for (DocumentSnapshot document : task.getResult()) {
                                String postId = document.getString("postId");  // Assuming "postId" is a reference to the userId
                                String postTitle = document.getString("postTitle");
                                String postCaption = document.getString("postDescription");
                                String postImage = document.getString("postImage");
                                Date timestamp = document.getDate("timestamp");
                                String posterUid = document.getString("posterUid");


                                // Fetch the user details based on the posterUid and compare it to the current user's uid
                                db.collection("user")
                                        .whereEqualTo("uid", posterUid)  // Compare posterUid to the uid in the "user" collection
                                        .get()
                                        .addOnCompleteListener(userTask -> {
                                            if (userTask.isSuccessful()) {
                                                if (!userTask.getResult().isEmpty()) {
                                                    DocumentSnapshot userDocument = userTask.getResult().getDocuments().get(0);
                                                    String username = userDocument.getString("username");
                                                    String profileImage = userDocument.getString("profileImage");


                                                    // Add the favourite item to the list with user details
                                                    favouriteList.add(new FavouriteModel(profileImage, username, userId, timestamp,
                                                            postTitle, postId, postCaption, postImage));
                                                    adapter.notifyDataSetChanged();
                                                }
                                            } else {
                                                Log.w("FavouriteCard", "Error fetching user details: ", userTask.getException());
                                            }
                                        });
                            }
                        } else {
                            Log.d("FavouriteCard", "No documents found.");
                        }
                    } else {
                        Log.w("FavouriteCard", "Error getting bookmark post.", task.getException());
                    }
                });
    }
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
//import com.example.catahome.Model.FavouriteModel;
//import com.example.catahome.adapter.FavouriteAdapter;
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
//public class FavouriteCard extends AppCompatActivity {
//
//    private RecyclerView favouriteRecyclerView;
//    private FavouriteAdapter adapter;
//    private FirebaseFirestore db;
//    private List<FavouriteModel> favouriteList = new ArrayList<>();
//    private ImageView arrowIcon;
//    private FirebaseStorage storage;
//    private StorageReference storageReference;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.card_favourite);
//
//        arrowIcon = findViewById(R.id.arrow_icon);
//        arrowIcon.setOnClickListener(v -> startActivity(new Intent(FavouriteCard.this, ProfilePage.class)));
//
//        //Initialized RecyclerView
//        favouriteRecyclerView = findViewById(R.id.favourite_recycle_view);
//        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 1);
//        favouriteRecyclerView.setLayoutManager(gridLayoutManager);
//
//        //Initialize Firebase instances
//        db = FirebaseFirestore.getInstance();
//        storage = FirebaseStorage.getInstance();
//        storageReference = storage.getReference();
//
//        // Set up adapter for RecyclerView without edit functionality
//        adapter = new FavouriteAdapter(favouriteList);
//        favouriteRecyclerView.setAdapter(adapter);
//
//        // Load data from Firestore or elsewhere and populate favouriteList
//        loadFavouriteData();
//    }
//
//    private void loadFavouriteData() {
//        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();  // Get the logged-in user ID
//
//        db.collection("user")
//                .document(userId)
//                .collection("bookmarks")
//                .get()
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful()) {
//                        if (task.getResult() != null) {
//                            favouriteList.clear(); // Clear the list before adding new items
//                            for (DocumentSnapshot document : task.getResult()) {
//                                String profileImage = document.getString("profileImage") ;
//                                String username = document.getString("posterUsername");
//                                String postId = document.getString("postId");  // Assuming there's a field for postId
//                                Date timestamp = document.getDate("timestamp");
//                                String postTitle = document.getString("postTitle");
//                                String postCaption = document.getString("postDescription");
//                                String postImage = document.getString("postImage");
//
//                                favouriteList.add(new FavouriteModel(profileImage, username, userId, timestamp,
//                                        postTitle, postId, postCaption, postImage));
//                            }
//                            adapter.notifyDataSetChanged();
//                            Log.d("FavouriteCard", "Loaded " + favouriteList.size() + " items into the favourite list.");
//                        } else {
//                            Log.d("FavouriteCard", "No documents found.");
//                        }
//                    } else {
//                        Log.w("FavouriteCard", "Error getting bookmark post.", task.getException());
//                    }
//                });
//    }
//}