package com.example.catahome;

import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.catahome.Model.ChatMessageModel;
import com.example.catahome.adapter.ChatRecyclerAdapter;
import com.google.firebase.Timestamp;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.firebase.ui.firestore.FirestoreRecyclerAdapter;
import com.firebase.ui.firestore.FirestoreRecyclerOptions;
import com.bumptech.glide.Glide;
import com.example.catahome.Model.ChatRoom;
import com.example.catahome.Utils.FirebaseUtil;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Query;

import java.util.Arrays;

public class ChatLog extends AppCompatActivity {

    ImageView backChatButton, profilePicture, searchChatButton, attachmentButton, sendMessageButton, badge;
    EditText inputMessage;
    TextView nameChat;
    String chatroomID, otherUser;
    ChatRoom chatRoomModel;
    ChatRecyclerAdapter adapter;
    RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_log);


        recyclerView = findViewById(R.id.recyclerview_chatlog);

        otherUser = getIntent().getStringExtra("uid");

        chatroomID = FirebaseUtil.getChatRoomId(FirebaseUtil.currentUserId(), otherUser);

        Log.d("ChatLog", "Received otherUser UID: " + otherUser);


        backChatButton = findViewById(R.id.back_chat_icon);
        profilePicture = findViewById(R.id.profile_chat_icon);
        searchChatButton = findViewById(R.id.search_chat_icon);
        attachmentButton = findViewById(R.id.attachment_button);
        sendMessageButton = findViewById(R.id.send_button);
        nameChat = findViewById(R.id.username_chat);
        inputMessage = findViewById(R.id.message_input);
        badge = findViewById(R.id.badged_user);

        //String userEmail = getIntent().getStringExtra("userEmail");
        String userName = getIntent().getStringExtra("userName");
        String profileImageURL = getIntent().getStringExtra("profileImage");
        boolean isBadged = getIntent().getBooleanExtra("isBadged", false);

        if (isBadged) {
            badge.setVisibility(View.VISIBLE);  // Show badge if the user has a badge
        } else {
            badge.setVisibility(View.GONE);  // Hide badge if the user doesn't have a badge
        }

        nameChat.setText(userName);

        sendMessageButton.setOnClickListener((v -> {
            String message = inputMessage.getText().toString().trim();
            if(message.isEmpty())
                return;
            sendMessageToUser(message);
        }));

        if (profileImageURL != null && !profileImageURL.isEmpty()) {
            // Load the profile image with Glide
            Glide.with(this).load(profileImageURL).into(profilePicture);
        } else {
            // Get the profile_icon drawable
            Drawable profileIconDrawable = ContextCompat.getDrawable(this, R.drawable.person_icon);

            // Apply the white color tint
            int whiteColor = ContextCompat.getColor(this, R.color.white); // Use Android's white color resource
            if (profileIconDrawable != null) {
                profileIconDrawable.setColorFilter(whiteColor, PorterDuff.Mode.SRC_IN);
            }

            // Set the tinted drawable as the image resource
            profilePicture.setImageDrawable(profileIconDrawable);
        }


        backChatButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        profilePicture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), ProfilePage.class);
                startActivity(intent);
                finish();
            }
        });

        getOrCreateChatRoom();
        setupChatRecyclerView();
    }


    private void setupChatRecyclerView() {
        recyclerView = findViewById(R.id.recyclerview_chatlog);

        // Use correct query ordering (ascending order to display messages chronologically)
        Query query = FirebaseUtil.getChatroomMessageReference(chatroomID)
                .orderBy("timestamp", Query.Direction.ASCENDING); // Changed from DESCENDING to ASCENDING

        FirestoreRecyclerOptions<ChatMessageModel> options = new FirestoreRecyclerOptions.Builder<ChatMessageModel>()
                .setQuery(query, ChatMessageModel.class)
                .build();

        adapter = new ChatRecyclerAdapter(options, getApplicationContext());
        LinearLayoutManager manager = new LinearLayoutManager(this);
        manager.setStackFromEnd(true); // Ensures RecyclerView starts from the end of the list
        recyclerView.setLayoutManager(manager);
        recyclerView.setAdapter(adapter);

        adapter.startListening(); // Ensure the adapter starts listening for Firestore changes
        adapter.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
            @Override
            public void onItemRangeInserted(int positionStart, int itemCount) {
                super.onItemRangeInserted(positionStart, itemCount);
                recyclerView.scrollToPosition(adapter.getItemCount() - 1); // Scroll to the last message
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
                            inputMessage.setText(""); // Clear the input field after successful send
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
                if(task.isSuccessful()){
                    chatRoomModel = task.getResult().toObject(ChatRoom.class);
                    if (chatRoomModel == null){
                        chatRoomModel = new ChatRoom(chatroomID, Arrays.asList(FirebaseUtil.currentUserId(), otherUser), Timestamp.now(), "");
                        FirebaseUtil.getChatRoomReference(chatroomID).set(chatRoomModel);
                    }
                }
            }
        });
    }

}