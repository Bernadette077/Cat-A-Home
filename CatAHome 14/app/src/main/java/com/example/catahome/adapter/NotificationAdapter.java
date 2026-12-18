package com.example.catahome.adapter;

import android.content.Context;
import android.content.Intent;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.catahome.ChatLog;
import com.example.catahome.CommentForum;
import com.example.catahome.Model.NotificationModel;
import com.example.catahome.R;
import com.example.catahome.Utils.FirebaseUtil;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {
    private final List<NotificationModel> notificationList;

    public NotificationAdapter(List<NotificationModel> notificationList) {
        this.notificationList = notificationList;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recycler_view_notification, parent, false); // Assume you have a layout for an individual notification item
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        NotificationModel notification = notificationList.get(position);

        holder.titleTextView.setText(notification.getTitle());
        holder.bodyTextView.setText(notification.getBody());
        if (notification.getTimestamp() != null) {
            Calendar calendar = Calendar.getInstance(Locale.getDefault());
            calendar.setTimeInMillis(notification.getTimestamp().toDate().getTime());
            String time = DateFormat.format("dd/MM/yyyy hh:mm aa", calendar).toString();
            holder.timeTextView.setText(time);
        }
        // Set the profile image using Glide
        Glide.with(holder.profileImageView.getContext())
                .load(notification.getProfileImage())
                .placeholder(R.drawable.profile_icon) // Optional placeholder
                .into(holder.profileImageView);

        if (notification.isBadged()) {
            holder.badgeImageView.setVisibility(View.VISIBLE);
        } else {
            holder.badgeImageView.setVisibility(View.GONE);
        }

        holder.relativeLayout.setOnClickListener(v -> {
            // Start CommentForum activity and pass the postId
            String postId = notification.getPostId();
            Log.d("Notification", "Post ID passed: " + postId);

            Intent intent = new Intent(v.getContext(), CommentForum.class);
            intent.putExtra("POST_ID", postId); // Pass the postId
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    static class NotificationViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView, bodyTextView, timeTextView;
        CircleImageView profileImageView;
        ImageView badgeImageView;
        RelativeLayout relativeLayout;

        public NotificationViewHolder(View itemView) {
            super(itemView);
            relativeLayout = itemView.findViewById(R.id.notification_container);
            titleTextView = itemView.findViewById(R.id.notification_title);
            bodyTextView = itemView.findViewById(R.id.notification_body);
            timeTextView = itemView.findViewById(R.id.notification_time);
            profileImageView = itemView.findViewById(R.id.profile_notification);
            badgeImageView = itemView.findViewById(R.id.badged_user);
        }
    }
}
