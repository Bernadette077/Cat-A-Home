package com.example.catahome.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.catahome.Model.AdoptCat;
import com.example.catahome.Model.AdoptPost;
import com.example.catahome.R;

import java.util.ArrayList;
import java.util.List;

public class ManageCatAdapter extends RecyclerView.Adapter<ManageCatAdapter.CatViewHolder> {

    private List<AdoptPost> catList;
    private List<AdoptPost> originalList; // Store original list for resetting
    private OnCatActionListener listener;

    public ManageCatAdapter(List<AdoptPost> catList, OnCatActionListener listener) {
        this.catList = catList;
        this.originalList = new ArrayList<>(catList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public CatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cat_post, parent, false);
        return new CatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CatViewHolder holder, int position) {
        AdoptPost cat = catList.get(position);
        holder.catName.setText(cat.getCatName());
        holder.catDescription.setText(cat.getCatDescription());
        Glide.with(holder.catImage.getContext()).load(cat.getImageUrl()).into(holder.catImage); // Load image using Glide
        holder.editButton.setOnClickListener(v -> listener.onEdit(cat));
        holder.deleteButton.setOnClickListener(v -> listener.onDelete(cat));
    }

    @Override
    public int getItemCount() {

        return catList.size();
    }

    public void updateCatList(List<AdoptPost> newList) {
        catList = newList;
        notifyDataSetChanged();
    }

    class CatViewHolder extends RecyclerView.ViewHolder {
        TextView catName, catDescription;
        ImageView catImage, editButton, deleteButton;

        public CatViewHolder(@NonNull View itemView) {
            super(itemView);
            catName = itemView.findViewById(R.id.catName);
            catDescription = itemView.findViewById(R.id.catDescription);
            catImage = itemView.findViewById(R.id.catImage);
            editButton = itemView.findViewById(R.id.editCatButton);
            deleteButton = itemView.findViewById(R.id.deleteCatButton);
        }
    }

    public interface OnCatActionListener {
        void onEdit(AdoptPost cat);
        void onDelete(AdoptPost cat);
    }
}

