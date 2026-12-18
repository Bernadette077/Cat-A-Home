package com.example.catahome.adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.catahome.AdoptBookCatPost;
import com.example.catahome.AdoptChatBook;
import com.example.catahome.Model.AdoptCat;
import com.example.catahome.Model.PostedCat;
import com.example.catahome.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class PostedCatAdapter extends RecyclerView.Adapter<PostedCatAdapter.ViewHolder> {
    private List<PostedCat> postedCats;
    private Context context;
    String myUid;

    public PostedCatAdapter(List<PostedCat> postedCats, Context context) {
        this.postedCats = postedCats;
        this.context = context;
        myUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_adopt_chat_book_cat, parent, false);
        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PostedCat postedCat = postedCats.get(position);

        holder.book_catName.setText(postedCat.getCatName());
        Glide.with(context).load(postedCat.getImageUrl()).into(holder.book_catPhoto);
        holder.book_status.setText(postedCat.getStatus());
        if (postedCat.isComplete()) {
            holder.btn_completeAdopt.setVisibility(View.GONE);
            holder.btn_cancelAdopt.setVisibility(View.GONE);
            holder.book_status.setText("Status: Completed");
        } else if (postedCat.isCancel()) {
            holder.btn_completeAdopt.setVisibility(View.GONE);
            holder.btn_cancelAdopt.setVisibility(View.GONE);
            holder.book_status.setText("Status: Cancelled");
        } else {
            holder.btn_completeAdopt.setVisibility(View.VISIBLE);
            holder.btn_cancelAdopt.setVisibility(View.VISIBLE);
//            holder.btn_completeAdopt.setOnClickListener(v -> {
//                updateDatabaseForCompletion(postedCat);
//                holder.btn_completeAdopt.setVisibility(View.GONE);
//                holder.btn_cancelAdopt.setVisibility(View.GONE);
//                postedCat.setComplete(true);
//                postedCat.setStatus("completed");
//                holder.book_status.setText("Status: Completed");
//            });
            holder.btn_completeAdopt.setOnClickListener(v -> {
                updateDatabaseForCompletion(postedCat);
                holder.btn_completeAdopt.setVisibility(View.GONE);
                holder.btn_cancelAdopt.setVisibility(View.GONE);
                postedCat.setComplete(true);
                postedCat.setStatus("completed");
                holder.book_status.setText("Status: Completed");
            });

            holder.btn_cancelAdopt.setOnClickListener(v -> {
                updateDatabaseForCancellation(postedCat);
                holder.btn_completeAdopt.setVisibility(View.GONE);
                holder.btn_cancelAdopt.setVisibility(View.GONE);
                postedCat.setCancel(true);
                postedCat.setStatus("cancelled");
                holder.book_status.setText("Status: Cancelled ");
            });

            // Set click listener for cat photo
            holder.book_catPhoto.setOnClickListener(v -> {
                Intent intent = new Intent(holder.itemView.getContext(), AdoptBookCatPost.class);
                intent.putExtra("postId", postedCat.getPostId()); // Pass the postId of the cat
                intent.putExtra("userUid", postedCat.getAdopterId());
                holder.itemView.getContext().startActivity(intent);
            });

            // Set click listener for cat name
            holder.book_catName.setOnClickListener(v -> {
                Intent intent = new Intent(holder.itemView.getContext(), AdoptBookCatPost.class);
                intent.putExtra("postId", postedCat.getPostId()); // Pass the postId of the cat
                intent.putExtra("userUid", postedCat.getAdopterId()); // Pass the userUid of the post author
                holder.itemView.getContext().startActivity(intent);
            });

            holder.book_chatAdopter.setOnClickListener(v -> {
                Intent intent = new Intent(holder.itemView.getContext(), AdoptChatBook.class);
                intent.putExtra("uid", postedCat.getAdopterId());
                intent.putExtra("postId", postedCat.getPostId());
                holder.itemView.getContext().startActivity(intent);
            });
        }
    }
    //        public void updateDatabaseForCompletion(PostedCat postedCat) {
//            FirebaseFirestore db = FirebaseFirestore.getInstance();
//            DocumentReference docRef = db.collection("user").document(myUid).collection("adopting_cat").document(postedCat.getPostId());
//
//            docRef.update("isComplete", true).addOnCompleteListener(new OnCompleteListener<Void>() {
//                @Override
//                public void onComplete(@NonNull Task<Void> task) {
//                    if (task.isSuccessful()) {
//                        docRef.update("status", "completed")
//                                .addOnCompleteListener(task1 -> {
//                                    if (task1.isSuccessful()) {
//                                        docRef.update("isCancel", false);
//                                    } else {
//                                        Log.d("Database", "Error updating status to completed: " + task1.getException());
//                                    }
//                                });
//                    } else {
//                        Log.d("Database", "Error updating isComplete: " + task.getException());
//                    }
//                }
//            });
//        }
    public void updateDatabaseForCompletion(PostedCat postedCat) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // ID of the cat
        String catId = postedCat.getPostId();

        // Update the cat_details collection
        DocumentReference catDetailsRef = db.collection("cat_details").document(catId);
        catDetailsRef.update("isComplete", true, "status", "completed").addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                // Update the posted_cat collection as well
                DocumentReference postedCatRef = db.collection("user").document(myUid)
                        .collection("posted_cat").document(catId);
                postedCatRef.update("status", "completed", "isComplete", true)
                        .addOnCompleteListener(task1 -> {
                            if (!task1.isSuccessful()) {
                                Log.d("Database", "Error updating posted_cat status: " + task1.getException());
                            }
                        });
            } else {
                Log.d("Database", "Error updating cat_details: " + task.getException());
            }
        });
    }

    public void updateDatabaseForCancellation(PostedCat postedCat) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference docRef = db.collection("user").document(myUid).collection("adopting_cat").document(postedCat.getPostId());

        docRef.update("isCancel", true).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    docRef.update("status", "cancelled")
                            .addOnCompleteListener(task1 -> {
                                if (task1.isSuccessful()) {
                                    docRef.update("isComplete", false);
                                } else {
                                    Log.d("Database", "Error updating status to cancelled: " + task1.getException());
                                }
                            });
                } else {
                    Log.d("Database", "Error updating isCancel: " + task.getException());
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return postedCats.size();
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView book_catName, book_status;
        public ImageView book_catPhoto, book_chatAdopter;
        public Button btn_completeAdopt, btn_cancelAdopt;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            book_catName = itemView.findViewById(R.id.book_catName);
            book_catPhoto = itemView.findViewById(R.id.book_catPhoto);
            book_chatAdopter = itemView.findViewById(R.id.book_chat_author);
            book_status = itemView.findViewById(R.id.book_status);
            btn_completeAdopt = itemView.findViewById(R.id.btn_completeAdopt);
            btn_cancelAdopt = itemView.findViewById(R.id.btn_cancelAdopt);
        }
    }
}