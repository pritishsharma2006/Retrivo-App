package com.retrivo.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;
import com.retrivo.R;
import com.retrivo.adapters.ItemsAdapter;
import com.retrivo.models.Item;
import com.retrivo.utils.Constants;
import com.retrivo.utils.FirebaseHelper;
import com.retrivo.utils.FooterManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ItemsAdapter adapter;
    List<Item> allItems = new ArrayList<>();
    List<Item> filteredItems = new ArrayList<>();

    TextInputEditText etSearch;
    Chip chipAll, chipLost, chipFound;
    ProgressBar progressBar;
    LinearLayout layoutEmpty;
    CoordinatorLayout rootLayout;

    String currentFilter = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        rootLayout = findViewById(R.id.rootLayout);
        recyclerView = findViewById(R.id.recyclerView);
        etSearch = findViewById(R.id.etSearch);
        chipAll = findViewById(R.id.chipAll);
        chipLost = findViewById(R.id.chipLost);
        chipFound = findViewById(R.id.chipFound);
        progressBar = findViewById(R.id.progressBar);
        layoutEmpty = findViewById(R.id.layoutEmpty);

        // Initialize Footer
        FooterManager.setupFooter(this);

        adapter = new ItemsAdapter(this, filteredItems, item -> {
            Intent intent = new Intent(this, ItemDetailActivity.class);
            intent.putExtra(Constants.KEY_ITEM_ID, item.getItemId());
            startActivity(intent);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        chipAll.setOnClickListener(v -> {
            updateChipSelection("all");
            applyFilter();
        });
        chipLost.setOnClickListener(v -> {
            updateChipSelection(currentFilter.equals("lost") ? "all" : "lost");
            applyFilter();
        });
        chipFound.setOnClickListener(v -> {
            updateChipSelection(currentFilter.equals("found") ? "all" : "found");
            applyFilter();
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) { applyFilter(); }
            public void afterTextChanged(Editable s) {}
        });

        loadItems();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            View v = getCurrentFocus();
            if (v instanceof TextInputEditText) {
                int[] outLocation = new int[2];
                v.getLocationOnScreen(outLocation);
                float x = event.getRawX() + v.getLeft() - outLocation[0];
                float y = event.getRawY() + v.getTop() - outLocation[1];

                if (x < v.getLeft() || x > v.getRight() || y < v.getTop() || y > v.getBottom()) {
                    v.clearFocus();
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                }
            }
        }
        return super.dispatchTouchEvent(event);
    }

    private void updateChipSelection(String filter) {
        currentFilter = filter;
        chipAll.setChecked(currentFilter.equals("all"));
        chipLost.setChecked(currentFilter.equals("lost"));
        chipFound.setChecked(currentFilter.equals("found"));
    }

    private void loadItems() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);

        FirebaseHelper.getFirestore()
                .collection(Constants.COLLECTION_ITEMS)
                .addSnapshotListener((value, error) -> {
                    progressBar.setVisibility(View.GONE);

                    if (error != null) {
                        Log.e("HomeActivity", "Firestore Error: " + error.getMessage());
                        Toast.makeText(this, "Failed to load items: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        recyclerView.setVisibility(View.VISIBLE);
                        return;
                    }
                    if (value == null) return;
                    
                    allItems.clear();
                    for (var doc : value.getDocuments()) {
                        Item item = doc.toObject(Item.class);
                        if (item != null && Constants.STATUS_ACTIVE.equals(item.getStatus())) {
                            allItems.add(item);
                        }
                    }
                    
                    Collections.sort(allItems, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));

                    applyFilter();
                });
    }

    private void applyFilter() {
        String query = etSearch.getText().toString().trim().toLowerCase();
        filteredItems.clear();

        for (Item item : allItems) {
            boolean matchesFilter = currentFilter.equals("all")
                    || item.getType().equals(currentFilter);
            boolean matchesSearch = query.isEmpty()
                    || item.getTitle().toLowerCase().contains(query)
                    || item.getDescription().toLowerCase().contains(query)
                    || item.getLocation().toLowerCase().contains(query)
                    || item.getCategory().toLowerCase().contains(query);

            if (matchesFilter && matchesSearch) {
                filteredItems.add(item);
            }
        }

        adapter.updateList(filteredItems);

        if (filteredItems.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            layoutEmpty.setVisibility(View.GONE);
        }
    }
}
