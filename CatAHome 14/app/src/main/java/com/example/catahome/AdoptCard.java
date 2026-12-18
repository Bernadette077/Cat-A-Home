package com.example.catahome;


import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;


import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.example.catahome.Model.AdoptModel;
import com.example.catahome.Model.ForumModel;
import com.example.catahome.adapter.AdoptAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;


import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class AdoptCard extends AppCompatActivity {


    private RecyclerView catRecyclerView;
    private AdoptAdapter adapter;
    private FirebaseFirestore db;
    private List<AdoptModel> catList = new ArrayList<>();
    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri imageUri;
    private ImageView profileImageView, arrowIcon;
    private Button uploadImageButton;
    private FirebaseStorage storage;
    private StorageReference storageReference;
    private TextView postId;
    private String userId;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adopt_card); // Inflate the layout


        // Initialize RecyclerView
        catRecyclerView = findViewById(R.id.adoption_recycler_view);
        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 2);
        catRecyclerView.setLayoutManager(gridLayoutManager);


        // Initialize Firebase instances
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        storageReference = storage.getReference();


        arrowIcon = findViewById(R.id.arrow_icon);
        arrowIcon.setOnClickListener(v -> startActivity(new Intent(AdoptCard.this, ProfilePage.class)));


        // Set up adapter for RecyclerView
        adapter = new AdoptAdapter(catList, new AdoptAdapter.OnCatActionListener() {


            @Override
            public void onEdit(AdoptModel cat) {
                // Inflate the dialog layout
                LayoutInflater inflater = getLayoutInflater();
                View dialogView = inflater.inflate(R.layout.card_edit_cat, null);


                // Create and show the dialog
                androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(AdoptCard.this)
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
                if (cat.getTimestamp() != null) {
                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
                    String formattedDate = dateFormat.format(cat.getTimestamp());
                    timestampPosted.setText(formattedDate);
                } else {
                    timestampPosted.setText("No timestamp available");
                }


                // Set up gender dropdown
                ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(AdoptCard.this, R.array.gender_array, android.R.layout.simple_spinner_item);
                genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                catGender.setAdapter(genderAdapter);
                catGender.setSelection(genderAdapter.getPosition(cat.getCatGender()));


                // Set up yes/no dropdowns for ferocious, illness, and injuries
                ArrayAdapter<CharSequence> yesNoAdapter = ArrayAdapter.createFromResource(AdoptCard.this, R.array.yes_no_array, android.R.layout.simple_spinner_item);
                yesNoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);


                catFerocious.setAdapter(yesNoAdapter);
                catFerocious.setSelection(yesNoAdapter.getPosition(cat.getCatFerocious()));


                catIllness.setAdapter(yesNoAdapter);
                catIllness.setSelection(yesNoAdapter.getPosition(cat.getCatIllness()));


                catInjuries.setAdapter(yesNoAdapter);
                catInjuries.setSelection(yesNoAdapter.getPosition(cat.getCatInjuries()));


                // Set the current image if available
                if (cat.getImageUrl() != null && !cat.getImageUrl().isEmpty()) {
                    Glide.with(AdoptCard.this).load(cat.getImageUrl()).into(profileImageView);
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
                        uploadImageToFirebase(imageUri, cat);
                    } else {
                        // No image selected, update other fields in Firestore
                        updateCatDetailsInFirestore(cat);
                        dialog.dismiss();
                    }
                });


                // Back arrow click handler
                backArrow.setOnClickListener(v -> dialog.dismiss());
            }


            @Override
            public void onDelete(AdoptModel cat) {
                // Handle delete action
                deleteCat(cat);
            }
        });


        catRecyclerView.setAdapter(adapter);


        // Fetch cat data;
        FirebaseAuth auth = FirebaseAuth.getInstance();
        String currentUserId = auth.getCurrentUser().getUid();
        fetchCatData(currentUserId);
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
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            // Display the selected image in ImageView
            profileImageView.setImageURI(imageUri);
        }
    }


    private void uploadImageToFirebase(Uri imageUri, final AdoptModel cat) {
        if (imageUri != null) {
            // Create a reference to the image in Firebase Storage
            StorageReference fileReference = storageReference.child("cat_images/" + System.currentTimeMillis() + ".jpg");


            // Upload the image to Firebase Storage
            fileReference.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot -> {
                        fileReference.getDownloadUrl().addOnSuccessListener(uri -> {
                            // Get the download URL and update Firestore
                            cat.setImageUrl(uri.toString());
                            updateCatDetailsInFirestore(cat);
                        });
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to upload image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }


    private void updateCatDetailsInFirestore(AdoptModel cat) {
        db.collection("cat_details").document(cat.getPostId())
                .set(cat)
                .addOnSuccessListener(aVoid -> {
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Cat details updated successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to update cat details: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }


    private void fetchCatData(String userId) {
        db.collection("cat_details")
                .whereEqualTo("userUid", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        Toast.makeText(this, "No cats found", Toast.LENGTH_SHORT).show();
                    } else {
                        catList.clear();
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            AdoptModel cat = document.toObject(AdoptModel.class);
                            String catUserId = cat.getUserUid(); // Get the user ID associated with the cat


                            // Fetch the profile image URL from the "user" collection for the user associated with the cat
                            db.collection("user").whereEqualTo("uid", catUserId).get()
                                    .addOnSuccessListener(userQuerySnapshot -> {
                                        if (!userQuerySnapshot.isEmpty()) {
                                            for (DocumentSnapshot userDocument : userQuerySnapshot.getDocuments()) {
                                                String profileImage = userDocument.getString("profileImage");
                                                String username = userDocument.getString("username");


                                                if (profileImage != null) {
                                                    // Update the AdoptModel with the fetched profile image URL
                                                    cat.setProfileImageURL(profileImage);
                                                }
                                                if (username != null) {
                                                    cat.setUsername(username); // Assuming there's a method in AdoptModel to set the username
                                                }
                                            }
                                        }
                                        // Add the cat to the list after updating the profile image URL
                                        catList.add(cat);
                                        // Notify the adapter that the data set has changed
                                        adapter.notifyDataSetChanged();
                                    })
                                    .addOnFailureListener(e -> {
                                        Log.e("fetchProfileImage", "Error fetching user profile: " + e.getMessage());
                                    });
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error fetching cat data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }


    private void deleteCat(AdoptModel cat) {
        // Inflate dialog layout
        LayoutInflater inflater = LayoutInflater.from(AdoptCard.this);
        View dialogView = inflater.inflate(R.layout.dialog_confirmation, null);


        // Create dialog
        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(AdoptCard.this)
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
                        Toast.makeText(AdoptCard.this, "Cat deleted successfully", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(AdoptCard.this, "Error deleting cat: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    });
        });


        // Show the dialog
        dialog.show();
    }
}


//package com.example.catahome;
//
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.recyclerview.widget.GridLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import android.content.Intent;
//import android.net.Uri;
//import android.os.Bundle;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.widget.ArrayAdapter;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.ImageView;
//import android.widget.Spinner;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import com.bumptech.glide.Glide;
//import com.example.catahome.Model.AdoptModel;
//import com.example.catahome.adapter.AdoptAdapter;
//import com.google.firebase.firestore.FirebaseFirestore;
//import com.google.firebase.firestore.QueryDocumentSnapshot;
//import com.google.firebase.storage.FirebaseStorage;
//import com.google.firebase.storage.StorageReference;
//
//import java.text.SimpleDateFormat;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Locale;
//
//public class AdoptCard extends AppCompatActivity {
//
//    private RecyclerView catRecyclerView;
//    private AdoptAdapter adapter;
//    private FirebaseFirestore db;
//    private List<AdoptModel> catList = new ArrayList<>();
//    private static final int PICK_IMAGE_REQUEST = 1;
//    private Uri imageUri;
//    private ImageView profileImageView, arrowIcon;
//    private Button uploadImageButton;
//    private FirebaseStorage storage;
//    private StorageReference storageReference;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_adopt_card); // Inflate the layout
//
//        // Initialize RecyclerView
//        catRecyclerView = findViewById(R.id.adoption_recycler_view);
//        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 2);
//        catRecyclerView.setLayoutManager(gridLayoutManager);
//
//        // Initialize Firebase instances
//        db = FirebaseFirestore.getInstance();
//        storage = FirebaseStorage.getInstance();
//        storageReference = storage.getReference();
//
//        arrowIcon = findViewById(R.id.arrow_icon);
//        arrowIcon.setOnClickListener(v -> startActivity(new Intent(AdoptCard.this, ProfilePage.class)));
//
//        // Set up adapter for RecyclerView
//        adapter = new AdoptAdapter(catList, new AdoptAdapter.OnCatActionListener() {
//            @Override
//            public void onEdit(AdoptModel cat) {
//                // Inflate the dialog layout
//                LayoutInflater inflater = getLayoutInflater();
//                View dialogView = inflater.inflate(R.layout.card_edit_cat, null);
//
//                // Create and show the dialog
//                androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(AdoptCard.this)
//                        .setView(dialogView)
//                        .setCancelable(true)
//                        .create();
//                dialog.show();
//
//                // Find dialog views
//                EditText catName = dialogView.findViewById(R.id.editCatName);
//                EditText catAge = dialogView.findViewById(R.id.editCatAge);
//                EditText catBreed = dialogView.findViewById(R.id.editCatBreed);
//                EditText catDescription = dialogView.findViewById(R.id.editCatDescription);
//                Spinner catGender = dialogView.findViewById(R.id.editCatGender);
//                Spinner catFerocious = dialogView.findViewById(R.id.editCatFerocious);
//                Spinner catIllness = dialogView.findViewById(R.id.editCatIllness);
//                Spinner catInjuries = dialogView.findViewById(R.id.editCatInjuries);
//                EditText catLocation = dialogView.findViewById(R.id.editCatLocation);
//                profileImageView = dialogView.findViewById(R.id.editProfileImage);
//                uploadImageButton = dialogView.findViewById(R.id.uploadImageButton);  // Button to trigger image upload
//                TextView postedBy = dialogView.findViewById(R.id.postedBy);
//                TextView timestampPosted = dialogView.findViewById(R.id.timestampPosted);
//                ImageView backArrow = dialogView.findViewById(R.id.arrow_icon);
//                Button btnSave = dialogView.findViewById(R.id.saveButton);
//
//                // Set up the upload image button
//                uploadImageButton.setOnClickListener(v -> openFileChooser());
//
//                // Populate fields with existing data
//                catName.setText(cat.getCatName());
//                catAge.setText(cat.getCatAge());
//                catBreed.setText(cat.getCatBreed());
//                catDescription.setText(cat.getCatDescription());
//                catLocation.setText(cat.getCatLocation());
//                postedBy.setText(cat.getUsername());
//
//                // Format timestamp as a readable string
//                if (cat.getTimestamp() != null) {
//                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
//                    String formattedDate = dateFormat.format(cat.getTimestamp());
//                    timestampPosted.setText(formattedDate);
//                } else {
//                    timestampPosted.setText("No timestamp available");
//                }
//
//                // Set up gender dropdown
//                ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(AdoptCard.this, R.array.gender_array, android.R.layout.simple_spinner_item);
//                genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//                catGender.setAdapter(genderAdapter);
//                catGender.setSelection(genderAdapter.getPosition(cat.getCatGender()));
//
//                // Set up yes/no dropdowns for ferocious, illness, and injuries
//                ArrayAdapter<CharSequence> yesNoAdapter = ArrayAdapter.createFromResource(AdoptCard.this, R.array.yes_no_array, android.R.layout.simple_spinner_item);
//                yesNoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//
//                catFerocious.setAdapter(yesNoAdapter);
//                catFerocious.setSelection(yesNoAdapter.getPosition(cat.getCatFerocious()));
//
//                catIllness.setAdapter(yesNoAdapter);
//                catIllness.setSelection(yesNoAdapter.getPosition(cat.getCatIllness()));
//
//                catInjuries.setAdapter(yesNoAdapter);
//                catInjuries.setSelection(yesNoAdapter.getPosition(cat.getCatInjuries()));
//
//                // Set the current image if available
//                if (cat.getImageUrl() != null && !cat.getImageUrl().isEmpty()) {
//                    Glide.with(AdoptCard.this).load(cat.getImageUrl()).into(profileImageView);
//                }
//
//                // Save button click handler
//                btnSave.setOnClickListener(v -> {
//                    cat.setCatName(catName.getText().toString());
//                    cat.setCatAge(catAge.getText().toString());
//                    cat.setCatBreed(catBreed.getText().toString());
//                    cat.setCatDescription(catDescription.getText().toString());
//                    cat.setCatGender(catGender.getSelectedItem().toString());
//                    cat.setCatFerocious(catFerocious.getSelectedItem().toString());
//                    cat.setCatIllness(catIllness.getSelectedItem().toString());
//                    cat.setCatInjuries(catInjuries.getSelectedItem().toString());
//                    cat.setCatLocation(catLocation.getText().toString());
//
//                    // Upload image and update Firestore with URL
//                    if (imageUri != null) {
//                        uploadImageToFirebase(imageUri, cat);
//                    } else {
//                        // No image selected, update other fields in Firestore
//                        updateCatDetailsInFirestore(cat);
//                        dialog.dismiss();
//                    }
//                });
//
//                // Back arrow click handler
//                backArrow.setOnClickListener(v -> dialog.dismiss());
//            }
//
//            @Override
//            public void onDelete(AdoptModel cat) {
//                // Handle delete action
//                deleteCat(cat);
//            }
//        });
//
//        catRecyclerView.setAdapter(adapter);
//
//        // Fetch cat data
//        fetchCatData();
//    }
//
//    private void openFileChooser() {
//        // Open file picker to select an image
//        Intent intent = new Intent(Intent.ACTION_PICK);
//        intent.setType("image/*");
//        startActivityForResult(intent, PICK_IMAGE_REQUEST);
//    }
//
//    @Override
//    public void onActivityResult(int requestCode, int resultCode, Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
//            imageUri = data.getData();
//            // Display the selected image in ImageView
//            profileImageView.setImageURI(imageUri);
//        }
//    }
//
//    private void uploadImageToFirebase(Uri imageUri, final AdoptModel cat) {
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
//                        Toast.makeText(this, "Failed to upload image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//                    });
//        }
//    }
//
//    private void updateCatDetailsInFirestore(AdoptModel cat) {
//        db.collection("cat_details").document(cat.getPostId())
//                .set(cat)
//                .addOnSuccessListener(aVoid -> {
//                    adapter.notifyDataSetChanged();
//                    Toast.makeText(this, "Cat details updated successfully", Toast.LENGTH_SHORT).show();
//                })
//                .addOnFailureListener(e -> {
//                    Toast.makeText(this, "Failed to update cat details: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//                });
//    }
//
//    private void fetchCatData() {
//        db.collection("cat_details")
//                .get()
//                .addOnSuccessListener(queryDocumentSnapshots -> {
//                    if (queryDocumentSnapshots.isEmpty()) {
//                        Toast.makeText(this, "No cats found", Toast.LENGTH_SHORT).show();
//                    } else {
//                        catList.clear();
//                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
//                            AdoptModel cat = document.toObject(AdoptModel.class);
//                            catList.add(cat);
//                        }
//                        adapter.notifyDataSetChanged();
//                    }
//                })
//                .addOnFailureListener(e -> {
//                    Toast.makeText(this, "Error fetching cat data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//                });
//    }
//
//    private void deleteCat(AdoptModel cat) {
//        // Inflate dialog layout
//        LayoutInflater inflater = LayoutInflater.from(AdoptCard.this);
//        View dialogView = inflater.inflate(R.layout.dialog_confirmation, null);
//
//        // Create dialog
//        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(AdoptCard.this)
//                .setView(dialogView)
//                .setCancelable(false) // Prevent dismissal by tapping outside
//                .create();
//
//        // Get buttons and set click listeners
//        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
//        Button btnDelete = dialogView.findViewById(R.id.btnDelete);
//
//        // Cancel button action
//        btnCancel.setOnClickListener(v -> dialog.dismiss());
//
//        // Delete button action
//        btnDelete.setOnClickListener(v -> {
//            FirebaseFirestore db = FirebaseFirestore.getInstance();
//            db.collection("cat_details").document(cat.getPostId())
//                    .delete()
//                    .addOnSuccessListener(aVoid -> {
//                        catList.remove(cat);
//                        adapter.notifyDataSetChanged();
//                        Toast.makeText(AdoptCard.this, "Cat deleted successfully", Toast.LENGTH_SHORT).show();
//                        dialog.dismiss();
//                    })
//                    .addOnFailureListener(e -> {
//                        Toast.makeText(AdoptCard.this, "Error deleting cat: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//                        dialog.dismiss();
//                    });
//        });
//
//        // Show the dialog
//        dialog.show();
//    }
