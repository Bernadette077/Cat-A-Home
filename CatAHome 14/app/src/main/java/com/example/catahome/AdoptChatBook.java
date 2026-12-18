package com.example.catahome;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.catahome.Model.ChatMessageModel;
import com.example.catahome.Model.ChatRoom;
import com.example.catahome.Utils.FirebaseUtil;
import com.example.catahome.adapter.ChatRecyclerAdapter;
import com.firebase.ui.firestore.FirestoreRecyclerOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.Arrays;

public class AdoptChatBook extends AppCompatActivity {
    ImageView backChatButton, profileImageView, adoptButton, attachmentButton, sendMessageButton, badge;
    EditText inputMessage;
    TextView username;
    String chatroomID, otherUser;
    ChatRoom chatRoomModel;
    ChatRecyclerAdapter adapter;
    RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adopt_chat_book);

        recyclerView = findViewById(R.id.recyclerview_chatlog);

        otherUser = getIntent().getStringExtra("uid"); // Grab the UID from intent
        fetchUserData(otherUser); // Fetch user data for displaying

        backChatButton = findViewById(R.id.back_chat_icon);
        profileImageView = findViewById(R.id.profile_chat_icon);
        adoptButton = findViewById(R.id.adopt_icon);
        attachmentButton = findViewById(R.id.attachment_button);
        sendMessageButton = findViewById(R.id.send_button);
        username = findViewById(R.id.username_chat); // Keep as TextView
        inputMessage = findViewById(R.id.message_input);
        badge = findViewById(R.id.badged_user);

        String postId = getIntent().getStringExtra("postId");
        chatroomID = FirebaseUtil.getChatRoomId(FirebaseUtil.currentUserId(), otherUser);
        Log.d("ChatLog", "Received otherUser UID: " + otherUser);

        sendMessageButton.setOnClickListener(v -> {
            String message = inputMessage.getText().toString().trim();
            if (!message.isEmpty()) {
                sendMessageToUser(message);
            }
        });

        backChatButton.setOnClickListener(v -> finish());

        this.username.setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), ProfilePage.class);
            intent.putExtra("userUid", otherUser);
            startActivity(intent);
        });

        profileImageView.setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), ProfilePage.class);
            intent.putExtra("userUid", otherUser);
            startActivity(intent);
        });

        adoptButton.setOnClickListener(view -> {
            Intent intent = new Intent(getApplicationContext(), AdoptBookStatus.class);
            startActivity(intent);
        });

        getOrCreateChatRoom();
        setupChatRecyclerView();


    }

    private void fetchUserData(String userId) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("user").document(userId).get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful() && task.getResult() != null) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {
                        String usernameStr = document.getString("username"); // Use usernameStr to store
                        String profileImageUrl = document.getString("profileImage");

                        setUserData(usernameStr, profileImageUrl); // Pass correct variables to setUserData
                    } else {
                        Log.d("UserData", "No such document: " + userId);
                    }
                } else {
                    Log.e("UserData", "Error fetching user data: " + task.getException());
                }
            }
        });
    }

    private void setUserData(String usernameStr, String profileImageUrl) {
        // Update UI elements with the fetched data
        this.username.setText(usernameStr); // Set fetched username
        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
            Glide.with(this).load(profileImageUrl).into(profileImageView); // Load profile image
        } else {
            profileImageView.setImageResource(R.drawable.profile_icon); // Fallback image
        }
    }

    private void setupChatRecyclerView() {
        recyclerView = findViewById(R.id.recyclerview_chatlog);

        Query query = FirebaseUtil.getChatroomMessageReference(chatroomID)
                .orderBy("timestamp", Query.Direction.ASCENDING);

        FirestoreRecyclerOptions<ChatMessageModel> options = new FirestoreRecyclerOptions.Builder<ChatMessageModel>()
                .setQuery(query, ChatMessageModel.class)
                .build();

        adapter = new ChatRecyclerAdapter(options, getApplicationContext());
        LinearLayoutManager manager = new LinearLayoutManager(this);
        manager.setStackFromEnd(true);
        recyclerView.setLayoutManager(manager);
        recyclerView.setAdapter(adapter);

        adapter.startListening();
        adapter.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
            @Override
            public void onItemRangeInserted(int positionStart, int itemCount) {
                super.onItemRangeInserted(positionStart, itemCount);
                recyclerView.scrollToPosition(adapter.getItemCount() - 1);
            }
        });
    }

    private void sendMessageToUser(String message) {
        if (chatRoomModel == null) {
            chatRoomModel = new ChatRoom(chatroomID, Arrays.asList(FirebaseUtil.currentUserId(), otherUser), Timestamp.now(), "");
        }

        chatRoomModel.setLastMessageTime(Timestamp.now());
        chatRoomModel.setLastMsgSenderID(FirebaseUtil.currentUserId());
        chatRoomModel.setLastMessage(message);

        FirebaseUtil.getChatRoomReference(chatroomID).set(chatRoomModel);

        ChatMessageModel chatMessageModel = new ChatMessageModel(message, FirebaseUtil.currentUserId(), Timestamp.now());
        FirebaseUtil.getChatroomMessageReference(chatroomID).add(chatMessageModel)
                .addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentReference> task) {
                        if (task.isSuccessful()) {
                            inputMessage.setText(""); // Clear input field after successful send
                        } else {
                            Log.e("ChatLog", "Error sending message: " + task.getException().getMessage());
                        }
                    }
                });
    }

    private void getOrCreateChatRoom() {
        FirebaseUtil.getChatRoomReference(chatroomID).get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                if (task.isSuccessful()) {
                    chatRoomModel = task.getResult().toObject(ChatRoom.class);
                    if (chatRoomModel == null) {
                        chatRoomModel = new ChatRoom(chatroomID, Arrays.asList(FirebaseUtil.currentUserId(), otherUser), Timestamp.now(), "");
                        FirebaseUtil.getChatRoomReference(chatroomID).set(chatRoomModel);
                    }
                }
            }
        });
    }
}