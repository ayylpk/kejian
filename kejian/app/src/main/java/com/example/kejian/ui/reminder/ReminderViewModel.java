package com.example.kejian.ui.reminder;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.example.kejian.data.local.database.AppDatabase;
import com.example.kejian.data.local.entity.ReminderEntity;
import com.example.kejian.util.AlarmScheduler;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** 提醒页 ViewModel */
public class ReminderViewModel extends AndroidViewModel {

    private final com.example.kejian.data.local.dao.ReminderDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public final MutableLiveData<List<ReminderEntity>> reminderList = new MutableLiveData<>();
    public final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public ReminderViewModel(Application application) {
        super(application);
        dao = AppDatabase.getInstance(application).reminderDao();
    }

    public void loadFromLocal() {
        isLoading.setValue(true);
        executor.execute(() -> {
            reminderList.postValue(dao.selectAll());
            isLoading.postValue(false);
        });
    }

    public void insert(ReminderEntity r) {
        executor.execute(() -> {
            dao.insert(r);
            reminderList.postValue(dao.selectAll());
            AlarmScheduler.scheduleReminder(getApplication(), r);
        });
    }

    public void delete(ReminderEntity r) {
        executor.execute(() -> {
            dao.delete(r);
            reminderList.postValue(dao.selectAll());
            AlarmScheduler.cancelReminder(getApplication(), r);
        });
    }
}
