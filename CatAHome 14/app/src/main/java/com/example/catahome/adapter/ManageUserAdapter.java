package com.example.catahome.adapter;

import android.view.LayoutInflater;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.catahome.Model.User;
import com.example.catahome.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentReference;

import java.util.ArrayList;
import java.util.List;

public class ManageUserAdapter extends RecyclerView.Adapter<ManageUserAdapter.UserViewHolder> {

    private List<User> userList;
    private OnUserActionListener listener;

    public ManageUserAdapter(List<User> userList, OnUserActionListener listener) {
        this.userList = userList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);
        holder.bind(user);
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public void updateUserList(List<User> newUserList) {
        this.userList = newUserList;
        notifyDataSetChanged();
    }

    public void updateUserAtPosition(int position, User updatedUser) {
        // Update the user in the list
        userList.set(position, updatedUser);
        // Notify the adapter that the specific item has changed
        notifyItemChanged(position);
    }


    class UserViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, emailTextView, roleTextView;
        ImageView editButton, deleteButton;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.nameTextView);
            emailTextView = itemView.findViewById(R.id.emailTextView);
            roleTextView = itemView.findViewById(R.id.roleTextView);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }

        public void bind(User user) {
            nameTextView.setText(user.getUsername());
            emailTextView.setText(user.getEmail());

            // Set the role and update the background and text color
            String role = user.getRole();

            // Update the UI with the correct role background and color
            updateRoleUI(role);

            // Set the role text after updating the UI (to avoid overwrite)
            roleTextView.setText(role);

            editButton.setOnClickListener(v -> listener.onEditUser(user));
            deleteButton.setOnClickListener(v -> listener.onDeleteUser(user));
        }

        private void updateRoleUI(String role) {
            if (role == null) {
                role = "user"; // Set a default role, which is user
            }

            switch (role) {
                case "admin":
                    roleTextView.setBackgroundResource(R.drawable.rounded_admin);
                    roleTextView.setText("Admin");
                    roleTextView.setTextColor(Color.WHITE);
                    break;
                case "user":
                    roleTextView.setBackgroundResource(R.drawable.rounded_user);
                    roleTextView.setText("User");
                    roleTextView.setTextColor(Color.WHITE);
                    break;
                case "badge":
                    roleTextView.setBackgroundResource(R.drawable.rounded_badge);
                    roleTextView.setText("Badge");
                    roleTextView.setTextColor(Color.WHITE);
                    break;
            }
        }
    }
}

