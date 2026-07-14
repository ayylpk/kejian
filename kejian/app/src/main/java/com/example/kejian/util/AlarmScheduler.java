package com.example.kejian.util;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.example.kejian.common.constant;
import com.example.kejian.data.local.entity.CourseEntity;
import com.example.kejian.data.local.entity.ExamEntity;
import com.example.kejian.data.local.entity.ReminderEntity;

import java.util.Calendar;
import java.util.List;

/** 闹钟调度：课程 / 考试 / 自定义提醒，均提前 30 分钟 */
public class AlarmScheduler {

    private static final String ACTION = "com.example.kejian.ALARM_NOTIFY";
    // requestCode 分段：课程 1000000+id*100+week、考试 2000000+id、提醒 3000000+id
    private static final int COURSE_BASE  = 1_000_000;
    private static final int EXAM_BASE    = 2_000_000;
    private static final int REMINDER_BASE = 3_000_000;
    private static final long MIN30 = 30L * 60 * 1000;

    // ==================== 课程 ====================

    /** 为一门课程设全部周次的闹钟 */
    public static void scheduleCourse(Context ctx, CourseEntity c) {
        if (constant.openingDate <= 0) return;
        String bw = c.getClassWeek();
        if (bw == null) return;
        int day;
        try { day = Integer.parseInt(c.getDayOfWeek()) - 1; }
        catch (NumberFormatException e) { return; }
        if (day < 0 || day > 6) return;

        long startMs = c.getStartTime();
        if (startMs <= 0) return;

        // 拆分时间部分
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(startMs);
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);

        for (int w = 0; w < bw.length() && w < 24; w++) {
            if (bw.charAt(w) != '1') continue;
            // 该周的星期 day（0=周一）
            cal.setTimeInMillis(constant.openingDate);
            cal.add(Calendar.DAY_OF_YEAR, w * 7 + day);
            cal.set(Calendar.HOUR_OF_DAY, hour);
            cal.set(Calendar.MINUTE, minute);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long trigger = cal.getTimeInMillis() - MIN30;
            if (trigger <= System.currentTimeMillis()) continue; // 该周已过期，跳过

            Intent intent = new Intent(ctx, com.example.kejian.receiver.AlarmReceiver.class);
            intent.setAction(ACTION);
            intent.putExtra("type", "course");
            intent.putExtra("title", c.getName());
            intent.putExtra("text", "即将开始上课");
            intent.putExtra("id", (int) c.getId());
            int code = COURSE_BASE + (int)(c.getId() % 10000) * 100 + (w + 1);
            PendingIntent pi = PendingIntent.getBroadcast(ctx, code, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            getAm(ctx).set(AlarmManager.RTC_WAKEUP, trigger, pi);
        }
    }

    /** 取消一门课程的全部闹钟 */
    public static void cancelCourse(Context ctx, CourseEntity c) {
        String bw = c.getClassWeek();
        if (bw == null) return;
        for (int w = 0; w < bw.length(); w++) {
            int code = COURSE_BASE + (int)(c.getId() % 10000) * 100 + (w + 1);
            Intent intent = new Intent(ctx, com.example.kejian.receiver.AlarmReceiver.class);
            intent.setAction(ACTION);
            PendingIntent pi = PendingIntent.getBroadcast(ctx, code, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            getAm(ctx).cancel(pi);
        }
    }

    // ==================== 考试 ====================

    public static void scheduleExam(Context ctx, ExamEntity e) {
        long trigger = e.getExamDate() - MIN30;
        if (trigger <= System.currentTimeMillis()) trigger = System.currentTimeMillis() + 2000;

        Intent intent = new Intent(ctx, com.example.kejian.receiver.AlarmReceiver.class);
        intent.setAction(ACTION);
        intent.putExtra("type", "exam");
        intent.putExtra("title", e.getCourseName());
        intent.putExtra("text", nvl(e.getLocation()) + "  即将开始考试");
        intent.putExtra("id", (int) e.getId());
        int code = EXAM_BASE + (int)(e.getId() % 100000);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, code, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        getAm(ctx).set(AlarmManager.RTC_WAKEUP, trigger, pi);
    }

    public static void cancelExam(Context ctx, ExamEntity e) {
        int code = EXAM_BASE + (int)(e.getId() % 100000);
        Intent intent = new Intent(ctx, com.example.kejian.receiver.AlarmReceiver.class);
        intent.setAction(ACTION);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, code, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        getAm(ctx).cancel(pi);
    }

    // ==================== 提醒 ====================

    public static void scheduleReminder(Context ctx, ReminderEntity r) {
        long trigger = r.getDatetime() - MIN30;
        if (trigger <= System.currentTimeMillis()) trigger = System.currentTimeMillis() + 2000;

        Intent intent = new Intent(ctx, com.example.kejian.receiver.AlarmReceiver.class);
        intent.setAction(ACTION);
        intent.putExtra("type", "reminder");
        intent.putExtra("title", r.getTitle());
        intent.putExtra("text", nvl(r.getDescription()));
        intent.putExtra("id", (int) r.getId());
        int code = REMINDER_BASE + (int)(r.getId() % 100000);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, code, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        getAm(ctx).set(AlarmManager.RTC_WAKEUP, trigger, pi);
    }

    public static void cancelReminder(Context ctx, ReminderEntity r) {
        int code = REMINDER_BASE + (int)(r.getId() % 100000);
        Intent intent = new Intent(ctx, com.example.kejian.receiver.AlarmReceiver.class);
        intent.setAction(ACTION);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, code, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        getAm(ctx).cancel(pi);
    }

    // ==================== 批量恢复（Boot / 导入后） ====================

    public static void rescheduleAllCourses(Context ctx, List<CourseEntity> courses) {
        for (CourseEntity c : courses) { cancelCourse(ctx, c); scheduleCourse(ctx, c); }
    }

    public static void rescheduleAllExams(Context ctx, List<ExamEntity> exams) {
        for (ExamEntity e : exams) { cancelExam(ctx, e); scheduleExam(ctx, e); }
    }

    public static void rescheduleAllReminders(Context ctx, List<ReminderEntity> reminders) {
        for (ReminderEntity r : reminders) {
            cancelReminder(ctx, r);
            scheduleReminder(ctx, r);
        }
    }

    // ==================== 工具 ====================

    private static AlarmManager getAm(Context ctx) {
        return (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
    }
    private static String nvl(String s) { return s == null ? "" : s; }
}
