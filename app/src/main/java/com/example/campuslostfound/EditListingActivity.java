package com.example.campuslostfound;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class EditListingActivity extends AppCompatActivity {

    private EditText editItemName, editDescription;
    private EditText editLocation, editDate;
    private Spinner editCategorySpinner;
    private Button saveChangesButton;

    private ListingRepository listingRepository;
    private Listing currentListing;

    private final String[] categories = {
            "Electronics",
            "Books & Stationery",
            "Bags & Wallets",
            "Clothing",
            "Keys",
            "ID Cards",
            "Accessories",
            "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        ThemeManager.applySavedTheme(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_listing);

        listingRepository = new ListingRepository();

        editItemName = findViewById(R.id.editItemName);
        editCategorySpinner = findViewById(R.id.editCategorySpinner);
        editDescription = findViewById(R.id.editDescription);
        editLocation = findViewById(R.id.editLocation);
        editDate = findViewById(R.id.editDate);
        saveChangesButton = findViewById(R.id.saveChangesButton);

        setupCategorySpinner();

        currentListing = (Listing) getIntent()
                .getSerializableExtra("listing");

        if (currentListing == null) {
            Toast.makeText(this, "Listing not available",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadListingData();

        editDate.setOnClickListener(v -> openDatePicker());

        saveChangesButton.setOnClickListener(v -> saveChanges());
    }

    private void setupCategorySpinner() {

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        editCategorySpinner.setAdapter(adapter);
    }

    private void loadListingData() {

        editItemName.setText(currentListing.getItemName());
        editDescription.setText(currentListing.getDescription());
        editLocation.setText(currentListing.getLocation());
        editDate.setText(currentListing.getDate());

        int position = 0;

        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(currentListing.getCategory())) {
                position = i;
                break;
            }
        }

        editCategorySpinner.setSelection(position);
    }

    private void openDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    String selectedDate = String.format(
                            java.util.Locale.getDefault(),
                            "%02d/%02d/%04d",
                            day,
                            month + 1,
                            year
                    );

                    editDate.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void saveChanges() {

        String name = editItemName.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String location = editLocation.getText().toString().trim();
        String date = editDate.getText().toString().trim();
        String category = editCategorySpinner.getSelectedItem().toString();

        if (name.isEmpty()) {
            editItemName.setError("Enter item name");
            return;
        }

        if (description.isEmpty()) {
            editDescription.setError("Enter description");
            return;
        }

        if (location.isEmpty()) {
            editLocation.setError("Enter location");
            return;
        }

        if (date.isEmpty()) {
            editDate.setError("Select date");
            return;
        }

        currentListing.setItemName(name);
        currentListing.setDescription(description);
        currentListing.setCategory(category);
        currentListing.setLocation(location);
        currentListing.setDate(date);

        saveChangesButton.setEnabled(false);
        saveChangesButton.setText("Saving...");

        listingRepository.updateListing(currentListing, task -> {

            saveChangesButton.setEnabled(true);
            saveChangesButton.setText("Save Changes");

            if (task.isSuccessful()) {

                Toast.makeText(this,
                        "Listing updated successfully!",
                        Toast.LENGTH_SHORT).show();

                finish();

            } else {

                Toast.makeText(this,
                        "Update failed: "
                                + task.getException().getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
