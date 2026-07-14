package com.example.kejian.util;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.example.kejian.MainActivity;
import com.example.kejian.R;

/** 通知渠道 + 发送通知 */
public class NotificationHelper {

    private static final String CHANNEL_ID = "kejian_alert";
    private static final String CHANNEL_NAME = "课表提醒";

    public static void createChannel(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("课程、考试、自定义提醒");
            ch.enableVibration(true);
            mgr(ctx).createNotificationChannel(ch);
        }
    }

    /** 发通知。type: course / exam / reminder，用于区分通知 ID */
    public static void notify(Context ctx, String type, int id,
                              String title, String subtitle) {
        Intent i = new Intent(ctx, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, i,
            PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));

        NotificationCompat.Builder b = new NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .setPriority(NotificationCompat.PRIORITY_HIGH);

        // 每个 entity 一个独立通知，同类型同 id 会覆盖
        int noteId = (type.equals("course") ? 10000000 : type.equals("exam") ? 20000000 : 30000000) + id;
        mgr(ctx).notify(noteId, b.build());
    }

    private static NotificationManager mgr(Context ctx) {
        return (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
    }
}
