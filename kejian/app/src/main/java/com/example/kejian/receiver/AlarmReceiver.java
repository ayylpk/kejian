package com.example.kejian.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.example.kejian.data.local.database.AppDatabase;
import com.example.kejian.util.AlarmScheduler;
import com.example.kejian.util.NotificationHelper;

import java.util.concurrent.Executors;

/** 收闹钟广播 → 发通知；兼 BootReceiver 恢复所有闹钟 */
public class AlarmReceiver extends BroadcastReceiver {

    private static final String TAG = "AlarmReceiver";
    private static final String ACTION_ALARM = "com.example.kejian.ALARM_NOTIFY";

    @Override
    public void onReceive(Context ctx, Intent intent) {
        String action = intent.getAction();
        if (action == null) return;

        if (ACTION_ALARM.equals(action)) {
            String type  = intent.getStringExtra("type");
            String title = intent.getStringExtra("title");
            String text  = intent.getStringExtra("text");
            int id       = intent.getIntExtra("id", 0);
            if (type  == null) type  = "reminder";
            if (title == null) title = "课间提醒";
            if (text  == null) text  = "";
            NotificationHelper.notify(ctx, type, id, title, text);
            Log.i(TAG, "通知: " + title);
        } else if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            Log.i(TAG, "开机恢复闹钟…");
            Executors.newSingleThreadExecutor().execute(() -> {
                AppDatabase db = AppDatabase.getInstance(ctx.getApplicationContext());
                AlarmScheduler.rescheduleAllCourses(ctx, db.courseDao().selectAll());
                AlarmScheduler.rescheduleAllExams(ctx, db.examDao().selectAll());
                AlarmScheduler.rescheduleAllReminders(ctx, db.reminderDao().selectAll());
                Log.i(TAG, "开机恢复完成");
            });
        }
    }
}
