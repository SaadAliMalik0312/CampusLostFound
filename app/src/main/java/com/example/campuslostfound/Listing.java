package com.example.campuslostfound;

public class Listing implements java.io.Serializable {

    private String listingId;
    private String userId;
    private String itemName;
    private String description;
    private String category;
    private String location;
    private String date;
    private String imageUrl;
    private String status;
    private String listingType;
    private String contactNumber;
    private long timestamp;

    public Listing() {
        // Required empty constructor for Firebase Firestore
    }

    public Listing(String listingId, String userId, String itemName,
                   String description, String category, String location,
                   String date, String imageUrl, String status,
                   String listingType, long timestamp) {

        this.listingId = listingId;
        this.userId = userId;
        this.itemName = itemName;
        this.description = description;
        this.category = category;
        this.location = location;
        this.date = date;
        this.imageUrl = imageUrl;
        this.status = status;
        this.listingType = listingType;
        this.timestamp = timestamp;
        this.contactNumber = "";
    }

    public String getListingId() { return listingId; }
    public void setListingId(String listingId) { this.listingId = listingId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getListingType() { return listingType; }
    public void setListingType(String listingType) { this.listingType = listingType; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
