package com.example.kejian.ui.login;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kejian.R;
import com.example.kejian.data.local.database.AppDatabase;
import com.example.kejian.data.local.entity.CourseEntity;
import com.example.kejian.data.local.entity.ExamEntity;
import com.example.kejian.data.local.entity.GradeEntity;
import com.example.kejian.network.ApiClient;
import com.example.kejian.parser.ZhengfangParser;
import com.example.kejian.util.AlarmScheduler;
import com.example.kejian.util.AppConfig;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private static final String LOGIN_URL = "https://jwxs.tcu.edu.cn/";
    private static final String COURSE_URL =
            "https://jwxs.tcu.edu.cn/student/courseSelect/thisSemesterCurriculum/callback";
    private static final String GRADE_URL =
            "https://jwxs.tcu.edu.cn/student/integratedQuery/scoreQuery/156xp25oIY/allPassingScores/callback";
    private static final String EXAM_URL_BASE =
            "https://jwxs.tcu.edu.cn/student/examinationManagement/examPlan/detail";

    private boolean course = false;
    private boolean grade = false;
    private boolean exam = false;

    private WebView webView;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final ApiClient api = new ApiClient();
    private String gradeHash = "";
    private boolean autoFetched = false;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        course = getIntent().getBooleanExtra("importCourse", true);
        grade  = getIntent().getBooleanExtra("importGrade",  true);
        exam   = getIntent().getBooleanExtra("importExam",   true);

        webView = findViewById(R.id.webview_login);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setSaveFormData(true);
        webView.getSettings().setUseWideViewPort(true);
        webView.getSettings().setLoadWithOverviewMode(true);
        webView.setInitialScale(70);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return false;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                Log.i(TAG, "页面加载: " + url);
                // 登录成功自动拉数据
                if (!autoFetched && url.contains("/student/")) {
                    autoFetched = true;
                    Log.i(TAG, "检测到登录成功，自动获取数据...");
                    view.postDelayed(() -> fetchAll(), 1000);
                }
            }
        });

        webView.loadUrl(LOGIN_URL);
        Log.i(TAG, "WebView 加载登录页: " + LOGIN_URL);

        // 返回键：WebView 先回退，退到头才关闭
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                if (webView.canGoBack()) webView.goBack();
                else { setResult(Activity.RESULT_CANCELED); finish(); }
            }
        });

        findViewById(R.id.btn_done).setOnClickListener(v -> fetchAll());

        findViewById(R.id.btn_setting).setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, y, m, d) -> {
                Calendar sel = Calendar.getInstance();
                sel.set(y, m, d, 0, 0, 0);
                sel.set(Calendar.MILLISECOND, 0);
                int dow = sel.get(Calendar.DAY_OF_WEEK); // Sun=1..Sat=7
                int offset = (dow + 5) % 7;  // 周一=0 .. 周日=6
                sel.add(Calendar.DAY_OF_MONTH, -offset);
                com.example.kejian.common.constant.openingDate = sel.getTimeInMillis();
                AppConfig.saveOpeningDate(LoginActivity.this, sel.getTimeInMillis());
                Toast.makeText(this,
                    "开学日期已设为 " + new SimpleDateFormat("yyyy-MM-dd 周一", Locale.CHINA).format(sel.getTime()),
                    Toast.LENGTH_SHORT).show();
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private void fetchAll() {
        String cookies = api.dumpCookie(COURSE_URL);
        if (cookies == null || cookies.isEmpty()) {
            Toast.makeText(this, "未检测到登录状态！请先在 WebView 中登录", Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this, "正在获取数据…", Toast.LENGTH_SHORT).show();

        executor.execute(() -> {
            ZhengfangParser parser = new ZhengfangParser();
            List<CourseEntity> courses = new ArrayList<>();
            List<GradeEntity> grades = new ArrayList<>();
            List<ExamEntity> exams = new ArrayList<>();

            if (course) {
                try {
                    String json = parser.fetchCourseJson(COURSE_URL);
                    courses = parser.parseCourses(json);
                    Log.i(TAG, "课表: " + courses.size());
                } catch (Exception e) { Log.e(TAG, "课表获取失败", e); }
            }

            if (grade) {
                try {
                    if (gradeHash.isEmpty()) extractGradeHash(parser);
                    String gradeUrl = gradeHash.isEmpty() ? GRADE_URL
                        : "https://jwxs.tcu.edu.cn/student/integratedQuery/scoreQuery/" + gradeHash + "/allPassingScores/callback";
                    Log.i(TAG, "成绩URL: " + gradeUrl);
                    String json = parser.fetchCourseJson(gradeUrl);
                    grades = parser.parseGradesJson(json);
                    Log.i(TAG, "成绩: " + grades.size());
                } catch (Exception e) { Log.e(TAG, "成绩获取失败", e); }
            }

            if (exam) {
                try {
                    try {
                        String html = parser.fetchCourseJson("https://jwxs.tcu.edu.cn/student/examinationManagement/examPlan/index");
                        Log.i(TAG, "考试页面HTML前200: " + (html != null ? html.substring(0, Math.min(200, html.length())) : "null"));
                    } catch (Exception ignored) {}
                    String examUrl = EXAM_URL_BASE + "?start=2026-06-00&end=2026-08-30&_=" + System.currentTimeMillis();
                    Log.i(TAG, "考试URL: " + examUrl);
                    String json = parser.fetchCourseJson(examUrl);
                    Log.i(TAG, "考试JSON前500: " + (json != null ? json.substring(0, Math.min(500, json.length())) : "null"));
                    exams = parser.parseExamsJson(json);
                    Log.i(TAG, "考试: " + exams.size());
                } catch (Exception e) { Log.e(TAG, "考试获取失败", e); }
            }

            final int cCnt = courses.size();
            final int gCnt = grades.size();
            final int eCnt = exams.size();
            final List<CourseEntity> finalCourses = courses;
            final List<GradeEntity> finalGrades = grades;
            final List<ExamEntity> finalExams = exams;

            runOnUiThread(() -> {
                StringBuilder sb = new StringBuilder();
                if (course) sb.append("课表 ").append(cCnt).append(" 条\n");
                if (grade)  sb.append("成绩 ").append(gCnt).append(" 条\n");
                if (exam)   sb.append("考试 ").append(eCnt).append(" 条\n");
                sb.append("\n确认返回？");
                String msg = sb.toString();
                new AlertDialog.Builder(LoginActivity.this)
                    .setTitle("导入完成")
                    .setMessage(msg)
                    .setPositiveButton("确认", (d, w) ->
                        saveAllAndFinish(finalCourses, finalGrades, finalExams))
                    .setNegativeButton("取消", null)
                    .show();
            });
        });
    }

    private void saveAllAndFinish(List<CourseEntity> courses,
                                   List<GradeEntity> grades,
                                   List<ExamEntity> exams) {
        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(LoginActivity.this);
            if (courses != null && !courses.isEmpty()) {
                db.courseDao().deleteAll();
                db.courseDao().insertAll(courses);
            }
            if (grades != null && !grades.isEmpty()) {
                db.gradeDao().deleteAll();
                db.gradeDao().insertAll(grades);
            }
            if (exams != null && !exams.isEmpty()) {
                db.examDao().deleteAll();
                db.examDao().insertAll(exams);
            }
            Log.i(TAG, "全部保存完成");
            AlarmScheduler.rescheduleAllCourses(LoginActivity.this, courses);
            AlarmScheduler.rescheduleAllExams(LoginActivity.this, exams);
            runOnUiThread(() -> {
                setResult(Activity.RESULT_OK);
                finish();
            });
        });
    }

    /** 从学生首页 HTML 中提取成绩查询的 hash token */
    private void extractGradeHash(ZhengfangParser parser) {
        try {
            String html = parser.fetchCourseJson("https://jwxs.tcu.edu.cn/student/integratedQuery/scoreQuery/allPassingScores/index");
            Matcher m = Pattern.compile("scoreQuery/([a-zA-Z0-9]+)/allPassingScores").matcher(html);
            if (m.find()) {
                gradeHash = m.group(1);
                Log.i(TAG, "提取到 gradeHash: " + gradeHash);
            } else {
                Log.w(TAG, "未找到 gradeHash");
            }
        } catch (Exception e) {
            Log.e(TAG, "提取 gradeHash 失败", e);
        }
    }

}
