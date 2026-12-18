package com.example.catahome.adapter;

import static androidx.core.content.ContextCompat.startActivity;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.catahome.AdoptChatBook;
import com.example.catahome.ChatLog;
import com.example.catahome.Model.AdoptPost;
import com.example.catahome.Model.User;
import com.example.catahome.ProfilePage;
import com.example.catahome.R;
import com.example.catahome.SearchChat;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class AdoptPostAdapter extends RecyclerView.Adapter<AdoptPostAdapter.ViewHolder> {

    private ArrayList<AdoptPost> adoptPosts;
    private Context context;
    private FirebaseFirestore db;
    String myUid;
    String postId;
    String myUsername, posterProfileImage;
    boolean isBadged;

    public AdoptPostAdapter(Context context, ArrayList<AdoptPost> adoptPosts) {
        this.context = context;
        this.adoptPosts = adoptPosts;
        this.db = FirebaseFirestore.getInstance();
        myUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_adopt_item_post, parent, false);

        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AdoptPost adoptPost = adoptPosts.get(position);

        fetchUserDetails(adoptPost.getUserUid(), holder);

        holder.postTitle.setText(adoptPost.getCatName());
        holder.postLocation.setText(adoptPost.getCatLocation());
        holder.postCatAge.setText("Age: " + adoptPost.getCatAge());
        holder.postCatType.setText("Type: " + adoptPost.getCatType());
        holder.postCatBreed.setText("Breed: " + adoptPost.getCatBreed());
        holder.postCatGender.setText("Gender: " + adoptPost.getCatGender());
        holder.postCatFerocious.setText("Neutured: " + adoptPost.getCatFerocious());
        holder.postCatInjuries.setText("Vaccinated: " + adoptPost.getCatInjuries());
        holder.postCatIllness.setText("Dewormed: " + adoptPost.getCatIllness());

        Log.d("AdoptPost", "Description: " + adoptPost.getCatDescription());
        holder.postCatDescription.setText(adoptPost.getCatDescription());

        Timestamp timestamp = adoptPost.getTimestamp(); // Ensure the type is correct
        if (timestamp != null) {
            long millis = timestamp.getSeconds() * 1000;  // Convert to milliseconds
            ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault());

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
            String formattedTimestamp = zdt.format(formatter);

            holder.postTime.setText(formattedTimestamp);
        } else {
            holder.postTime.setText("Unknown Time"); // In case the timestamp is null
        }

        Picasso.get().load(adoptPost.getImageUrl()).into(holder.postCatPhoto);

        Picasso.get().load(adoptPost.getProfileImage()).into(holder.postUserProfile); // Load profile image too

        holder.postUserProfile.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProfilePage.class);
            intent.putExtra("userUid", adoptPost.getUserUid()); // Pass the UID of the post owner
            context.startActivity(intent);
        });

        holder.postUsername.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProfilePage.class);
            intent.putExtra("userUid", adoptPost.getUserUid()); // Pass the UID of the post owner
            context.startActivity(intent);
        });

        if (adoptPost.getUserUid().equals(myUid)) {
            holder.btnAdoptMe.setVisibility(View.GONE);
        } else {
            holder.btnAdoptMe.setVisibility(View.VISIBLE);
        }

        db.collection("user")  // Change this to the correct name of your users collection if needed
                .document(myUid)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            myUsername = document.getString("username");
                        } else {
                            Toast.makeText(context, "No such document.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(context, "Error fetching username.", Toast.LENGTH_SHORT).show();
                    }
                });

        holder.btnAdoptMe.setOnClickListener(v -> {
            adoptPosts.remove(position); // Remove item from the list
            notifyItemRemoved(position);   // Notify adapter that item is removed

            db.collection("cat_details").document(adoptPost.getPostId())
                    .update("isBook", true) // Sets the book status in Firestore
                    .addOnSuccessListener(aVoid -> {
                        // Create a new document in the adopting_cat sub-collection
                        Map<String, Object> adoptingCatData = new HashMap<>();
                        adoptingCatData.put("isCancel", false);
                        adoptingCatData.put("isComplete", false);
                        adoptingCatData.put("postAuthorId", adoptPost.getUserUid());
                        adoptingCatData.put("postId", adoptPost.getPostId());
                        adoptingCatData.put("status", "ongoing");
                        adoptingCatData.put("catName", adoptPost.getCatName());
                        adoptingCatData.put("imageUrl", adoptPost.getImageUrl());

                        // Save adopting_cat data
                        db.collection("user").document(myUid)
                                .collection("adopting_cat")
                                .document(adoptPost.getPostId())
                                .set(adoptingCatData)
                                .addOnSuccessListener(aVoid1 -> {
                                    // Now save the posted_cat data
                                    Map<String, Object> postedCatData = new HashMap<>();
                                    postedCatData.put("catName", adoptPost.getCatName());
                                    postedCatData.put("imageUrl", adoptPost.getImageUrl());
                                    postedCatData.put("isCancel", false);
                                    postedCatData.put("isComplete", false);
                                    postedCatData.put("adopterId", myUid);
                                    postedCatData.put("adopterUsername", myUsername);
                                    postedCatData.put("postId", adoptPost.getPostId());
                                    postedCatData.put("status", "ongoing");

                                    db.collection("user").document(adoptPost.getUserUid())
                                            .get()
                                            .addOnCompleteListener(userTask -> {
                                                if (userTask.isSuccessful() && userTask.getResult() != null) {
                                                    DocumentSnapshot userDocument = userTask.getResult();
                                                    if (userDocument.exists()) {
                                                        String posterUsername = userDocument.getString("username");
                                                        String posterProfileImage = userDocument.getString("profileImage");
                                                        boolean isBadged = "badge".equals(userDocument.getString("role")); // Determine if the user has a badge

                                                        Intent intent = new Intent(context, AdoptChatBook.class);
                                                        intent.putExtra("uid", adoptPost.getUserUid());
                                                        intent.putExtra("userName", posterUsername);
                                                        intent.putExtra("isBadged", isBadged);
                                                        intent.putExtra("profileImage", posterProfileImage);
                                                        context.startActivity(intent);
                                                    } else {
                                                        Log.e("AdoptPostAdapter", "User does not exist.");
                                                    }
                                                } else {
                                                    Log.e("AdoptPostAdapter", "Failed to retrieve user document: " + userTask.getException());
                                                }
                                            });
                                });
                    })
                    .addOnFailureListener(e -> {
                        // Handle update error
                        Toast.makeText(context, "Failed to update adoption status.", Toast.LENGTH_SHORT).show();
                    });
        });

        holder.moreButton.setOnClickListener(v -> showMoreOptions(holder.moreButton, adoptPost.getUserUid(), myUid, adoptPost.getPostId(), adoptPost));
        if (adoptPost.isBook()) {
            holder.itemView.setVisibility(View.GONE);
        } else {
            holder.itemView.setVisibility(View.VISIBLE);
        }
    }

    private void showMoreOptions(ImageView moreButton, String uid, String myUid, String postId,AdoptPost post) {
        PopupMenu popupMenu = new PopupMenu(context, moreButton, Gravity.END);


        if (uid.equals(myUid)) {
            popupMenu.getMenu().add(Menu.NONE, 0, 0, "Delete");

            popupMenu.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == 0) {
                    deletePost(postId, post.getImageUrl());
                }
                return false;
            });

        } else {
            popupMenu.getMenu().add(Menu.NONE, 1, 1, "Report");

            popupMenu.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == 1) {
                    showReportDialog(post);
                }
                return false;
            });
        }

        popupMenu.show();
    }

    private void showReportDialog(AdoptPost post) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Report Post");

        String[] reportReasons = {
                "Inappropriate",
                "Misleading/Scamming",
                "Hateful/Cyberbullying",
                "Physical Harm (self and others)",
                "Others"
        };

        final String[] selectedReason = {""};

        builder.setSingleChoiceItems(reportReasons, -1, (dialog, which) -> selectedReason[0] = reportReasons[which]);

        builder.setPositiveButton("Submit", (dialog, which) -> {
            if (!selectedReason[0].isEmpty()) {
                saveReportToFirestore(post, selectedReason[0]);
            } else {
                Toast.makeText(context, "Please select a reason.", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }

    private void deletePost(String postId, String imageUrl) {
        ProgressDialog pd = new ProgressDialog(context);
        pd.setMessage("Deleting...");
        pd.show();

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("cat_details")
                .document(postId)
                .delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        // Post deleted successfully, proceed to delete the image
                        StorageReference picRef = FirebaseStorage.getInstance().getReferenceFromUrl(imageUrl);
                        picRef.delete()
                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void unused) {
                                        Toast.makeText(context, "Delete successfully", Toast.LENGTH_SHORT).show();
                                        pd.dismiss();
                                    }
                                })
                                .addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        // Handle image deletion failure gracefully
                                        Log.e("Storage", "Image deletion failed: " + e.getMessage());
                                        pd.dismiss();
                                        Toast.makeText(context, "Post deleted, but image deletion failed.", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Handle post deletion failure gracefully
                        Log.e("Firestore", "Post deletion failed: " + e.getMessage());
                        pd.dismiss();
                        Toast.makeText(context, "Post deletion failed.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveReportToFirestore(AdoptPost post, String reason) {
        String reportedUid = post.getUserUid();
        String reporterUid = myUid;

        Map<String, Object> reportData = new HashMap<>();
        reportData.put("reportedUid", reportedUid);
        reportData.put("reporterUid", reporterUid);
        reportData.put("postId", post.getPostId());
        reportData.put("reason", reason);
        reportData.put("postTitle", post.getCatName());
        reportData.put("postImage", post.getImageUrl());
        reportData.put("postDescription", post.getCatDescription());
        reportData.put("timestamp", FieldValue.serverTimestamp());
        reportData.put("status", "pending");

        db.collection("adopt_reports")
                .add(reportData)
                .addOnSuccessListener(documentReference -> Toast.makeText(context, "Report submitted successfully.", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> {
                    Log.e("Adopt Report", "Error submitting report: " + e.getMessage());
                    Toast.makeText(context, "Failed to submit report.", Toast.LENGTH_SHORT).show();
                });
    }

    private void fetchUserDetails(String userUid, ViewHolder holder) {
        db.collection("user")
                .whereEqualTo("uid", userUid)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null && !task.getResult().isEmpty()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String username = document.getString("username");
                            String profileImage = document.getString("profileImage");
                            String role = document.getString("role");
                            posterProfileImage = document.getString("profileImage");
                            isBadged = "badge".equals(document.getString("role")); // Check if role is 'badge'
                            holder.postUsername.setText(username);

                            AdoptPost post = new AdoptPost();
                            post.setBadged(isBadged);
                            post.setPosterProfileImage(posterProfileImage);
                            post.setPosterUsername(username);

                            // Use .equals() to compare string content
                            if ("badge".equals(role)) {
                                holder.badgeImageView.setVisibility(View.VISIBLE); // Show badge
                            } else {
                                holder.badgeImageView.setVisibility(View.GONE); // Hide badge
                            }

                            // Check if the profile image URL is valid before loading
                            Log.d("ProfileImage", "Loading URL: " + profileImage);
                            Drawable placeholderDrawable = ContextCompat.getDrawable(holder.postUserProfile.getContext(), R.drawable.person_icon);

                            // Apply the coffee color tint to the drawable
                            int coffeeColor = ContextCompat.getColor(holder.postUserProfile.getContext(), R.color.coffee);
                            if (placeholderDrawable != null) {
                                placeholderDrawable.setColorFilter(coffeeColor, PorterDuff.Mode.SRC_IN);
                            }
                            Glide.with(holder.postUserProfile.getContext())
                                    .load(profileImage)
                                    .placeholder(placeholderDrawable) // Use the dynamically tinted drawable
                                    .into(holder.postUserProfile);

                        }
                    } else {
                        holder.postUsername.setText("Unknown User");
                        holder.postUserProfile.setImageResource(R.drawable.error_image);
                    }
                });
    }

    @Override
    public int getItemCount() {
        return adoptPosts.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView postUsername;
        public TextView postTime;
        public TextView postTitle;
        public TextView postLocation;
        public TextView postCatAge;
        public TextView postCatType;
        public TextView postCatBreed;
        public TextView postCatGender;
        public TextView postCatFerocious;
        public TextView postCatInjuries;
        public TextView postCatIllness;
        public TextView postCatDescription;
        public Button btnAdoptMe;
        public ImageView postCatPhoto;
        public CircleImageView postUserProfile;
        public ImageView moreButton;
        public ImageView badgeImageView;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            postUsername = itemView.findViewById(R.id.post_username);
            postTitle = itemView.findViewById(R.id.post_title);
            postLocation = itemView.findViewById(R.id.post_location);
            postTime = itemView.findViewById(R.id.post_time_date);
            postCatAge = itemView.findViewById(R.id.post_cat_age);
            postCatType = itemView.findViewById(R.id.post_cat_type);
            postCatBreed = itemView.findViewById(R.id.post_cat_breed);
            postCatGender = itemView.findViewById(R.id.post_cat_gender);
            postCatFerocious = itemView.findViewById(R.id.post_cat_ferocious);
            postCatInjuries = itemView.findViewById(R.id.post_cat_injuries);
            postCatIllness = itemView.findViewById(R.id.post_cat_illness);
            postCatDescription = itemView.findViewById(R.id.post_description);
            btnAdoptMe = itemView.findViewById(R.id.btn_adoptme);
            postCatPhoto = itemView.findViewById(R.id.post_cat_photo);
            postUserProfile = itemView.findViewById(R.id.post_user_profile);
            moreButton = itemView.findViewById(R.id.more_button);
            badgeImageView = itemView.findViewById(R.id.badged_user);
        }
    }
}

//package com.example.catahome.adapter;
//
//import static androidx.core.content.ContextCompat.startActivity;
//
//import android.app.AlertDialog;
//import android.app.ProgressDialog;
//import android.content.Context;
//import android.content.Intent;
//import android.graphics.PorterDuff;
//import android.graphics.drawable.Drawable;
//import android.util.Log;
//import android.view.Gravity;
//import android.view.LayoutInflater;
//import android.view.Menu;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.Button;
//import android.widget.ImageView;
//import android.widget.PopupMenu;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.annotation.NonNull;
//import androidx.constraintlayout.widget.ConstraintLayout;
//import androidx.core.content.ContextCompat;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.bumptech.glide.Glide;
//import com.example.catahome.AdoptChatBook;
//import com.example.catahome.ChatLog;
//import com.example.catahome.Model.AdoptPost;
//import com.example.catahome.Model.User;
//import com.example.catahome.ProfilePage;
//import com.example.catahome.R;
//import com.example.catahome.SearchChat;
//import com.google.android.gms.tasks.OnFailureListener;
//import com.google.android.gms.tasks.OnSuccessListener;
//import com.google.firebase.Timestamp;
//import com.google.firebase.auth.FirebaseAuth;
//import com.google.firebase.firestore.DocumentSnapshot;
//import com.google.firebase.firestore.FieldValue;
//import com.google.firebase.firestore.FirebaseFirestore;
//import com.google.firebase.firestore.QueryDocumentSnapshot;
//import com.google.firebase.storage.FirebaseStorage;
//import com.google.firebase.storage.StorageReference;
//import com.squareup.picasso.Picasso;
//
//import java.time.Instant;
//import java.time.ZoneId;
//import java.time.ZonedDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.Map;
//
//public class AdoptPostAdapter extends RecyclerView.Adapter<AdoptPostAdapter.ViewHolder> {
//
//    private ArrayList<AdoptPost> adoptPosts;
//    private Context context;
//    private FirebaseFirestore db;
//    String myUid;
//    String postId;
//    String myUsername, posterProfileImage;
//    boolean isBadged;
//
//    public AdoptPostAdapter(Context context, ArrayList<AdoptPost> adoptPosts) {
//        this.context = context;
//        this.adoptPosts = adoptPosts;
//        this.db = FirebaseFirestore.getInstance();
//        myUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
//    }
//
//    @NonNull
//    @Override
//    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_adopt_item_post, parent, false);
//
//        return new ViewHolder(itemView);
//    }
//
//    @Override
//    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
//        AdoptPost adoptPost = adoptPosts.get(position);
//
//        fetchUserDetails(adoptPost.getUserUid(), holder);
//
//        holder.postTitle.setText(adoptPost.getCatName());
//        holder.postLocation.setText(adoptPost.getCatLocation());
//        holder.postCatAge.setText("Age: " + adoptPost.getCatAge());
//        holder.postCatType.setText("Type: " + adoptPost.getCatType());
//        holder.postCatBreed.setText("Breed: " + adoptPost.getCatBreed());
//        holder.postCatGender.setText("Gender: " + adoptPost.getCatGender());
//        holder.postCatFerocious.setText("Neutured: " + adoptPost.getCatFerocious());
//        holder.postCatInjuries.setText("Vaccinated: " + adoptPost.getCatInjuries());
//        holder.postCatIllness.setText("Dewormed: " + adoptPost.getCatIllness());
//
//        Log.d("AdoptPost", "Description: " + adoptPost.getCatDescription());
//        holder.postCatDescription.setText(adoptPost.getCatDescription());
//
//        Timestamp timestamp = adoptPost.getTimestamp(); // Ensure the type is correct
//        if (timestamp != null) {
//            long millis = timestamp.getSeconds() * 1000;  // Convert to milliseconds
//            ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault());
//
//            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
//            String formattedTimestamp = zdt.format(formatter);
//
//            holder.postTime.setText(formattedTimestamp);
//        } else {
//            holder.postTime.setText("Unknown Time"); // In case the timestamp is null
//        }
//
//        Picasso.get().load(adoptPost.getImageUrl()).into(holder.postCatPhoto);
//
//        Picasso.get().load(adoptPost.getProfileImage()).into(holder.postUserProfile); // Load profile image too
//
//        holder.postUserProfile.setOnClickListener(v -> {
//            Intent intent = new Intent(context, ProfilePage.class);
//            intent.putExtra("userUid", adoptPost.getUserUid()); // Pass the UID of the post owner
//            context.startActivity(intent);
//        });
//
//        holder.postUsername.setOnClickListener(v -> {
//            Intent intent = new Intent(context, ProfilePage.class);
//            intent.putExtra("userUid", adoptPost.getUserUid()); // Pass the UID of the post owner
//            context.startActivity(intent);
//        });
//
//        if (adoptPost.getUserUid().equals(myUid)) {
//            holder.btnAdoptMe.setVisibility(View.GONE);
//        } else {
//            holder.btnAdoptMe.setVisibility(View.VISIBLE);
//        }
//
//        db.collection("user")  // Change this to the correct name of your users collection if needed
//                .document(myUid)
//                .get()
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful() && task.getResult() != null) {
//                        DocumentSnapshot document = task.getResult();
//                        if (document.exists()) {
//                            myUsername = document.getString("username");
//                        } else {
//                            Toast.makeText(context, "No such document.", Toast.LENGTH_SHORT).show();
//                        }
//                    } else {
//                        Toast.makeText(context, "Error fetching username.", Toast.LENGTH_SHORT).show();
//                    }
//                });
//
//        holder.btnAdoptMe.setOnClickListener(v -> {
//            adoptPosts.remove(position); // Remove item from the list
//            notifyItemRemoved(position);   // Notify adapter that item is removed
//
//            db.collection("cat_details").document(adoptPost.getPostId())
//                    .update("isBook", true) // Sets the book status in Firestore
//                    .addOnSuccessListener(aVoid -> {
//                        // Create a new document in the adopting_cat sub-collection
//                        Map<String, Object> adoptingCatData = new HashMap<>();
//                        adoptingCatData.put("isCancel", false);
//                        adoptingCatData.put("isComplete", false);
//                        adoptingCatData.put("postAuthorId", adoptPost.getUserUid());
//                        adoptingCatData.put("postId", adoptPost.getPostId());
//                        adoptingCatData.put("status", "ongoing");
//                        adoptingCatData.put("catName", adoptPost.getCatName());
//                        adoptingCatData.put("imageUrl", adoptPost.getImageUrl());
//
//                        // Save adopting_cat data
//                        db.collection("user").document(myUid)
//                                .collection("adopting_cat")
//                                .document(adoptPost.getPostId())
//                                .set(adoptingCatData)
//                                .addOnSuccessListener(aVoid1 -> {
//                                    // Now save the posted_cat data
//                                    Map<String, Object> postedCatData = new HashMap<>();
//                                    postedCatData.put("catName", adoptPost.getCatName());
//                                    postedCatData.put("imageUrl", adoptPost.getImageUrl());
//                                    postedCatData.put("isCancel", false);
//                                    postedCatData.put("isComplete", false);
//                                    postedCatData.put("adopterId", myUid);
//                                    postedCatData.put("adopterUsername", myUsername);
//                                    postedCatData.put("postId", adoptPost.getPostId());
//                                    postedCatData.put("status", "ongoing");
//
//                                    db.collection("user").document(adoptPost.getUserUid())
//                                            .get()
//                                            .addOnCompleteListener(userTask -> {
//                                                if (userTask.isSuccessful() && userTask.getResult() != null) {
//                                                    DocumentSnapshot userDocument = userTask.getResult();
//                                                    if (userDocument.exists()) {
//                                                        String posterUsername = userDocument.getString("username");
//                                                        String posterProfileImage = userDocument.getString("profileImage");
//                                                        boolean isBadged = "badge".equals(userDocument.getString("role")); // Determine if the user has a badge
//
//                                                        Intent intent = new Intent(context, AdoptChatBook.class);
//                                                        intent.putExtra("uid", adoptPost.getUserUid());
//                                                        intent.putExtra("userName", posterUsername);
//                                                        intent.putExtra("isBadged", isBadged);
//                                                        intent.putExtra("profileImage", posterProfileImage);
//                                                        context.startActivity(intent);
//                                                    } else {
//                                                        Log.e("AdoptPostAdapter", "User does not exist.");
//                                                    }
//                                                } else {
//                                                    Log.e("AdoptPostAdapter", "Failed to retrieve user document: " + userTask.getException());
//                                                }
//                                            });
//                                });
//                    })
//                    .addOnFailureListener(e -> {
//                        // Handle update error
//                        Toast.makeText(context, "Failed to update adoption status.", Toast.LENGTH_SHORT).show();
//                    });
//        });
//
//        holder.moreButton.setOnClickListener(v -> showMoreOptions(holder.moreButton, adoptPost.getUserUid(), myUid, adoptPost.getPostId(), adoptPost));
//        if (adoptPost.isBook()) {
//            holder.itemView.setVisibility(View.GONE);
//        } else {
//            holder.itemView.setVisibility(View.VISIBLE);
//        }
//    }
//
//    private void showMoreOptions(ImageView moreButton, String uid, String myUid, String postId,AdoptPost post) {
//        PopupMenu popupMenu = new PopupMenu(context, moreButton, Gravity.END);
//
//
//        if (uid.equals(myUid)) {
//            popupMenu.getMenu().add(Menu.NONE, 0, 0, "Delete");
//
//            popupMenu.setOnMenuItemClickListener(item -> {
//                int id = item.getItemId();
//                if (id == 0) {
//                    deletePost(postId, post.getImageUrl());
//                }
//                return false;
//            });
//
//        } else {
//            popupMenu.getMenu().add(Menu.NONE, 1, 1, "Report");
//
//            popupMenu.setOnMenuItemClickListener(item -> {
//                int id = item.getItemId();
//                if (id == 1) {
//                    showReportDialog(post);
//                }
//                return false;
//            });
//        }
//
//        popupMenu.show();
//    }
//
//    private void showReportDialog(AdoptPost post) {
//        AlertDialog.Builder builder = new AlertDialog.Builder(context);
//        builder.setTitle("Report Post");
//
//        String[] reportReasons = {
//                "Inappropriate",
//                "Misleading/Scamming",
//                "Hateful/Cyberbullying",
//                "Physical Harm (self and others)",
//                "Others"
//        };
//
//        final String[] selectedReason = {""};
//
//        builder.setSingleChoiceItems(reportReasons, -1, (dialog, which) -> selectedReason[0] = reportReasons[which]);
//
//        builder.setPositiveButton("Submit", (dialog, which) -> {
//            if (!selectedReason[0].isEmpty()) {
//                saveReportToFirestore(post, selectedReason[0]);
//            } else {
//                Toast.makeText(context, "Please select a reason.", Toast.LENGTH_SHORT).show();
//            }
//        });
//
//        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
//
//        builder.create().show();
//    }
//
//    private void deletePost(String postId, String imageUrl) {
//        ProgressDialog pd = new ProgressDialog(context);
//        pd.setMessage("Deleting...");
//        pd.show();
//
//        FirebaseFirestore db = FirebaseFirestore.getInstance();
//        db.collection("cat_details")
//                .document(postId)
//                .delete()
//                .addOnSuccessListener(new OnSuccessListener<Void>() {
//                    @Override
//                    public void onSuccess(Void aVoid) {
//                        // Post deleted successfully, proceed to delete the image
//                        StorageReference picRef = FirebaseStorage.getInstance().getReferenceFromUrl(imageUrl);
//                        picRef.delete()
//                                .addOnSuccessListener(new OnSuccessListener<Void>() {
//                                    @Override
//                                    public void onSuccess(Void unused) {
//                                        Toast.makeText(context, "Delete successfully", Toast.LENGTH_SHORT).show();
//                                        pd.dismiss();
//                                    }
//                                })
//                                .addOnFailureListener(new OnFailureListener() {
//                                    @Override
//                                    public void onFailure(@NonNull Exception e) {
//                                        // Handle image deletion failure gracefully
//                                        Log.e("Storage", "Image deletion failed: " + e.getMessage());
//                                        pd.dismiss();
//                                        Toast.makeText(context, "Post deleted, but image deletion failed.", Toast.LENGTH_SHORT).show();
//                                    }
//                                });
//                    }
//                })
//                .addOnFailureListener(new OnFailureListener() {
//                    @Override
//                    public void onFailure(@NonNull Exception e) {
//                        // Handle post deletion failure gracefully
//                        Log.e("Firestore", "Post deletion failed: " + e.getMessage());
//                        pd.dismiss();
//                        Toast.makeText(context, "Post deletion failed.", Toast.LENGTH_SHORT).show();
//                    }
//                });
//    }
//
//    private void saveReportToFirestore(AdoptPost post, String reason) {
//        String reportedUid = post.getUserUid();
//        String reporterUid = myUid;
//
//        Map<String, Object> reportData = new HashMap<>();
//        reportData.put("reportedUid", reportedUid);
//        reportData.put("reporterUid", reporterUid);
//        reportData.put("postId", post.getPostId());
//        reportData.put("reason", reason);
//        reportData.put("postTitle", post.getCatName());
//        reportData.put("postImage", post.getImageUrl());
//        reportData.put("postDescription", post.getCatDescription());
//        reportData.put("timestamp", FieldValue.serverTimestamp());
//        reportData.put("status", "pending");
//
//        db.collection("adopt_reports")
//                .add(reportData)
//                .addOnSuccessListener(documentReference -> Toast.makeText(context, "Report submitted successfully.", Toast.LENGTH_SHORT).show())
//                .addOnFailureListener(e -> {
//                    Log.e("Adopt Report", "Error submitting report: " + e.getMessage());
//                    Toast.makeText(context, "Failed to submit report.", Toast.LENGTH_SHORT).show();
//                });
//    }
//
//    private void fetchUserDetails(String userUid, ViewHolder holder) {
//        db.collection("user")
//                .whereEqualTo("uid", userUid)
//                .get()
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful() && task.getResult() != null && !task.getResult().isEmpty()) {
//                        for (QueryDocumentSnapshot document : task.getResult()) {
//                            String username = document.getString("username");
//                            String profileImage = document.getString("profileImage");
//                            String role = document.getString("role");
//                            posterProfileImage = document.getString("profileImage");
//                            isBadged = "badge".equals(document.getString("role")); // Check if role is 'badge'
//                            holder.postUsername.setText(username);
//
//                            AdoptPost post = new AdoptPost();
//                            post.setBadged(isBadged);
//                            post.setPosterProfileImage(posterProfileImage);
//                            post.setPosterUsername(username);
//
//                            // Use .equals() to compare string content
//                            if ("badge".equals(role)) {
//                                holder.badgeImageView.setVisibility(View.VISIBLE); // Show badge
//                            } else {
//                                holder.badgeImageView.setVisibility(View.GONE); // Hide badge
//                            }
//
//                            // Check if the profile image URL is valid before loading
//                                Log.d("ProfileImage", "Loading URL: " + profileImage);
//                                Drawable placeholderDrawable = ContextCompat.getDrawable(holder.postUserProfile.getContext(), R.drawable.person_icon);
//
//                                // Apply the coffee color tint to the drawable
//                                int coffeeColor = ContextCompat.getColor(holder.postUserProfile.getContext(), R.color.coffee);
//                                if (placeholderDrawable != null) {
//                                    placeholderDrawable.setColorFilter(coffeeColor, PorterDuff.Mode.SRC_IN);
//                                }
//                                Glide.with(holder.postUserProfile.getContext())
//                                        .load(profileImage)
//                                        .placeholder(placeholderDrawable) // Use the dynamically tinted drawable
//                                        .into(holder.postUserProfile);
//
//                        }
//                    } else {
//                        holder.postUsername.setText("Unknown User");
//                        holder.postUserProfile.setImageResource(R.drawable.error_image);
//                    }
//                });
//    }
//
//    @Override
//    public int getItemCount() {
//        return adoptPosts.size();
//    }
//
//    public static class ViewHolder extends RecyclerView.ViewHolder {
//        public TextView postUsername;
//        public TextView postTime;
//        public TextView postTitle;
//        public TextView postLocation;
//        public TextView postCatAge;
//        public TextView postCatType;
//        public TextView postCatBreed;
//        public TextView postCatGender;
//        public TextView postCatFerocious;
//        public TextView postCatInjuries;
//        public TextView postCatIllness;
//        public TextView postCatDescription;
//        public Button btnAdoptMe;
//        public ImageView postCatPhoto;
//        public ImageView postUserProfile;
//        public ImageView moreButton;
//        public ImageView badgeImageView;
//        public ViewHolder(@NonNull View itemView) {
//            super(itemView);
//
//            postUsername = itemView.findViewById(R.id.post_username);
//            postTitle = itemView.findViewById(R.id.post_title);
//            postLocation = itemView.findViewById(R.id.post_location);
//            postTime = itemView.findViewById(R.id.post_time_date);
//            postCatAge = itemView.findViewById(R.id.post_cat_age);
//            postCatType = itemView.findViewById(R.id.post_cat_type);
//            postCatBreed = itemView.findViewById(R.id.post_cat_breed);
//            postCatGender = itemView.findViewById(R.id.post_cat_gender);
//            postCatFerocious = itemView.findViewById(R.id.post_cat_ferocious);
//            postCatInjuries = itemView.findViewById(R.id.post_cat_injuries);
//            postCatIllness = itemView.findViewById(R.id.post_cat_illness);
//            postCatDescription = itemView.findViewById(R.id.post_description);
//            btnAdoptMe = itemView.findViewById(R.id.btn_adoptme);
//            postCatPhoto = itemView.findViewById(R.id.post_cat_photo);
//            postUserProfile = itemView.findViewById(R.id.post_user_profile);
//            moreButton = itemView.findViewById(R.id.more_button);
//            badgeImageView = itemView.findViewById(R.id.badged_user);
//        }
//    }
//}