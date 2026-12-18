package com.example.catahome.adapter;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.catahome.Model.User;
import com.example.catahome.R;

import java.util.List;

public class AdoptNGOChatAdapter extends RecyclerView.Adapter<AdoptNGOChatAdapter.UserViewHolder> {

    private List<User> userList;

    public AdoptNGOChatAdapter(List<User> userList) {
        this.userList = userList;
    }

    private OnUserClickListener onUserClickListener;

    public AdoptNGOChatAdapter(List<User> userList, OnUserClickListener onUserClickListener) {
        this.userList = userList;
        this.onUserClickListener = onUserClickListener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.search_user_recycle_row, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);
        holder.emailTextView.setText(user.getEmail());
        holder.usernameTextView.setText(user.getUsername());

        // Load the profile picture from the URL using Glide
        String profileImage = user.getProfileImageURL();
        if (profileImage != null && !profileImage.isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(profileImage)
                    .into(holder.profilePic);
        } else {
            // Optionally set a default profile picture if the URL is empty
            Glide.with(holder.itemView.getContext())
                    .load(R.drawable.profile_icon) // Use a default image
                    .into(holder.profilePic);
        }

        // Display the badge only if the user is badged
        if (user.isBadged()) {
            holder.badgeImageView.setVisibility(View.VISIBLE);
        } else {
            holder.badgeImageView.setVisibility(View.GONE);
        }

        Log.d("UserAdapter", "Binding user: " + user.getUsername());
        holder.itemView.setOnClickListener(v -> onUserClickListener.onUserClick(user));

    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {

        public TextView emailTextView, usernameTextView;
        public ImageView profilePic, badgeImageView;

        public UserViewHolder(View itemView) {
            super(itemView);
            emailTextView = itemView.findViewById(R.id.email_text);
            usernameTextView = itemView.findViewById(R.id.username_text);
            profilePic = itemView.findViewById(R.id.profile_pic_view);
            badgeImageView = itemView.findViewById(R.id.badged_user); // Reference to badge
        }

    }

    // Interface for click listener
    public interface OnUserClickListener {
        void onUserClick(User user);
    }
}
