package com.example.campuslostfound;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ItemDetailsActivity extends AppCompatActivity {

    TextView detailListingType;
    TextView detailItemName;
    TextView detailCategory;
    TextView detailDescription;
    TextView detailLocation;
    TextView detailContactNumber;
    TextView detailDate;
    TextView detailStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        ThemeManager.applySavedTheme(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_details);

        detailListingType = findViewById(R.id.detailListingType);
        detailItemName = findViewById(R.id.detailItemName);
        detailCategory = findViewById(R.id.detailCategory);
        detailDescription = findViewById(R.id.detailDescription);
        detailLocation = findViewById(R.id.detailLocation);
        detailContactNumber = findViewById(R.id.detailContactNumber);
        detailDate = findViewById(R.id.detailDate);
        detailStatus = findViewById(R.id.detailStatus);

        String type = getIntent().getStringExtra("listingType");
        String name = getIntent().getStringExtra("itemName");
        String category = getIntent().getStringExtra("category");
        String description = getIntent().getStringExtra("description");
        String location = getIntent().getStringExtra("location");
        String contactNumber = getIntent().getStringExtra("contactNumber");
        String date = getIntent().getStringExtra("date");
        String status = getIntent().getStringExtra("status");

        if (name == null || name.isEmpty()) {
            Toast.makeText(
                    this,
                    "Listing details not available",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        detailListingType.setText(
                type == null ? "ITEM" : type.toUpperCase()
        );

        detailItemName.setText(name);
        detailCategory.setText("Category: " + safeText(category));
        detailDescription.setText("Description: " + safeText(description));
        detailLocation.setText("Location: " + safeText(location));
        detailContactNumber.setText(
                "Contact Number: " + safeText(contactNumber)
        );
        detailDate.setText("Date: " + safeText(date));
        detailStatus.setText("Status: " + safeText(status));
    }

    private String safeText(String value) {
        return value == null || value.isEmpty()
                ? "Not available"
                : value;
    }
}
