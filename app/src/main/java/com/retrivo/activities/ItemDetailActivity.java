package com.retrivo.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FieldValue;
import com.retrivo.R;
import com.retrivo.models.Item;
import com.retrivo.utils.Constants;
import com.retrivo.utils.FirebaseHelper;

public class ItemDetailActivity extends AppCompatActivity {

    ImageView ivItemImage;
    TextView tvTitle, tvType, tvStatus, tvCategory, tvDescription, tvLocation, tvPostedBy;
    MaterialButton btnChat, btnResolve, btnDelete;

    Item currentItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        initViews();
        setupToolbar();

        String itemId = getIntent().getStringExtra(Constants.KEY_ITEM_ID);
        if (itemId != null) {
            loadItem(itemId);
        } else {
            Toast.makeText(this, getString(R.string.msg_error_item_id), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        ivItemImage = findViewById(R.id.ivItemImage);
        tvTitle = findViewById(R.id.tvTitle);
        tvType = findViewById(R.id.tvType);
        tvStatus = findViewById(R.id.tvStatus);
        tvCategory = findViewById(R.id.tvCategory);
        tvDescription = findViewById(R.id.tvDescription);
        tvLocation = findViewById(R.id.tvLocation);
        tvPostedBy = findViewById(R.id.tvPostedBy);
        btnChat = findViewById(R.id.btnChat);
        btnResolve = findViewById(R.id.btnResolve);
        btnDelete = findViewById(R.id.btnDelete);

        ivItemImage.setOnClickListener(v -> {
            if (currentItem != null && currentItem.getImageBase64() != null) {
                Intent intent = new Intent(this, FullScreenImageActivity.class);
                intent.putExtra("image_base64", currentItem.getImageBase64());
                startActivity(intent);
            }
        });
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadItem(String itemId) {
        FirebaseHelper.getFirestore()
                .collection(Constants.COLLECTION_ITEMS)
                .document(itemId)
                .get()
                .addOnSuccessListener(doc -> {
                    currentItem = doc.toObject(Item.class);
                    if (currentItem != null) {
                        bindData();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, getString(R.string.msg_load_failed), Toast.LENGTH_SHORT).show());
    }

    private void bindData() {
        tvTitle.setText(currentItem.getTitle());
        tvCategory.setText(currentItem.getCategory());
        tvDescription.setText(currentItem.getDescription());
        tvLocation.setText(currentItem.getLocation());
        tvPostedBy.setText(currentItem.getPostedByName());

        tvType.setText(currentItem.getType().toUpperCase());
        
        String currentUid = FirebaseHelper.getCurrentUserId();
        boolean isOwner = currentItem.getPostedBy().equals(currentUid);

        updateStatusAndButtons(isOwner);
        loadImage();

        btnChat.setOnClickListener(v -> {
            String chatId = generateChatId(currentUid, currentItem.getPostedBy());
            Intent intent = new Intent(this, ChatActivity.class);
            intent.putExtra(Constants.KEY_CHAT_ID, chatId);
            intent.putExtra(Constants.KEY_ITEM_ID, currentItem.getItemId());
            intent.putExtra(Constants.KEY_OTHER_USER_NAME, currentItem.getPostedByName());
            startActivity(intent);
        });

        btnResolve.setOnClickListener(v -> markResolved());
        btnDelete.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void updateStatusAndButtons(boolean isOwner) {
        if (Constants.STATUS_RESOLVED.equals(currentItem.getStatus())) {
            tvStatus.setVisibility(View.VISIBLE);
            btnResolve.setVisibility(View.GONE);
            btnChat.setVisibility(View.GONE);
            btnDelete.setVisibility(isOwner ? View.VISIBLE : View.GONE);
        } else {
            tvStatus.setVisibility(View.GONE);
            btnDelete.setVisibility(View.GONE);
            if (isOwner) {
                btnResolve.setVisibility(View.VISIBLE);
                btnChat.setVisibility(View.GONE);
            } else {
                btnResolve.setVisibility(View.GONE);
                btnChat.setVisibility(View.VISIBLE);
            }
        }
    }

    private void loadImage() {
        if (currentItem.getImageBase64() != null && !currentItem.getImageBase64().isEmpty()) {
            try {
                byte[] bytes = Base64.decode(currentItem.getImageBase64(), Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                ivItemImage.setImageBitmap(bitmap);
                // We keep fitCenter or similar in XML, but can adjust here if needed
            } catch (Exception e) {
                ivItemImage.setImageResource(R.drawable.ic_launcher_background);
            }
        }
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_post_title)
                .setMessage(R.string.delete_post_message)
                .setPositiveButton("Delete", (dialog, which) -> deletePost())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deletePost() {
        btnDelete.setEnabled(false);
        FirebaseHelper.getFirestore()
                .collection(Constants.COLLECTION_ITEMS)
                .document(currentItem.getItemId())
                .delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, getString(R.string.msg_delete_success), Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to delete: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnDelete.setEnabled(true);
                });
    }

    private void markResolved() {
        btnResolve.setEnabled(false);
        FirebaseHelper.getFirestore()
                .collection(Constants.COLLECTION_ITEMS)
                .document(currentItem.getItemId())
                .update("status", Constants.STATUS_RESOLVED)
                .addOnSuccessListener(unused -> {
                    currentItem.setStatus(Constants.STATUS_RESOLVED);
                    
                    FirebaseHelper.getFirestore()
                            .collection(Constants.COLLECTION_USERS)
                            .document(FirebaseHelper.getCurrentUserId())
                            .update("itemsResolved", FieldValue.increment(1));
                    
                    Toast.makeText(this, getString(R.string.msg_resolved_success), Toast.LENGTH_SHORT).show();
                    bindData();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnResolve.setEnabled(true);
                });
    }

    private String generateChatId(String uid1, String uid2) {
        return uid1.compareTo(uid2) < 0 ? uid1 + "_" + uid2 : uid2 + "_" + uid1;
    }
}
