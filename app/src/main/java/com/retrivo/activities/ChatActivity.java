package com.retrivo.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;
import com.retrivo.R;
import com.retrivo.adapters.ChatAdapter;
import com.retrivo.models.Message;
import com.retrivo.utils.Constants;
import com.retrivo.utils.FirebaseHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatActivity extends AppCompatActivity {

    RecyclerView recyclerMessages;
    TextInputEditText etMessage;
    FloatingActionButton btnSend;
    TextView tvChatTitle, tvItemTag;
    LinearLayout layoutMessageInput;
    View layoutSuspended;

    ChatAdapter chatAdapter;
    List<Message> messageList = new ArrayList<>();

    String chatId, currentUserId, currentUserName, otherUserId, otherUserName, itemId, itemTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        initViews();
        setupToolbar();

        chatId = getIntent().getStringExtra(Constants.KEY_CHAT_ID);
        itemId = getIntent().getStringExtra(Constants.KEY_ITEM_ID);
        otherUserName = getIntent().getStringExtra(Constants.KEY_OTHER_USER_NAME);
        currentUserId = FirebaseHelper.getCurrentUserId();
        
        if (chatId == null || !chatId.contains("_")) {
            finish();
            return;
        }

        String[] ids = chatId.split("_");
        otherUserId = ids[0].equals(currentUserId) ? ids[1] : ids[0];

        tvChatTitle.setText(otherUserName != null ? otherUserName : "Chat");

        chatAdapter = new ChatAdapter(this, messageList);
        recyclerMessages.setLayoutManager(new LinearLayoutManager(this));
        recyclerMessages.setAdapter(chatAdapter);

        FirebaseHelper.getFirestore()
                .collection(Constants.COLLECTION_USERS)
                .document(currentUserId)
                .get()
                .addOnSuccessListener(doc -> {
                    currentUserName = doc.getString("name");
                    checkItemStatusAndSyncTags();
                });

        btnSend.setOnClickListener(v -> sendMessage());
        
        listenForChatSummary();
    }

    private void initViews() {
        recyclerMessages = findViewById(R.id.recyclerMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        tvChatTitle = findViewById(R.id.tvChatTitle);
        tvItemTag = findViewById(R.id.tvItemTag);
        layoutMessageInput = findViewById(R.id.layoutMessageInput);
        layoutSuspended = findViewById(R.id.layoutSuspended);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void checkItemStatusAndSyncTags() {
        if (itemId == null) {
            listenForMessages();
            return;
        }

        FirebaseHelper.getFirestore()
                .collection(Constants.COLLECTION_ITEMS)
                .document(itemId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        itemTitle = doc.getString("title");
                        String status = doc.getString("status");
                        
                        syncItemTag();

                        if (Constants.STATUS_RESOLVED.equals(status)) {
                            suspendChat();
                        } else {
                            layoutMessageInput.setVisibility(View.VISIBLE);
                            layoutSuspended.setVisibility(View.GONE);
                        }
                    }
                    listenForMessages();
                });
    }

    private void syncItemTag() {
        if (itemId == null || itemTitle == null) return;
        
        Map<String, Object> tagUpdate = new HashMap<>();
        tagUpdate.put("items/" + itemId, itemTitle);
        tagUpdate.put("chatId", chatId);
        tagUpdate.put("otherUserId", otherUserId);
        tagUpdate.put("otherUserName", otherUserName);

        FirebaseHelper.getDatabaseReference().child("user_chats").child(currentUserId).child(chatId).updateChildren(tagUpdate);
        
        Map<String, Object> receiverUpdate = new HashMap<>(tagUpdate);
        receiverUpdate.put("otherUserId", currentUserId);
        receiverUpdate.put("otherUserName", currentUserName);
        FirebaseHelper.getDatabaseReference().child("user_chats").child(otherUserId).child(chatId).updateChildren(receiverUpdate);
    }

    private void listenForChatSummary() {
        FirebaseHelper.getDatabaseReference()
                .child("user_chats")
                .child(currentUserId)
                .child(chatId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.hasChild("items")) {
                            List<String> titles = new ArrayList<>();
                            for (DataSnapshot itemSnap : snapshot.child("items").getChildren()) {
                                titles.add(itemSnap.getValue(String.class));
                            }
                            if (!titles.isEmpty()) {
                                tvItemTag.setVisibility(View.VISIBLE);
                                tvItemTag.setText("Items: " + TextUtils.join(", ", titles));
                            }
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void suspendChat() {
        layoutMessageInput.setVisibility(View.GONE);
        layoutSuspended.setVisibility(View.VISIBLE);
    }

    private void listenForMessages() {
        FirebaseHelper.getDatabaseReference()
                .child(Constants.DB_CHATS)
                .child(chatId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        messageList.clear();
                        for (DataSnapshot snap : snapshot.getChildren()) {
                            Message msg = snap.getValue(Message.class);
                            if (msg != null) messageList.add(msg);
                        }
                        chatAdapter.notifyDataSetChanged();
                        if (!messageList.isEmpty()) {
                            recyclerMessages.scrollToPosition(messageList.size() - 1);
                        }
                        resetUnreadCount();
                    }
                    @Override
                    public void onCancelled(DatabaseError error) {}
                });
    }

    private void resetUnreadCount() {
        FirebaseHelper.getDatabaseReference().child("user_chats").child(currentUserId).child(chatId).child("unreadCount").setValue(0);
    }

    private void sendMessage() {
        String text = etMessage.getText().toString().trim();
        if (text.isEmpty()) return;

        String messageId = FirebaseHelper.getDatabaseReference().child(Constants.DB_CHATS).child(chatId).push().getKey();
        Message message = new Message(messageId, currentUserId, currentUserName, text, System.currentTimeMillis());

        FirebaseHelper.getDatabaseReference().child(Constants.DB_CHATS).child(chatId).child(messageId).setValue(message)
                .addOnSuccessListener(unused -> {
                    etMessage.setText("");
                    updateChatSummaries(text);
                });
    }

    private void updateChatSummaries(String lastMsg) {
        long time = System.currentTimeMillis();
        Map<String, Object> update = new HashMap<>();
        update.put("lastMessage", lastMsg);
        update.put("timestamp", time);

        FirebaseHelper.getDatabaseReference().child("user_chats").child(currentUserId).child(chatId).updateChildren(update);
        
        update.put("unreadCount", ServerValue.increment(1));
        FirebaseHelper.getDatabaseReference().child("user_chats").child(otherUserId).child(chatId).updateChildren(update);
    }
}
