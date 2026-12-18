package com.example.catahome.adapter;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.view.LayoutInflater;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catahome.Model.TitleCategory;
import com.example.catahome.R;

import java.util.List;

public class ForumAdapter extends RecyclerView.Adapter<ForumAdapter.ForumViewHolder> {
        private List<TitleCategory> categoryList;
        private OnCategoryClickListener listener;

        public interface OnCategoryClickListener {
            void onCategoryClick(TitleCategory category);
        }

        public ForumAdapter(List<TitleCategory> categoryList, OnCategoryClickListener listener) {
            this.categoryList = categoryList;
            this.listener = listener;
        }

        @Override
        public ForumViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.forum_main_recycler_view, parent, false);
            return new ForumViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ForumViewHolder holder, int position) {
            TitleCategory category = categoryList.get(position);
            holder.categoryTitle.setText(category.getTitle());
            holder.itemView.setOnClickListener(v -> listener.onCategoryClick(category));
        }

        @Override
        public int getItemCount() {
            return categoryList.size();
        }

        public class ForumViewHolder extends RecyclerView.ViewHolder {
            TextView categoryTitle;

            public ForumViewHolder(View itemView) {
                super(itemView);
                categoryTitle = itemView.findViewById(R.id.forum_title);
            }
        }

}
