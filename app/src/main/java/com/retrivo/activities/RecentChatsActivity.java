package com.retrivo.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.retrivo.R;
import com.retrivo.adapters.RecentChatsAdapter;
import com.retrivo.models.ChatSummary;
import com.retrivo.utils.Constants;
import com.retrivo.utils.FirebaseHelper;
import com.retrivo.utils.FooterManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RecentChatsActivity extends AppCompatActivity {

    RecyclerView recyclerRecentChats;
    RecentChatsAdapter adapter;
    List<ChatSummary> chatList = new ArrayList<>();
    ProgressBar progressBar;
    LinearLayout layoutEmpty;
    ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recent_chats);

        recyclerRecentChats = findViewById(R.id.recyclerRecentChats);
        progressBar = findViewById(R.id.progressBar);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        btnBack = findViewById(R.id.btnBack);

        // Initialize Footer
        FooterManager.setupFooter(this);

        btnBack.setOnClickListener(v -> finish());

        adapter = new RecentChatsAdapter(this, chatList, chat -> {
            Intent intent = new Intent(this, ChatActivity.class);
            intent.putExtra(Constants.KEY_CHAT_ID, chat.getChatId());
            intent.putExtra(Constants.KEY_OTHER_USER_NAME, chat.getOtherUserName());
            startActivity(intent);
        });

        recyclerRecentChats.setLayoutManager(new LinearLayoutManager(this));
        recyclerRecentChats.setAdapter(adapter);

        loadRecentChats();
    }

    private void loadRecentChats() {
        progressBar.setVisibility(View.VISIBLE);
        layoutEmpty.setVisibility(View.GONE);
        
        String currentUid = FirebaseHelper.getCurrentUserId();
        
        FirebaseHelper.getDatabaseReference()
                .child("user_chats")
                .child(currentUid)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        progressBar.setVisibility(View.GONE);
                        chatList.clear();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            ChatSummary chat = ds.getValue(ChatSummary.class);
                            if (chat != null) {
                                chatList.add(chat);
                            }
                        }
                        
                        Collections.sort(chatList, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));
                        adapter.notifyDataSetChanged();
                        
                        if (chatList.isEmpty()) {
                            layoutEmpty.setVisibility(View.VISIBLE);
                        } else {
                            layoutEmpty.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressBar.setVisibility(View.GONE);
                    }
                });
    }
}
