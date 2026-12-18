package com.example.campuslostfound;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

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

    public void getRecentListings(
            OnCompleteListener<QuerySnapshot> listener) {

        db.collection("listings")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(listener);
    }

    public void getMyListings(
            String userId,
            OnCompleteListener<QuerySnapshot> listener) {

        db.collection("listings")
                .whereEqualTo("userId", userId)
                .get()
                .addOnCompleteListener(listener);
    }


    public FirebaseFirestore getDatabase() {
        return db;
    }
}
