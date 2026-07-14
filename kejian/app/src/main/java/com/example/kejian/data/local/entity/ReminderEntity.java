package com.example.kejian.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** 存放本地自定义提醒信息 */
@Entity(tableName = "reminder")
public class ReminderEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String title;       // 标题
    private String description; // 描述
    private long datetime;      // 提醒时间 (时间戳)
    private boolean enabled;    // 是否启用

    // ====== Getter / Setter ======

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public long getDatetime() { return datetime; }
    public void setDatetime(long datetime) { this.datetime = datetime; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
