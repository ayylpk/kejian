package com.example.kejian.util;

import android.content.Context;

public class AppConfig {
    // 用户数据（需要永久保存）
    private static final String PREF_NAME = "app_config";
    private static final String KEY_OPENING_DATE = "opening_date";

    public static void saveOpeningDate(Context context, long timestamp) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit().putLong(KEY_OPENING_DATE, timestamp).apply();
    }

    public static long getOpeningDate(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getLong(KEY_OPENING_DATE, 0L);
    }
}
