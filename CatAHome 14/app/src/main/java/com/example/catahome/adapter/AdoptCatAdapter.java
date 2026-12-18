package com.example.catahome.adapter;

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
import com.example.catahome.AdoptPostPreview;
import com.example.catahome.Model.AdoptCat;
import com.example.catahome.ProfilePage;
import com.example.catahome.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class AdoptCatAdapter extends RecyclerView.Adapter<AdoptCatAdapter.ViewHolder> {

    private List<AdoptCat> adoptCats;
    String myUid;

    public AdoptCatAdapter(List<AdoptCat> adoptCats) {
        this.adoptCats = adoptCats;
        myUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new ViewHolder(inflater.inflate(R.layout.activity_adopt_chat_book_cat, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AdoptCat adoptCat = adoptCats.get(position);
        holder.book_catName.setText(adoptCat.getCatName());
        holder.book_status.setText("Status: " + adoptCat.getStatus());

        Glide.with(holder.itemView.getContext())
                .load(adoptCat.getImageUrl())
                .into(holder.book_catPhoto);

        // Set button visibility based on the adoption status
        if (adoptCat.isComplete()) {
            holder.btn_completeAdopt.setVisibility(View.GONE);
            holder.btn_cancelAdopt.setVisibility(View.GONE);
            holder.book_status.setText("Status: Completed");
        } else if (adoptCat.isCancel()) {
            holder.btn_completeAdopt.setVisibility(View.GONE);
            holder.btn_cancelAdopt.setVisibility(View.GONE);
            holder.book_status.setText("Status: Cancelled");
        } else {
            holder.btn_completeAdopt.setVisibility(View.VISIBLE);
            holder.btn_cancelAdopt.setVisibility(View.VISIBLE);
//            holder.btn_completeAdopt.setOnClickListener(v -> {
//                updateDatabaseForCompletion(adoptCat);
//                holder.btn_completeAdopt.setVisibility(View.GONE);
//                holder.btn_cancelAdopt.setVisibility(View.GONE);
//                adoptCat.setComplete(true);
//                adoptCat.setStatus("completed");
//                holder.book_status.setText("Status: Completed");
//            });

            holder.btn_completeAdopt.setOnClickListener(v -> {
                updateDatabaseForCompletion(adoptCat);
                holder.btn_completeAdopt.setVisibility(View.GONE);
                holder.btn_cancelAdopt.setVisibility(View.GONE);
                adoptCat.setComplete(true);
                adoptCat.setStatus("completed");
                holder.book_status.setText("Status: Completed");
            });

            holder.btn_cancelAdopt.setOnClickListener(v -> {
                updateDatabaseForCancellation(adoptCat);
                holder.btn_completeAdopt.setVisibility(View.GONE);
                holder.btn_cancelAdopt.setVisibility(View.GONE);
                adoptCat.setCancel(true);
                adoptCat.setStatus("cancelled");
                holder.book_status.setText("Status: Cancelled ");
            });
        }

        // Set click listener for cat photo
        holder.book_catPhoto.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), AdoptBookCatPost.class);
            intent.putExtra("postId", adoptCat.getPostId()); // Pass the postId of the cat
            intent.putExtra("userUid", adoptCat.getPostAuthorId()); // Pass the userUid of the post author
            holder.itemView.getContext().startActivity(intent);
        });

        // Set click listener for cat name
        holder.book_catName.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), AdoptBookCatPost.class);
            intent.putExtra("postId", adoptCat.getPostId()); // Pass the postId of the cat
            intent.putExtra("userUid", adoptCat.getPostAuthorId()); // Pass the userUid of the post author
            holder.itemView.getContext().startActivity(intent);
        });

        holder.book_chatAuthor.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), AdoptChatBook.class);
            intent.putExtra("uid", adoptCat.getPostAuthorId());
            intent.putExtra("postId", adoptCat.getPostId());
            holder.itemView.getContext().startActivity(intent);
        });
    }

    //    private void updateDatabaseForCompletion(AdoptCat adoptCat) {
//        FirebaseFirestore db = FirebaseFirestore.getInstance();
//        DocumentReference docRef = db.collection("user").document(myUid).collection("adopting_cat").document(adoptCat.getPostId());
//
//        docRef.update("isComplete", true).addOnCompleteListener(new OnCompleteListener<Void>() {
//            @Override
//            public void onComplete(@NonNull Task<Void> task) {
//                if (task.isSuccessful()) {
//                    docRef.update("status", "completed")
//                            .addOnCompleteListener(task1 -> {
//                                if (task1.isSuccessful()) {
//                                    docRef.update("isCancel", false);
//                                } else {
//                                    Log.d("Database", "Error updating status to completed: " + task1.getException());
//                                }
//                            });
//                } else {
//                    Log.d("Database", "Error updating isComplete: " + task.getException());
//                }
//            }
//        });
//    }
    private void updateDatabaseForCompletion(AdoptCat adoptCat) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // ID of the cat
        String catId = adoptCat.getPostId();

        // Update the cat_details collection
        DocumentReference catDetailsRef = db.collection("cat_details").document(catId);
        catDetailsRef.update("isComplete", true, "status", "completed").addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                // Update the adopting_cat collection as well
                DocumentReference adoptingCatRef = db.collection("user").document(myUid)
                        .collection("adopting_cat").document(catId);
                adoptingCatRef.update("status", "completed", "isComplete", true)
                        .addOnCompleteListener(task1 -> {
                            if (!task1.isSuccessful()) {
                                Log.d("Database", "Error updating adopting_cat status: " + task1.getException());
                            }
                        });
            } else {
                Log.d("Database", "Error updating cat_details: " + task.getException());
            }
        });
    }

    private void updateDatabaseForCancellation(AdoptCat adoptCat) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference docRef = db.collection("user").document(myUid).collection("adopting_cat").document(adoptCat.getPostId());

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
        return adoptCats.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView book_catName;
        public TextView book_status;
        public ImageView book_catPhoto, book_chatAuthor;
        public Button btn_completeAdopt;
        public Button btn_cancelAdopt;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            book_catName = itemView.findViewById(R.id.book_catName);
            book_chatAuthor = itemView.findViewById(R.id.book_chat_author);
            book_status = itemView.findViewById(R.id.book_status);
            book_catPhoto = itemView.findViewById(R.id.book_catPhoto);
            btn_completeAdopt = itemView.findViewById(R.id.btn_completeAdopt);
            btn_cancelAdopt = itemView.findViewById(R.id.btn_cancelAdopt);
        }
    }
}