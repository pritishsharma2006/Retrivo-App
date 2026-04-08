package com.retrivo.utils;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.FirebaseFirestore;

public class FirebaseHelper {

    private static FirebaseAuth auth;
    private static FirebaseFirestore firestore;
    private static DatabaseReference databaseReference;

    public static FirebaseAuth getAuth() {
        if (auth == null) auth = FirebaseAuth.getInstance();
        return auth;
    }

    public static FirebaseFirestore getFirestore() {
        if (firestore == null) firestore = FirebaseFirestore.getInstance();
        return firestore;
    }

    public static DatabaseReference getDatabaseReference() {
        if (databaseReference == null)
            databaseReference = FirebaseDatabase.getInstance("https://retrivo-c3abb-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();
        return databaseReference;
    }

    public static String getCurrentUserId() {
        if (getAuth().getCurrentUser() != null)
            return getAuth().getCurrentUser().getUid();
        return null;
    }

    public static boolean isLoggedIn() {
        return getAuth().getCurrentUser() != null;
    }
}