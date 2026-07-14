package com.example.kejian.data.local.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.kejian.data.local.dao.CourseDao;
import com.example.kejian.data.local.dao.ExamDao;
import com.example.kejian.data.local.dao.GradeDao;
import com.example.kejian.data.local.dao.ReminderDao;
import com.example.kejian.data.local.entity.CourseEntity;
import com.example.kejian.data.local.entity.ExamEntity;
import com.example.kejian.data.local.entity.GradeEntity;
import com.example.kejian.data.local.entity.ReminderEntity;

/** Room 数据库单例，统一管理四个表的入口 */
@Database(
    entities = {
        CourseEntity.class,
        GradeEntity.class,
        ExamEntity.class,
        ReminderEntity.class
    },
    version = 4,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract CourseDao courseDao();
    public abstract GradeDao gradeDao();
    public abstract ExamDao examDao();
    public abstract ReminderDao reminderDao();


    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        AppDatabase.class,
                        "campus_edu.db"
                    )
                    .fallbackToDestructiveMigration()
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}
