package com.example.kejian.data.local.dao;

import androidx.room.*;

import com.example.kejian.data.local.entity.CourseEntity;

import java.util.List;

/** 课程表 Room 数据访问 */
@Dao
public interface CourseDao {

    @Insert
    void insert(CourseEntity course);

    @Insert
    void insertAll(List<CourseEntity> courses);

    @Delete
    void delete(CourseEntity course);

    @Update
    void update(CourseEntity course);

    @Query("SELECT * FROM course")
    List<CourseEntity> selectAll();

    @Query("SELECT * FROM course WHERE id = :id")
    CourseEntity selectById(long id);

    @Query("DELETE FROM course")
    void deleteAll();

}
