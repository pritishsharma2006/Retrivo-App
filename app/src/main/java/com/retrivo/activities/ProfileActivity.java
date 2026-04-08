package com.retrivo.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.firebase.auth.FirebaseAuth;
import com.retrivo.R;
import com.retrivo.utils.Constants;
import com.retrivo.utils.FirebaseHelper;
import com.retrivo.utils.FooterManager;
import com.retrivo.utils.ThemeManager;

public class ProfileActivity extends AppCompatActivity {

    TextView tvName, tvEmail, tvItemsPosted, tvItemsResolved;
    Button btnMyPosts, btnLogout;
    MaterialSwitch switchDarkMode;
    ImageView ivThemeIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvItemsPosted = findViewById(R.id.tvItemsPosted);
        tvItemsResolved = findViewById(R.id.tvItemsResolved);
        btnMyPosts = findViewById(R.id.btnMyPosts);
        btnLogout = findViewById(R.id.btnLogout);
        switchDarkMode = findViewById(R.id.switchDarkMode);
        ivThemeIcon = findViewById(R.id.ivThemeIcon);

        // Initialize Footer
        FooterManager.setupFooter(this);

        // Initialize Theme Toggle
        boolean isDark = ThemeManager.isDarkMode(this);
        switchDarkMode.setChecked(isDark);
        updateThemeIcon(isDark);

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            ThemeManager.setDarkMode(this, isChecked);
            updateThemeIcon(isChecked);
            recreate();
        });

        loadUserData();
        loadItemCounts();

        btnMyPosts.setOnClickListener(v -> 
                startActivity(new Intent(this, MyPostsActivity.class)));

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void updateThemeIcon(boolean isDark) {
        if (ivThemeIcon != null) {
            ivThemeIcon.setImageResource(isDark ? R.drawable.ic_moon : R.drawable.ic_sun);
        }
    }

    private void loadUserData() {
        String uid = FirebaseHelper.getCurrentUserId();
        if (uid == null) return;

        FirebaseHelper.getFirestore()
                .collection(Constants.COLLECTION_USERS)
                .document(uid)
                .addSnapshotListener((doc, error) -> {
                    if (doc != null && doc.exists()) {
                        tvName.setText(doc.getString("name"));
                        tvEmail.setText(doc.getString("email"));
                    }
                });
    }

    private void loadItemCounts() {
        String uid = FirebaseHelper.getCurrentUserId();
        if (uid == null) return;

        // Count Total Posted Items
        FirebaseHelper.getFirestore()
                .collection(Constants.COLLECTION_ITEMS)
                .whereEqualTo("postedBy", uid)
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        tvItemsPosted.setText(String.valueOf(value.size()));
                    }
                });

        // Count Resolved Items
        FirebaseHelper.getFirestore()
                .collection(Constants.COLLECTION_ITEMS)
                .whereEqualTo("postedBy", uid)
                .whereEqualTo("status", Constants.STATUS_RESOLVED)
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        tvItemsResolved.setText(String.valueOf(value.size()));
                    }
                });
    }
}
