package com.example.catahome;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.widget.AdapterView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import com.example.catahome.Utils.IntValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;

import com.github.mikephil.charting.utils.ColorTemplate;
import com.github.mikephil.charting.utils.ViewPortHandler;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.concurrent.atomic.AtomicInteger;


public class AdminHomeFrag extends Fragment {

    private FirebaseFirestore db;
    private PieChart pieChart;
    private BarChart barChart;
    private LineChart lineChart;

    BottomNavigationView bottomNavigationView;

    public AdminHomeFrag() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_admin_home, container, false);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize bottom navigation view
        bottomNavigationView = getActivity().findViewById(R.id.bottomNav);

        // Setup spinners
        Spinner yearSpinner = view.findViewById(R.id.yearSpinner);
        Spinner catsReportedSpinner = view.findViewById(R.id.catsReportedSpinner);

        // Initialize charts
        pieChart = view.findViewById(R.id.pieChart);
        barChart = view.findViewById(R.id.barChart);
        lineChart = view.findViewById(R.id.lineChart);

        // Setup cards
        setupCards(view);

        // Setup spinners
        setupYearSpinner(yearSpinner);
        setupCatsReportedSpinner(catsReportedSpinner);

        // Set the default year (2025) in the spinners
        yearSpinner.setSelection(getYearPosition(2025));
        catsReportedSpinner.setSelection(getYearPosition(2025));

        // Fetch data for graphs
        fetchUserRegistrationTrends(2025, lineChart);
        fetchReportedCats(2025);
        fetchSuccessfulAdoptions();

        return view;
    }

    // Helper method to get the position of a year in the year list
    private int getYearPosition(int year) {
        List<String> years = generateYearList();
        return years.indexOf(String.valueOf(year));
    }

    private void setupYearSpinner(Spinner yearSpinner) {
        List<String> years = new ArrayList<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int i = currentYear - 1; i <= currentYear + 1; i++) {
            years.add(String.valueOf(i));
        }

        // Custom ArrayAdapter to handle invisible selected item
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(requireContext(), R.layout.spinner_empty_item, years) {
            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                // Use the dropdown layout for the dropdown view
                LayoutInflater inflater = LayoutInflater.from(getContext());
                convertView = inflater.inflate(R.layout.spinner_dropdown_item, parent, false);
                TextView textView = (TextView) convertView;
                textView.setText(getItem(position));
                return convertView;
            }
        };

        yearSpinner.setAdapter(adapter);

        yearSpinner.setOnItemSelectedListener(new YearSpinnerListener());
    }

    private void setupCatsReportedSpinner(Spinner catsReportedSpinner) {
        List<String> years = generateYearList();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                R.layout.spinner_empty_item, years);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);

        catsReportedSpinner.setAdapter(adapter);

        catsReportedSpinner.setOnItemSelectedListener(new YearSpinnerListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int selectedYear = Integer.parseInt((String) parent.getItemAtPosition(position));
                fetchReportedCats(selectedYear); // Fetch data for the selected year
            }
        });
    }

    private List<String> generateYearList() {
        List<String> years = new ArrayList<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int i = currentYear - 1; i <= currentYear + 1; i++) {
            years.add(String.valueOf(i));
        }
        return years;
    }

    private void setupCards(View view) {
        CardView adoptionCard = view.findViewById(R.id.adoptionCard);
        CardView manageUserCard = view.findViewById(R.id.manageUserCard);
        CardView manageContentCard = view.findViewById(R.id.manageContentCard);

        // Navigate to Adoption Fragment and update Bottom Navigation
        adoptionCard.setOnClickListener(v -> {
            navigateToFragment(new AdminAdoptFrag());
            bottomNavigationView.setSelectedItemId(R.id.menu_adoption); // Update Bottom Navigation
        });

        // Navigate to User Management Fragment and update Bottom Navigation
        manageUserCard.setOnClickListener(v -> {
            navigateToFragment(new AdminUserFrag());
            bottomNavigationView.setSelectedItemId(R.id.menu_user); // Update Bottom Navigation
        });

        // Navigate to Content Review Fragment and update Bottom Navigation
        manageContentCard.setOnClickListener(v -> {
            navigateToFragment(new AdminReviewFrag());
            bottomNavigationView.setSelectedItemId(R.id.menu_review); // Update Bottom Navigation
        });
    }

    private void navigateToFragment(Fragment fragment) {
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.main_frame_layout, fragment) // R.id.main_frame_layout is the ID of your Fragment container
                    .addToBackStack(null) // Add to back stack to allow back navigation
                    .commit();
        }
    }

    // Method to fetch data for the LineChart
    private void fetchUserRegistrationTrends(int year, LineChart lineChart) {
        db.collection("user")
                .whereGreaterThanOrEqualTo("dateCreated", new Timestamp(new GregorianCalendar(year, Calendar.JANUARY, 1).getTime()))
                .whereLessThan("dateCreated", new Timestamp(new GregorianCalendar(year + 1, Calendar.JANUARY, 1).getTime()))
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    // Initialize an array to hold counts for each month
                    int[] monthlyCounts = new int[12];

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Timestamp registrationDate = document.getTimestamp("dateCreated");
                        if (registrationDate != null) {
                            int month = registrationDate.toDate().getMonth(); // 0 = Jan, 11 = Dec
                            monthlyCounts[month]++;
                        }
                    }

                    // Prepare line chart entries
                    List<Entry> lineEntries = new ArrayList<>();
                    for (int i = 0; i < 12; i++) {
                        lineEntries.add(new Entry(i + 1, monthlyCounts[i])); // X-axis: Month (1-12), Y-axis: Count
                    }

                    LineDataSet lineDataSet = new LineDataSet(lineEntries, "Registrations in " + year);
                    lineDataSet.setColor(getResources().getColor(R.color.macaroni));
                    lineDataSet.setValueTextColor(getResources().getColor(R.color.coffee));
                    lineDataSet.setCircleColor(getResources().getColor(R.color.macaroni));
                    lineDataSet.setLineWidth(2f);
                    lineDataSet.setCircleRadius(5f);
                    lineDataSet.setDrawFilled(true);
                    Drawable gradientDrawable = ContextCompat.getDrawable(requireContext(), R.drawable.gradient_fill);
                    lineDataSet.setFillDrawable(gradientDrawable);

                    LineData lineData = new LineData(lineDataSet);
                    lineData.setValueFormatter(new ValueFormatter() {
                        @Override
                        public String getFormattedValue(float value) {
                            return String.valueOf((int) value);
                        }
                    });

                    lineChart.setData(lineData);

                    // Customize the X-axis
                    XAxis xAxis = lineChart.getXAxis();
                    xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
                    xAxis.setGranularity(1f);
                    xAxis.setLabelCount(12, true);
                    xAxis.setAxisMinimum(1);
                    xAxis.setAxisMaximum(12);
                    xAxis.setValueFormatter(new ValueFormatter() {
                        private final String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

                        @Override
                        public String getFormattedValue(float value) {
                            int index = (int) value - 1;
                            if (index >= 0 && index < months.length) {
                                return months[index];
                            } else {
                                return "";
                            }
                        }
                    });

                    // Customize the Y-axis
                    YAxis yAxisLeft = lineChart.getAxisLeft();
                    yAxisLeft.setGranularity(1f);
                    yAxisLeft.setAxisMinimum(0f);
                    yAxisLeft.setDrawGridLines(false);
                    lineChart.getAxisRight().setEnabled(false);

                    // Customize the chart
                    lineChart.getDescription().setEnabled(false);
                    lineChart.getLegend().setEnabled(false);
                    lineChart.setExtraBottomOffset(10f);
                    lineChart.setScaleEnabled(false);

                    // Refresh the chart
                    lineChart.invalidate();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(), "Failed to fetch trends for year " + year + ": " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private class YearSpinnerListener implements android.widget.AdapterView.OnItemSelectedListener {
        @Override
        public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
            int selectedYear = Integer.parseInt((String) parent.getItemAtPosition(position));
            fetchUserRegistrationTrends(selectedYear, lineChart);
        }

        @Override
        public void onNothingSelected(android.widget.AdapterView<?> parent) {
            // Handle case when nothing is selected
        }
    }

    private void fetchReportedCats(int year) {
        db.collection("cat_details")
                .whereGreaterThanOrEqualTo("timestamp", new Timestamp(new GregorianCalendar(year, Calendar.JANUARY, 1).getTime()))
                .whereLessThan("timestamp", new Timestamp(new GregorianCalendar(year + 1, Calendar.JANUARY, 1).getTime()))
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    // Initialize an array to hold counts for each month
                    int[] monthlyCounts = new int[12];

                    // Iterate through the documents
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        // Timestamp field which is "reportDate"
                        Timestamp reportDate = document.getTimestamp("timestamp");
                        if (reportDate != null) {
                            // Get the month (0 = Jan, 11 = Dec)
                            int month = reportDate.toDate().getMonth();
                            monthlyCounts[month]++;
                        }
                    }

                    // Prepare bar chart entries
                    List<BarEntry> barEntries = new ArrayList<>();
                    for (int i = 0; i < 12; i++) {
                        barEntries.add(new BarEntry(i, monthlyCounts[i]));
                    }

                    // Set up BarDataSet
                    BarDataSet barDataSet = new BarDataSet(barEntries, "");
                    barDataSet.setColor(getResources().getColor(R.color.macaroni));
                    barDataSet.setValueTextColor(getResources().getColor(R.color.coffee));

                    // Set value formatter to display integer values
                    barDataSet.setValueFormatter(new ValueFormatter() {
                        @Override
                        public String getFormattedValue(float value) {
                            // Round the value to the nearest integer and return as string
                            return String.format("%d", (int) value);
                        }
                    });

                    // Create BarData and set it to the chart
                    BarData barData = new BarData(barDataSet);
                    barChart.setData(barData);

                    // Customize the X-axis labels
                    XAxis xAxis = barChart.getXAxis();
                    xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
                    xAxis.setDrawGridLines(false);
                    xAxis.setGranularity(1f); // Ensure labels are spaced correctly

                    xAxis.setValueFormatter(new ValueFormatter() {
                        private final String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

                        @Override
                        public String getFormattedValue(float value) {
                            return months[(int) value];
                        }
                    });

                    // Customize the Y-axis
                    YAxis yAxisLeft = barChart.getAxisLeft();
                    yAxisLeft.setGranularity(1f);
                    yAxisLeft.setAxisMinimum(0f); // Start from 0
                    //yAxisLeft.setDrawGridLines(false); // Disable horizontal grid lines
                    barChart.getAxisRight().setEnabled(false); // Disable the right Y-axis
                    //barChart.getAxisLeft().setEnabled(false); // Disable the left Y-axis

                    // Remove the description label
                    barChart.getDescription().setEnabled(false);

                    // Remove the legend box
                    barChart.getLegend().setEnabled(false);

                    // Disable zooming
                    barChart.setScaleEnabled(false);

                    // Refresh the chart
                    barChart.invalidate();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getActivity(), "Failed to fetch reported cats: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }


    private void fetchSuccessfulAdoptions() {
        db.collection("user")
                .get()
                .addOnSuccessListener(usersSnapshot -> {
                    AtomicInteger successfulCount = new AtomicInteger();
                    AtomicInteger processedUsers = new AtomicInteger(0); // Counter for processed users

                    // Get the total number of users to compare when all have been processed
                    int totalUsers = usersSnapshot.getDocuments().size();

                    // Count the total number of documents in "cat_details" collection
                    db.collection("cat_details")
                            .get()
                            .addOnSuccessListener(catDetailsSnapshot -> {
                                int totalQuota = catDetailsSnapshot.size(); // Total number of cats reported in the system

                                // Iterate through each user document
                                for (DocumentSnapshot userDoc : usersSnapshot.getDocuments()) {
                                    userDoc.getReference()
                                            .collection("adopting_cat")
                                            .whereEqualTo("status", "completed")
                                            .get()
                                            .addOnSuccessListener(adoptionsSnapshot -> {
                                                // Count successful adoptions for this user
                                                if (!adoptionsSnapshot.isEmpty()) {
                                                    successfulCount.addAndGet(adoptionsSnapshot.size());
                                                }

                                                // Increment the processed user counter
                                                processedUsers.incrementAndGet();

                                                // After processing all users, update the PieChart
                                                if (processedUsers.get() == totalUsers) {
                                                    // Calculate remaining quota
                                                    int successfulAdoptions = successfulCount.get();
                                                    int remainingQuota = totalQuota - successfulAdoptions;

                                                    // Create the PieChart data
                                                    List<PieEntry> entries = new ArrayList<>();
                                                    if (successfulAdoptions > 0) {
                                                        entries.add(new PieEntry(successfulAdoptions, "Total Cats Adopted"));
                                                    }
                                                    entries.add(new PieEntry(remainingQuota, "Total Cats Reported"));

                                                    // Create a PieDataSet
                                                    PieDataSet dataSet = new PieDataSet(entries, "");

                                                    // Set custom colors for the slices using color resources
                                                    dataSet.setColors(
                                                            ContextCompat.getColor(requireContext(), R.color.macaroni), // Macaroni color for successful adoptions
                                                            ContextCompat.getColor(requireContext(), R.color.peach)    // Cream color for remaining quota
                                                    );

                                                    dataSet.setValueTextColor(Color.WHITE);
                                                    dataSet.setValueTextSize(14f);

                                                    // Create PieData with custom value formatter to show integer values only
                                                    PieData data = new PieData(dataSet);
                                                    data.setValueFormatter(new IntValueFormatter()); // Use custom formatter

                                                    // Configure the PieChart
                                                    pieChart.setData(data);
                                                    pieChart.setUsePercentValues(false); // Disable percentage display
                                                    pieChart.getDescription().setEnabled(false); // Hide description text
                                                    pieChart.setCenterTextSize(18f);
                                                    pieChart.setEntryLabelColor(R.color.coffee);
                                                    pieChart.setEntryLabelTextSize(12f);

                                                    // Refresh the chart
                                                    pieChart.invalidate();
                                                }
                                            })
                                            .addOnFailureListener(e -> {
                                                Toast.makeText(requireContext(), "Failed to fetch data for user: " + userDoc.getId(), Toast.LENGTH_SHORT).show();
                                            });
                                }
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(requireContext(), "Failed to fetch cat details data.", Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "Failed to fetch user data.", Toast.LENGTH_SHORT).show();
                });
    }

}

//    private void fetchSuccessfulAdoptions() {
//        db.collection("user")
//                .get()
//                .addOnSuccessListener(usersSnapshot -> {
//                    AtomicInteger successfulCount = new AtomicInteger();
//                    AtomicInteger processedUsers = new AtomicInteger(0); // Counter for processed users
//
//                    // Get the total number of users to compare when all have been processed
//                    int totalUsers = usersSnapshot.getDocuments().size();
//
//                    // Count the total number of documents in "cat_details" collection
//                    db.collection("cat_details")
//                            .get()
//                            .addOnSuccessListener(catDetailsSnapshot -> {
//                                int totalQuota = catDetailsSnapshot.size(); // Total number of cats reported in the system
//
//                                // Iterate through each user document
//                                for (DocumentSnapshot userDoc : usersSnapshot.getDocuments()) {
//                                    userDoc.getReference()
//                                            .collection("adopting_cat")
//                                            .whereEqualTo("status", "completed")
//                                            .get()
//                                            .addOnSuccessListener(adoptionsSnapshot -> {
//                                                // Count successful adoptions for this user
//                                                if (!adoptionsSnapshot.isEmpty()) {
//                                                    successfulCount.addAndGet(adoptionsSnapshot.size());
//                                                }
//
//                                                // Increment the processed user counter
//                                                processedUsers.incrementAndGet();
//
//                                                // After processing all users, update the PieChart
//                                                if (processedUsers.get() == totalUsers) {
//                                                    // Calculate remaining quota
//                                                    int successfulAdoptions = successfulCount.get();
//                                                    int remainingQuota = totalQuota - successfulAdoptions;
//
//                                                    // Create the PieChart data
//                                                    List<PieEntry> entries = new ArrayList<>();
//                                                    if (successfulAdoptions > 0) {
//                                                        entries.add(new PieEntry(successfulAdoptions, "Total Cats Adopted"));
//                                                    }
//                                                    entries.add(new PieEntry(remainingQuota, "Total Cats Reported"));
//
//                                                    // Create a PieDataSet
//                                                    PieDataSet dataSet = new PieDataSet(entries, "");
//
//                                                    // Set custom colors for the slices using color resources
//                                                    dataSet.setColors(
//                                                            ContextCompat.getColor(requireContext(), R.color.macaroni), // Macaroni color for successful adoptions
//                                                            ContextCompat.getColor(requireContext(), R.color.peach)    // Cream color for remaining quota
//                                                    );
//
//                                                    dataSet.setValueTextColor(Color.WHITE);
//                                                    dataSet.setValueTextSize(14f);
//
//                                                    // Create PieData with custom value formatter to show integer values only
//                                                    PieData data = new PieData(dataSet);
//                                                    data.setValueFormatter(new ValueFormatter() {
//
//                                                        public String getFormattedValue(float value, PieEntry entry, int dataSetIndex, ViewPortHandler viewPortHandler) {
//                                                            // Return integer value as a string, without decimals
//                                                            return String.valueOf((int) value); // Cast float to int to remove decimals
//                                                        }
//                                                    });
//
//                                                    // Configure the PieChart
//                                                    pieChart.setData(data);
//                                                    pieChart.setUsePercentValues(false); // Disable percentage display
//                                                    pieChart.getDescription().setEnabled(false); // Hide description text
//                                                    pieChart.setCenterTextSize(18f);
//                                                    pieChart.setEntryLabelColor(R.color.coffee);
//                                                    pieChart.setEntryLabelTextSize(12f);
//
//                                                    // Refresh the chart
//                                                    pieChart.invalidate();
//                                                }
//                                            })
//                                            .addOnFailureListener(e -> {
//                                                Toast.makeText(requireContext(), "Failed to fetch data for user: " + userDoc.getId(), Toast.LENGTH_SHORT).show();
//                                            });
//                                }
//                            })
//                            .addOnFailureListener(e -> {
//                                Toast.makeText(requireContext(), "Failed to fetch cat details data.", Toast.LENGTH_SHORT).show();
//                            });
//                })
//                .addOnFailureListener(e -> {
//                    Toast.makeText(requireContext(), "Failed to fetch user data.", Toast.LENGTH_SHORT).show();
//                });
//    }
