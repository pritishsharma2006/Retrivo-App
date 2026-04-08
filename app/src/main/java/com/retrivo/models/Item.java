package com.retrivo.models;

public class Item {
    private String itemId;
    private String title;
    private String description;
    private String location;
    private String category;
    private String type; // "lost" or "found"
    private String status; // "active" or "resolved"
    private String postedBy; // user uid
    private String postedByName;
    private String imageBase64; // nullable
    private long timestamp;

    public Item() {} // required for Firestore

    public Item(String itemId, String title, String description, String location,
                String category, String type, String status,
                String postedBy, String postedByName, String imageBase64, long timestamp) {
        this.itemId = itemId;
        this.title = title;
        this.description = description;
        this.location = location;
        this.category = category;
        this.type = type;
        this.status = status;
        this.postedBy = postedBy;
        this.postedByName = postedByName;
        this.imageBase64 = imageBase64;
        this.timestamp = timestamp;
    }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPostedBy() { return postedBy; }
    public void setPostedBy(String postedBy) { this.postedBy = postedBy; }

    public String getPostedByName() { return postedByName; }
    public void setPostedByName(String postedByName) { this.postedByName = postedByName; }

    public String getImageBase64() { return imageBase64; }
    public void setImageBase64(String imageBase64) { this.imageBase64 = imageBase64; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}