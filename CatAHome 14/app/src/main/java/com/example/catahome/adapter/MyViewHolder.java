package com.example.catahome.adapter;

import android.annotation.SuppressLint;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catahome.R;

import java.util.Date;

public class MyViewHolder extends RecyclerView.ViewHolder {

    TextView username, titlePost, captionPost, datePosted;
    ImageView profileImage, postImage;

    public MyViewHolder(@NonNull View itemView) {
        super(itemView);
        profileImage = itemView.findViewById(R.id.user_icon_forum);
        username = itemView.findViewById(R.id.username_forum);
        titlePost = itemView.findViewById(R.id.post_title);
        captionPost = itemView.findViewById(R.id.caption_post);
        postImage = itemView.findViewById(R.id.post_image);
        datePosted = itemView.findViewById(R.id.date_posted);
    }
}
