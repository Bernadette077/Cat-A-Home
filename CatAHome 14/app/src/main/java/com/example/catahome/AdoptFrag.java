package com.example.catahome;


import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;


import com.example.catahome.Model.AdoptPost;
import com.example.catahome.adapter.AdoptPostAdapter;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.ArrayList;
import java.util.Arrays;


public class AdoptFrag extends Fragment {


    private RecyclerView recyclerView;
    private ArrayList<AdoptPost> adoptPostsArrayList;
    private AdoptPostAdapter adoptPostAdapter;
    private FirebaseFirestore mFirebaseFirestore;
    FloatingActionButton createButton;
    private EditText searchBar;
    boolean filterNewest = true; // Flag to track filter choice


    private SwipeRefreshLayout swipeRefreshLayout;


    private TextView endMessage;
    private Button backToTopButton;
    private ImageView adoptButton;
    private String selectedGender = "";
    private String selectedAge = "";
    private String selectedFerocious = "";
    private String selectedIllness = "";
    private String selectedInjuries = "";


    public AdoptFrag() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_adopt, container, false);


        recyclerView = view.findViewById(R.id.recyclerview_adopt_post);
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_layout);
        endMessage = view.findViewById(R.id.end_message);
        backToTopButton = view.findViewById(R.id.button_back_to_top);
        searchBar = view.findViewById(R.id.search_bar);
        ImageButton searchButton = view.findViewById(R.id.search_button);
        ImageView filterButton = view.findViewById(R.id.filter_adopt);
        Button btnNewest = view.findViewById(R.id.btn_newest);
        Button btnOldest = view.findViewById(R.id.btn_oldest);
        adoptButton = view.findViewById(R.id.btn_adoptStatus);


        mFirebaseFirestore = FirebaseFirestore.getInstance();


        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        adoptPostsArrayList = new ArrayList<>();
        adoptPostAdapter = new AdoptPostAdapter(getActivity(), adoptPostsArrayList);
        recyclerView.setAdapter(adoptPostAdapter);


        createButton = view.findViewById(R.id.adopt_create_adoption);
        createButton.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), AdoptCreatePost.class);
            startActivity(intent);
        });


        btnNewest.setOnClickListener(v -> {
            filterNewest = true; // Set to sort newest
            fetchAdoptPosts(); // Fetch posts sorted by newest
            // Change colors
            btnNewest.setBackgroundColor(getResources().getColor(R.color.peach));
            btnOldest.setBackgroundColor(getResources().getColor(R.color.cream));
        });


        btnOldest.setOnClickListener(v -> {
            filterNewest = false; // Set to sort oldest
            fetchAdoptPosts(); // Fetch posts sorted by oldest
            // Change colors
            btnNewest.setBackgroundColor(getResources().getColor(R.color.cream));
            btnOldest.setBackgroundColor(getResources().getColor(R.color.peach));
        });


        adoptButton.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), AdoptBookStatus.class);
            startActivity(intent);
        });


        filterButton.setOnClickListener(v -> showFilterDialog());


        searchButton.setOnClickListener(v -> {
            performSearch(); // Call searchPosts to handle filtering based on the search query
        });


        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                fetchAdoptPosts();
            }
        });


        fetchAdoptPosts();


        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);


                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager != null && layoutManager.findLastVisibleItemPosition() == adoptPostsArrayList.size() - 1) {
                    showEndMessage();
                } else {
                    endMessage.setVisibility(View.GONE);
                    backToTopButton.setVisibility(View.GONE);
                }
            }
        });


        backToTopButton.setOnClickListener(v -> {
            recyclerView.smoothScrollToPosition(0); // Scroll to the top
            fetchAdoptPosts(); // Fetch data after scrolling back to the top
        });


        searchButton.setOnClickListener(v -> performSearch());


        return view;
    }


    public void refreshPosts() {
        recyclerView.smoothScrollToPosition(0);
        fetchAdoptPosts();
    }


    private void fetchAdoptPosts() {
        swipeRefreshLayout.setRefreshing(true);
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();


        mFirebaseFirestore.collection("user").document(currentUserId)
                .collection("adopting_cat")
                .whereIn("status", Arrays.asList("completed", "ongoing")) // Use whereIn to filter statuses
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        ArrayList<String> postIdsToRemove = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String postId = document.getString("postId");
                            if (postId != null) {
                                postIdsToRemove.add(postId);
                            }
                        }


                        // Step 2: Now fetch cat_details without the isBook filter
                        Query query = mFirebaseFirestore.collection("cat_details")
                                .orderBy("timestamp", filterNewest ? Query.Direction.DESCENDING : Query.Direction.ASCENDING);


                        query.get().addOnCompleteListener(task1 -> {
                            if (task1.isSuccessful()) {
                                adoptPostsArrayList.clear(); // Clear the list first
                                for (QueryDocumentSnapshot document : task1.getResult()) {
                                    AdoptPost adoptPost = document.toObject(AdoptPost.class);
                                    if (adoptPost != null &&
                                            adoptPost.getCatName() != null &&
                                            adoptPost.getCatLocation() != null &&
                                            adoptPost.getUsername() != null) {


                                        // Only add the post if its postId is not in postIdsToRemove
                                        if (!postIdsToRemove.contains(adoptPost.getPostId())) {
                                            adoptPostsArrayList.add(adoptPost); // Add the post to the list
                                        }
                                    }
                                }
                                adoptPostAdapter.notifyDataSetChanged(); // Update the UI
                                endMessage.setVisibility(View.GONE);
                                backToTopButton.setVisibility(View.GONE);
                            } else {
                                Log.e("FirestoreError", "Error getting documents: ", task1.getException());
                                if (isAdded()) {
                                    Toast.makeText(getActivity(), "Error getting documents: " + task1.getException(), Toast.LENGTH_SHORT).show();
                                }
                            }
                            swipeRefreshLayout.setRefreshing(false);
                        });
                    } else {
                        Log.e("FirestoreError", "Error getting adopting_cat documents: ", task.getException());
                        swipeRefreshLayout.setRefreshing(false);
                    }
                });
        endMessage.setVisibility(View.GONE);
        backToTopButton.setVisibility(View.GONE);
    }


    private void showEndMessage() {
        endMessage.setVisibility(View.VISIBLE);
        backToTopButton.setVisibility(View.VISIBLE);
    }


    private void performSearch() {
        String searchText = searchBar.getText().toString().toLowerCase();
        ArrayList<AdoptPost> filteredList = new ArrayList<>();


        for (AdoptPost post : adoptPostsArrayList) {
            if (post.getCatName().toLowerCase().contains(searchText) ||
                    post.getCatLocation().toLowerCase().contains(searchText) ||
                    post.getUsername().toLowerCase().contains(searchText) ||
                    post.getCatDescription().toLowerCase().contains(searchText) ||
                    post.getCatType().toLowerCase().contains(searchText) ||
                    post.getCatBreed().toLowerCase().contains(searchText)
            ) {
                filteredList.add(post);
            }
        }


        // Update the adapter's list
        adoptPostAdapter = new AdoptPostAdapter(getActivity(), filteredList);
        recyclerView.setAdapter(adoptPostAdapter);
        adoptPostAdapter.notifyDataSetChanged();
    }


    private void showFilterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Filter Options");


        // Create a layout for the dialog
        LinearLayout layout = new LinearLayout(getActivity());
        layout.setOrientation(LinearLayout.VERTICAL);


        // Gender filter
        TextView genderLabel = new TextView(getActivity());
        genderLabel.setText("Gender");
        layout.addView(genderLabel);


        CheckBox genderMale = new CheckBox(getActivity());
        genderMale.setText("Male");
        genderMale.setTag("Male");
        layout.addView(genderMale);


        CheckBox genderFemale = new CheckBox(getActivity());
        genderFemale.setText("Female");
        genderFemale.setTag("Female");
        layout.addView(genderFemale);


        CheckBox genderUnknown = new CheckBox(getActivity());
        genderUnknown.setText("Unknown");
        genderUnknown.setTag("Unknown");
        layout.addView(genderUnknown);


        // Age filter
        TextView ageLabel = new TextView(getActivity());
        ageLabel.setText("Age");
        layout.addView(ageLabel);


        CheckBox ageLessThan1 = new CheckBox(getActivity());
        ageLessThan1.setText("Less than 1 year old");
        ageLessThan1.setTag("Less than 1 year old");
        layout.addView(ageLessThan1);


        CheckBox ageBetween1And5 = new CheckBox(getActivity());
        ageBetween1And5.setText("1 to 5 years old");
        ageBetween1And5.setTag("1 to 5 years old");
        layout.addView(ageBetween1And5);


        CheckBox ageMoreThan5 = new CheckBox(getActivity());
        ageMoreThan5.setText("More than 5 years old");
        ageMoreThan5.setTag("More than 5 years old");
        layout.addView(ageMoreThan5);


        // Ferocious filter
        TextView ferociousLabel = new TextView(getActivity());
        ferociousLabel.setText("Neutured");
        layout.addView(ferociousLabel);


        CheckBox ferociousYes = new CheckBox(getActivity());
        ferociousYes.setText("Yes");
        ferociousYes.setTag("Yes");
        layout.addView(ferociousYes);


        CheckBox ferociousNo = new CheckBox(getActivity());
        ferociousNo.setText("No");
        ferociousNo.setTag("No");
        layout.addView(ferociousNo);


        // Illness filter
        TextView illnessLabel = new TextView(getActivity());
        illnessLabel.setText("Vaccinated");
        layout.addView(illnessLabel);


        CheckBox illnessYes = new CheckBox(getActivity());
        illnessYes.setText("Yes");
        illnessYes.setTag("Yes");
        layout.addView(illnessYes);


        CheckBox illnessNo = new CheckBox(getActivity());
        illnessNo.setText("No");
        illnessNo.setTag("No");
        layout.addView(illnessNo);


        // Injuries filter
        TextView injuriesLabel = new TextView(getActivity());
        injuriesLabel.setText("Dewormed");
        layout.addView(injuriesLabel);


        CheckBox injuriesYes = new CheckBox(getActivity());
        injuriesYes.setText("Yes");
        injuriesYes.setTag("Yes");
        layout.addView(injuriesYes);


        CheckBox injuriesNo = new CheckBox(getActivity());
        injuriesNo.setText("No");
        injuriesNo.setTag("No");
        layout.addView(injuriesNo);


        builder.setView(layout);


        // Set apply button
        builder.setPositiveButton("Apply", (dialog, which) -> {
            // Collect selected options for Gender
            selectedGender = "";
            if (genderMale.isChecked()) selectedGender += "Male, ";
            if (genderFemale.isChecked()) selectedGender += "Female, ";
            if (genderUnknown.isChecked()) selectedGender += "Unknown, ";
            if (!selectedGender.isEmpty()) selectedGender = selectedGender.substring(0, selectedGender.length() - 2); // Remove trailing comma


            // Collect selected options for Age
            selectedAge = "";
            if (ageLessThan1.isChecked()) selectedAge += "Less than 1 year old, ";
            if (ageBetween1And5.isChecked()) selectedAge += "1 to 5 years old, ";
            if (ageMoreThan5.isChecked()) selectedAge += "More than 5 years old, ";
            if (!selectedAge.isEmpty()) selectedAge = selectedAge.substring(0, selectedAge.length() - 2); // Remove trailing comma


            // Collect selections for Ferocious, Illness, and Injuries
            selectedFerocious = (ferociousYes.isChecked() ? "Yes" : "") + (ferociousNo.isChecked() ? ", No" : "");
            selectedIllness = (illnessYes.isChecked() ? "Yes" : "") + (illnessNo.isChecked() ? ", No" : "");
            selectedInjuries = (injuriesYes.isChecked() ? "Yes" : "") + (injuriesNo.isChecked() ? ", No" : "");


            applyFilters();
        });


        builder.setNegativeButton("Cancel", null);
        builder.show();
    }


    private void applyFilters() {
        swipeRefreshLayout.setRefreshing(true);
        mFirebaseFirestore.collection("cat_details")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        ArrayList<AdoptPost> filteredList = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            AdoptPost adoptPost = document.toObject(AdoptPost.class);
                            if (adoptPost != null &&
                                    adoptPost.getCatGender() != null &&
                                    adoptPost.getCatAge() != null &&
                                    adoptPost.getCatFerocious() != null &&
                                    adoptPost.getCatIllness() != null &&
                                    adoptPost.getCatInjuries() != null) {


                                if (matchesFilters(adoptPost)) {
                                    filteredList.add(adoptPost);
                                }
                            }
                        }
                        adoptPostsArrayList.clear();
                        adoptPostsArrayList.addAll(filteredList);
                        adoptPostAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(getActivity(), "Error getting documents: " + task.getException(), Toast.LENGTH_SHORT).show();
                    }
                    swipeRefreshLayout.setRefreshing(false);
                });
    }






    private boolean matchesFilters(AdoptPost adoptPost) {
        boolean match = true;


        // Gender filter
        if (!selectedGender.isEmpty()) {
            String[] selectedGenders = selectedGender.split(", ");
            boolean genderMatch = false;
            for (String selectedGender : selectedGenders) {
                String catGender = adoptPost.getCatGender(); // Get the cat gender
                if (catGender != null && catGender.equalsIgnoreCase(selectedGender)) {
                    genderMatch = true;
                    break;
                }
            }
            if (!genderMatch) {
                match = false;
            }
        }


        // Age group filter
        if (!selectedAge.isEmpty()) {
            String[] selectedAges = selectedAge.split(", ");
            boolean ageMatch = false;
            for (String selectedAge : selectedAges) {
                String catAge = adoptPost.getCatAge(); // Get the cat age
                // Check age logic safely
                if (catAge != null) {
                    if (selectedAge.equals("Less than 1 year old") && isLessThanOneYear(catAge)) {
                        ageMatch = true;
                    } else if (selectedAge.equals("1 to 5 years old") && isBetweenOneAndFiveYears(catAge)) {
                        ageMatch = true;
                    } else if (selectedAge.equals("More than 5 years old") && isMoreThanFiveYears(catAge)) {
                        ageMatch = true;
                    }
                }}
            if (!ageMatch) {
                match = false;
            }
        }


        // Ferocious filter
        if (!selectedFerocious.isEmpty()) {
            String[] selectedFerociousValues = selectedFerocious.split(", ");
            boolean ferociousMatch = false;
            for (String value : selectedFerociousValues) {
                String catFerocious = adoptPost.getCatFerocious(); // Get the ferocious status
                if (catFerocious != null && catFerocious.equalsIgnoreCase(value)) {
                    ferociousMatch = true;
                    break;
                }
            }
            if (!ferociousMatch) {
                match = false;
            }
        }


        // Illness filter
        if (!selectedIllness.isEmpty()) {
            String[] selectedIllnessValues = selectedIllness.split(", ");
            boolean illnessMatch = false;
            for (String value : selectedIllnessValues) {
                String catIllness = adoptPost.getCatIllness(); // Get the illness status
                if (catIllness != null && catIllness.equalsIgnoreCase(value)) {
                    illnessMatch = true;
                    break;
                }
            }
            if (!illnessMatch) {
                match = false;
            }
        }


        // Injuries filter
        if (!selectedInjuries.isEmpty()) {
            String[] selectedInjuriesValues = selectedInjuries.split(", ");
            boolean injuriesMatch = false;
            for (String value : selectedInjuriesValues) {
                String catInjuries = adoptPost.getCatInjuries(); // Get the injuries status
                if (catInjuries != null && catInjuries.equalsIgnoreCase(value)) {
                    injuriesMatch = true;
                    break;
                }
            }
            if (!injuriesMatch) {
                match = false;
            }
        }


        return match;
    }
    // The methods below are used to determine age groups
    private boolean isLessThanOneYear(String age) {
        if (age.toLowerCase().contains("month")) {
            return true; // Any age less than 1 year will include months
        }
        return age.toLowerCase().contains("year") && Integer.parseInt(age.split(" ")[0]) < 1;
    }


    private boolean isBetweenOneAndFiveYears(String age) {
        if (age.toLowerCase().contains("year")) {
            int years = Integer.parseInt(age.split(" ")[0]);
            return years >= 1 && years <= 5;
        }
        return false;
    }


    private boolean isMoreThanFiveYears(String age) {
        if (age.toLowerCase().contains("year")) {
            int years = Integer.parseInt(age.split(" ")[0]);
            return years > 5;
        }
        return false;
    }
    private CheckBox[] createCheckboxGroup(String[] labels) {
        CheckBox[] checkboxes = new CheckBox[labels.length];
        for (int i = 0; i < labels.length; i++) {
            checkboxes[i] = new CheckBox(getActivity());
            checkboxes[i].setText(labels[i]);
            checkboxes[i].setTag(labels[i]); // Set the tag for identification
        }
        return checkboxes;
    }


    private String getCheckedBoxValue(CheckBox[] checkboxes) {
        StringBuilder checkedValues = new StringBuilder();
        for (CheckBox checkBox : checkboxes) {
            if (checkBox.isChecked()) {
                if (checkedValues.length() > 0) {
                    checkedValues.append(", ");
                }
                checkedValues.append((String) checkBox.getTag());
            }
        }
        return checkedValues.toString();
    }
}



//package com.example.catahome;
//
//import android.app.AlertDialog;
//import android.content.Intent;
//import android.os.Bundle;
//import android.util.Log;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.Button;
//import android.widget.CheckBox;
//import android.widget.EditText;
//import android.widget.ImageButton;
//import android.widget.ImageView;
//import android.widget.LinearLayout;
//import android.widget.TextView;
//import android.widget.Toast;
//import androidx.annotation.NonNull;
//import androidx.annotation.Nullable;
//import androidx.fragment.app.Fragment;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
//
//import com.example.catahome.Model.AdoptPost;
//import com.example.catahome.adapter.AdoptPostAdapter;
//import com.google.android.gms.tasks.OnCompleteListener;
//import com.google.android.gms.tasks.Task;
//import com.google.android.material.floatingactionbutton.FloatingActionButton;
//import com.google.firebase.auth.FirebaseAuth;
//import com.google.firebase.firestore.FirebaseFirestore;
//import com.google.firebase.firestore.Query;
//import com.google.firebase.firestore.QueryDocumentSnapshot;
//import com.google.firebase.firestore.QuerySnapshot;
//import java.util.ArrayList;
//import java.util.Arrays;
//
//public class AdoptFrag extends Fragment {
//
//    private RecyclerView recyclerView;
//    private ArrayList<AdoptPost> adoptPostsArrayList;
//    private AdoptPostAdapter adoptPostAdapter;
//    private FirebaseFirestore mFirebaseFirestore;
//    FloatingActionButton createButton;
//    private EditText searchBar;
//    boolean filterNewest = true; // Flag to track filter choice
//
//    private SwipeRefreshLayout swipeRefreshLayout;
//
//    private TextView endMessage;
//    private Button backToTopButton;
//    private ImageView adoptButton;
//    private String selectedGender = "";
//    private String selectedAge = "";
//    private String selectedFerocious = "";
//    private String selectedIllness = "";
//    private String selectedInjuries = "";
//
//    public AdoptFrag() {
//        // Required empty public constructor
//    }
//
//    @Override
//    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
//                             Bundle savedInstanceState) {
//        View view = inflater.inflate(R.layout.fragment_adopt, container, false);
//
//        recyclerView = view.findViewById(R.id.recyclerview_adopt_post);
//        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_layout);
//        endMessage = view.findViewById(R.id.end_message);
//        backToTopButton = view.findViewById(R.id.button_back_to_top);
//        searchBar = view.findViewById(R.id.search_bar);
//        ImageButton searchButton = view.findViewById(R.id.search_button);
//        ImageView filterButton = view.findViewById(R.id.filter_adopt);
//        Button btnNewest = view.findViewById(R.id.btn_newest);
//        Button btnOldest = view.findViewById(R.id.btn_oldest);
//        adoptButton = view.findViewById(R.id.btn_adoptStatus);
//
//        mFirebaseFirestore = FirebaseFirestore.getInstance();
//
//        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
//        adoptPostsArrayList = new ArrayList<>();
//        adoptPostAdapter = new AdoptPostAdapter(getActivity(), adoptPostsArrayList);
//        recyclerView.setAdapter(adoptPostAdapter);
//
//        createButton = view.findViewById(R.id.adopt_create_adoption);
//        createButton.setOnClickListener(v -> {
//            Intent intent = new Intent(getContext(), AdoptCreatePost.class);
//            startActivity(intent);
//        });
//
//        btnNewest.setOnClickListener(v -> {
//            filterNewest = true; // Set to sort newest
//            fetchAdoptPosts(); // Fetch posts sorted by newest
//            // Change colors
//            btnNewest.setBackgroundColor(getResources().getColor(R.color.peach));
//            btnOldest.setBackgroundColor(getResources().getColor(R.color.cream));
//        });
//
//        btnOldest.setOnClickListener(v -> {
//            filterNewest = false; // Set to sort oldest
//            fetchAdoptPosts(); // Fetch posts sorted by oldest
//            // Change colors
//            btnNewest.setBackgroundColor(getResources().getColor(R.color.cream));
//            btnOldest.setBackgroundColor(getResources().getColor(R.color.peach));
//        });
//
//        adoptButton.setOnClickListener(v -> {
//            Intent intent = new Intent(getContext(), AdoptBookStatus.class);
//            startActivity(intent);
//        });
//
//        filterButton.setOnClickListener(v -> showFilterDialog());
//
//        searchButton.setOnClickListener(v -> {
//            performSearch(); // Call searchPosts to handle filtering based on the search query
//        });
//
//        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
//            @Override
//            public void onRefresh() {
//                fetchAdoptPosts();
//            }
//        });
//
//        fetchAdoptPosts();
//
//        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
//            @Override
//            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
//                super.onScrolled(recyclerView, dx, dy);
//
//                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
//                if (layoutManager != null && layoutManager.findLastVisibleItemPosition() == adoptPostsArrayList.size() - 1) {
//                    showEndMessage();
//                } else {
//                    endMessage.setVisibility(View.GONE);
//                    backToTopButton.setVisibility(View.GONE);
//                }
//            }
//        });
//
//        backToTopButton.setOnClickListener(v -> {
//            recyclerView.smoothScrollToPosition(0); // Scroll to the top
//            fetchAdoptPosts(); // Fetch data after scrolling back to the top
//        });
//
//        searchButton.setOnClickListener(v -> performSearch());
//
//        return view;
//    }
//
//    public void refreshPosts() {
//        recyclerView.smoothScrollToPosition(0);
//        fetchAdoptPosts();
//    }
//
//    //    private void fetchAdoptPosts() {
////        swipeRefreshLayout.setRefreshing(true);
////        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
////
////        // Step 1: Fetch the adopting_cat documents first
////        mFirebaseFirestore.collection("user").document(currentUserId)
////                .collection("adopting_cat")
////                .whereIn("status", new ArrayList<>(Arrays.asList("completed", "ongoing"))) // Use whereIn to filter statuses
////                .get()
////                .addOnCompleteListener(task -> {
////                    if (task.isSuccessful()) {
////                        ArrayList<String> postIdsToRemove = new ArrayList<>();
////                        for (QueryDocumentSnapshot document : task.getResult()) {
////                            String postId = document.getString("postId");
////                            if (postId != null) {
////                                postIdsToRemove.add(postId);
////                            }
////                        }
////
////                        // Step 2: Now fetch cat_details
////                        Query query = mFirebaseFirestore.collection("cat_details")
////                                .orderBy("timestamp", Query.Direction.DESCENDING); // Fetch all posts sorted by timestamp
////
////                        query.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
////                            @Override
////                            public void onComplete(@NonNull Task<QuerySnapshot> task) {
////                                if (task.isSuccessful()) {
////                                    adoptPostsArrayList.clear(); // Clear the list first
////                                    for (QueryDocumentSnapshot document : task.getResult()) {
////                                        AdoptPost adoptPost = document.toObject(AdoptPost.class);
////                                        // Step 3: Only add the post if its postId is not in postIdsToRemove
////                                        if (!postIdsToRemove.contains(adoptPost.getPostId()) && !adoptPost.isBook()) {
////                                            adoptPostsArrayList.add(adoptPost); // Add the post to the list only if isBook is false
////                                        }
////                                    }
////                                    adoptPostAdapter.notifyDataSetChanged(); // Update the UI
////                                    endMessage.setVisibility(View.GONE);
////                                    backToTopButton.setVisibility(View.GONE);
////                                } else {
////                                    Log.e("FirestoreError", "Error getting documents: ", task.getException());
////                                    if (isAdded()) {
////                                        Toast.makeText(getActivity(), "Error getting documents: " + task.getException(), Toast.LENGTH_SHORT).show();
////                                    }
////                                }
////                                swipeRefreshLayout.setRefreshing(false);
////                            }
////                        });
////                    } else {
////                        Log.e("FirestoreError", "Error getting adopting_cat documents: ", task.getException());
////                        swipeRefreshLayout.setRefreshing(false);
////                    }
////                });
////        endMessage.setVisibility(View.GONE);
////        backToTopButton.setVisibility(View.GONE);
////    }
//    private void fetchAdoptPosts() {
//        swipeRefreshLayout.setRefreshing(true);
//        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
//
//        // Step 1: Fetch the adopting_cat documents first
//        mFirebaseFirestore.collection("user").document(currentUserId)
//                .collection("adopting_cat")
//                .whereIn("status", Arrays.asList("completed", "ongoing")) // Use whereIn to filter statuses
//                .get()
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful()) {
//                        ArrayList<String> postIdsToRemove = new ArrayList<>();
//                        for (QueryDocumentSnapshot document : task.getResult()) {
//                            String postId = document.getString("postId");
//                            if (postId != null) {
//                                postIdsToRemove.add(postId);
//                            }
//                        }
//
//                        // Step 2: Now fetch cat_details without the isBook filter
//                        Query query = mFirebaseFirestore.collection("cat_details")
//                                .orderBy("timestamp", filterNewest ? Query.Direction.DESCENDING : Query.Direction.ASCENDING);
//
//                        query.get().addOnCompleteListener(task1 -> {
//                            if (task1.isSuccessful()) {
//                                adoptPostsArrayList.clear(); // Clear the list first
//                                for (QueryDocumentSnapshot document : task1.getResult()) {
//                                    AdoptPost adoptPost = document.toObject(AdoptPost.class);
//                                    // Only add the post if its postId is not in postIdsToRemove
//                                    if (!postIdsToRemove.contains(adoptPost.getPostId())) {
//                                        adoptPostsArrayList.add(adoptPost); // Add the post to the list
//                                    }
//                                }
//                                adoptPostAdapter.notifyDataSetChanged(); // Update the UI
//                                endMessage.setVisibility(View.GONE);
//                                backToTopButton.setVisibility(View.GONE);
//                            } else {
//                                Log.e("FirestoreError", "Error getting documents: ", task1.getException());
//                                if (isAdded()) {
//                                    Toast.makeText(getActivity(), "Error getting documents: " + task1.getException(), Toast.LENGTH_SHORT).show();
//                                }
//                            }
//                            swipeRefreshLayout.setRefreshing(false);
//                        });
//                    } else {
//                        Log.e("FirestoreError", "Error getting adopting_cat documents: ", task.getException());
//                        swipeRefreshLayout.setRefreshing(false);
//                    }
//                });
//        endMessage.setVisibility(View.GONE);
//        backToTopButton.setVisibility(View.GONE);
//    }
//
//    private void showEndMessage() {
//        endMessage.setVisibility(View.VISIBLE);
//        backToTopButton.setVisibility(View.VISIBLE);
//    }
//
//    private void performSearch() {
//        String searchText = searchBar.getText().toString().toLowerCase();
//        ArrayList<AdoptPost> filteredList = new ArrayList<>();
//
//        for (AdoptPost post : adoptPostsArrayList) {
//            if (post.getCatName().toLowerCase().contains(searchText) ||
//                    post.getCatLocation().toLowerCase().contains(searchText) ||
//                    post.getUsername().toLowerCase().contains(searchText) ||
//                    post.getCatDescription().toLowerCase().contains(searchText) ||
//                    post.getCatType().toLowerCase().contains(searchText) ||
//                    post.getCatBreed().toLowerCase().contains(searchText)
//            ) {
//                filteredList.add(post);
//            }
//        }
//
//        // Update the adapter's list
//        adoptPostAdapter = new AdoptPostAdapter(getActivity(), filteredList);
//        recyclerView.setAdapter(adoptPostAdapter);
//        adoptPostAdapter.notifyDataSetChanged();
//    }
//
//    private void showFilterDialog() {
//        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
//        builder.setTitle("Filter Options");
//
//        // Create a layout for the dialog
//        LinearLayout layout = new LinearLayout(getActivity());
//        layout.setOrientation(LinearLayout.VERTICAL);
//
//        // Gender filter
//        TextView genderLabel = new TextView(getActivity());
//        genderLabel.setText("Gender");
//        layout.addView(genderLabel);
//
//        CheckBox genderMale = new CheckBox(getActivity());
//        genderMale.setText("Male");
//        genderMale.setTag("Male");
//        layout.addView(genderMale);
//
//        CheckBox genderFemale = new CheckBox(getActivity());
//        genderFemale.setText("Female");
//        genderFemale.setTag("Female");
//        layout.addView(genderFemale);
//
//        CheckBox genderUnknown = new CheckBox(getActivity());
//        genderUnknown.setText("Unknown");
//        genderUnknown.setTag("Unknown");
//        layout.addView(genderUnknown);
//
//        // Age filter
//        TextView ageLabel = new TextView(getActivity());
//        ageLabel.setText("Age");
//        layout.addView(ageLabel);
//
//        CheckBox ageLessThan1 = new CheckBox(getActivity());
//        ageLessThan1.setText("Less than 1 year old");
//        ageLessThan1.setTag("Less than 1 year old");
//        layout.addView(ageLessThan1);
//
//        CheckBox ageBetween1And5 = new CheckBox(getActivity());
//        ageBetween1And5.setText("1 to 5 years old");
//        ageBetween1And5.setTag("1 to 5 years old");
//        layout.addView(ageBetween1And5);
//
//        CheckBox ageMoreThan5 = new CheckBox(getActivity());
//        ageMoreThan5.setText("More than 5 years old");
//        ageMoreThan5.setTag("More than 5 years old");
//        layout.addView(ageMoreThan5);
//
//        // Ferocious filter
//        TextView ferociousLabel = new TextView(getActivity());
//        ferociousLabel.setText("Neutured");
//        layout.addView(ferociousLabel);
//
//        CheckBox ferociousYes = new CheckBox(getActivity());
//        ferociousYes.setText("Yes");
//        ferociousYes.setTag("Yes");
//        layout.addView(ferociousYes);
//
//        CheckBox ferociousNo = new CheckBox(getActivity());
//        ferociousNo.setText("No");
//        ferociousNo.setTag("No");
//        layout.addView(ferociousNo);
//
//        // Illness filter
//        TextView illnessLabel = new TextView(getActivity());
//        illnessLabel.setText("Vaccinated");
//        layout.addView(illnessLabel);
//
//        CheckBox illnessYes = new CheckBox(getActivity());
//        illnessYes.setText("Yes");
//        illnessYes.setTag("Yes");
//        layout.addView(illnessYes);
//
//        CheckBox illnessNo = new CheckBox(getActivity());
//        illnessNo.setText("No");
//        illnessNo.setTag("No");
//        layout.addView(illnessNo);
//
//        // Injuries filter
//        TextView injuriesLabel = new TextView(getActivity());
//        injuriesLabel.setText("Dewormed");
//        layout.addView(injuriesLabel);
//
//        CheckBox injuriesYes = new CheckBox(getActivity());
//        injuriesYes.setText("Yes");
//        injuriesYes.setTag("Yes");
//        layout.addView(injuriesYes);
//
//        CheckBox injuriesNo = new CheckBox(getActivity());
//        injuriesNo.setText("No");
//        injuriesNo.setTag("No");
//        layout.addView(injuriesNo);
//
//        builder.setView(layout);
//
//        // Set apply button
//        builder.setPositiveButton("Apply", (dialog, which) -> {
//            // Collect selected options for Gender
//            selectedGender = "";
//            if (genderMale.isChecked()) selectedGender += "Male, ";
//            if (genderFemale.isChecked()) selectedGender += "Female, ";
//            if (genderUnknown.isChecked()) selectedGender += "Unknown, ";
//            if (!selectedGender.isEmpty()) selectedGender = selectedGender.substring(0, selectedGender.length() - 2); // Remove trailing comma
//
//            // Collect selected options for Age
//            selectedAge = "";
//            if (ageLessThan1.isChecked()) selectedAge += "Less than 1 year old, ";
//            if (ageBetween1And5.isChecked()) selectedAge += "1 to 5 years old, ";
//            if (ageMoreThan5.isChecked()) selectedAge += "More than 5 years old, ";
//            if (!selectedAge.isEmpty()) selectedAge = selectedAge.substring(0, selectedAge.length() - 2); // Remove trailing comma
//
//            // Collect selections for Ferocious, Illness, and Injuries
//            selectedFerocious = (ferociousYes.isChecked() ? "Yes" : "") + (ferociousNo.isChecked() ? ", No" : "");
//            selectedIllness = (illnessYes.isChecked() ? "Yes" : "") + (illnessNo.isChecked() ? ", No" : "");
//            selectedInjuries = (injuriesYes.isChecked() ? "Yes" : "") + (injuriesNo.isChecked() ? ", No" : "");
//
//            applyFilters();
//        });
//
//        builder.setNegativeButton("Cancel", null);
//        builder.show();
//    }
//
//    private void applyFilters() {
//        swipeRefreshLayout.setRefreshing(true);
//        mFirebaseFirestore.collection("cat_details")
//                .get()
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful()) {
//                        ArrayList<AdoptPost> filteredList = new ArrayList<>();
//                        for (QueryDocumentSnapshot document : task.getResult()) {
//                            AdoptPost adoptPost = document.toObject(AdoptPost.class);
//                            if (matchesFilters(adoptPost)) {
//                                filteredList.add(adoptPost);
//                            }
//                        }
//                        adoptPostsArrayList.clear();
//                        adoptPostsArrayList.addAll(filteredList);
//                        adoptPostAdapter.notifyDataSetChanged();
//                    } else {
//                        Toast.makeText(getActivity(), "Error getting documents: " + task.getException(), Toast.LENGTH_SHORT).show();
//                    }
//                    swipeRefreshLayout.setRefreshing(false);
//                });
//    }
//
////    // Method to check if the post matches the filters
////    private boolean matchesFilters(AdoptPost adoptPost) {
////        boolean match = true;
////
////        // Gender filter
////        if (!selectedGender.isEmpty()) {
////            String[] selectedGenders = selectedGender.split(", ");
////            boolean genderMatch = false;
////            for (String selectedGender : selectedGenders) {
////                if (adoptPost.getCatGender().equalsIgnoreCase(selectedGender)) {
////                    genderMatch = true;
////                    break;
////                }
////            }
////            if (!genderMatch) {
////                match = false;
////            }
////        }
////
////        // Age group filter
////        if (!selectedAge.isEmpty()) {
////            String[] selectedAges = selectedAge.split(", ");
////            boolean ageMatch = false;
////            for (String selectedAge : selectedAges) {
////                if (selectedAge.equals("Less than 1 year old") && isLessThanOneYear(adoptPost.getCatAge())) {
////                    ageMatch = true;
////                    break;
////                } else if (selectedAge.equals("1 to 5 years old") && isBetweenOneAndFiveYears(adoptPost.getCatAge())) {
////                    ageMatch = true;
////                    break;
////                } else if (selectedAge.equals("More than 5 years old") && isMoreThanFiveYears(adoptPost.getCatAge())) {
////                    ageMatch = true;
////                    break;
////                }
////            }
////            if (!ageMatch) {
////                match = false;
////            }
////        }
////
////// Ferocious filter
////        if (!selectedFerocious.isEmpty()) {
////            String[] selectedFerociousValues = selectedFerocious.split(", ");
////            boolean ferociousMatch = false;
////            for (String value : selectedFerociousValues) {
////                // Use "Yes" or "No" matching based on what you have
////                if (adoptPost.getCatFerocious().equalsIgnoreCase(value)) {
////                    ferociousMatch = true;
////                    break;
////                }
////            }
////            if (!ferociousMatch) {
////                match = false;
////            }
////        }
////
////        // Illness filter
////        if (!selectedIllness.isEmpty()) {
////            String[] selectedIllnessValues = selectedIllness.split(", ");
////            boolean illnessMatch = false;
////            for (String value : selectedIllnessValues) {
////                // Same "Yes" or "No" logic
////                if (adoptPost.getCatIllness().equalsIgnoreCase(value)) {
////                    illnessMatch = true;
////                    break;
////                }
////            }
////            if (!illnessMatch) {
////                match = false;
////            }
////        }
////
////        // Injuries filter
////        if (!selectedInjuries.isEmpty()) {
////            String[] selectedInjuriesValues = selectedInjuries.split(", ");
////            boolean injuriesMatch = false;
////            for (String value : selectedInjuriesValues) {
////                // Ensure to use the same comparison logic
////                if (adoptPost.getCatInjuries().equalsIgnoreCase(value)) {
////                    injuriesMatch = true;
////                    break;
////                }
////            }
////            if (!injuriesMatch) {
////                match = false;
////            }
////        }
////
////        return match;
////    }
//
//    private boolean matchesFilters(AdoptPost adoptPost) {
//        boolean match = true;
//
//        // Gender filter
//        if (!selectedGender.isEmpty()) {
//            String[] selectedGenders = selectedGender.split(", ");
//            boolean genderMatch = false;
//            for (String selectedGender : selectedGenders) {
//                String catGender = adoptPost.getCatGender(); // Get the cat gender
//                if (catGender != null && catGender.equalsIgnoreCase(selectedGender)) {
//                    genderMatch = true;
//                    break;
//                }
//            }
//            if (!genderMatch) {
//                match = false;
//            }
//        }
//
//        // Age group filter
//        if (!selectedAge.isEmpty()) {
//            String[] selectedAges = selectedAge.split(", ");
//            boolean ageMatch = false;
//            for (String selectedAge : selectedAges) {
//                String catAge = adoptPost.getCatAge(); // Get the cat age
//                // Check age logic safely
//                if (selectedAge.equals("Less than 1 year old") && isLessThanOneYear(catAge)) {
//                    ageMatch = true;
//                } else if (selectedAge.equals("1 to 5 years old") && isBetweenOneAndFiveYears(catAge)) {
//                    ageMatch = true;
//                } else if (selectedAge.equals("More than 5 years old") && isMoreThanFiveYears(catAge)) {
//                    ageMatch = true;
//                }
//            }
//            if (!ageMatch) {
//                match = false;
//            }
//        }
//
//        // Ferocious filter
//        if (!selectedFerocious.isEmpty()) {
//            String[] selectedFerociousValues = selectedFerocious.split(", ");
//            boolean ferociousMatch = false;
//            for (String value : selectedFerociousValues) {
//                String catFerocious = adoptPost.getCatFerocious(); // Get the ferocious status
//                if (catFerocious != null && catFerocious.equalsIgnoreCase(value)) {
//                    ferociousMatch = true;
//                    break;
//                }
//            }
//            if (!ferociousMatch) {
//                match = false;
//            }
//        }
//
//        // Illness filter
//        if (!selectedIllness.isEmpty()) {
//            String[] selectedIllnessValues = selectedIllness.split(", ");
//            boolean illnessMatch = false;
//            for (String value : selectedIllnessValues) {
//                String catIllness = adoptPost.getCatIllness(); // Get the illness status
//                if (catIllness != null && catIllness.equalsIgnoreCase(value)) {
//                    illnessMatch = true;
//                    break;
//                }
//            }
//            if (!illnessMatch) {
//                match = false;
//            }
//        }
//
//        // Injuries filter
//        if (!selectedInjuries.isEmpty()) {
//            String[] selectedInjuriesValues = selectedInjuries.split(", ");
//            boolean injuriesMatch = false;
//            for (String value : selectedInjuriesValues) {
//                String catInjuries = adoptPost.getCatInjuries(); // Get the injuries status
//                if (catInjuries != null && catInjuries.equalsIgnoreCase(value)) {
//                    injuriesMatch = true;
//                    break;
//                }
//            }
//            if (!injuriesMatch) {
//                match = false;
//            }
//        }
//
//        return match;
//    }
//    // The methods below are used to determine age groups
//    private boolean isLessThanOneYear(String age) {
//        if (age.toLowerCase().contains("month")) {
//            return true; // Any age less than 1 year will include months
//        }
//        return age.toLowerCase().contains("year") && Integer.parseInt(age.split(" ")[0]) < 1;
//    }
//
//    private boolean isBetweenOneAndFiveYears(String age) {
//        if (age.toLowerCase().contains("year")) {
//            int years = Integer.parseInt(age.split(" ")[0]);
//            return years >= 1 && years <= 5;
//        }
//        return false;
//    }
//
//    private boolean isMoreThanFiveYears(String age) {
//        if (age.toLowerCase().contains("year")) {
//            int years = Integer.parseInt(age.split(" ")[0]);
//            return years > 5;
//        }
//        return false;
//    }
//    private CheckBox[] createCheckboxGroup(String[] labels) {
//        CheckBox[] checkboxes = new CheckBox[labels.length];
//        for (int i = 0; i < labels.length; i++) {
//            checkboxes[i] = new CheckBox(getActivity());
//            checkboxes[i].setText(labels[i]);
//            checkboxes[i].setTag(labels[i]); // Set the tag for identification
//        }
//        return checkboxes;
//    }
//
//    private String getCheckedBoxValue(CheckBox[] checkboxes) {
//        StringBuilder checkedValues = new StringBuilder();
//        for (CheckBox checkBox : checkboxes) {
//            if (checkBox.isChecked()) {
//                if (checkedValues.length() > 0) {
//                    checkedValues.append(", ");
//                }
//                checkedValues.append((String) checkBox.getTag());
//            }
//        }
//        return checkedValues.toString();
//    }
//}

