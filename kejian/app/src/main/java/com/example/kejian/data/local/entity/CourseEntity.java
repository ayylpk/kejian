package com.example.kejian.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Calendar;
import java.util.List;

/** 存放本地课程表信息 */
@Entity(tableName = "course")
public class CourseEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String name;        // 课程名
    private Double credit;      // 学分
    private String teacher;     // 教师
    private String classroom;   // 教室
    private String dayOfWeek;  //上课时间
    private int classSessions;  // 开始节次
    private int continuingSession;  // 结束节次
    private long startTime;
    private long endTime;
    private String classWeek;      // 周次位图 (如 "111111111100000000000000")
    private String coursePlace;   //上课地点
    private String category;    // 类型 (必修/选修)

    // ====== Getter / Setter ======

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getCredit() {return credit; }
    public void setCredit(Double credit) { this.credit = credit; }

    public String getTeacher() { return teacher; }
    public void setTeacher(String teacher) { this.teacher = teacher; }

    public String getClassroom() { return classroom; }
    public void setClassroom(String classroom) { this.classroom = classroom; }

    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public int getClassSessions() { return classSessions; }
    public void setClassSessions(int classSessions) { this.classSessions = classSessions; }

    public int getContinuingSession() { return continuingSession; }
    public void setContinuingSession(int continuingSession) { this.continuingSession = continuingSession; }

    public String getClassWeek() { return classWeek; }
    public void setClassWeek(String classWeek) { this.classWeek = classWeek; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCoursePlace() { return coursePlace; }
    public void setCoursePlace(String coursePlace) { this.coursePlace = coursePlace; }

    public long getStartTime() { return startTime; }
    public void setStartTime(long startTime) { this.startTime = startTime; }

    public void setStartTimeByPeriod(int period) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 8);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        switch (period) {
            case 1:
                this.startTime = calendar.getTimeInMillis();
                break;
            case 3:
                calendar.set(Calendar.HOUR_OF_DAY, 10);
                calendar.set(Calendar.MINUTE, 5);
                this.startTime = calendar.getTimeInMillis();
                break;
            case 5:
                calendar.set(Calendar.HOUR_OF_DAY, 14);
                this.startTime = calendar.getTimeInMillis();
                break;
            case 7:
                calendar.set(Calendar.HOUR_OF_DAY, 16);
                this.startTime = calendar.getTimeInMillis();
                break;
            case 9:
                calendar.set(Calendar.HOUR_OF_DAY, 18);
                calendar.set(Calendar.MINUTE, 30);
                this.startTime = calendar.getTimeInMillis();
                break;
            default:
                break;
        }
    }

    public long getEndTime() { return endTime; }
    public void setEndTime(long endTime) { this.endTime = endTime; }

    public void calcEndTime() {
        this.endTime = this.startTime + 95 * 60 * 1000;
    }
}
