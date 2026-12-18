package com.example.catahome;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catahome.Model.AdoptCat;
import com.example.catahome.Model.PostedCat;
import com.example.catahome.adapter.AdoptCatAdapter;
import com.example.catahome.adapter.PostedCatAdapter;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdoptBookStatus extends AppCompatActivity {
    private RecyclerView recyclerView;
    private AdoptCatAdapter adoptCatAdapter;
    ImageView backButton;
    Button statusAdoptingButton, statusMyPostButton;
    private String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adopt_book_status);

        recyclerView = findViewById(R.id.recycler_view_book_status);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        backButton = findViewById(R.id.btn_back);
        statusAdoptingButton = findViewById(R.id.status_adopting);
        statusMyPostButton = findViewById(R.id.status_myPost);

        backButton.setOnClickListener(v -> finish());
        statusAdoptingButton.setOnClickListener(v -> fetchAdoptCats("adopting"));
        statusMyPostButton.setOnClickListener(v -> fetchAdoptCats("mypost"));

        fetchAdoptCats("adopting");
    }

    private void fetchAdoptCats(String filter) {
        FirebaseFirestore firebaseFirestore = FirebaseFirestore.getInstance();
        List<AdoptCat> adoptCats = new ArrayList<>();
        List<PostedCat> postedCats = new ArrayList<>();

        // Depending on the button clicked, we change the query
        if (filter.equals("adopting")) {
            // Fetching adopting cats for the current user
            firebaseFirestore.collection("user")
                    .document(userId)
                    .collection("adopting_cat")
                    .get()
                    .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<QuerySnapshot> task) {
                            if (task.isSuccessful()) {
                                for (QueryDocumentSnapshot document : task.getResult()) {
                                    AdoptCat adoptCat = new AdoptCat(
                                            document.getString("catName"),
                                            document.getString("imageUrl"),
                                            document.getBoolean("isCancel") != null ? document.getBoolean("isCancel") : false,
                                            document.getBoolean("isComplete") != null ? document.getBoolean("isComplete") : false,
                                            document.getString("postAuthorId"),
                                            document.getString("postAuthorUsername"),
                                            document.getString("postId"),
                                            document.getString("status")
                                    );
                                    adoptCats.add(adoptCat);
                                }
                                updateAdoptAdapter(adoptCats);
                            } else {
                                Toast.makeText(AdoptBookStatus.this, "Error fetching adopting cats", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        } else if (filter.equals("mypost")) {
            // Fetching items in the posted_cat sub-collection where the user is the post author
            firebaseFirestore.collection("user")
                    .document(userId)
                    .collection("posted_cat") // Changed to "posted_cat" collection
                    .get()
                    .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<QuerySnapshot> task) {
                            if (task.isSuccessful()) {
                                for (QueryDocumentSnapshot document : task.getResult()) {
                                    PostedCat postedCat = new PostedCat(
                                            document.getString("catName"),
                                            document.getString("imageUrl"),
                                            document.getBoolean("isCancel"),
                                            document.getBoolean("isComplete"),
                                            document.getString("adopterId"),
                                            document.getString("adopterUsername"),
                                            document.getString("postId"),
                                            document.getString("status")
                                    );
                                    postedCats.add(postedCat);
                                }
                                updatePostedAdapter(postedCats);
                            } else {
                                Toast.makeText(AdoptBookStatus.this, "Error fetching your posts", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        }
    }

    private void updateAdoptAdapter(List<AdoptCat> adoptCats) {
        if (adoptCatAdapter == null) {
            adoptCatAdapter = new AdoptCatAdapter(adoptCats);
            recyclerView.setAdapter(adoptCatAdapter);
        } else {
            adoptCatAdapter.notifyDataSetChanged(); // Notify adapter of changes if it's already initialized
            adoptCatAdapter = new AdoptCatAdapter(adoptCats); // Create a new instance of the adapter
            recyclerView.setAdapter(adoptCatAdapter);
        }
    }

    private void updatePostedAdapter(List<PostedCat> postedCats) {
        PostedCatAdapter postedCatAdapter = new PostedCatAdapter(postedCats, this); // Adjust constructor if needed
        recyclerView.setAdapter(postedCatAdapter);
    }
}
