package com.example.catahome;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catahome.Model.TitleCategory;
import com.example.catahome.adapter.ForumAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;


public class ForumFrag extends Fragment {

    private RecyclerView recyclerView;
    private ForumAdapter adapter;
    private List<TitleCategory> categoryList = new ArrayList<>();
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_forum, container, false);

        recyclerView = rootView.findViewById(R.id.recyclerView_forum);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new ForumAdapter(categoryList, category -> {
            // Navigate to ForumActivity with selected category ID
            Intent intent = new Intent(getContext(), Forum.class);
            intent.putExtra("CATEGORY_ID", category.getId());
            intent.putExtra("CATEGORY_TITLE", category.getTitle());
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        loadCategories();

        return rootView;
    }

    private void loadCategories() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("forum")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Clear the previous list to prevent duplication
                        categoryList.clear();

                        // Add new data to the list
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String id = document.getString("titleId");
                            String title = document.getString("title");
                            TitleCategory category = new TitleCategory(id, title);
                            categoryList.add(category);
                        }

                        // Notify the adapter that the data has changed
                        adapter.notifyDataSetChanged();
                    }
                });
    }


}