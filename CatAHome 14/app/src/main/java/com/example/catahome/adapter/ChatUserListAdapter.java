package com.example.catahome.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catahome.Model.UserListChat;
import com.example.catahome.R;

import java.util.List;

public class ChatUserListAdapter extends RecyclerView.Adapter<ChatUserListAdapter.ChatUserViewHolder> {

    private List<UserListChat> chatUsers;
    private OnChatClickListener listener;

    // Constructor with Click Listener
    public ChatUserListAdapter(List<UserListChat> chatUsers, OnChatClickListener listener) {
        this.chatUsers = chatUsers;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ChatUserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.chat_user_item, parent, false);
        return new ChatUserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatUserViewHolder holder, int position) {
        UserListChat chatUser = chatUsers.get(position);

        // Set data to the ViewHolder
        holder.usernameTextView.setText(chatUser.getUsername());
        holder.emailTextView.setText(chatUser.getEmail());
        holder.lastMessageTextView.setText(chatUser.getLastMessage());

        // Add click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onChatClick(chatUser);
            }
        });
    }

    @Override
    public int getItemCount() {
        return chatUsers.size();
    }

    public static class ChatUserViewHolder extends RecyclerView.ViewHolder {
        public TextView usernameTextView;
        public TextView emailTextView;
        public TextView lastMessageTextView;

        public ChatUserViewHolder(View itemView) {
            super(itemView);

            // Initialize views
            usernameTextView = itemView.findViewById(R.id.username_text);
            emailTextView = itemView.findViewById(R.id.email_text);
            lastMessageTextView = itemView.findViewById(R.id.last_message);
        }
    }

    // Interface for handling item clicks
    public interface OnChatClickListener {
        void onChatClick(UserListChat chatUser);
    }
}


