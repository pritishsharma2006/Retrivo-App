package com.retrivo.models;

public class User {
    private String uid;
    private String name;
    private String email;
    private int itemsPosted;
    private int itemsResolved;

    public User() {}

    public User(String uid, String name, String email) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.itemsPosted = 0;
        this.itemsResolved = 0;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public int getItemsPosted() { return itemsPosted; }
    public void setItemsPosted(int itemsPosted) { this.itemsPosted = itemsPosted; }

    public int getItemsResolved() { return itemsResolved; }
    public void setItemsResolved(int itemsResolved) { this.itemsResolved = itemsResolved; }
}
