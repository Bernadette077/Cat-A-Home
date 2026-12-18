package com.example.catahome.adapter;

import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.catahome.Model.CommentRoom;
import com.example.catahome.R;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ForumCommentAdapter extends RecyclerView.Adapter<ForumCommentAdapter.CommentViewHolder> {

    private List<CommentRoom> commentList;

    public ForumCommentAdapter(List<CommentRoom> commentList) {
        this.commentList = commentList;
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.recycler_view_comment, parent, false);
        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        CommentRoom comment = commentList.get(position);

        holder.username.setText(comment.getUsername());
        holder.commentText.setText(comment.getCommentText());

        if (comment.getTimestamp() != null) {
            Calendar calendar = Calendar.getInstance(Locale.getDefault());
            calendar.setTimeInMillis(comment.getTimestamp().toDate().getTime());
            String time = DateFormat.format("dd/MM/yyyy hh:mm aa", calendar).toString();
            holder.timestamp.setText(time);
        }

        if (comment.isBadged()) {
            holder.badgeImageView.setVisibility(View.VISIBLE);
        } else {
            holder.badgeImageView.setVisibility(View.GONE);
        }

        if (comment.getProfileImageURL() != null && !comment.getProfileImageURL().equals("no profile picture")) {
            Glide.with(holder.profileImage.getContext())
                    .load(comment.getProfileImageURL())
                    .into(holder.profileImage);
        } else {
            holder.profileImage.setImageResource(R.drawable.profile_icon);
        }
    }

    @Override
    public int getItemCount() {
        return commentList.size();
    }

    public static class CommentViewHolder extends RecyclerView.ViewHolder {
        TextView username, commentText, timestamp;
        ImageView profileImage, badgeImageView;

        public CommentViewHolder(@NonNull View itemView) {
            super(itemView);
            username = itemView.findViewById(R.id.commenter_username);
            commentText = itemView.findViewById(R.id.comment_caption);
            timestamp = itemView.findViewById(R.id.comment_time);
            profileImage = itemView.findViewById(R.id.commenter_profile);
            badgeImageView = itemView.findViewById(R.id.badged_user);
        }
    }
}

