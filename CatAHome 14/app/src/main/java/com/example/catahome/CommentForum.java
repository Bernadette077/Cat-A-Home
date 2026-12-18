package com.example.catahome;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.catahome.Model.CategoryIdHolder;
import com.example.catahome.Model.CommentRoom;
import com.example.catahome.Model.ForumPost;
import com.example.catahome.Model.NotificationModel;
import com.example.catahome.Model.User;
import com.example.catahome.adapter.ForumCommentAdapter;
import com.example.catahome.adapter.ForumPostAdapter;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CommentForum extends AppCompatActivity {

    ImageView backButton, postProfilePic, postImage, favButton, bookmarkButton;
    TextView posterUsername, postTime, postTitle, postDesc, likesNum;
    EditText commentInput;
    ImageButton sendButton;
    FirebaseFirestore db;
    String myUid;
    ImageView profileImage, badge;
    LinearLayout profileLayout;
    private List<ForumPost> forumPost = new ArrayList<>();
    private Map<String, Boolean> likesStatus = new HashMap<>();
    private Map<String, Boolean> bookmarksStatus = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comment_forum);

        db = FirebaseFirestore.getInstance();
        myUid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Initialize views
        postProfilePic = findViewById(R.id.user_icon_forum);
        postImage = findViewById(R.id.post_image);
        favButton = findViewById(R.id.fav_icon_outline);
        bookmarkButton = findViewById(R.id.bookmark_forum);
        posterUsername = findViewById(R.id.username_forum);
        postTime = findViewById(R.id.date_posted);
        postTitle = findViewById(R.id.post_title);
        postDesc = findViewById(R.id.caption_post);
        likesNum = findViewById(R.id.fav_number);
        commentInput = findViewById(R.id.comment_input);
        sendButton = findViewById(R.id.send_button);
        profileImage = findViewById(R.id.user_icon_forum);
        backButton = findViewById(R.id.back_chat_icon);
        badge = findViewById(R.id.badged_user);
        backButton.setOnClickListener(v -> finish());

        String postId = getIntent().getStringExtra("POST_ID");
        if (postId != null) {
            loadPostDetails(postId);
        } else {
            Toast.makeText(this, "Post ID not found!", Toast.LENGTH_SHORT).show();
            finish();
        }

        sendButton.setOnClickListener(v -> sendComment(postId));

        favButton.setOnClickListener(v -> toggleLike(postId));
        bookmarkButton.setOnClickListener(v -> toggleBookmark(postId));

        loadComments(postId);

    }

    private void toggleBookmark(String postId) {
        db.collection("user")
                .document(myUid)
                .collection("bookmarks")
                .document(postId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // If already bookmarked, remove it
                        db.collection("user").document(myUid)
                                .collection("bookmarks").document(postId).delete()
                                .addOnSuccessListener(aVoid -> {
                                    bookmarkButton.setColorFilter(ContextCompat.getColor(this, R.color.black));
                                    Toast.makeText(this, "Removed from bookmarks", Toast.LENGTH_SHORT).show();
                                });
                    } else {
                        // If not bookmarked, add it
                        Map<String, Object> bookmarkData = new HashMap<>();
                        bookmarkData.put("postId", postId);
                        // Set other fields as per your data structure
                        db.collection("user").document(myUid)
                                .collection("bookmarks").document(postId).set(bookmarkData)
                                .addOnSuccessListener(aVoid -> {
                                    bookmarkButton.setColorFilter(ContextCompat.getColor(this, R.color.red));
                                    Toast.makeText(this, "Added to bookmarks", Toast.LENGTH_SHORT).show();
                                });
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error toggling bookmark", Toast.LENGTH_SHORT).show());
    }

    private void toggleLike(String postId) {
        db.collection("forum")
                .document(getCategoryId())
                .collection("posts")
                .document(postId)
                .collection("likes")
                .document(myUid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Unlike the post
                        documentSnapshot.getReference().delete()
                                .addOnSuccessListener(aVoid -> {
                                    favButton.setImageResource(R.drawable.fav_icon_outline);
                                    updateLikesCount(postId);
                                });
                    } else {
                        // Like the post
                        Map<String, Object> likeData = new HashMap<>();
                        likeData.put("uid", myUid);
                        // Set other fields as necessary
                        db.collection("forum").document(getCategoryId())
                                .collection("posts").document(postId)
                                .collection("likes").document(myUid).set(likeData)
                                .addOnSuccessListener(aVoid -> {
                                    favButton.setImageResource(R.drawable.fav_icon_filled);
                                    favButton.setColorFilter(ContextCompat.getColor(this, R.color.red));
                                    updateLikesCount(postId);
                                });
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error toggling like", Toast.LENGTH_SHORT).show());
    }

    private void updateLikesCount(String postId) {
        db.collection("forum")
                .document(getCategoryId())
                .collection("posts")
                .document(postId)
                .collection("likes")
                .get()
                .addOnSuccessListener(likesSnapshot -> {
                    likesNum.setText(String.valueOf(likesSnapshot.size()));
                })
                .addOnFailureListener(e -> Log.e("CommentForum", "Error fetching likes count", e));
    }

    private void updateRecyclerView(List<CommentRoom> commentList) {
        RecyclerView recyclerView = findViewById(R.id.recyclerview_comment);
        ForumCommentAdapter adapter = new ForumCommentAdapter(commentList);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void loadComments(String postId) {
        // Reference the comments subcollection
        db.collection("forum")
                .document(getCategoryId())
                .collection("posts")
                .document(postId)
                .collection("comments")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e("CommentForum", "Error fetching comments", error);
                        return;
                    }

                    if (value != null && !value.isEmpty()) {
                        List<CommentRoom> commentList = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : value) {
                            CommentRoom comment = new CommentRoom();
                            comment.setCommentId(doc.getString("commentId"));
                            comment.setCommentText(doc.getString("commentText"));
                            comment.setTimestamp(doc.getTimestamp("timestamp"));
                            comment.setUid(doc.getString("uid"));
                            comment.setUsername(doc.getString("username"));
                            comment.setProfileImageURL(doc.getString("profileImage"));
                            comment.setBadged(doc.getBoolean("isBadged"));

                            commentList.add(comment);
                        }

                        // Update RecyclerView with the fetched comments
                        updateRecyclerView(commentList);
                    } else {
                        Log.d("CommentForum", "No comments found");
                    }
                });
    }




    private void sendComment(String postId) {
        String commentText = commentInput.getText().toString().trim();
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (commentText.isEmpty()) {
            Toast.makeText(this, "Comment cannot be empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = currentUser.getUid();

        // Fetch the user document directly
        db.collection("user")
                .document(uid)
                .get() // Use get() instead of addSnapshotListener
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = new User();
                        user.setUserId(uid);
                        user.setUsername(documentSnapshot.getString("username"));
                        user.setProfileImageURL(documentSnapshot.getString("profileImage"));
                        boolean isBadged = "badge".equals(documentSnapshot.getString("role")); // Check if role is 'badge'
                        String username = user.getUsername();
                        String profileImage = user.getProfileImageURL();

                        // Generate a unique comment ID
                        String commentId = db.collection("forum")
                                .document(getCategoryId())
                                .collection("posts")
                                .document(postId)
                                .collection("comments")
                                .document()
                                .getId();

                        // Create a comment object
                        Map<String, Object> comment = new HashMap<>();
                        comment.put("commentId", commentId);
                        comment.put("commentText", commentText);
                        comment.put("timestamp", Timestamp.now());
                        comment.put("uid", uid);
                        comment.put("username", username);
                        comment.put("profileImage", profileImage);
                        comment.put("isBadged", isBadged);

                        // Reference the comments subcollection
                        db.collection("forum")
                                .document(getCategoryId())
                                .collection("posts")
                                .document(postId)
                                .collection("comments")
                                .add(comment)
                                .addOnSuccessListener(documentReference -> {
                                    Toast.makeText(this, "Comment added successfully!", Toast.LENGTH_SHORT).show();
                                    commentInput.setText(""); // Clear input field

                                    // Now we will create a notification
                                    sendCommentNotification(postId, uid, username, commentText, profileImage, isBadged);
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(this, "Failed to add comment!", Toast.LENGTH_SHORT).show();
                                    Log.e("CommentForum", "Error adding comment", e);
                                });
                    } else {
                        Toast.makeText(this, "User not found!", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error fetching user data!", Toast.LENGTH_SHORT).show();
                    Log.e("CommentForum", "Error fetching user data", e);
                });
    }

    private void sendCommentNotification(String postId, String commenterUid, String commenterUsername, String commentText, String profileImage, boolean isBadged) {
        // Reference the post to find the author
        db.collection("forum")
                .document(getCategoryId())
                .collection("posts")
                .document(postId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String postOwnerUid = documentSnapshot.getString("uid"); // Owner of the post
                        if (!postOwnerUid.equals(commenterUid)) { // Avoid notifying the commenter themselves
                            // Create a notification entry
                            Map<String, Object> notification = new HashMap<>();
                            notification.put("title", commenterUsername);
                            notification.put("body", "Commented: " + commentText);
                            notification.put("timestamp", Timestamp.now());
                            notification.put("postId", postId);
                            notification.put("commenterUid", commenterUid);
                            notification.put("recipientUid", postOwnerUid);
                            notification.put("profileImage", profileImage);
                            notification.put("isBadged", isBadged);

                            // Add notification to Firestore under a collection such as "notifications" for the post owner
                            db.collection("user").document(postOwnerUid).collection("notifications").add(notification)
                                    .addOnSuccessListener(aVoid -> Log.d("Notification", "Notification sent successfully"))
                                    .addOnFailureListener(e -> Log.e("Notification", "Error sending notification", e));
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e("CommentForum", "Error fetching post owner info", e));
    }

    private void loadPostDetails(String postId) {
        // Reference to the Firestore document
        db.collection("forum")
                .document(getCategoryId())
                .collection("posts")
                .document(postId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Retrieve post data
                        String title = documentSnapshot.getString("postTitle");
                        String description = documentSnapshot.getString("postDescription");
                        String username = documentSnapshot.getString("username");
                        String image = documentSnapshot.getString("postImage");
                        String profileImage = documentSnapshot.getString("profileImage");
                        Timestamp time = documentSnapshot.getTimestamp("postTime");
                        Boolean isBadged = documentSnapshot.getBoolean("isBadged");

                        // Check if the current user has liked the post
                        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
                        DocumentReference likesRef = db.collection("forum")
                                .document(getCategoryId())
                                .collection("posts")
                                .document(postId)
                                .collection("likes")
                                .document(currentUserId);

                        likesRef.get().addOnSuccessListener(likeSnapshot -> {
                            if (likeSnapshot.exists()) {
                                favButton.setImageResource(R.drawable.fav_icon_filled);
                                favButton.setColorFilter(ContextCompat.getColor(CommentForum.this, R.color.red), PorterDuff.Mode.SRC_IN);
                            } else {
                                favButton.setImageResource(R.drawable.fav_icon_outline);
                            }
                        });

                        if (isBadged) {
                            badge.setVisibility(View.VISIBLE);  // Show badge if the user has a badge
                        } else {
                            badge.setVisibility(View.GONE);  // Hide badge if the user doesn't have a badge
                        }

                        // Other data population
                        posterUsername.setText(username);
                        postDesc.setText(description);
                        postTitle.setText(title);

                        if (time != null) {
                            Calendar calendar = Calendar.getInstance(Locale.getDefault());
                            calendar.setTimeInMillis(time.toDate().getTime());
                            String formattedTime = DateFormat.format("dd/MM/yyyy hh:mm aa", calendar).toString();
                            postTime.setText(formattedTime);
                        }

                        // Load profile image
                        if (profileImage != null && !profileImage.equals("noImage")) {
                            Glide.with(this).load(profileImage).into(postProfilePic);
                        } else {
                            postProfilePic.setImageResource(R.drawable.profile_icon);
                        }

                        if (image != null && !image.equals("noImage")) {
                            Glide.with(this).load(image).into(postImage);
                        } else {
                            postImage.setVisibility(View.GONE);
                        }
                    } else {
                        Toast.makeText(this, "Post not found!", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load post details!", Toast.LENGTH_SHORT).show();
                    Log.e("CommentForum", "Error loading post details", e);
                });
    }




    private String getCategoryId() {
        return CategoryIdHolder.getCategoryId();
    }

}

