package com.example.campuslostfound;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.firestore.FirebaseFirestore;

public class ListingRepository {

    private final FirebaseFirestore db;

    public ListingRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public void addListing(Listing listing, OnCompleteListener<Void> listener) {

        String listingId = db.collection("listings").document().getId();

        listing.setListingId(listingId);

        db.collection("listings")
                .document(listingId)
                .set(listing)
                .addOnCompleteListener(listener);
    }

    public FirebaseFirestore getDatabase() {
        return db;
    }
}
