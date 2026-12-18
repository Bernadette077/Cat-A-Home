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
import com.bumptech.glide.request.RequestOptions;
import com.example.catahome.Model.AdoptModel;
import com.example.catahome.R;


import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class AdoptAdapter extends RecyclerView.Adapter<AdoptAdapter.AdoptPostViewHolder> {


    private List<AdoptModel> catList;
    private List<AdoptModel> originalList;
    private OnCatActionListener listener;


    public AdoptAdapter(List<AdoptModel> catList, OnCatActionListener listener){
        this.catList = catList;
        this.originalList = new ArrayList<>(catList);
        this.listener = listener;
    }


    @NonNull
    @Override
    public AdoptAdapter.AdoptPostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_adoptcat_post, parent, false);
        return new AdoptPostViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull AdoptAdapter.AdoptPostViewHolder holder, int position) {
        AdoptModel cat = catList.get(position);
        holder.catName.setText(cat.getCatName());
        holder.catDescription.setText(cat.getCatDescription());
        Glide.with(holder.catImage.getContext()).load(cat.getImageUrl()).into(holder.catImage);
        holder.editButton.setOnClickListener(v -> listener.onEdit(cat));
        holder.deleteButton.setOnClickListener(v -> listener.onDelete(cat));


        holder.postUsername.setText(cat.getUsername());
        Glide.with(holder.profileImage.getContext()).load(cat.getProfileImageURL()).into(holder.profileImage);


        // Set the profile image, use pre-fetched URL from the model
        String profileImageURL = cat.getProfileImageURL();
        if (profileImageURL != null && !profileImageURL.isEmpty()) {
            Glide.with(holder.profileImage.getContext())
                    .load(profileImageURL)
                    .apply(RequestOptions.circleCropTransform())  // Apply circular crop for profile picture
                    .placeholder(R.drawable.profile_icon)  // Add placeholder if image is not available
                    .into(holder.profileImage);
        } else {
            holder.profileImage.setImageResource(R.drawable.profile_icon); // Default image if no profile image URL
        }


        // Format the date for display but keep it as a Date object internally
        if (cat.getTimestamp() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
            String formattedDate = sdf.format(cat.getTimestamp());
            holder.postTimestamp.setText(formattedDate);  // Set the formatted string to the TextView
        } else {
            holder.postTimestamp.setText("Unknown Date");
        }
    }


    @Override
    public int getItemCount() {
        return catList.size();
    }


    public void updateCatList(List<AdoptModel> newList){
        catList = newList;
        notifyDataSetChanged();
    }


    class AdoptPostViewHolder extends RecyclerView.ViewHolder{
        TextView postUsername, postTimestamp, catName, catDescription;
        ImageView profileImage, catImage, editButton, deleteButton;


        public AdoptPostViewHolder(@NonNull View itemView){
            super(itemView);
            postUsername = itemView.findViewById(R.id.post_username);
            profileImage = itemView.findViewById(R.id.post_user_profile);
            postTimestamp = itemView.findViewById(R.id.post_time_date);


            catName = itemView.findViewById(R.id.catName);
            catDescription = itemView.findViewById(R.id.catDescription);
            catImage = itemView.findViewById(R.id.catImage);
            editButton = itemView.findViewById(R.id.editCatButton);
            deleteButton = itemView.findViewById(R.id.deleteCatButton);
        }
    }


    public interface OnCatActionListener{
        void onEdit(AdoptModel cat);
        void onDelete(AdoptModel cat);
    }
}

//package com.example.catahome.adapter;
//
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.ImageView;
//import android.widget.TextView;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.bumptech.glide.Glide;
//import com.example.catahome.Model.AdoptModel;
//import com.example.catahome.R;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class AdoptAdapter extends RecyclerView.Adapter<AdoptAdapter.AdoptPostViewHolder> {
//
//    private List<AdoptModel> catList;
//    private List<AdoptModel> originalList;
//    private OnCatActionListener listener;
//
//    public AdoptAdapter(List<AdoptModel> catList, OnCatActionListener listener){
//        this.catList = catList;
//        this.originalList = new ArrayList<>(catList);
//        this.listener = listener;
//    }
//
//    @NonNull
//    @Override
//    public AdoptAdapter.AdoptPostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View view = LayoutInflater.from(parent.getContext())
//                .inflate(R.layout.item_adoptcat_post, parent, false);
//        return new AdoptPostViewHolder(view);
//    }
//
//    @Override
//    public void onBindViewHolder(@NonNull AdoptAdapter.AdoptPostViewHolder holder, int position) {
//        AdoptModel cat = catList.get(position);
//        holder.catName.setText(cat.getCatName());
//        holder.catDescription.setText(cat.getCatDescription());
//        Glide.with(holder.catImage.getContext()).load(cat.getImageUrl()).into(holder.catImage);
//        holder.editButton.setOnClickListener(v -> listener.onEdit(cat));
//        holder.deleteButton.setOnClickListener(v -> listener.onDelete(cat));
//    }
//
//    @Override
//    public int getItemCount() {
//        return catList.size();
//    }
//
//    public void updateCatList(List<AdoptModel> newList){
//        catList = newList;
//        notifyDataSetChanged();
//    }
//
//    class AdoptPostViewHolder extends RecyclerView.ViewHolder{
//        TextView catName, catDescription;
//        ImageView catImage, editButton, deleteButton;
//
//        public AdoptPostViewHolder(@NonNull View itemView){
//            super(itemView);
//            catName = itemView.findViewById(R.id.catName);
//            catDescription = itemView.findViewById(R.id.catDescription);
//            catImage = itemView.findViewById(R.id.catImage);
//            editButton = itemView.findViewById(R.id.editCatButton);
//            deleteButton = itemView.findViewById(R.id.deleteCatButton);
//        }
//    }
//
//    public interface OnCatActionListener{
//        void onEdit(AdoptModel cat);
//        void onDelete(AdoptModel cat);
//    }
//}

