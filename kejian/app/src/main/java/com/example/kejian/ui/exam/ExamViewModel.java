package com.example.kejian.ui.exam;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.example.kejian.data.local.database.AppDatabase;
import com.example.kejian.data.local.entity.ExamEntity;
import com.example.kejian.util.AlarmScheduler;
import com.example.kejian.data.local.entity.GradeEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExamViewModel extends AndroidViewModel {

    private final com.example.kejian.data.local.dao.ExamDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public final MutableLiveData<List<ExamEntity>> examList = new MutableLiveData<>();

    public ExamViewModel(Application application) {
        super(application);
        dao = AppDatabase.getInstance(application).examDao();
    }

    public void loadFromLocal() {
        executor.execute(() -> {
            examList.postValue(dao.selectAll());
        });
    }

    public void search(String keyword) {
        executor.execute(() -> {
            List<ExamEntity> result = dao.searchByName(keyword);
            examList.postValue(result);
        });
    }

    public void insert(ExamEntity exam) {
        executor.execute(() -> {
            dao.insert(exam);
            examList.postValue(dao.selectAll());
            AlarmScheduler.scheduleExam(getApplication(), exam);
        });
    }

    public void delete(ExamEntity exam) {
        executor.execute(() -> {
            dao.delete(exam);
            examList.postValue(dao.selectAll());
            AlarmScheduler.cancelExam(getApplication(), exam);
        });
    }
}
