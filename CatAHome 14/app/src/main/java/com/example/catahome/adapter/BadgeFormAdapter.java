package com.example.catahome.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.widget.Toast;
import android.widget.TextView;
import android.widget.Button;

import java.util.List;

import com.example.catahome.Model.BadgeModel;
import com.example.catahome.R;
import com.google.firebase.firestore.FirebaseFirestore;

public class BadgeFormAdapter extends RecyclerView.Adapter<BadgeFormAdapter.ViewHolder> {

    private List<BadgeModel> badgeFormList;
    private Context context;

    public BadgeFormAdapter(List<BadgeModel> badgeFormList, Context context) {
        this.badgeFormList = badgeFormList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_badge_form, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BadgeModel badgeForm = badgeFormList.get(position);

        // Set the fields in the view
        holder.textViewPICName.setText(badgeForm.getPicName());
        holder.textViewShelterName.setText(badgeForm.getShelterName());
        holder.textViewContactNo.setText(badgeForm.getContactNo());
        holder.textViewEmail.setText(badgeForm.getEmail());
        holder.textViewLocation.setText(badgeForm.getLocation());
        holder.textViewWebsiteUrl.setText(badgeForm.getWebsiteUrl());

        // Approve button action
        holder.btnApprove.setOnClickListener(v -> showConfirmationDialog(badgeForm, "approved"));

        // Reject button action
        holder.btnReject.setOnClickListener(v -> showConfirmationDialog(badgeForm, "rejected"));
    }

    @Override
    public int getItemCount() {
        return badgeFormList.size();
    }

    //Shows the confirmation dialog before proceeding with approve/reject action.
    private void showConfirmationDialog(BadgeModel badgeForm, String status) {
        // Inflate dialog layout
        LayoutInflater inflater = LayoutInflater.from(context);
        View dialogView = inflater.inflate(R.layout.dialog_confirmation, null);

        // Create dialog
        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(context)
                .setView(dialogView)
                .setCancelable(false) // Prevent dismissal by tapping outside
                .create();

        // Get buttons and set click listeners
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnConfirm = dialogView.findViewById(R.id.btnConfirm);

        // Cancel button action
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        // Confirm button action
        btnConfirm.setOnClickListener(v -> {
            // Proceed with updating the badge status (approve/reject)
            updateBadgeStatus(badgeForm, status);
            dialog.dismiss(); // Dismiss dialog after action
        });

        // Show the dialog
        dialog.show();
    }

    // Updates the badge status in Firestore and updates the role in the user collection if approved
    private void updateBadgeStatus(BadgeModel badgeForm, String status) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Update the badge status in the "badge" collection
        db.collection("badge").document(badgeForm.getUid())
                .update("status", status)
                .addOnSuccessListener(aVoid -> {
                    // Handle the success based on approval/rejection
                    if ("approved".equals(status)) {
                        // If approved, update the role in the "user" collection
                        updateUserRole(badgeForm.getUid());
                    } else {
                        Toast.makeText(context, "Badge " + status, Toast.LENGTH_SHORT).show();
                    }

                    // Remove the approved/rejected badge application from the list
                    int position = badgeFormList.indexOf(badgeForm);
                    if (position >= 0) {
                        badgeFormList.remove(position);
                        notifyItemRemoved(position);  // Notify that the item was removed
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Error updating badge status: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // Updates the user role in the "user" collection to "badge".
    private void updateUserRole(String userId) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("user").document(userId)
                .update("role", "badge")
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "User role updated to badge.", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Error updating user role: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewPICName, textViewShelterName, textViewContactNo, textViewEmail, textViewLocation, textViewWebsiteUrl;
        Button btnApprove, btnReject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            textViewPICName = itemView.findViewById(R.id.textViewPICName);
            textViewShelterName = itemView.findViewById(R.id.textViewShelterName);
            textViewContactNo = itemView.findViewById(R.id.textViewContactNo);
            textViewEmail = itemView.findViewById(R.id.textViewEmail);
            textViewLocation = itemView.findViewById(R.id.textViewLocation);
            textViewWebsiteUrl = itemView.findViewById(R.id.textViewWebsiteUrl);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}

