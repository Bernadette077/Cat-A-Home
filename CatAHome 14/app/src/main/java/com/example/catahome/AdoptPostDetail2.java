package com.example.catahome;

import com.example.catahome.R;
import com.google.android.gms.maps.model.LatLng;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.HashMap;
import java.util.Map;

public class AdoptPostDetail2 extends AppCompatActivity {

    private String postId;
    private String catDescription;
    private Button btnChooseLocation, btnFerociousYes, btnFerociousNo, btnInjuriesYes, btnInjuriesNo,
            btnIllYes, btnIllNo, btnPrevious, btnNext;
    private String selectedFerocious = "No", selectedInjuries = "No", selectedIll = "No";
    private TextView tvSelectedAddress;
    private EditText description;
    private ImageView btnBack;
    private FirebaseFirestore firestore;
    private static final int REQUEST_CODE_LOCATION = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adopt_post_detail2);

        firestore = FirebaseFirestore.getInstance();

        postId = getIntent().getStringExtra("postId");

        btnBack = findViewById(R.id.btn_back);
        btnPrevious = findViewById(R.id.btn_previous);
        btnNext = findViewById(R.id.btn_next);
        btnChooseLocation = findViewById(R.id.btn_choose_location);
        tvSelectedAddress = findViewById(R.id.tv_selected_address);
        btnFerociousYes = findViewById(R.id.cat_ferocious_yes);
        btnFerociousNo = findViewById(R.id.cat_ferocious_no);
        btnInjuriesYes = findViewById(R.id.cat_injuries_yes);
        btnInjuriesNo = findViewById(R.id.cat_injuries_no);
        btnIllYes = findViewById(R.id.cat_ill_yes);
        btnIllNo = findViewById(R.id.cat_ill_no);
        description = findViewById(R.id.description);

        btnBack.setOnClickListener(v -> finish());
        btnPrevious.setOnClickListener(v -> finish());

        btnChooseLocation.setOnClickListener(v -> {
            Intent intent = new Intent(this, MapsActivity.class);
            startActivityForResult(intent, REQUEST_CODE_LOCATION);
        });

        btnFerociousYes.setOnClickListener(v -> {
            selectedFerocious = "Yes";
            updateButtonColors();
        });
        btnFerociousNo.setOnClickListener(v -> {
            selectedFerocious = "No";
            updateButtonColors();
        });

        btnInjuriesYes.setOnClickListener(v -> {
            selectedInjuries = "Yes";
            updateButtonColors();
        });
        btnInjuriesNo.setOnClickListener(v -> {
            selectedInjuries = "No";
            updateButtonColors();
        });

        btnIllYes.setOnClickListener(v -> {
            selectedIll = "Yes";
            updateButtonColors();
        });
        btnIllNo.setOnClickListener(v -> {
            selectedIll = "No";
            updateButtonColors();
        });

        btnNext.setOnClickListener(v -> {
            if (isValidCatDetails()) {
                saveCatDetails();
                Intent intent = new Intent(this, AdoptPostPreview.class);
                intent.putExtra("postId", postId);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Please complete all fields!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_CODE_LOCATION) {
                LatLng location = data.getParcelableExtra("selectedLocation");
                String address = data.getStringExtra("selectedAddress");

                // Check if retrieved data is null
                if (location == null || address == null) {
                    Log.e("AdoptPostDetail2", "Received location or address is null");
                    Toast.makeText(this, "Error: Location data is invalid", Toast.LENGTH_SHORT).show();
                    return; // Exit early to prevent further issues
                }

                tvSelectedAddress.setText("Location: " + address);
            }
        }
    }

    private String getSelectedFerocious() {
        return selectedFerocious;
    }

    private String getSelectedInjuries() {
        return selectedInjuries;
    }

    private String getSelectedIllness() {
        return selectedIll;
    }

    private boolean isValidCatDetails() {
        catDescription = description.getText().toString().trim();
        String selectedLocation = tvSelectedAddress.getText().toString().trim();
        String selectedFerocious = getSelectedFerocious();
        String selectedInjuries = getSelectedInjuries();
        String selectedIllness = getSelectedIllness();

        return !catDescription.isEmpty() &&
                !selectedLocation.equals("Selected Address: None") &&
                !selectedFerocious.isEmpty() &&
                !selectedInjuries.isEmpty() &&
                !selectedIllness.isEmpty();
    }


    private void updateButtonColors() {
        btnFerociousYes.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.cream));
        btnFerociousNo.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.cream));
        btnInjuriesYes.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.cream));
        btnInjuriesNo.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.cream));
        btnIllYes.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.cream));
        btnIllNo.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.cream));

        if (selectedFerocious.equals("Yes")) {
            btnFerociousYes.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.macaroni));
        } else if (selectedFerocious.equals("No")) {
            btnFerociousNo.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.macaroni));
        }

        if (selectedInjuries.equals("Yes")) {
            btnInjuriesYes.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.macaroni));
        } else if (selectedInjuries.equals("No")) {
            btnInjuriesNo.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.macaroni));
        }

        if (selectedIll.equals("Yes")) {
            btnIllYes.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.macaroni));
        } else if (selectedIll.equals("No")) {
            btnIllNo.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.macaroni));
        }
    }

    private void saveCatDetails() {
        String description = catDescription;
        String location = tvSelectedAddress.getText().toString();
        String selectedFerocious = getSelectedFerocious();
        String selectedInjuries = getSelectedInjuries();
        String selectedIllness = getSelectedIllness();

        Map<String, Object> catDetails = new HashMap<>();
        catDetails.put("catDescription", description);
        catDetails.put("catLocation", location);
        catDetails.put("catFerocious", selectedFerocious);
        catDetails.put("catInjuries", selectedInjuries);
        catDetails.put("catIllness", selectedIllness);

        firestore.collection("cat_details").document(postId)
                .set(catDetails, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    Log.d("CatApp", "Cat details updated successfully!");
                    Toast.makeText(this, "Cat details updated successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.e("CatApp", "Failed to update cat details: " + e.getMessage());
                    Toast.makeText(this, "Failed to update cat details: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}