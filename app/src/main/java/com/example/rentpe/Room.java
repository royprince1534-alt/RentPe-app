package com.example.rentpe; // Apna package name check kar lena

import com.google.firebase.firestore.Exclude;

public class Room {
    private String rent;
    private String address;
    private String description;
    private String postedBy;
    private String imageUrl; // NAYA: Photo ka link save karne ke liye
    private String documentId;

    public Room() {
        // Khali constructor Firebase ke liye zaroori hai
    }

    public Room(String rent, String address, String description, String postedBy, String imageUrl) {
        this.rent = rent;
        this.address = address;
        this.description = description;
        this.postedBy = postedBy;
        this.imageUrl = imageUrl;
    }

    public String getRent() { return rent; }
    public String getAddress() { return address; }
    public String getDescription() { return description; }
    public String getPostedBy() { return postedBy; }

    // Photo link laane ke liye
    public String getImageUrl() { return imageUrl; }

    @Exclude
    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }
}