package com.example.catahome;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.SearchView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.Button;

import com.example.catahome.Model.AdoptPost;
import com.example.catahome.adapter.ManageCatAdapter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AdminAdoptFrag extends Fragment {

    private RecyclerView catRecyclerView;
    private ManageCatAdapter adapter;
    private FirebaseFirestore db;
    private List<AdoptPost> catList = new ArrayList<>();
    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri imageUri;
    private ImageView profileImageView;
    private Button uploadImageButton;
    private FirebaseStorage storage;
    private StorageReference storageReference;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_adopt, container, false);

        // Initialize RecyclerView
        catRecyclerView = view.findViewById(R.id.catRecyclerView);
        GridLayoutManager gridLayoutManager = new GridLayoutManager(getContext(), 2);
        catRecyclerView.setLayoutManager(gridLayoutManager);

        // Get the SearchView by its ID
        SearchView searchView = view.findViewById(R.id.searchBar);

        // Display "Search..." text and set the query hint text color
        EditText searchEditText = searchView.findViewById(androidx.appcompat.R.id.search_src_text);
        searchEditText.setHint("Search...");
        searchEditText.setHintTextColor(ContextCompat.getColor(requireContext(), R.color.coffee));

        // Initialize Firebase instances
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        storageReference = storage.getReference();

        // Set up adapter for RecyclerView
        adapter = new ManageCatAdapter(catList, new ManageCatAdapter.OnCatActionListener() {

            @Override
            public void onEdit(AdoptPost cat) {
                // Inflate the dialog layout
                LayoutInflater inflater = getLayoutInflater();
                View dialogView = inflater.inflate(R.layout.card_edit_cat, null);

                // Create and show the dialog
                androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(getContext())
                        .setView(dialogView)
                        .setCancelable(true)
                        .create();
                dialog.show();

                // Find dialog views
                EditText catName = dialogView.findViewById(R.id.editCatName);
                EditText catAge = dialogView.findViewById(R.id.editCatAge);
                EditText catBreed = dialogView.findViewById(R.id.editCatBreed);
                EditText catDescription = dialogView.findViewById(R.id.editCatDescription);
                Spinner catGender = dialogView.findViewById(R.id.editCatGender);
                Spinner catFerocious = dialogView.findViewById(R.id.editCatFerocious);
                Spinner catIllness = dialogView.findViewById(R.id.editCatIllness);
                Spinner catInjuries = dialogView.findViewById(R.id.editCatInjuries);
                EditText catLocation = dialogView.findViewById(R.id.editCatLocation);
                profileImageView = dialogView.findViewById(R.id.editProfileImage);
                uploadImageButton = dialogView.findViewById(R.id.uploadImageButton);  // Button to trigger image upload
                TextView postedBy = dialogView.findViewById(R.id.postedBy);
                TextView timestampPosted = dialogView.findViewById(R.id.timestampPosted);
                ImageView backArrow = dialogView.findViewById(R.id.arrow_icon);
                Button btnSave = dialogView.findViewById(R.id.saveButton);

                // Set up the upload image button
                uploadImageButton.setOnClickListener(v -> openFileChooser());

                // Populate fields with existing data
                catName.setText(cat.getCatName());
                catAge.setText(cat.getCatAge());
                catBreed.setText(cat.getCatBreed());
                catDescription.setText(cat.getCatDescription());
                catLocation.setText(cat.getCatLocation());
                postedBy.setText(cat.getUsername());

                // Format timestamp as a readable string
                if (cat != null && cat.getTimestamp() != null) {
                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()); // Declare dateFormat here

                    com.google.firebase.Timestamp firebaseTimestamp = cat.getTimestamp();
                    String formattedDate = dateFormat.format(firebaseTimestamp.toDate());
                    timestampPosted.setText(formattedDate);
                } else {
                    timestampPosted.setText("No timestamp available");
                }

                // Set up gender dropdown
                ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(getContext(), R.array.gender_array, android.R.layout.simple_spinner_item);
                genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                catGender.setAdapter(genderAdapter);
                catGender.setSelection(genderAdapter.getPosition(cat.getCatGender()));

                // Set up yes/no dropdowns for ferocious, illness, and injuries
                ArrayAdapter<CharSequence> yesNoAdapter = ArrayAdapter.createFromResource(getContext(), R.array.yes_no_array, android.R.layout.simple_spinner_item);
                yesNoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

                catFerocious.setAdapter(yesNoAdapter);
                catFerocious.setSelection(yesNoAdapter.getPosition(cat.getCatFerocious()));

                catIllness.setAdapter(yesNoAdapter);
                catIllness.setSelection(yesNoAdapter.getPosition(cat.getCatIllness()));

                catInjuries.setAdapter(yesNoAdapter);
                catInjuries.setSelection(yesNoAdapter.getPosition(cat.getCatInjuries()));

                // Set the current image if available
                if (cat.getImageUrl() != null && !cat.getImageUrl().isEmpty()) {
                    Glide.with(getContext()).load(cat.getImageUrl()).into(profileImageView);
                }


                // Save button click handler
                btnSave.setOnClickListener(v -> {
                    cat.setCatName(catName.getText().toString());
                    cat.setCatAge(catAge.getText().toString());
                    cat.setCatBreed(catBreed.getText().toString());
                    cat.setCatDescription(catDescription.getText().toString());
                    cat.setCatGender(catGender.getSelectedItem().toString());
                    cat.setCatFerocious(catFerocious.getSelectedItem().toString());
                    cat.setCatIllness(catIllness.getSelectedItem().toString());
                    cat.setCatInjuries(catInjuries.getSelectedItem().toString());
                    cat.setCatLocation(catLocation.getText().toString());

                    // Upload image and update Firestore with URL
                    if (imageUri != null) {
                        //uploadImageToFirebase(imageUri, cat);
                        uploadImageToFirebase(imageUri, cat, dialog);
                    } else {
                        // No image selected, update other fields in Firestore
//                        updateCatDetailsInFirestore(cat);
//                        dialog.dismiss();
                        // No image selected, update Firestore with other fields
                        updateCatDetailsInFirestore(cat, dialog);
                    }
                });

                // Back arrow click handler
                backArrow.setOnClickListener(v -> dialog.dismiss());
            }

            @Override
            public void onDelete(AdoptPost cat) {
                // Handle delete action
                deleteCat(cat);
            }
        });

        catRecyclerView.setAdapter(adapter);

        // Fetch cat data
        fetchCatData();

        // Handle search functionality
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterAndSortList(newText);
                return true;
            }
        });

        return view;
    }

    private void filterAndSortList(String query) {
        List<AdoptPost> filteredList = new ArrayList<>();

        // Loop through the list of cats and add those whose name matches the query
        for (AdoptPost cat : catList) {
            if (cat.getCatName().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(cat);
            }
        }

        // Update the adapter with the filtered list
        adapter.updateCatList(filteredList);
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

    private void uploadImageToFirebase(Uri imageUri, final AdoptPost cat, androidx.appcompat.app.AlertDialog dialog) {
        if (imageUri != null) {
            StorageReference fileReference = storageReference.child("cat_images/" + System.currentTimeMillis() + ".jpg");

            fileReference.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot -> fileReference.getDownloadUrl().addOnSuccessListener(uri -> {
                        cat.setImageUrl(uri.toString());
                        updateCatDetailsInFirestore(cat, dialog);
                    }))
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to upload image: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }


//    private void uploadImageToFirebase(Uri imageUri, final AdoptPost cat) {
//        if (imageUri != null) {
//            // Create a reference to the image in Firebase Storage
//            StorageReference fileReference = storageReference.child("cat_images/" + System.currentTimeMillis() + ".jpg");
//
//            // Upload the image to Firebase Storage
//            fileReference.putFile(imageUri)
//                    .addOnSuccessListener(taskSnapshot -> {
//                        fileReference.getDownloadUrl().addOnSuccessListener(uri -> {
//                            // Get the download URL and update Firestore
//                            cat.setImageUrl(uri.toString());
//                            updateCatDetailsInFirestore(cat);
//                        });
//                    })
//                    .addOnFailureListener(e -> {
//                        Toast.makeText(getContext(), "Failed to upload image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//                    });
//        }
//    }

    private void updateCatDetailsInFirestore(AdoptPost cat, androidx.appcompat.app.AlertDialog dialog) {
        db.collection("cat_details").document(cat.getPostId())
                .set(cat)
                .addOnSuccessListener(aVoid -> {
                    adapter.notifyDataSetChanged();
                    Toast.makeText(getContext(), "Cat details updated successfully", Toast.LENGTH_SHORT).show();
                    dialog.dismiss(); // Dismiss the dialog here
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to update cat details: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }


//    private void updateCatDetailsInFirestore(AdoptPost cat) {
//        db.collection("cat_details").document(cat.getPostId())
//                .set(cat)
//                .addOnSuccessListener(aVoid -> {
//                    adapter.notifyDataSetChanged();
//                    Toast.makeText(getContext(), "Cat details updated successfully", Toast.LENGTH_SHORT).show();
//                })
//                .addOnFailureListener(e -> {
//                    Toast.makeText(getContext(), "Failed to update cat details: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//                });
//    }

    private void fetchCatData() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("cat_details")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        Toast.makeText(getContext(), "No cats found", Toast.LENGTH_SHORT).show();
                    } else {
                        catList.clear();
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            AdoptPost cat = document.toObject(AdoptPost.class);
                            catList.add(cat);
                        }
                        adapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error fetching cat data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void deleteCat(AdoptPost cat) {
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
            db.collection("cat_details").document(cat.getPostId())
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        catList.remove(cat);
                        adapter.notifyDataSetChanged();
                        Toast.makeText(getContext(), "Cat deleted successfully", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getContext(), "Error deleting cat: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    });
        });

        // Show the dialog
        dialog.show();
    }
}