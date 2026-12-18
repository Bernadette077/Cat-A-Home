package com.example.catahome.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catahome.Model.Report;
import com.example.catahome.R;

import java.util.ArrayList;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ReportViewHolder> {

    private ArrayList<Report> reportList;

    private OnEditClickListener onEditClickListener;

    public ReportAdapter(ArrayList<Report> reportList, OnEditClickListener onEditClickListener) {
        this.reportList = reportList;
        this.onEditClickListener = onEditClickListener;
    }

//    public ReportAdapter(ArrayList<Report> reportList) {
//        this.reportList = reportList;
//    }

    @Override
    public ReportViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_report, parent, false);
        return new ReportViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(ReportViewHolder holder, int position) {
        Report report = reportList.get(position);
        holder.reasonTextView.setText(report.getReason());
        holder.statusTextView.setText(report.getStatus());

        // Handle status color
        if ("Resolved".equalsIgnoreCase(report.getStatus())) {
            holder.statusTextView.setBackgroundResource(R.drawable.rounded_resolved);
        } else {
            holder.statusTextView.setBackgroundResource(R.drawable.rounded_pending);
        }

        // Handle edit button click
        holder.editButton.setOnClickListener(v -> {
            if (onEditClickListener != null) {
                onEditClickListener.onEditClicked(report);
            }
        });
    }

    @Override
    public int getItemCount() {
        return reportList.size();
    }

    public class ReportViewHolder extends RecyclerView.ViewHolder {

        public TextView reasonTextView, statusTextView;
        public ImageView editButton;

        public ReportViewHolder(View view) {
            super(view);
            reasonTextView = view.findViewById(R.id.reasonTextView);
            statusTextView = view.findViewById(R.id.statusTextView);
            editButton = view.findViewById(R.id.editButton);
        }
    }
    public interface OnEditClickListener {
        void onEditClicked(Report report);
    }

}