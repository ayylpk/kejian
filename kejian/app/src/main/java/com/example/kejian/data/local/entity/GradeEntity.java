package com.example.kejian.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** 存放本地成绩信息 */
@Entity(tableName = "grade")
public class GradeEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String courseName;  // 课程名
    private double score;       // 分数
    private double credit;      // 学分
    private String semester;    // 学期
    private String category;    // 类型 (期末/补考/重修)
    private double GPA;         // 绩点

    // ====== Getter / Setter ======

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }

    public double getCredit() { return credit; }
    public void setCredit(double credit) { this.credit = credit; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getGPA() { return GPA; }
    public void setGPA(double GPA) { this.GPA = GPA; }
}
