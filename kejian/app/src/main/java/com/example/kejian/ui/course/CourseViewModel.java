package com.example.kejian.ui.course;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.example.kejian.data.local.dao.CourseDao;
import com.example.kejian.data.local.database.AppDatabase;
import com.example.kejian.data.local.entity.CourseEntity;
import com.example.kejian.parser.ZhengfangParser;
import com.example.kejian.util.AlarmScheduler;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** 课表页 ViewModel：日常读本地 DB，导入时从 API 获取并覆盖 */
public class CourseViewModel extends AndroidViewModel {

    private final CourseDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final ZhengfangParser parser = new ZhengfangParser();

    public final MutableLiveData<List<CourseEntity>> courseList = new MutableLiveData<>();
    public final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    public final MutableLiveData<String> errorMsg = new MutableLiveData<>();

    public CourseViewModel(Application application) {
        super(application);
        dao = AppDatabase.getInstance(application).courseDao();
    }

    public void loadFromLocal() {
        isLoading.setValue(true);
        executor.execute(() -> {
            List<CourseEntity> list = dao.selectAll();
            courseList.postValue(list);
            isLoading.postValue(false);
        });
    }

    /** 更新单条课程 */
    public void update(CourseEntity course) {
        executor.execute(() -> {
            dao.update(course);
            courseList.postValue(dao.selectAll());
            AlarmScheduler.scheduleCourse(getApplication(), course);
        });
    }

    /** 删除单条课程 */
    public void delete(CourseEntity course) {
        executor.execute(() -> {
            dao.delete(course);
            courseList.postValue(dao.selectAll());
            AlarmScheduler.cancelCourse(getApplication(), course);
        });
    }
}
