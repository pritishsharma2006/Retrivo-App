package com.retrivo.utils;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.retrivo.R;
import com.retrivo.activities.HomeActivity;
import com.retrivo.activities.ProfileActivity;
import com.retrivo.activities.RecentChatsActivity;
import com.retrivo.activities.ReportItemActivity;

public class FooterManager {

    public static void setupFooter(Activity activity) {
        View footerHome = activity.findViewById(R.id.footerHome);
        View footerChats = activity.findViewById(R.id.footerChats);
        View footerAdd = activity.findViewById(R.id.footerAdd);
        View footerProfile = activity.findViewById(R.id.footerProfile);
        TextView tvFooterChatBadge = activity.findViewById(R.id.tvFooterChatBadge);

        if (footerHome != null) {
            footerHome.setOnClickListener(v -> {
                if (!(activity instanceof HomeActivity)) {
                    activity.startActivity(new Intent(activity, HomeActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                    activity.overridePendingTransition(0, 0);
                }
            });
        }

        if (footerChats != null) {
            footerChats.setOnClickListener(v -> {
                if (!(activity instanceof RecentChatsActivity)) {
                    activity.startActivity(new Intent(activity, RecentChatsActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                    activity.overridePendingTransition(0, 0);
                }
            });
        }

        if (footerAdd != null) {
            footerAdd.setOnClickListener(v -> {
                if (!(activity instanceof ReportItemActivity)) {
                    activity.startActivity(new Intent(activity, ReportItemActivity.class));
                    activity.overridePendingTransition(0, 0);
                }
            });
        }

        if (footerProfile != null) {
            footerProfile.setOnClickListener(v -> {
                if (!(activity instanceof ProfileActivity)) {
                    activity.startActivity(new Intent(activity, ProfileActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                    activity.overridePendingTransition(0, 0);
                }
            });
        }

        if (tvFooterChatBadge != null) {
            listenForUnreadChats(tvFooterChatBadge);
        }
    }

    private static void listenForUnreadChats(TextView badge) {
        String currentUid = FirebaseHelper.getCurrentUserId();
        if (currentUid == null) return;

        FirebaseHelper.getDatabaseReference()
                .child("user_chats")
                .child(currentUid)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        int totalUnread = 0;
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            Long count = ds.child("unreadCount").getValue(Long.class);
                            if (count != null) {
                                totalUnread += count.intValue();
                            }
                        }

                        if (totalUnread > 0) {
                            badge.setVisibility(View.VISIBLE);
                            badge.setText(totalUnread > 99 ? "99+" : String.valueOf(totalUnread));
                        } else {
                            badge.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }
}
