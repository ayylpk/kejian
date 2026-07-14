package com.example.kejian.data.local.dao;

import androidx.room.*;

import com.example.kejian.data.local.entity.ExamEntity;
import com.example.kejian.data.local.entity.GradeEntity;

import java.util.List;

/** 考试 Room 数据访问 */
@Dao
public interface ExamDao {

    @Insert
    void insert(ExamEntity exam);

    @Insert
    void insertAll(List<ExamEntity> exams);

    @Delete
    void delete(ExamEntity exam);

    @Update
    void update(ExamEntity exam);

    @Query("SELECT * FROM exam")
    List<ExamEntity> selectAll();

    @Query("SELECT * FROM exam WHERE courseName LIKE '%' || :keyword || '%'")
    List<ExamEntity> searchByName(String keyword);

    @Query("DELETE FROM exam")
    void deleteAll();
}
