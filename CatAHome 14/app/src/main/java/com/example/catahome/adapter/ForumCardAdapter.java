package com.example.catahome.adapter;

import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.catahome.Model.ForumModel;
import com.example.catahome.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ForumCardAdapter extends RecyclerView.Adapter<ForumCardAdapter.ForumViewPostHolder> {

    private List<ForumModel> forumList;
    private List<ForumModel> originalList;


    public ForumCardAdapter(List<ForumModel> forumList ) {
        this.forumList = forumList;
        this.originalList = new ArrayList<>(forumList);
    }

    @NonNull
    @Override
    public ForumViewPostHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_profile_forum_post,parent,false);
        return new ForumViewPostHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ForumViewPostHolder holder, int position) {
        ForumModel list = forumList.get(position);
        holder.userName.setText(list.getUsername());
        holder.postTitle.setText(list.getPostTitle());
        holder.postCaption.setText(list.getPostCaption());

        // Format the date for display but keep it as a Date object internally
        if (list.getTimestamp() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
            String formattedDate = sdf.format(list.getTimestamp());
            holder.postDate.setText(formattedDate);  // Set the formatted string to the TextView
        } else {
            holder.postDate.setText("Unknown Date");
        }

        try {
            Drawable placeholderDrawable = ContextCompat.getDrawable(holder.userImage.getContext(), R.drawable.person_icon);

            // Apply the coffee color tint to the drawable
            int coffeeColor = ContextCompat.getColor(holder.userImage.getContext(), R.color.coffee);
            if (placeholderDrawable != null) {
                placeholderDrawable.setColorFilter(coffeeColor, PorterDuff.Mode.SRC_IN);
            }

            // Use the tinted drawable as the placeholder in Glide
            Glide.with(holder.userImage.getContext())
                    .load(list.getProfileImageURL())
                    .placeholder(placeholderDrawable) // Use the dynamically tinted drawable
                    .into(holder.userImage);

            if (list.getPostImage() == null || list.getPostImage().equals("noImage")) {
                holder.postImage.setVisibility(View.GONE);
            } else {
                holder.postImage.setVisibility(View.VISIBLE);
                Glide.with(holder.itemView.getContext())
                        .load(list.getPostImage())
                        .into(holder.postImage);
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Optionally show a fallback image or handle the error in the UI
        }
    }

    @Override
    public int getItemCount() {
        return forumList.size();
    }

    public class ForumViewPostHolder extends RecyclerView.ViewHolder {

        TextView userName, postTitle, postCaption, postDate;
        ImageView userImage, postImage;

        public ForumViewPostHolder(@NonNull View itemView) {
            super(itemView);
            userName = itemView.findViewById(R.id.username_forum);
            postTitle = itemView.findViewById(R.id.post_title);
            postCaption = itemView.findViewById(R.id.caption_post);
            postDate = itemView.findViewById(R.id.date_posted);
            postImage = itemView.findViewById(R.id.post_image);
            userImage = itemView.findViewById(R.id.user_icon_forum);
        }
    }
}

