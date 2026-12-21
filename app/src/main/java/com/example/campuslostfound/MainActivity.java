package com.example.campuslostfound;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Button settingsButton;
    Button reportLostButton, reportFoundButton;
    Button myListingsButton, logoutButton;

    EditText searchItems;
    TextView listingsMessage;

    Spinner categoryFilterSpinner, typeFilterSpinner;

    LinearLayout recentListingsContainer;

    ListingRepository listingRepository;

    private final List<Listing> allListings = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        ThemeManager.applySavedTheme(this);
        SplashScreen.installSplashScreen(this);

        super.onCreate(savedInstanceState);
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {

            Intent intent = new Intent(
                    MainActivity.this,
                    LoginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
            return;
        }
        setContentView(R.layout.activity_main);

        listingRepository = new ListingRepository();

        settingsButton = findViewById(R.id.settingsButton);
        reportLostButton = findViewById(R.id.reportLostButton);
        reportFoundButton = findViewById(R.id.reportFoundButton);
        myListingsButton = findViewById(R.id.myListingsButton);
        logoutButton = findViewById(R.id.logoutButton);

        searchItems = findViewById(R.id.searchItems);
        listingsMessage = findViewById(R.id.listingsMessage);

        categoryFilterSpinner =
                findViewById(R.id.categoryFilterSpinner);

        typeFilterSpinner =
                findViewById(R.id.typeFilterSpinner);

        recentListingsContainer =
                findViewById(R.id.recentListingsContainer);

        setupFilters();

        reportLostButton.setOnClickListener(v ->
                openReportForm("Lost Item"));

        reportFoundButton.setOnClickListener(v ->
                openReportForm("Found Item"));

        myListingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    MyListingsActivity.class
            );
            startActivity(intent);
        });

        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    SettingsActivity.class
            );
            startActivity(intent);
        });

        logoutButton.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();

            Intent intent = new Intent(
                    MainActivity.this,
                    LoginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });

        searchItems.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        loadRecentListings();
    }

    private void setupFilters() {

        String[] categories = {
                "All Categories",
                "Electronics",
                "Books & Stationery",
                "Bags & Wallets",
                "Clothing",
                "Keys",
                "ID Cards",
                "Accessories",
                "Other"
        };

        String[] types = {
                "All Types",
                "Lost Item",
                "Found Item"
        };

        ArrayAdapter<String> categoryAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        categories
                );

        categoryAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        categoryFilterSpinner.setAdapter(categoryAdapter);

        ArrayAdapter<String> typeAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        types
                );

        typeAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        typeFilterSpinner.setAdapter(typeAdapter);

        categoryFilterSpinner.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {
                        applyFilters();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                }
        );

        typeFilterSpinner.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {
                        applyFilters();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                }
        );
    }

    private void openReportForm(String reportType) {

        Intent intent = new Intent(
                MainActivity.this,
                ReportItemActivity.class
        );

        intent.putExtra("REPORT_TYPE", reportType);
        startActivity(intent);
    }

    private void loadRecentListings() {

        listingsMessage.setVisibility(View.VISIBLE);
        listingsMessage.setText("Loading listings...");

        listingRepository.getRecentListings(task -> {

            if (task.isSuccessful()) {

                QuerySnapshot snapshot = task.getResult();

                allListings.clear();

                if (snapshot != null) {

                    for (int i = 0; i < snapshot.size(); i++) {

                        Listing listing = snapshot.getDocuments()
                                .get(i)
                                .toObject(Listing.class);

                        if (listing != null) {
                            allListings.add(listing);
                        }
                    }
                }

                applyFilters();

            } else {

                listingsMessage.setVisibility(View.VISIBLE);

                listingsMessage.setText(
                        "Unable to load listings. Please try again."
                );

                Toast.makeText(
                        MainActivity.this,
                        "Error loading listings",
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void applyFilters() {

        String searchText = searchItems.getText()
                .toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        String selectedCategory =
                categoryFilterSpinner.getSelectedItem() == null
                        ? "All Categories"
                        : categoryFilterSpinner.getSelectedItem().toString();

        String selectedType =
                typeFilterSpinner.getSelectedItem() == null
                        ? "All Types"
                        : typeFilterSpinner.getSelectedItem().toString();

        List<Listing> filteredListings = new ArrayList<>();

        for (Listing listing : allListings) {

            String itemName = safeText(listing.getItemName())
                    .toLowerCase(Locale.ROOT);

            String description = safeText(listing.getDescription())
                    .toLowerCase(Locale.ROOT);

            String category = safeText(listing.getCategory());

            String type = safeText(listing.getListingType());

            boolean matchesSearch =
                    searchText.isEmpty()
                            || itemName.contains(searchText)
                            || description.contains(searchText)
                            || category.toLowerCase(Locale.ROOT)
                            .contains(searchText);

            boolean matchesCategory =
                    selectedCategory.equals("All Categories")
                            || selectedCategory.equals(category);

            boolean matchesType =
                    selectedType.equals("All Types")
                            || selectedType.equals(type);

            if (matchesSearch && matchesCategory && matchesType) {
                filteredListings.add(listing);
            }
        }

        displayListings(filteredListings);
    }

    private String safeText(String value) {
        return value == null ? "" : value;
    }

    private void displayListings(List<Listing> listings) {

        // Keep the message TextView and remove only old listing cards.
        while (recentListingsContainer.getChildCount() > 1) {
            recentListingsContainer.removeViewAt(1);
        }

        if (listings.isEmpty()) {

            listingsMessage.setVisibility(View.VISIBLE);

            if (allListings.isEmpty()) {
                listingsMessage.setText(
                        "No listings available yet.\n" +
                                "New lost and found items will appear here."
                );
            } else {
                listingsMessage.setText(
                        "No matching listings found."
                );
            }

            return;
        }

        listingsMessage.setVisibility(View.GONE);

        for (Listing listing : listings) {

            View card = LayoutInflater.from(this)
                    .inflate(
                            R.layout.item_listing,
                            recentListingsContainer,
                            false
                    );

            TextView typeText =
                    card.findViewById(R.id.listingTypeText);

            TextView nameText =
                    card.findViewById(R.id.listingItemName);

            TextView categoryText =
                    card.findViewById(R.id.listingCategory);

            TextView locationText =
                    card.findViewById(R.id.listingLocation);

            TextView dateText =
                    card.findViewById(R.id.listingDate);

            TextView statusText =
                    card.findViewById(R.id.listingStatus);

            typeText.setText(
                    safeText(listing.getListingType()).toUpperCase(
                            Locale.ROOT
                    )
            );

            nameText.setText(safeText(listing.getItemName()));

            categoryText.setText(
                    "Category: " + safeText(listing.getCategory())
            );

            locationText.setText(
                    "Location: " + safeText(listing.getLocation())
            );

            dateText.setText(
                    "Date: " + safeText(listing.getDate())
            );

            statusText.setText(safeText(listing.getStatus()));
            card.setOnClickListener(v -> {

                Intent intent = new Intent(
                        MainActivity.this,
                        ItemDetailsActivity.class
                );

                intent.putExtra("listingType", listing.getListingType());
                intent.putExtra("itemName", listing.getItemName());
                intent.putExtra("category", listing.getCategory());
                intent.putExtra("description", listing.getDescription());
                intent.putExtra("location", listing.getLocation());
                intent.putExtra("date", listing.getDate());
                intent.putExtra("status", listing.getStatus());
                intent.putExtra("contactNumber", listing.getContactNumber());

                startActivity(intent);
            });
            recentListingsContainer.addView(card);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (listingRepository != null &&
                recentListingsContainer != null) {
            loadRecentListings();
        }
    }
}
