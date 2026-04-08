package com.retrivo.utils;

public class Constants {
    public static final String COLLEGE_EMAIL_DOMAIN = "@iiitn.ac.in";

    // Firestore collections
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_ITEMS = "items";

    // Realtime DB
    public static final String DB_CHATS = "chats";

    // Item types
    public static final String TYPE_LOST = "lost";
    public static final String TYPE_FOUND = "found";

    // Item status
    public static final String STATUS_ACTIVE = "active";
    public static final String STATUS_RESOLVED = "resolved";

    // Categories
    public static final String[] CATEGORIES = {
            "Phone", "Wallet", "Keys", "ID Card",
            "Bag", "Bottle", "Earphones", "Laptop", "Other"
    };

    // Intent keys
    public static final String KEY_ITEM_ID = "itemId";
    public static final String KEY_CHAT_ID = "chatId";
    public static final String KEY_OTHER_USER_NAME = "otherUserName";
}