package com.example.kejian.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** 日期格式化与考试倒计时计算 */
public class DateUtils {

    private DateUtils() {}

    private static final SimpleDateFormat SDF_DATE = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);
    private static final SimpleDateFormat SDF_DATETIME = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA);

    public static String formatDate(long timestamp) {
        return SDF_DATE.format(new Date(timestamp));
    }

    public static String formatDateTime(long timestamp) {
        return SDF_DATETIME.format(new Date(timestamp));
    }

    /** 计算两个时间戳之间的天数 */
    public static long daysBetween(long from, long to) {
        long diff = to - from;
        return diff / (1000 * 60 * 60 * 24);
    }

    /** 考试倒计时（天数） */
    public static long examCountdown(long examTimestamp) {
        return daysBetween(System.currentTimeMillis(), examTimestamp);
    }

    /**
     * 计算当前是第几周
     * @param startDate 开学日期，格式 "yyyy-MM-dd"
     */
    public static int getCurrentWeek(String startDate) {
        try {
            Date start = SDF_DATE.parse(startDate);
            long diff = System.currentTimeMillis() - start.getTime();
            long days = diff / (1000 * 60 * 60 * 24);
            return (int) (days / 7) + 1;
        } catch (Exception e) {
            return 0;
        }
    }
}
