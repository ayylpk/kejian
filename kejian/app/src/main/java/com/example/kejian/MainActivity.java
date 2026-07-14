package com.example.kejian;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.splashscreen.SplashScreen;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.kejian.common.constant;
import com.example.kejian.util.AppConfig;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.kejian.util.NotificationHelper;

import java.util.Calendar;

import static com.example.kejian.common.constant.currentDayOfWeek;
import static com.example.kejian.common.constant.currentWeek;
import static com.example.kejian.common.constant.openingDate;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NotificationHelper.createChannel(this);

        // Android 13+ 运行时请求通知权限，否则通知会被静默丢弃
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }

        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()   //建立容器
            .findFragmentById(R.id.nav_host_fragment);
        NavController navController = navHost.getNavController();   //控制Fragment切换

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);     //底部导航栏
        NavigationUI.setupWithNavController(bottomNav, navController, false);


        long savedDate = AppConfig.getOpeningDate(this);
        if (savedDate != 0) {
            constant.openingDate = savedDate;
        }

        Calendar cal = Calendar.getInstance();
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        currentDayOfWeek = (dow + 5) % 7 + 1;

        if (openingDate > 0) {
            long now = System.currentTimeMillis();
            long diffDays = (now - openingDate) / (24L * 60 * 60 * 1000);
            if (diffDays < 0) diffDays = 0;
            currentWeek = (int)(diffDays / 7) + 1;
            if (currentWeek > 24) currentWeek = 24;
        }
    }
}
