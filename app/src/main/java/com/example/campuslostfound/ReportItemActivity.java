
package com.example.campuslostfound;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

import java.util.Calendar;

public class ReportItemActivity extends AppCompatActivity {

    private Spinner reportTypeSpinner, categorySpinner;
    private EditText itemNameInput, descriptionInput;
    private EditText locationInput, dateInput;
    private Button submitListingButton;

    private ListingRepository listingRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_item);

        listingRepository = new ListingRepository();

        reportTypeSpinner = findViewById(R.id.reportTypeSpinner);
        categorySpinner = findViewById(R.id.categorySpinner);
        itemNameInput = findViewById(R.id.itemNameInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        locationInput = findViewById(R.id.locationInput);
        dateInput = findViewById(R.id.dateInput);
        submitListingButton = findViewById(R.id.submitListingButton);

        setupSpinners();
        String selectedType = getIntent().getStringExtra("REPORT_TYPE");

        if ("Found Item".equals(selectedType)) {
            reportTypeSpinner.setSelection(1);
        } else {
            reportTypeSpinner.setSelection(0);
        }

        dateInput.setOnClickListener(v -> openDatePicker());

        submitListingButton.setOnClickListener(v -> submitListing());
    }

    private void setupSpinners() {

        String[] reportTypes = {
                "Lost Item",
                "Found Item"
        };

        String[] categories = {
                "Select Category",
                "Electronics",
                "Books & Stationery",
                "Bags & Wallets",
                "Clothing",
                "Keys",
                "ID Cards",
                "Accessories",
                "Other"
        };

        ArrayAdapter<String> reportAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                reportTypes
        );

        reportAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        reportTypeSpinner.setAdapter(reportAdapter);

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        categoryAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        categorySpinner.setAdapter(categoryAdapter);
    }

    private void openDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String selectedDate = String.format(
                            java.util.Locale.getDefault(),
                            "%02d/%02d/%04d",
                            dayOfMonth,
                            month + 1,
                            year
                    );

                    dateInput.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.getDatePicker().setMaxDate(
                System.currentTimeMillis()
        );

        datePickerDialog.show();
    }

    private void submitListing() {

        String itemName = itemNameInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        String date = dateInput.getText().toString().trim();

        String reportType = reportTypeSpinner.getSelectedItem().toString();
        String category = categorySpinner.getSelectedItem().toString();

        if (itemName.isEmpty()) {
            itemNameInput.setError("Enter item name");
            itemNameInput.requestFocus();
            return;
        }

        if (category.equals("Select Category")) {
            Toast.makeText(this, "Please select a category",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (description.isEmpty()) {
            descriptionInput.setError("Enter item description");
            descriptionInput.requestFocus();
            return;
        }

        if (location.isEmpty()) {
            locationInput.setError("Enter item location");
            locationInput.requestFocus();
            return;
        }

        if (date.isEmpty()) {
            Toast.makeText(this, "Please select a date",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "Please login first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = FirebaseAuth.getInstance()
                .getCurrentUser().getUid();

        String status = "Active";

        Listing listing = new Listing(
                "",
                userId,
                itemName,
                description,
                category,
                location,
                date,
                "",
                status,
                reportType,
                System.currentTimeMillis()
        );

        submitListingButton.setEnabled(false);
        submitListingButton.setText("Submitting...");

        listingRepository.addListing(listing, task -> {

            submitListingButton.setEnabled(true);
            submitListingButton.setText("Submit Report");

            if (task.isSuccessful()) {

                Toast.makeText(
                        ReportItemActivity.this,
                        "Item reported successfully!",
                        Toast.LENGTH_LONG
                ).show();

                finish();

            } else {

                Toast.makeText(
                        ReportItemActivity.this,
                        "Failed to submit report: "
                                + task.getException().getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }
}
