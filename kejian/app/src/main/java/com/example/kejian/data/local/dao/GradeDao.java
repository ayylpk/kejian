package com.example.kejian.data.local.dao;

import androidx.room.*;

import com.example.kejian.data.local.entity.GradeEntity;

import java.util.List;

/** 成绩 Room 数据访问 */
@Dao
public interface GradeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<GradeEntity> grades);

    @Query("DELETE FROM grade")
    void deleteAll();

    @Query("SELECT * FROM grade")
    List<GradeEntity> selectAll();

    @Query("SELECT * FROM grade WHERE courseName LIKE '%' || :keyword || '%'")
    List<GradeEntity> searchByName(String keyword);

    @Query("SELECT DISTINCT semester FROM grade ORDER BY semester DESC")
    List<String> getDistinctSemesters();

    @Query("SELECT * FROM grade WHERE semester = :semester")
    List<GradeEntity> getBySemester(String semester);

}
