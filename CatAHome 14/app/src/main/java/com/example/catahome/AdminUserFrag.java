package com.example.catahome;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.core.content.ContextCompat;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import androidx.appcompat.widget.SearchView;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.ArrayAdapter;
import android.widget.Button;

import com.bumptech.glide.Glide;
import com.example.catahome.Model.User;
import com.example.catahome.adapter.ManageUserAdapter;
import com.example.catahome.adapter.OnUserActionListener;
import com.example.catahome.adapter.UserAdapter;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AdminUserFrag extends Fragment {

    private RecyclerView recyclerView;
    private ManageUserAdapter userAdapter;
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private StorageReference storageReference;
    private List<User> userList = new ArrayList<>();
    private SearchView searchBar;
    private Spinner sortSpinner;
    private ImageButton reviewBadgeButton;
    private Uri imageUri;
    private ImageView profileImageView;
    private static final int PICK_IMAGE_REQUEST = 1;

    public AdminUserFrag() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_user, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewUsers);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Initialize the search bar and sort spinner
        searchBar = view.findViewById(R.id.searchBar);
        sortSpinner = view.findViewById(R.id.sortSpinner);
        reviewBadgeButton = view.findViewById(R.id.reviewBadgeButton);

        // Display "Search..." text and set the query hint text color
        EditText searchEditText = searchBar.findViewById(androidx.appcompat.R.id.search_src_text);
        searchEditText.setHint("Search...");
        searchEditText.setHintTextColor(ContextCompat.getColor(requireContext(), R.color.coffee));

        // Initialize Firebase instances
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        storageReference = storage.getReference();

        // Fetch users immediately when the fragment is created
        fetchUsers();

        userAdapter = new ManageUserAdapter(userList, new OnUserActionListener() {
            @Override
            public void onEditUser(User user) {
                editUser(user);
            }

            @Override
            public void onDeleteUser(User user) {
                deleteUser(user);
            }
        });

        recyclerView.setAdapter(userAdapter);

        // Set up the SearchView to filter users
        searchBar.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                String selectedFilter = sortSpinner.getSelectedItem().toString(); // Get selected filter option (name, email, or role)
                filterUsers(newText, selectedFilter);
                return true;
            }
        });

        reviewBadgeButton.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), BadgeReviewActivity.class);
            startActivity(intent);
        });

        return view;
    }

    private void fetchUsers() {
        db.collection("user")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    userList.clear();
                    for (DocumentSnapshot document : queryDocumentSnapshots) {
                        User user = document.toObject(User.class);
                        if (user != null) {
                            user.setUid(document.getId());
                            userList.add(user);
                        }
                    }
                    userAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error fetching users: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void editUser(User user) {
        // Inflate the dialog layout
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.card_edit_user, null);

        // Create and show the dialog
        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();
        dialog.show();

        // Find dialog views
        EditText usernameEditText = dialogView.findViewById(R.id.editUsername);
        EditText emailEditText = dialogView.findViewById(R.id.editEmail);
        EditText bioEditText = dialogView.findViewById(R.id.editBio);
        EditText passwordEditText = dialogView.findViewById(R.id.editPassword);
        Spinner roleSpinner = dialogView.findViewById(R.id.editRole);
        TextView userDateCreated = dialogView.findViewById(R.id.dateCreated);
        profileImageView = dialogView.findViewById(R.id.editProfileImage);
        ImageView backArrow = dialogView.findViewById(R.id.arrow_icon);
        Button uploadImageButton = dialogView.findViewById(R.id.uploadImageButton);
        Button btnSave = dialogView.findViewById(R.id.saveButton);

        // Set up the upload image button
        uploadImageButton.setOnClickListener(v -> openFileChooser());

        // Populate fields with existing user data
        usernameEditText.setText(user.getUsername());
        emailEditText.setText(user.getEmail());
        bioEditText.setText(user.getBio());
        passwordEditText.setText(""); // Leave password blank for security

        // Format timestamp as a readable string
        if (user.getDateCreated() != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
            String formattedDate = dateFormat.format(user.getDateCreated());
            userDateCreated.setText(formattedDate);
        } else {
            userDateCreated.setText("No timestamp available");
        }

        // Set up the role spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                getContext(),
                R.array.roles_array, // Array of roles, e.g., "admin", "user"
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);

        // Set current role from the user data
        int rolePosition = adapter.getPosition(user.getRole());
        roleSpinner.setSelection(rolePosition);

        // Set the profile image if available (using Glide for image loading)
        if (user.getProfileImage() != null) {
            Glide.with(getContext())
                    .load(user.getProfileImage())
                    .into(profileImageView);
        }

        btnSave.setOnClickListener(v -> {
            // Update user data before closing dialog
            String updatedUsername = usernameEditText.getText().toString();
            String updatedEmail = emailEditText.getText().toString();
            String updatedBio = bioEditText.getText().toString();
            String updatedPassword = passwordEditText.getText().toString();
            String updatedRole = roleSpinner.getSelectedItem().toString();

            // Prepare user data for Firestore update
            Map<String, Object> updatedUser = new HashMap<>();
            updatedUser.put("username", updatedUsername);
            updatedUser.put("email", updatedEmail);
            updatedUser.put("bio", updatedBio);
            updatedUser.put("role", updatedRole);
            if (!updatedPassword.isEmpty()) {
                updatedUser.put("password", updatedPassword); // Only update if password is provided
            }

            if (imageUri != null) {
                uploadImageToFirebase(imageUri, user, updatedUser, dialog);
            } else {
                updateUserInFirestore(user, updatedUser, dialog);
            }
        });

        backArrow.setOnClickListener(v -> dialog.dismiss());
    }

    private void openFileChooser() {
        // Open file picker to select an image
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == getActivity().RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            // Display the selected image in ImageView
            profileImageView.setImageURI(imageUri);
        }
    }

//    @Override
//    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
//            imageUri = data.getData();
//
//            // Update the profileImageView to show the selected image
//            ImageView profileImageView = getView().findViewById(R.id.editProfileImage);
//            if (profileImageView != null) {
//                Glide.with(this)
//                        .load(imageUri)
//                        .into(profileImageView);
//            }
//        }
//    }

    private void uploadImageToFirebase(Uri imageUri, User user, Map<String, Object> updatedUser, androidx.appcompat.app.AlertDialog dialog) {
        StorageReference fileReference = storageReference.child("user_profiles/" + System.currentTimeMillis() + ".jpg");

        fileReference.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> fileReference.getDownloadUrl().addOnSuccessListener(uri -> {
                    updatedUser.put("profileImage", uri.toString());
                    updateUserInFirestore(user, updatedUser, dialog);
                }))
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to upload image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateUserInFirestore(User user, Map<String, Object> updatedUser, androidx.appcompat.app.AlertDialog dialog) {
        db.collection("user").document(user.getUid())
                .update(updatedUser)
                .addOnSuccessListener(aVoid -> {
                    user.setUsername((String) updatedUser.get("username"));
                    user.setEmail((String) updatedUser.get("email"));
                    user.setBio((String) updatedUser.get("bio"));
                    user.setRole((String) updatedUser.get("role"));
                    user.setProfileImage((String) updatedUser.get("profileImage"));

                    Toast.makeText(getContext(), "User updated successfully", Toast.LENGTH_SHORT).show();
                    fetchUsers();
                    dialog.dismiss();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error updating user: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }


//    private void editUser(User user) {
//        // Inflate the dialog layout
//        LayoutInflater inflater = getLayoutInflater();
//        View dialogView = inflater.inflate(R.layout.card_edit_user, null);
//
//        // Create and show the dialog
//        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(getContext())
//                .setView(dialogView)
//                .setCancelable(true)
//                .create();
//        dialog.show();
//
//        // Find dialog views
//        EditText usernameEditText = dialogView.findViewById(R.id.editUsername);
//        EditText emailEditText = dialogView.findViewById(R.id.editEmail);
//        EditText bioEditText = dialogView.findViewById(R.id.editBio);
//        EditText passwordEditText = dialogView.findViewById(R.id.editPassword);
//        Spinner roleSpinner = dialogView.findViewById(R.id.editRole);
//        TextView userDateCreated = dialogView.findViewById(R.id.dateCreated);
//        ImageView profileImageView = dialogView.findViewById(R.id.editProfileImage);
//        ImageView backArrow = dialogView.findViewById(R.id.arrow_icon);
//        Button btnSave = dialogView.findViewById(R.id.saveButton);
//
//        // Populate fields with existing user data
//        usernameEditText.setText(user.getUsername());
//        emailEditText.setText(user.getEmail());
//        bioEditText.setText(user.getBio());
//        passwordEditText.setText(""); // Leave password blank for security
//
//        // Format timestamp as a readable string
//        if (user.getDateCreated() != null) {
//            SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
//            String formattedDate = dateFormat.format(user.getDateCreated());
//            userDateCreated.setText(formattedDate);
//        } else {
//            userDateCreated.setText("No timestamp available");
//        }
//
//        // Set up the role spinner
//        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
//                getContext(),
//                R.array.roles_array, // Array of roles, e.g., "admin", "user"
//                android.R.layout.simple_spinner_item
//        );
//        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//        roleSpinner.setAdapter(adapter);
//
//        // Set current role from the user data
//        int rolePosition = adapter.getPosition(user.getRole());
//        roleSpinner.setSelection(rolePosition);
//
//        // Set the profile image if available (using Glide for image loading)
//        if (user.getProfileImage() != null) {
//            Glide.with(getContext())
//                    .load(user.getProfileImage())
//                    .into(profileImageView);
//        }
//
//        // Back arrow click handler (close dialog)
//        btnSave.setOnClickListener(v -> {
//            // Update user data before closing dialog
//            String updatedUsername = usernameEditText.getText().toString();
//            String updatedEmail = emailEditText.getText().toString();
//            String updatedBio = bioEditText.getText().toString();
//            String updatedPassword = passwordEditText.getText().toString();
//            String updatedRole = roleSpinner.getSelectedItem().toString();
//
//            // Prepare user data for Firestore update
//            Map<String, Object> updatedUser = new HashMap<>();
//            updatedUser.put("username", updatedUsername);
//            updatedUser.put("email", updatedEmail);
//            updatedUser.put("bio", updatedBio);
//            updatedUser.put("role", updatedRole);
//            if (!updatedPassword.isEmpty()) {
//                updatedUser.put("password", updatedPassword); // Only update if password is provided
//            }
//
//            // Update user details in Firestore
//            db.collection("user").document(user.getUid())
//                    .update(updatedUser)
//                    .addOnSuccessListener(aVoid -> {
//                        // Update the user in the list (assumes you have a reference to the user in the list)
//                        user.setUsername(updatedUsername);
//                        user.setEmail(updatedEmail);
//                        user.setBio(updatedBio);
//                        user.setRole(updatedRole);
//
//                        // You may also want to update the profile image if needed
//
//                        Toast.makeText(getContext(), "User updated successfully", Toast.LENGTH_SHORT).show();
//                        fetchUsers(); // Refresh user list
//                        dialog.dismiss(); // Close the dialog
//                    })
//                    .addOnFailureListener(e -> {
//                        Toast.makeText(getContext(), "Error updating user: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//                    });
//        });
//
//        // Back arrow click handler
//        backArrow.setOnClickListener(v -> dialog.dismiss());
//    }


    private void deleteUser(User user) {
        // Inflate dialog layout
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View dialogView = inflater.inflate(R.layout.dialog_confirmation, null);

        // Create dialog
        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setView(dialogView)
                .setCancelable(false) // Prevent dismissal by tapping outside
                .create();

        // Get buttons and set click listeners
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnDelete = dialogView.findViewById(R.id.btnConfirm);

        // Cancel button action
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        // Delete button action
        btnDelete.setOnClickListener(v -> {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("user").document(user.getUid())
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        // Remove the user from the list
                        int index = userList.indexOf(user);
                        if (index >= 0) {
                            userList.remove(index);
                            // Notify the adapter of the specific item removed
                            userAdapter.notifyItemRemoved(index);
                        }
                        Toast.makeText(getContext(), "User deleted successfully", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getContext(), "Error deleting user: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    });
        });

        // Show the dialog
        dialog.show();
    }


    private void filterUsers(String query, String selectedFilter) {
        List<User> filteredUsers = new ArrayList<>();
        String queryLowerCase = query.toLowerCase();

        for (User user : userList) {
            // Check if the user object is not null
            if (user != null) {
                boolean matches = false;
                // Check the filter option
                switch (selectedFilter) {
                    case "Sort by Name": // Filter by name
                        if (user.getUsername() != null && user.getUsername().toLowerCase().contains(queryLowerCase)) {
                            matches = true;
                        }
                        break;

                    case "Sort by Email": // Filter by email
                        if (user.getEmail() != null && user.getEmail().toLowerCase().contains(queryLowerCase)) {
                            matches = true;
                        }
                        break;

                    case "Sort by Role": // Filter by role
                        if (user.getRole() != null && user.getRole().toLowerCase().contains(queryLowerCase)) {
                            matches = true;
                        }
                        break;

                    default:
                        // Default filter is by name
                        if (user.getUsername() != null && user.getUsername().toLowerCase().contains(queryLowerCase)) {
                            matches = true;
                        }
                        break;
                }

                // If it matches any of the criteria, add the user to the filtered list
                if (matches) {
                    filteredUsers.add(user);
                }
            }
        }

        // Update the adapter with the filtered list
        userAdapter.updateUserList(filteredUsers);
    }
}