package com.example.kejian.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** 存放本地考试信息 */
@Entity(tableName = "exam")
public class ExamEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String courseName;  // 课程名
    private long examDate;      // 考试日期 (时间戳)
    private String start;       // 开始 (如 "2026-06-23 09:00")
    private String end;         // 结束 (如 "2026-06-23 11:00")
    private String location;    // 地点


    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public long getExamDate() { return examDate; }
    public void setExamDate(long examDate) { this.examDate = examDate; }

    public String getStart() { return start; }
    public void setStart(String start) { this.start = start; }

    public String getEnd() { return end; }
    public void setEnd(String end) { this.end = end; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}
