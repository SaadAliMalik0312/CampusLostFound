
package com.example.campuslostfound;

import android.app.DatePickerDialog;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.InputStream;
import java.io.IOException;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

import java.util.Calendar;

public class ReportItemActivity extends AppCompatActivity {

    private Spinner reportTypeSpinner, categorySpinner;
    private EditText itemNameInput, descriptionInput;
    private EditText locationInput, dateInput;
    private EditText contactNumberInput;

    private Button submitListingButton, selectImageButton;
    private ImageView itemImagePreview;

    private Uri selectedImageUri;

    private ListingRepository listingRepository;
    private AIClassifier aiClassifier;

    private ActivityResultLauncher<String> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        ThemeManager.applySavedTheme(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_item);

        listingRepository = new ListingRepository();
        try {
            aiClassifier = new AIClassifier(this);
        } catch (IOException e) {
            Toast.makeText(
                    this,
                    "AI model could not be loaded",
                    Toast.LENGTH_LONG
            ).show();
        }

        reportTypeSpinner = findViewById(R.id.reportTypeSpinner);
        categorySpinner = findViewById(R.id.categorySpinner);

        itemNameInput = findViewById(R.id.itemNameInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        locationInput = findViewById(R.id.locationInput);
        dateInput = findViewById(R.id.dateInput);
        contactNumberInput = findViewById(R.id.contactNumberInput);

        submitListingButton = findViewById(R.id.submitListingButton);
        selectImageButton = findViewById(R.id.selectImageButton);
        itemImagePreview = findViewById(R.id.itemImagePreview);

        setupImagePicker();
        setupSpinners();

        String selectedType = getIntent().getStringExtra("REPORT_TYPE");

        if ("Found Item".equals(selectedType)) {
            reportTypeSpinner.setSelection(1);
        } else {
            reportTypeSpinner.setSelection(0);
        }

        dateInput.setOnClickListener(v -> openDatePicker());

        selectImageButton.setOnClickListener(v ->
                imagePickerLauncher.launch("image/*")
        );

        submitListingButton.setOnClickListener(v -> submitListing());
    }

    private void setupImagePicker() {

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {

                    if (uri != null) {

                        selectedImageUri = uri;

                        itemImagePreview.setImageURI(selectedImageUri);
                        itemImagePreview.setVisibility(View.VISIBLE);
                        predictImageCategory(selectedImageUri);

                        selectImageButton.setText("Change Image");

                        Toast.makeText(
                                this,
                                "Image selected successfully",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }
    private void predictImageCategory(Uri imageUri) {

        if (aiClassifier == null) {
            Toast.makeText(
                    this,
                    "AI model is not available",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        try {
            InputStream inputStream =
                    getContentResolver().openInputStream(imageUri);

            if (inputStream == null) {
                Toast.makeText(
                        this,
                        "Unable to read selected image",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();

            if (bitmap == null) {
                Toast.makeText(
                        this,
                        "Invalid image",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            String prediction = aiClassifier.classify(bitmap);

            String category = "";

            switch (prediction) {
                case "Bags":
                case "Wallet":
                    category = "Bags & Wallets";
                    break;

                case "Books":
                    category = "Books & Stationery";
                    break;

                case "Keys":
                    category = "Keys";
                    break;

                case "Mobile":
                    category = "Electronics";
                    break;
            }

            for (int i = 0; i < categorySpinner.getCount(); i++) {
                if (categorySpinner.getItemAtPosition(i)
                        .toString().equals(category)) {

                    categorySpinner.setSelection(i);
                    break;
                }
            }

            Toast.makeText(
                    this,
                    "AI Prediction: " + prediction,
                    Toast.LENGTH_LONG
            ).show();

            bitmap.recycle();

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "AI prediction failed: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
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
        String contactNumber = contactNumberInput.getText().toString().trim();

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
        if (contactNumber.isEmpty()) {
            contactNumberInput.setError("Enter contact number");
            contactNumberInput.requestFocus();
            return;
        }

        String digitsOnly = contactNumber.replaceAll("[^0-9]", "");

        if (digitsOnly.length() < 7 || digitsOnly.length() > 15) {
            contactNumberInput.setError("Enter a valid contact number");
            contactNumberInput.requestFocus();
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
        listing.setContactNumber(contactNumber);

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

                String errorMessage = task.getException() != null
                        ? task.getException().getMessage()
                        : "Unknown error";

                Toast.makeText(
                        ReportItemActivity.this,
                        "Failed to submit report: " + errorMessage,
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }
    @Override
    protected void onDestroy() {

        if (aiClassifier != null) {
            aiClassifier.close();
        }

        super.onDestroy();
    }
}
