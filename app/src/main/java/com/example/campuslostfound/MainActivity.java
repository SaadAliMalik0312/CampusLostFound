package com.example.campuslostfound;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.QuerySnapshot;

public class MainActivity extends AppCompatActivity {

    Button settingsButton;
    Button reportLostButton, reportFoundButton, myListingsButton, logoutButton;

    EditText searchItems;
    TextView listingsMessage;
    LinearLayout recentListingsContainer;

    ListingRepository listingRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        ThemeManager.applySavedTheme(this);
        SplashScreen.installSplashScreen(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listingRepository = new ListingRepository();

        settingsButton = findViewById(R.id.settingsButton);
        reportLostButton = findViewById(R.id.reportLostButton);
        reportFoundButton = findViewById(R.id.reportFoundButton);
        myListingsButton = findViewById(R.id.myListingsButton);
        logoutButton = findViewById(R.id.logoutButton);

        searchItems = findViewById(R.id.searchItems);
        listingsMessage = findViewById(R.id.listingsMessage);

        recentListingsContainer =
                findViewById(R.id.recentListingsContainer);

        reportLostButton.setOnClickListener(v ->
                openReportForm("Lost Item"));

        reportFoundButton.setOnClickListener(v ->
                openReportForm("Found Item"));

        myListingsButton.setOnClickListener(v ->
                Toast.makeText(this,
                        "My Listings screen coming soon!",
                        Toast.LENGTH_SHORT).show());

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

        loadRecentListings();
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
        listingsMessage.setText("Loading recent listings...");

        listingRepository.getRecentListings(task -> {

            if (task.isSuccessful()) {

                QuerySnapshot snapshot = task.getResult();

                recentListingsContainer.removeAllViews();

                if (snapshot == null || snapshot.isEmpty()) {

                    listingsMessage.setText(
                            "No listings available yet.\n" +
                                    "New lost and found items will appear here."
                    );

                    listingsMessage.setVisibility(View.VISIBLE);
                    return;
                }

                listingsMessage.setVisibility(View.GONE);

                for (int i = 0; i < snapshot.size(); i++) {

                    Listing listing = snapshot.getDocuments()
                            .get(i)
                            .toObject(Listing.class);

                    if (listing == null) {
                        continue;
                    }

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
                            listing.getListingType() == null
                                    ? "ITEM"
                                    : listing.getListingType().toUpperCase()
                    );

                    nameText.setText(
                            listing.getItemName()
                    );

                    categoryText.setText(
                            "Category: " + listing.getCategory()
                    );

                    locationText.setText(
                            "Location: " + listing.getLocation()
                    );

                    dateText.setText(
                            "Date: " + listing.getDate()
                    );

                    statusText.setText(
                            listing.getStatus()
                    );

                    recentListingsContainer.addView(card);
                }

            } else {

                listingsMessage.setVisibility(View.VISIBLE);

                listingsMessage.setText(
                        "Unable to load listings. Please try again."
                );

                Toast.makeText(
                        MainActivity.this,
                        "Error: " + task.getException().getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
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
