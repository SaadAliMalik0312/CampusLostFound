package com.example.campuslostfound;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.util.TypedValue;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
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

        loadMyListings();
    }

    private void loadMyListings() {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "Please login first",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String userId = FirebaseAuth.getInstance()
                .getCurrentUser().getUid();

        myListingsMessage.setText("Loading your listings...");
        myListingsMessage.setVisibility(View.VISIBLE);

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

                for (com.google.firebase.firestore.DocumentSnapshot document
                        : snapshot.getDocuments()) {

                    Listing listing = document.toObject(Listing.class);

                    if (listing == null) {
                        continue;
                    }

                    TextView itemView = new TextView(this);

                    itemView.setText(
                            listing.getItemName()
                                    + "\n"
                                    + listing.getListingType()
                                    + " • "
                                    + listing.getCategory()
                                    + "\n"
                                    + "Location: "
                                    + listing.getLocation()
                                    + "\n"
                                    + "Status: "
                                    + listing.getStatus()
                    );

                    itemView.setTextSize(15);
                    TypedValue textColor = new TypedValue();

                    getTheme().resolveAttribute(
                            com.google.android.material.R.attr.colorOnSurface,
                            textColor,
                            true
                    );

                    itemView.setTextColor(textColor.data);
                    itemView.setPadding(20, 20, 20, 20);

                    LinearLayout.LayoutParams params =
                            new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                            );

                    params.setMargins(0, 0, 0, 16);



                    myListingsContainer.addView(itemView, params);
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
}
