package com.retrivo.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.retrivo.R;
import com.retrivo.adapters.ItemsAdapter;
import com.retrivo.models.Item;
import com.retrivo.utils.Constants;
import com.retrivo.utils.FirebaseHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MyPostsActivity extends AppCompatActivity {

    RecyclerView recyclerMyPosts;
    ItemsAdapter adapter;
    List<Item> myItems = new ArrayList<>();
    ProgressBar progressBar;
    LinearLayout layoutEmpty;
    ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_posts);

        recyclerMyPosts = findViewById(R.id.recyclerMyPosts);
        progressBar = findViewById(R.id.progressBar);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        adapter = new ItemsAdapter(this, myItems, item -> {
            Intent intent = new Intent(this, ItemDetailActivity.class);
            intent.putExtra(Constants.KEY_ITEM_ID, item.getItemId());
            startActivity(intent);
        });

        recyclerMyPosts.setLayoutManager(new LinearLayoutManager(this));
        recyclerMyPosts.setAdapter(adapter);

        loadMyPosts();
    }

    private void loadMyPosts() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerMyPosts.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);

        String uid = FirebaseHelper.getCurrentUserId();

        // Simple query without orderBy to avoid Index requirement.
        FirebaseHelper.getFirestore()
                .collection(Constants.COLLECTION_ITEMS)
                .whereEqualTo("postedBy", uid)
                .addSnapshotListener((value, error) -> {
                    progressBar.setVisibility(View.GONE);

                    if (error != null) {
                        Log.e("MyPostsActivity", "Firestore Error: " + error.getMessage());
                        Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    if (value == null) return;

                    myItems.clear();
                    for (var doc : value.getDocuments()) {
                        Item item = doc.toObject(Item.class);
                        if (item != null) myItems.add(item);
                    }

                    // Sort locally
                    Collections.sort(myItems, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));

                    adapter.updateList(myItems);

                    if (myItems.isEmpty()) {
                        recyclerMyPosts.setVisibility(View.GONE);
                        layoutEmpty.setVisibility(View.VISIBLE);
                    } else {
                        recyclerMyPosts.setVisibility(View.VISIBLE);
                        layoutEmpty.setVisibility(View.GONE);
                    }
                });
    }
}