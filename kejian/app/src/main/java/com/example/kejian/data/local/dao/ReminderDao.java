package com.example.kejian.data.local.dao;

import androidx.room.*;

import com.example.kejian.data.local.entity.ReminderEntity;

import java.util.List;

/** 提醒 Room 数据访问 */
@Dao
public interface ReminderDao {

    @Insert
    void insert(ReminderEntity reminder);

    @Insert
    void insertAll(List<ReminderEntity> reminders);

    @Delete
    void delete(ReminderEntity reminder);

    @Update
    void update(ReminderEntity reminder);

    @Query("SELECT * FROM reminder")
    List<ReminderEntity> selectAll();

    @Query("SELECT * FROM reminder WHERE id = :id")
    ReminderEntity selectById(int id);

    @Query("DELETE FROM reminder")
    void deleteAll();
}
