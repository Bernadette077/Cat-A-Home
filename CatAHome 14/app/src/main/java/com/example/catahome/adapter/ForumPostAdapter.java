package com.example.catahome.adapter;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import com.example.catahome.CommentForum;
import com.example.catahome.EditPostActivity;
import com.example.catahome.Model.CategoryIdHolder;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.catahome.Model.ForumPost;
import com.example.catahome.R;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public class ForumPostAdapter extends RecyclerView.Adapter<ForumPostAdapter.ForumPostViewHolder> {

    Context context;
    public static final int EDIT_POST_REQUEST_CODE = 1001; // You can use any unique integer
    private List<ForumPost> forumPost;
    String myUid;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    boolean processLikes = false;
    public ForumPostAdapter(Context context, List<ForumPost> forumPost) {

        this.forumPost = forumPost;
        this.context = context;
        myUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    @Override
    public ForumPostViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.forum_post_recycler_view, parent, false);
        return new ForumPostViewHolder(view);

    }

    private String getCategoryId() {
        return CategoryIdHolder.getCategoryId();
    }

    @Override
    public void onBindViewHolder(ForumPostViewHolder holder, int position) {
        ForumPost post = forumPost.get(position);  // Store the post in a variable

        String uid = post.getUid();
        String email = post.getEmail();
        String username = post.getUsername();
        String profilePic = post.getProfileImageURL();
        String postId = post.getPostId();
        String title = post.getPostTitle() != null ? post.getPostTitle() : "No Title";
        String desc = post.getPostDescription();
        String postImg = post.getPostImage();
        Timestamp timePosted = post.getPostTime();
        String titleId = post.getTitleId();

        holder.postFavNum.setText(String.valueOf(post.getPostLikes())); // Set initial like count

        // Check if the user has liked the post and set the drawable accordingly
        db.collection("forum")
                .document(getCategoryId())
                .collection("posts")
                .document(postId)
                .collection("likes")
                .document(myUid)
                .get()
                .addOnSuccessListener(likeSnapshot -> {
                    if (likeSnapshot.exists()) {
                        holder.favourite.setImageResource(R.drawable.fav_icon_filled);
                        holder.favourite.setColorFilter(Color.RED);
                    } else {
                        holder.favourite.setImageResource(R.drawable.fav_icon_outline);
                    }
                });

        if (title == null) title = "No Title";  // Default title
        if (desc == null) desc = "No Description";

        // Set data in holder views
        holder.postUsername.setText(username);

        // Convert Timestamp to dd/MM/yyyy hh:mm aa format
        Calendar calendar = Calendar.getInstance(Locale.getDefault());
        calendar.setTimeInMillis(timePosted.toDate().getTime());
        String timeP = DateFormat.format("dd/MM/yyyy hh:mm aa", calendar).toString();
        holder.timeStamp.setText(timeP);

        holder.postTitle.setText(title);
        holder.postDesc.setText(desc);

        // Use Glide consistently for both profile picture and post image
        try {
            Drawable placeholderDrawable = ContextCompat.getDrawable(holder.profPicture.getContext(), R.drawable.person_icon);

            // Apply the coffee color tint to the drawable
            int coffeeColor = ContextCompat.getColor(holder.profPicture.getContext(), R.color.coffee);
            if (placeholderDrawable != null) {
                placeholderDrawable.setColorFilter(coffeeColor, PorterDuff.Mode.SRC_IN);
            }

            // Use the tinted drawable as the placeholder in Glide
            Glide.with(holder.profPicture.getContext())
                    .load(profilePic)
                    .placeholder(placeholderDrawable) // Use the dynamically tinted drawable
                    .into(holder.profPicture);

            if (postImg == null || postImg.equals("noImage")) {
                holder.postImage.setVisibility(View.GONE);
            } else {
                holder.postImage.setVisibility(View.VISIBLE);
                Glide.with(holder.itemView.getContext())
                        .load(postImg)
                        .into(holder.postImage);
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Optionally show a fallback image or handle the error in the UI
        }

        // Display the badge only if the user is badged
        if (post.isBadged()) {
            holder.badgeImageView.setVisibility(View.VISIBLE);
        } else {
            holder.badgeImageView.setVisibility(View.GONE);
        }

        // Set listeners for actions (like, comment, bookmark, more)
        holder.favourite.setOnClickListener(v -> toggleLike(holder, postId, post.getUid(), post.getPostTitle(), myUid));
        holder.postComment.setOnClickListener(v -> {
            // Navigate to comment page with post details
            Intent intent = new Intent(context, CommentForum.class);
            intent.putExtra("isBadged", post.isBadged());
            intent.putExtra("POST_ID", post.getPostId());

            context.startActivity(intent);
        });

        checkIfBookmarked(postId, holder.postBookmark);
        holder.postBookmark.setOnClickListener(v -> {
            // Toggle bookmark (add or remove from Firestore)
            toggleBookmark(postId, holder.postBookmark, post, uid, username, email, profilePic);
        });

        // Show delete options only for current user's post
        holder.moreButton.setOnClickListener(v -> showMoreOptions(holder.moreButton, uid, myUid, postId, postImg, titleId, post));
    }

    private void checkIfBookmarked(String postId, ImageView bookmarkButton) {
        db.collection("user")
                .document(myUid)
                .collection("bookmarks")
                .document(postId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Post is bookmarked, change button color to red
                        bookmarkButton.setColorFilter(ContextCompat.getColor(context, R.color.red)); // Use a red color for bookmarked state
                    } else {
                        // Post is not bookmarked, reset to default color
                        bookmarkButton.setColorFilter(ContextCompat.getColor(context, R.color.black)); // Default color
                    }
                })
                .addOnFailureListener(e -> Log.e("Firestore", "Error checking bookmark: " + e.getMessage()));
    }


    private void toggleBookmark(String postId, ImageView bookmarkButton, ForumPost post, String uid, String username, String email, String posterProfPic) {
        db.collection("user")
                .document(myUid)
                .collection("bookmarks")
                .document(postId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // If already bookmarked, remove it
                        db.collection("user")
                                .document(myUid)
                                .collection("bookmarks")
                                .document(postId)
                                .delete()
                                .addOnSuccessListener(aVoid -> {
                                    // Change button color to default
                                    bookmarkButton.setColorFilter(ContextCompat.getColor(context, R.color.black));
                                    Toast.makeText(context, "Removed from bookmarks", Toast.LENGTH_SHORT).show();
                                })
                                .addOnFailureListener(e -> Toast.makeText(context, "Error removing bookmark", Toast.LENGTH_SHORT).show());
                    } else {
                        // If not bookmarked, add it
                        Map<String, Object> bookmarkData = new HashMap<>();
                        bookmarkData.put("posterUid", uid);
                        bookmarkData.put("posterUsername", username);
                        bookmarkData.put("posterEmail", email);
                        bookmarkData.put("profileImage", posterProfPic);
                        bookmarkData.put("postId", postId);
                        bookmarkData.put("postTitle", post.getPostTitle());
                        bookmarkData.put("postDescription", post.getPostDescription());
                        bookmarkData.put("postImage", post.getPostImage());
                        bookmarkData.put("timestamp", FieldValue.serverTimestamp());

                        db.collection("user")
                                .document(myUid)
                                .collection("bookmarks")
                                .document(postId)
                                .set(bookmarkData)
                                .addOnSuccessListener(aVoid -> {
                                    // Change button color to red
                                    bookmarkButton.setColorFilter(ContextCompat.getColor(context, R.color.red));
                                    Toast.makeText(context, "Added to bookmarks", Toast.LENGTH_SHORT).show();
                                })
                                .addOnFailureListener(e -> Toast.makeText(context, "Error adding bookmark", Toast.LENGTH_SHORT).show());
                    }
                })
                .addOnFailureListener(e -> Log.e("Firestore", "Error toggling bookmark: " + e.getMessage()));
    }

    private void toggleLike(ForumPostViewHolder holder, String postId, String ownerId, String title, String currentUserId) {
        db.collection("forum")
                .document(getCategoryId())
                .collection("posts")
                .document(postId)
                .collection("likes")
                .document(currentUserId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Unlike the post
                        db.collection("forum")
                                .document(getCategoryId())
                                .collection("posts")
                                .document(postId)
                                .collection("likes")
                                .document(currentUserId)
                                .delete()
                                .addOnSuccessListener(aVoid -> {
                                    holder.favourite.setImageResource(R.drawable.fav_icon_outline);
                                    updateLikesCount(postId, holder);
                                });
                    } else {
                        // Like the post
                        db.collection("user")
                                .document(currentUserId)
                                .get()
                                .addOnSuccessListener(userSnapshot -> {
                                    if (userSnapshot.exists()) {
                                        String likerUsername = userSnapshot.getString("username");
                                        String likerProfileImage = userSnapshot.getString("profileImage");
                                        boolean likerIsBadged = "badge".equals(userSnapshot.getString("role")); // Check if role is 'badge'

                                        Map<String, Object> likeData = new HashMap<>();
                                        likeData.put("uid", currentUserId);
                                        likeData.put("username", likerUsername);
                                        likeData.put("profileImage", likerProfileImage);
                                        likeData.put("postId", postId);
                                        likeData.put("timestamp", FieldValue.serverTimestamp());
                                        likeData.put("isBadged", likerIsBadged);

                                        db.collection("forum")
                                                .document(getCategoryId())
                                                .collection("posts")
                                                .document(postId)
                                                .collection("likes")
                                                .document(currentUserId)
                                                .set(likeData)
                                                .addOnSuccessListener(aVoid -> {
                                                    holder.favourite.setImageResource(R.drawable.fav_icon_filled);
                                                    holder.favourite.setColorFilter(Color.RED);
                                                    updateLikesCount(postId, holder);

                                                    // Send notification to the post owner
                                                    sendNotificationToOwner(postId, ownerId, title, likerUsername, currentUserId, likerProfileImage, likerIsBadged);
                                                });
                                    }
                                });
                    }
                });
    }

    private void sendNotificationToOwner(String postId, String ownerId, String title, String likerUsername, String likerUid, String likerProfileImage, boolean likerIsBadged) {
        String notificationMessage = " liked: " + title;

        Map<String, Object> notificationData = new HashMap<>();
        notificationData.put("title", likerUsername);
        notificationData.put("body", notificationMessage);
        notificationData.put("postId", postId);
        notificationData.put("uid", likerUid);
        notificationData.put("username", likerUsername);
        notificationData.put("profileImage", likerProfileImage);
        notificationData.put("timestamp", FieldValue.serverTimestamp());
        notificationData.put("isBadged", likerIsBadged);

        db.collection("user")
                .document(ownerId)
                .collection("notifications")
                .add(notificationData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Notification sent to the owner!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.e("Firestore", "Error sending notification: ", e);
                });
    }


    private void updateLikesCount(String postId, ForumPostViewHolder holder) {
        db.collection("forum")
                .document(getCategoryId())
                .collection("posts")
                .document(postId)
                .collection("likes")
                .get()
                .addOnSuccessListener(likesSnapshot -> {
                    int newLikesCount = (int) likesSnapshot.size(); // Counting documents for the total likes
                    holder.postFavNum.setText(String.valueOf(newLikesCount)); // Update UI with new count
                    ForumPost post = forumPost.get(holder.getAdapterPosition());
                    post.setPostLikes(newLikesCount); // Update local postLikes
                });
    }

    private void showMoreOptions(ImageView moreButton, String uid, String myUid, String postId, String postImg, String titleId, ForumPost post) {
        PopupMenu popupMenu = new PopupMenu(context, moreButton, Gravity.END);

        if (uid.equals(myUid)) { // Check if the post belongs to the current user
            // Show Edit option, followed by Delete
            popupMenu.getMenu().add(Menu.NONE, 0, 0, "Edit");
            popupMenu.getMenu().add(Menu.NONE, 1, 1, "Delete");

            popupMenu.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == 0) {
                    // Open EditPostActivity
                    Intent editIntent = new Intent(context, EditPostActivity.class);
                    // Pass necessary data to the edit intent
                    editIntent.putExtra("POST_ID", postId);
                    editIntent.putExtra("POST_TITLE", post.getPostTitle());
                    editIntent.putExtra("POST_DESCRIPTION", post.getPostDescription());
                    ((Activity)context).startActivityForResult(editIntent, EDIT_POST_REQUEST_CODE);
                } else if (id == 1) {
                    // Call method to delete the post
                    beginDelete(postId, postImg);
                }
                return false;
            });
        } else {
            // Show Report option for other users' posts
            popupMenu.getMenu().add(Menu.NONE, 2, 2, "Report");
            popupMenu.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == 2) {
                    showReportDialog(post);
                }
                return false;
            });
        }

        popupMenu.show();
    }

    private void showReportDialog(ForumPost post) {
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

    private void saveReportToFirestore(ForumPost post, String reason) {
        String reportedUid = post.getUid();
        String reporterUid = myUid;
        String postId = post.getPostId();

        // Declare forumId as a String variable
        final String[] forumId = new String[1];  // or String forumId = null; for default value

        db.collection("forum")
                .document(getCategoryId())  // Assuming getCategoryId() fetches the correct forum document ID
                .get()
                .addOnSuccessListener(forumSnapshot -> {
                    if (forumSnapshot.exists()) {
                        forumId[0] = forumSnapshot.getString("titleId");  // Retrieve the titleId
                    }

                    // Proceed to save the report with the forumId
                    Map<String, Object> reportData = new HashMap<>();
                    reportData.put("reportedUid", reportedUid);
                    reportData.put("reporterUid", reporterUid);
                    reportData.put("postId", postId);
                    reportData.put("reason", reason);
                    reportData.put("postTitle", post.getPostTitle());
                    reportData.put("postImage", post.getPostImage());
                    reportData.put("postDescription", post.getPostDescription());
                    reportData.put("status", "pending");
                    reportData.put("timestamp", FieldValue.serverTimestamp());
                    reportData.put("forumId", forumId[0]);  // Use the forumId value from the array

                    db.collection("reports")
                            .add(reportData)
                            .addOnSuccessListener(documentReference -> Toast.makeText(context, "Report submitted successfully.", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> {
                                Log.e("Report", "Error submitting report: " + e.getMessage());
                                Toast.makeText(context, "Failed to submit report.", Toast.LENGTH_SHORT).show();
                            });
                });
    }


//    private void saveReportToFirestore(ForumPost post, String reason) {
//        String reportedUid = post.getUid();
//        String reporterUid = myUid;
//        Log.d("ForumPost", "forumId: " + post.getTitleId());
//        String forumId = post.getTitleId() != null ? post.getTitleId() : "defaultForumId";
//
//        Map<String, Object> reportData = new HashMap<>();
//        reportData.put("reportedUid", reportedUid);
//        reportData.put("reporterUid", reporterUid);
//        reportData.put("postId", post.getPostId());
//        reportData.put("reason", reason);
//        reportData.put("postTitle", post.getPostTitle());
//        reportData.put("postImage", post.getPostImage());
//        reportData.put("postDescription", post.getPostDescription());
//        reportData.put("status", "pending");
//        reportData.put("timestamp", FieldValue.serverTimestamp());
//        reportData.put("forumId", forumId);
//
//        db.collection("reports")
//                .add(reportData)
//                .addOnSuccessListener(documentReference -> Toast.makeText(context, "Report submitted successfully.", Toast.LENGTH_SHORT).show())
//                .addOnFailureListener(e -> {
//                    Log.e("Report", "Error submitting report: " + e.getMessage());
//                    Toast.makeText(context, "Failed to submit report.", Toast.LENGTH_SHORT).show();
//                });
//    }

    private void beginDelete(String postId, String postImg) {
        if(postImg.equals("noImage")){
            deleteWithoutImage(postId);
        } else{
            deleteWithImage(postId,postImg);
        }
    }

    private void deleteWithImage(String postId, String postImg) {
        ProgressDialog pd = new ProgressDialog(context);
        pd.setMessage("Deleting...");
        pd.show();

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("forum")
                .document(getCategoryId())
                .collection("posts")
                .document(postId)
                .delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        // Post deleted successfully, proceed to delete the image
                        StorageReference picRef = FirebaseStorage.getInstance().getReferenceFromUrl(postImg);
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

    private void deleteWithoutImage(String postId) {
        ProgressDialog pd = new ProgressDialog(context);
        pd.setMessage("Deleting...");

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("forum") // Collection: forum
                .document(getCategoryId()) // Document: titleId
                .collection("posts") // Subcollection: posts
                .document(postId) // Document: postId
                .delete() // Delete the post document
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(context, "Delete successfully", Toast.LENGTH_SHORT).show();
                        pd.dismiss();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        pd.dismiss();
                        Toast.makeText(context, "" + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public int getItemCount() {
        return forumPost.size();
    }

    public class ForumPostViewHolder extends RecyclerView.ViewHolder {
        ImageView postImage, profPicture, favourite, postComment, postBookmark, moreButton, badgeImageView;
        TextView postUsername, timeStamp, postTitle, postDesc, postFavNum;

        public ForumPostViewHolder(View itemView) {
            super(itemView);

            profPicture = itemView.findViewById(R.id.user_icon_forum);
            postUsername = itemView.findViewById(R.id.username_forum);

            timeStamp = itemView.findViewById(R.id.date_posted);
            postTitle = itemView.findViewById(R.id.post_title);
            postDesc = itemView.findViewById(R.id.caption_post);
            postImage = itemView.findViewById(R.id.post_image);

            postComment = itemView.findViewById(R.id.comment_icon);
            postBookmark = itemView.findViewById(R.id.bookmark_forum);
            favourite = itemView.findViewById(R.id.fav_icon_outline);
            postFavNum = itemView.findViewById(R.id.fav_number);
            badgeImageView = itemView.findViewById(R.id.badged_user);
            moreButton = itemView.findViewById(R.id.more_button);
        }
    }

}

