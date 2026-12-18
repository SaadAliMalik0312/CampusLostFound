package com.example.campuslostfound;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

public class MyListingsActivity extends AppCompatActivity {

    private LinearLayout myListingsContainer;
    private TextView myListingsMessage;

    private ListingRepository listingRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        ThemeManager.applySavedTheme(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_listings);

        myListingsContainer = findViewById(R.id.myListingsContainer);
        myListingsMessage = findViewById(R.id.myListingsMessage);

        listingRepository = new ListingRepository();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMyListings();
    }

    private void loadMyListings() {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            finish();
            return;
        }

        String userId = FirebaseAuth.getInstance()
                .getCurrentUser().getUid();

        myListingsMessage.setText("Loading your listings...");
        myListingsMessage.setVisibility(View.VISIBLE);
        myListingsContainer.removeAllViews();

        listingRepository.getMyListings(userId, task -> {

            if (task.isSuccessful()) {

                QuerySnapshot snapshot = task.getResult();

                myListingsContainer.removeAllViews();

                if (snapshot == null || snapshot.isEmpty()) {
                    myListingsMessage.setText(
                            "You haven't reported any items yet."
                    );
                    return;
                }

                myListingsMessage.setVisibility(View.GONE);

                for (DocumentSnapshot document : snapshot.getDocuments()) {

                    Listing listing = document.toObject(Listing.class);

                    if (listing != null) {
                        addListingCard(listing);
                    }
                }

            } else {

                myListingsMessage.setText(
                        "Unable to load your listings."
                );

                Toast.makeText(
                        this,
                        "Error: " + task.getException().getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void addListingCard(Listing listing) {

        int textColor = resolveColor(
                com.google.android.material.R.attr.colorOnSurface
        );

        int surfaceColor = resolveColor(
                com.google.android.material.R.attr.colorSurface
        );

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));

        GradientDrawable background = new GradientDrawable();
        background.setColor(surfaceColor);
        background.setCornerRadius(dp(14));
        background.setStroke(dp(1), textColor);

        card.setBackground(background);
        card.setElevation(dp(3));

        TextView itemName = new TextView(this);
        itemName.setText(listing.getItemName());
        itemName.setTextSize(19);
        itemName.setTypeface(null, Typeface.BOLD);
        itemName.setTextColor(textColor);

        TextView details = new TextView(this);
        details.setText(
                listing.getListingType()
                        + " • " + listing.getCategory()
                        + "\nLocation: " + listing.getLocation()
                        + "\nDate: " + listing.getDate()
                        + "\nStatus: " + listing.getStatus()
        );
        details.setTextSize(14);
        details.setTextColor(textColor);
        details.setLineSpacing(dp(5), 1f);

        card.addView(itemName);

        LinearLayout.LayoutParams detailParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        detailParams.topMargin = dp(10);
        card.addView(details, detailParams);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(android.view.Gravity.CENTER_VERTICAL);

        Button editButton = new Button(this);
        editButton.setText("Edit");

        Button deleteButton = new Button(this);
        deleteButton.setText("Delete");

        Button returnedButton = new Button(this);
        returnedButton.setText("Mark Returned");

        buttons.addView(editButton, buttonParams());
        buttons.addView(deleteButton, buttonParams());
        buttons.addView(returnedButton, buttonParams());

        LinearLayout.LayoutParams buttonLayoutParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        buttonLayoutParams.topMargin = dp(12);
        card.addView(buttons, buttonLayoutParams);

        editButton.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MyListingsActivity.this,
                    EditListingActivity.class
            );

            intent.putExtra("listing", listing);
            startActivity(intent);
        });

        deleteButton.setOnClickListener(v ->
                confirmDelete(listing)
        );

        returnedButton.setOnClickListener(v ->
                markReturned(listing)
        );

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(16);

        myListingsContainer.addView(card, cardParams);
    }

    private void confirmDelete(Listing listing) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Listing")
                .setMessage(
                        "Are you sure you want to delete "
                                + listing.getItemName() + "?"
                )
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Delete", (dialog, which) -> {

                    listingRepository.deleteListing(
                            listing.getListingId(),
                            task -> {

                                if (task.isSuccessful()) {
                                    Toast.makeText(
                                            this,
                                            "Listing deleted successfully",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    loadMyListings();

                                } else {
                                    Toast.makeText(
                                            this,
                                            "Delete failed",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }
                            }
                    );
                })
                .show();
    }

    private void markReturned(Listing listing) {

        if ("Returned".equalsIgnoreCase(listing.getStatus())) {
            Toast.makeText(
                    this,
                    "This item is already marked as returned",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        listingRepository.markAsReturned(
                listing.getListingId(),
                task -> {

                    if (task.isSuccessful()) {

                        Toast.makeText(
                                this,
                                "Item marked as returned",
                                Toast.LENGTH_SHORT
                        ).show();

                        loadMyListings();

                    } else {

                        Toast.makeText(
                                this,
                                "Status update failed",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    private LinearLayout.LayoutParams buttonParams() {

        return new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
        );
    }

    private int resolveColor(int attribute) {

        TypedValue value = new TypedValue();
        getTheme().resolveAttribute(attribute, value, true);
        return value.data;
    }

    private int dp(int value) {

        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }
}
