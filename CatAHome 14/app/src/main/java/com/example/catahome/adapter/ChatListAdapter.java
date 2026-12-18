package com.example.catahome.adapter;

import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.drawable.Drawable;
import android.graphics.PorterDuff;
import androidx.core.content.ContextCompat;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.catahome.ChatLog;
import com.example.catahome.Model.ChatRoom;
import com.example.catahome.R;
import com.example.catahome.Utils.FirebaseUtil;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.ChatViewHolder> {

    private List<ChatRoom> chatRooms;
    private OnChatClickListener listener;

    public ChatListAdapter(List<ChatRoom> chatRooms, OnChatClickListener listener) {
        this.chatRooms = chatRooms;
        this.listener = listener;

        // Set OnChatClickListener when chat item is clicked
        for (ChatRoom chatRoom : chatRooms) {
            if (listener != null) {
                listener.onChatClick(chatRoom);
            }
        }
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recent_chat_view, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatRoom chatRoom = chatRooms.get(position);

        // Set the username
        holder.usernameTextView.setText(chatRoom.getOtherUserName());

        // Set the profile image using Glide
        Drawable placeholderDrawable = ContextCompat.getDrawable(holder.profileImageView.getContext(), R.drawable.person_icon);

        // Apply the coffee color tint to the drawable
        int coffeeColor = ContextCompat.getColor(holder.profileImageView.getContext(), R.color.coffee);
        if (placeholderDrawable != null) {
            placeholderDrawable.setColorFilter(coffeeColor, PorterDuff.Mode.SRC_IN);
        }

        // Use the tinted drawable as the placeholder in Glide
        Glide.with(holder.profileImageView.getContext())
                .load(chatRoom.getOtherUserProfileImage())
                .placeholder(placeholderDrawable) // Use the dynamically tinted drawable
                .into(holder.profileImageView);
        // Set the last message
        holder.lastMessageTextView.setText(chatRoom.getLastMessage());

        if (chatRoom.isBadged()) {
            holder.badgeImageView.setVisibility(View.VISIBLE);
        } else {
            holder.badgeImageView.setVisibility(View.GONE);
        }

        // Set the last message time, formatting it to a readable format
        if (chatRoom.getLastMessageTime() != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            String formattedTime = dateFormat.format(chatRoom.getLastMessageTime().toDate());
            holder.lastMessageTimeTextView.setText(formattedTime);
        } else {
            holder.lastMessageTimeTextView.setText(""); // Default text for no message time
        }

        // Set click listener on whole chat item
        holder.linearLayout.setOnClickListener(v -> {
            // Start ChatLog activity and pass necessary data
            Intent intent = new Intent(v.getContext(), ChatLog.class);
            intent.putExtra("uid", chatRoom.getUserIDs().get(0).equals(FirebaseUtil.currentUserId()) ?
                    chatRoom.getUserIDs().get(1) : chatRoom.getUserIDs().get(0)); // Pass other user ID
            intent.putExtra("userName", chatRoom.getOtherUserName());
            intent.putExtra("profileImageURL", chatRoom.getOtherUserProfileImage());
            v.getContext().startActivity(intent);
        });
    }

    public interface OnChatClickListener {
        void onChatClick(ChatRoom chatRoom);
    }


    // Helper method to shorten the last message
    private String shortenMessage(String message) {
        int maxLength = 30; // Maximum characters before shortening
        if (message.length() > maxLength) {
            return message.substring(0, maxLength) + "...";  // Truncate and add "..."
        }
        return message;
    }



    @Override
    public int getItemCount() {
        return chatRooms.size();
    }

    public static class ChatViewHolder extends RecyclerView.ViewHolder {
        public TextView usernameTextView, lastMessageTextView, lastMessageTimeTextView;
        public ImageView profileImageView, badgeImageView;
        LinearLayout linearLayout;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            linearLayout = itemView.findViewById(R.id.recentchat_container);
            usernameTextView = itemView.findViewById(R.id.username_chatfrag);
            lastMessageTextView = itemView.findViewById(R.id.lastmessage_chatfrag);
            lastMessageTimeTextView = itemView.findViewById(R.id.time_chatfrag);
            profileImageView = itemView.findViewById(R.id.profile_chatfrag);
            badgeImageView = itemView.findViewById(R.id.badged_user);
        }
    }
}



