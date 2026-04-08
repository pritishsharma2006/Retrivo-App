package com.retrivo.adapters;

import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.retrivo.R;
import com.retrivo.models.ChatSummary;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RecentChatsAdapter extends RecyclerView.Adapter<RecentChatsAdapter.ViewHolder> {

    private Context context;
    private List<ChatSummary> chatList;
    private OnChatClickListener listener;

    public interface OnChatClickListener {
        void onChatClick(ChatSummary chat);
    }

    public RecentChatsAdapter(Context context, List<ChatSummary> chatList, OnChatClickListener listener) {
        this.context = context;
        this.chatList = chatList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recent_chat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChatSummary chat = chatList.get(position);
        
        // 1. COMPLETELY HIDE GHOST ROWS (Rows with missing names)
        if (chat.getOtherUserName() == null || chat.getOtherUserName().trim().isEmpty()) {
            holder.itemView.setVisibility(View.GONE);
            holder.itemView.setLayoutParams(new RecyclerView.LayoutParams(0, 0));
            return;
        } else {
            holder.itemView.setVisibility(View.VISIBLE);
            holder.itemView.setLayoutParams(new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        holder.tvName.setText(chat.getOtherUserName());
        holder.tvLastMessage.setText(chat.getLastMessage());

        // 2. DISPLAY ALL ASSOCIATED ITEM TAGS
        holder.layoutTags.removeAllViews();
        boolean hasTags = false;
        
        // Show tags from the items map
        Map<String, String> itemsMap = chat.getItems();
        if (itemsMap != null && !itemsMap.isEmpty()) {
            hasTags = true;
            for (String title : itemsMap.values()) {
                addTagView(holder.layoutTags, title);
            }
        }
        
        // Show the tag container only if tags exist
        holder.scrollTags.setVisibility(hasTags ? View.VISIBLE : View.GONE);

        // 3. FORMAT TIMESTAMP AND UNREAD COUNT
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        holder.tvTimestamp.setText(sdf.format(new Date(chat.getTimestamp())));

        if (chat.getUnreadCount() > 0) {
            holder.tvUnreadCount.setVisibility(View.VISIBLE);
            holder.tvUnreadCount.setText(String.valueOf(chat.getUnreadCount()));
            holder.tvName.setTypeface(null, Typeface.BOLD);
            holder.tvLastMessage.setTypeface(null, Typeface.BOLD);
            holder.tvLastMessage.setTextColor(ContextCompat.getColor(context, R.color.text_main));
        } else {
            holder.tvUnreadCount.setVisibility(View.GONE);
            holder.tvName.setTypeface(null, Typeface.NORMAL);
            holder.tvLastMessage.setTypeface(null, Typeface.NORMAL);
            holder.tvLastMessage.setTextColor(ContextCompat.getColor(context, R.color.text_sub));
        }
        
        holder.itemView.setOnClickListener(v -> listener.onChatClick(chat));
    }

    private void addTagView(LinearLayout parent, String title) {
        if (title == null || title.isEmpty()) return;
        
        TextView tv = new TextView(context);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 12, 0); // Horizontal spacing between multiple tags
        tv.setLayoutParams(params);
        
        tv.setText(title.toUpperCase());
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setTextColor(ContextCompat.getColor(context, R.color.white));
        tv.setBackgroundResource(R.drawable.bg_tag_blue);
        tv.setPadding(20, 6, 20, 6);
        
        parent.addView(tv);
    }

    @Override
    public int getItemCount() {
        return chatList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvLastMessage, tvTimestamp, tvUnreadCount;
        LinearLayout layoutTags;
        HorizontalScrollView scrollTags;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvLastMessage = itemView.findViewById(R.id.tvLastMessage);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
            tvUnreadCount = itemView.findViewById(R.id.tvUnreadCount);
            layoutTags = itemView.findViewById(R.id.layoutTags);
            scrollTags = itemView.findViewById(R.id.scrollTags);
        }
    }
}
