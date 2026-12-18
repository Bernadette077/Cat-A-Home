package com.example.catahome.adapter;

import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.catahome.Model.User;
import com.example.catahome.R;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private List<User> userList;

    public UserAdapter(List<User> userList) {
        this.userList = userList;
    }

    public UserAdapter(List<User> userList, OnUserActionListener onUserActionListener) {
        this.userList = userList;
    }

    private OnUserClickListener onUserClickListener;

    public UserAdapter(List<User> userList, OnUserClickListener onUserClickListener) {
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
        Drawable placeholderDrawable = ContextCompat.getDrawable(holder.profilePic.getContext(), R.drawable.person_icon);

        // Apply the coffee color tint to the drawable
        int coffeeColor = ContextCompat.getColor(holder.profilePic.getContext(), R.color.coffee);
        if (placeholderDrawable != null) {
            placeholderDrawable.setColorFilter(coffeeColor, PorterDuff.Mode.SRC_IN);
        }

        // Use the tinted drawable as the placeholder in Glide
        Glide.with(holder.profilePic.getContext())
                .load(user.getProfileImageURL())
                .placeholder(placeholderDrawable) // Use the dynamically tinted drawable
                .into(holder.profilePic);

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
