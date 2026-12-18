package com.example.catahome;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.catahome.Model.Report;
import com.example.catahome.Model.ReportedPost;
import com.example.catahome.adapter.ReportAdapter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Query;

import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Spinner;
import android.widget.Button;

import com.bumptech.glide.Glide;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

public class AdminReviewFrag extends Fragment {

    private RecyclerView reportsRecyclerView;
    private FirebaseFirestore db;
    private ReportAdapter reportAdapter;
    private ArrayList<Report> reportList;

    public AdminReviewFrag() {
        // Empty constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_admin_review, container, false);

        // Initialize FirebaseFirestore
        db = FirebaseFirestore.getInstance();

        // Initialize RecyclerView and adapter
        reportsRecyclerView = view.findViewById(R.id.reportsRecyclerView);
        reportsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        reportList = new ArrayList<>();
//        reportAdapter = new ReportAdapter(reportList);
//        reportsRecyclerView.setAdapter(reportAdapter);

        reportAdapter = new ReportAdapter(reportList, new ReportAdapter.OnEditClickListener() {
            @Override
            public void onEditClicked(Report report) {
                showEditDialog(report); // Call method to display card_edit_review
            }
        });
        reportsRecyclerView.setAdapter(reportAdapter);


        // Fetch data from Firestore
        fetchReportsFromFirestore();

        return view;
    }

//    private void fetchReportsFromFirestore() {
//        // Fetch reports from both "adopt_reports" and "reports" collections
//        db.collection("adopt_reports")
//                .get()
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful()) {
//                        QuerySnapshot documentSnapshots = task.getResult();
//                        for (DocumentSnapshot document : documentSnapshots) {
//                            Report report = document.toObject(Report.class);
//                            if (report != null) {
//                                report.setReportId(document.getId());
//                                report.setCollectionName("adopt_reports");
//                                reportList.add(report);
//                            }
//                        }
//                        reportAdapter.notifyDataSetChanged();
//                    } else {
//                        Toast.makeText(getContext(), "Error fetching adopt reports.", Toast.LENGTH_SHORT).show();
//                    }
//                });
//
//        db.collection("reports")
//                .get()
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful()) {
//                        QuerySnapshot documentSnapshots = task.getResult();
//                        for (DocumentSnapshot document : documentSnapshots) {
//                            Report report = document.toObject(Report.class);
//                            if (report != null) {
//                                report.setReportId(document.getId());
//                                report.setCollectionName("reports");
//                                reportList.add(report);
//                            }
//                        }
//                        reportAdapter.notifyDataSetChanged();
//                    } else {
//                        Toast.makeText(getContext(), "Error fetching general reports.", Toast.LENGTH_SHORT).show();
//                    }
//                });
//    }

    private void fetchReportsFromFirestore() {
        // Listen to "adopt_reports" collection
        db.collection("adopt_reports")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(getContext(), "Error fetching adopt reports.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        reportList.clear(); // Clear the list to avoid duplication
                        for (DocumentSnapshot document : value.getDocuments()) {
                            Report report = document.toObject(Report.class);
                            if (report != null) {
                                report.setReportId(document.getId());
                                report.setCollectionName("adopt_reports");
                                reportList.add(report);
                            }
                        }
                        reportAdapter.notifyDataSetChanged(); // Notify adapter about the changes
                    }
                });

        // Listen to "reports" collection
        db.collection("reports")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(getContext(), "Error fetching general reports.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        for (DocumentSnapshot document : value.getDocuments()) {
                            Report report = document.toObject(Report.class);
                            if (report != null) {
                                report.setReportId(document.getId());
                                report.setCollectionName("reports");
                                reportList.add(report);
                            }
                        }
                        reportAdapter.notifyDataSetChanged(); // Notify adapter about the changes
                    }
                });
    }

    private void showEditDialog(Report report) {
        // Inflate the dialog layout
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.card_edit_review, null);

        // Create and show the dialog
        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();
        dialog.show();

        // Find views in the dialog
        TextView postTitle = dialogView.findViewById(R.id.postTitle);
        TextView postDesc = dialogView.findViewById(R.id.postDesc);
        TextView postedBy = dialogView.findViewById(R.id.postedBy);
        TextView reasonReport = dialogView.findViewById(R.id.reasonReport);
        TextView reportedBy = dialogView.findViewById(R.id.reportedBy);
        Spinner removePostSpinner = dialogView.findViewById(R.id.removePost); // Spinner for "Remove Post?"
        ImageView postImage = dialogView.findViewById(R.id.postImage);
        Button confirmButton = dialogView.findViewById(R.id.confirmButton); // Confirm button

        // Populate fields with existing data
        postTitle.setText(report.getPostTitle());
        postDesc.setText(report.getPostDescription());
        reasonReport.setText(report.getReason());

        // Fetch usernames for postedBy and reportedBy
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Fetch username for postedBy
        db.collection("user").document(report.getReportedUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists() && documentSnapshot.contains("username")) {
                        String username = documentSnapshot.getString("username");
                        postedBy.setText(username != null ? username : "Unknown User");
                    } else {
                        postedBy.setText("Unknown User");
                    }
                })
                .addOnFailureListener(e -> postedBy.setText("Error Fetching Username"));

        // Fetch username for reportedBy
        db.collection("user").document(report.getReporterUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists() && documentSnapshot.contains("username")) {
                        String username = documentSnapshot.getString("username");
                        reportedBy.setText(username != null ? username : "Unknown User");
                    } else {
                        reportedBy.setText("Unknown User");
                    }
                })
                .addOnFailureListener(e -> reportedBy.setText("Error Fetching Username"));

        // Set the image using Glide or similar library
        if (report.getPostImage() != null && !report.getPostImage().isEmpty()) {
            Glide.with(getContext()).load(report.getPostImage()).into(postImage);
        }

        // Set up spinner for "Remove Post?" (Yes/No options)
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(getContext(),
                R.array.yes_no_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        removePostSpinner.setAdapter(adapter);

        // Handle dialog dismissal with a back arrow
        ImageView backArrow = dialogView.findViewById(R.id.arrow_icon);
        backArrow.setOnClickListener(v -> dialog.dismiss());

        // Handle confirm button click
        confirmButton.setOnClickListener(v -> {
            String selectedOption = removePostSpinner.getSelectedItem().toString();

            if (report.getCollectionName().equals("reports")) { // Handle reports from "reports"
                db.collection("reports")
                        .document(report.getReportId())  // Assuming Report has reportId field
                        .update("status", "resolved")
                        .addOnSuccessListener(aVoid -> {
                            // Update the local report status
                            report.setStatus("resolved");

                            if ("Yes".equals(selectedOption)) {
                                // If admin selects "Yes", delete the post from the forum
                                db.collection("forum")
                                        .document(report.getForumId())  // Reference the forum document
                                        .collection("posts")  // Reference the "posts" subcollection
                                        .document(report.getPostId())  // Use the postId from the report
                                        .delete()
                                        .addOnSuccessListener(aVoid1 -> {
                                            reportList.remove(report); // Remove report from local list
                                            reportAdapter.notifyDataSetChanged(); // Notify adapter
                                            Toast.makeText(getContext(), "Post removed successfully", Toast.LENGTH_SHORT).show();
                                            dialog.dismiss();
                                        })
                                        .addOnFailureListener(e -> Toast.makeText(getContext(), "Error removing post", Toast.LENGTH_SHORT).show());
                            } else {
                                // Just update the status locally
                                reportAdapter.notifyDataSetChanged(); // Notify adapter
                                dialog.dismiss();
                            }
                        })
                        .addOnFailureListener(e -> Toast.makeText(getContext(), "Error updating report status", Toast.LENGTH_SHORT).show());
            } else if (report.getCollectionName().equals("adopt_reports")) { // Handle reports from "adopt_reports"
                db.collection("adopt_reports")
                        .document(report.getReportId())
                        .update("status", "resolved")
                        .addOnSuccessListener(aVoid -> {
                            // Update the local report status
                            report.setStatus("resolved");

                            if ("Yes".equals(selectedOption)) {
                                // If admin selects "Yes", delete the post from the "cat_details" collection
                                db.collection("cat_details")
                                        .document(report.getPostId())
                                        .delete()
                                        .addOnSuccessListener(aVoid1 -> {
                                            reportList.remove(report); // Remove report from local list
                                            reportAdapter.notifyDataSetChanged(); // Notify adapter
                                            Toast.makeText(getContext(), "Post removed successfully", Toast.LENGTH_SHORT).show();
                                            dialog.dismiss();
                                        })
                                        .addOnFailureListener(e -> Toast.makeText(getContext(), "Error removing post from cat_details", Toast.LENGTH_SHORT).show());
                            } else {
                                // Just update the status locally
                                reportAdapter.notifyDataSetChanged(); // Notify adapter
                                dialog.dismiss();
                            }
                        })
                        .addOnFailureListener(e -> Toast.makeText(getContext(), "Error updating adopt_reports status", Toast.LENGTH_SHORT).show());
            } else {
                Toast.makeText(getContext(), "Invalid report collection", Toast.LENGTH_SHORT).show();
            }
        });
    }


//    private void showEditDialog(Report report) {
//        // Inflate the dialog layout
//        LayoutInflater inflater = getLayoutInflater();
//        View dialogView = inflater.inflate(R.layout.card_edit_review, null);
//
//        // Create and show the dialog
//        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(getContext())
//                .setView(dialogView)
//                .setCancelable(true)
//                .create();
//        dialog.show();
//
//        // Find views in the dialog
//        TextView postTitle = dialogView.findViewById(R.id.postTitle);
//        TextView postDesc = dialogView.findViewById(R.id.postDesc);
//        TextView postedBy = dialogView.findViewById(R.id.postedBy);
//        TextView reasonReport = dialogView.findViewById(R.id.reasonReport);
//        TextView reportedBy = dialogView.findViewById(R.id.reportedBy);
//        Spinner removePostSpinner = dialogView.findViewById(R.id.removePost); // Spinner for "Remove Post?"
//        ImageView postImage = dialogView.findViewById(R.id.postImage);
//        Button confirmButton = dialogView.findViewById(R.id.confirmButton); // Confirm button
//
//        // Populate fields with existing data
//        postTitle.setText(report.getPostTitle());
//        postDesc.setText(report.getPostDescription());
//        reasonReport.setText(report.getReason());
//
//        // Fetch usernames for postedBy and reportedBy
//        FirebaseFirestore db = FirebaseFirestore.getInstance();
//
//        // Fetch username for postedBy
//        db.collection("user").document(report.getReportedUid()).get()
//                .addOnSuccessListener(documentSnapshot -> {
//                    if (documentSnapshot.exists() && documentSnapshot.contains("username")) {
//                        String username = documentSnapshot.getString("username");
//                        postedBy.setText(username != null ? username : "Unknown User");
//                    } else {
//                        postedBy.setText("Unknown User");
//                    }
//                })
//                .addOnFailureListener(e -> postedBy.setText("Error Fetching Username"));
//
//        // Fetch username for reportedBy
//        db.collection("user").document(report.getReporterUid()).get()
//                .addOnSuccessListener(documentSnapshot -> {
//                    if (documentSnapshot.exists() && documentSnapshot.contains("username")) {
//                        String username = documentSnapshot.getString("username");
//                        reportedBy.setText(username != null ? username : "Unknown User");
//                    } else {
//                        reportedBy.setText("Unknown User");
//                    }
//                })
//                .addOnFailureListener(e -> reportedBy.setText("Error Fetching Username"));
//
//        // Set the image using Glide or similar library
//        if (report.getPostImage() != null && !report.getPostImage().isEmpty()) {
//            Glide.with(getContext()).load(report.getPostImage()).into(postImage);
//        }
//
//        // Set up spinner for "Remove Post?" (Yes/No options)
//        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(getContext(),
//                R.array.yes_no_array, android.R.layout.simple_spinner_item);
//        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//        removePostSpinner.setAdapter(adapter);
//
//        // Handle dialog dismissal with a back arrow
//        ImageView backArrow = dialogView.findViewById(R.id.arrow_icon);
//        backArrow.setOnClickListener(v -> dialog.dismiss());
//
//        // Handle confirm button click
//        confirmButton.setOnClickListener(v -> {
//            String selectedOption = removePostSpinner.getSelectedItem().toString();
//
//            if (report.getCollectionName().equals("reports")) { // Handle reports from "reports"
//                // Update the status of the report in the "reports" collection
//                db.collection("reports")
//                        .document(report.getReportId())  // Assuming Report has reportId field
//                        .update("status", "resolved")
//                        .addOnSuccessListener(aVoid -> {
//                            if ("Yes".equals(selectedOption)) {
//                                // If admin selects "Yes", delete the post from the forum
//                                String forumId = report.getForumId();  // Assuming the report has a forumId
//                                String postId = report.getPostId();    // Assuming report has postId
//
//                                db.collection("forum")
//                                        .document(forumId)  // Reference the forum document
//                                        .collection("posts")  // Reference the "posts" subcollection
//                                        .document(postId)  // Use the postId from the report
//                                        .delete()
//                                        .addOnSuccessListener(aVoid1 -> {
//                                            Toast.makeText(getContext(), "Post removed successfully", Toast.LENGTH_SHORT).show();
//                                            dialog.dismiss(); // Close dialog
//                                        })
//                                        .addOnFailureListener(e -> {
//                                            Toast.makeText(getContext(), "Error removing post", Toast.LENGTH_SHORT).show();
//                                        });
//                            } else {
//                                // If admin selects "No", just update the report status to "resolved"
//                                dialog.dismiss(); // Close dialog
//                            }
//                        })
//                        .addOnFailureListener(e -> {
//                            Toast.makeText(getContext(), "Error updating report status", Toast.LENGTH_SHORT).show();
//                        });
//            } else if (report.getCollectionName().equals("adopt_reports")) { // Handle reports from "adopt_reports"
//                // Update the status of the report in the "adopt_reports" collection
//                db.collection("adopt_reports")
//                        .document(report.getReportId())  // Assuming Report has reportId field
//                        .update("status", "resolved")
//                        .addOnSuccessListener(aVoid -> {
//                            if ("Yes".equals(selectedOption)) {
//                                // If admin selects "Yes", delete the post from the "cat_details" collection
//                                String postId = report.getPostId(); // Assuming the report has postId
//
//                                db.collection("cat_details")
//                                        .document(postId)  // Use the postId to delete the cat detail
//                                        .delete()
//                                        .addOnSuccessListener(aVoid1 -> {
//                                            Toast.makeText(getContext(), "Post removed successfully", Toast.LENGTH_SHORT).show();
//                                            dialog.dismiss(); // Close dialog
//                                        })
//                                        .addOnFailureListener(e -> {
//                                            Toast.makeText(getContext(), "Error removing post from cat_details", Toast.LENGTH_SHORT).show();
//                                        });
//                            } else {
//                                // If admin selects "No", just update the report status to "resolved"
//                                dialog.dismiss(); // Close dialog
//                            }
//                        })
//                        .addOnFailureListener(e -> {
//                            Toast.makeText(getContext(), "Error updating adopt_reports status", Toast.LENGTH_SHORT).show();
//                        });
//            } else {
//                Toast.makeText(getContext(), "Invalid report collection", Toast.LENGTH_SHORT).show();
//            }
//        });

//    }


}

