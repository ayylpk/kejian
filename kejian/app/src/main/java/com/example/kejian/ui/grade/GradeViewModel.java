package com.example.kejian.ui.grade;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.example.kejian.data.local.database.AppDatabase;
import com.example.kejian.data.local.entity.GradeEntity;
import com.example.kejian.network.ApiClient;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GradeViewModel extends AndroidViewModel {

    private final com.example.kejian.data.local.dao.GradeDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public final MutableLiveData<List<GradeEntity>> gradeList = new MutableLiveData<>();
    public final MutableLiveData<List<String>> semesters = new MutableLiveData<>();

    private List<GradeEntity> allGrades;

    public GradeViewModel(Application application) {
        super(application);
        dao = AppDatabase.getInstance(application).gradeDao();
    }

    public void loadFromLocal() {
        executor.execute(() -> {
            allGrades = dao.selectAll();
            gradeList.postValue(allGrades);
            semesters.postValue(dao.getDistinctSemesters());
        });
    }

    public void search(String keyword) {
        executor.execute(() -> {
            List<GradeEntity> result = dao.searchByName(keyword);
            gradeList.postValue(result);
        });
    }

    /// 按学期筛选 → 搜索失效
    public void filterBySemester(String semester) {
        executor.execute(() -> {
            gradeList.postValue(dao.getBySemester(semester));
        });
    }


    public void reset() {
        gradeList.postValue(allGrades);
    }

}
