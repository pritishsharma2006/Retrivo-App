package com.retrivo.models;

import java.util.HashMap;
import java.util.Map;

public class ChatSummary {
    private String chatId;
    private String otherUserId;
    private String otherUserName;
    private String lastMessage;
    private long timestamp;
    private long unreadCount;
    private Map<String, String> items = new HashMap<>(); // itemId -> itemTitle

    public ChatSummary() {}

    public String getChatId() { return chatId; }
    public void setChatId(String chatId) { this.chatId = chatId; }

    public String getOtherUserId() { return otherUserId; }
    public void setOtherUserId(String otherUserId) { this.otherUserId = otherUserId; }

    public String getOtherUserName() { return otherUserName; }
    public void setOtherUserName(String otherUserName) { this.otherUserName = otherUserName; }

    public String getLastMessage() { return lastMessage; }
    public void setLastMessage(String lastMessage) { this.lastMessage = lastMessage; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public long getUnreadCount() { return unreadCount; }
    public void setUnreadCount(long unreadCount) { this.unreadCount = unreadCount; }

    public Map<String, String> getItems() { return items; }
    public void setItems(Map<String, String> items) { this.items = items; }
}
