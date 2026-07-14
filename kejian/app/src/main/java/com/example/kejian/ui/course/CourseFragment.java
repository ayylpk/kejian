package com.example.kejian.ui.course;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Date;
import java.util.function.Consumer;

import androidx.appcompat.app.AlertDialog;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.GestureDetectorCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kejian.R;
import com.example.kejian.common.constant;
import com.example.kejian.util.AppConfig;
import com.example.kejian.data.local.entity.CourseEntity;
import com.example.kejian.ui.login.LoginActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CourseFragment extends Fragment {

    private CourseViewModel    viewModel;
    private int                currentWeek = constant.currentWeek;
    private List<CourseEntity> allCourses = new ArrayList<>();
    private TextView           tvWeekTitle;
    private ScheduleAdapter    adapter;
    private GestureDetectorCompat gestureDetector;
    private RecyclerView       rvSchedule;

    @Override public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(this).get(CourseViewModel.class);
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = i.inflate(R.layout.fragment_course, container, false);

        tvWeekTitle = root.findViewById(R.id.tv_week_title);
        tvWeekTitle.setText("第 " + currentWeek + " 周");

        // 高亮今天
        int[] dayIds = {R.id.day_1, R.id.day_2, R.id.day_3, R.id.day_4, R.id.day_5, R.id.day_6, R.id.day_7};
        int dow = constant.currentDayOfWeek;
        if (dow >= 1 && dow <= 7) {
            View todayOval = root.findViewById(dayIds[dow - 1]);
            todayOval.setBackgroundResource(R.drawable.bg_day_oval_today);
            ((TextView) todayOval).setTextColor(0xFFFFFFFF);
        }

        // RecyclerView — 7列网格
        rvSchedule = root.findViewById(R.id.rv_schedule);
        rvSchedule.setLayoutManager(new GridLayoutManager(getContext(), 7));
        adapter = new ScheduleAdapter(getResources().getDisplayMetrics().density);
        rvSchedule.setAdapter(adapter);

        adapter.setOnCourseClickListener(course -> showCourseDetail(course));

        // 根据 RecyclerView 实际高度动态计算每格高度
        rvSchedule.addOnLayoutChangeListener((v, left, top, right, bottom,
                                      oldLeft, oldTop, oldRight, oldBottom) -> {
            int h = bottom - top;
            if (h > 0) adapter.setCellHeight(h / 5);
        });

        // 左右滑动切换周次（GestureDetector，不干扰 RecyclerView 滚动）
        gestureDetector = new GestureDetectorCompat(getContext(),
            new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onFling(@Nullable MotionEvent e1, @NonNull MotionEvent e2,
                                       float vx, float vy) {
                    if (e1 == null) return false;
                    float dx = e2.getX() - e1.getX();
                    if (Math.abs(dx) > 50 * getResources().getDisplayMetrics().density) {
                        changeWeek(dx > 0 ? -1 : 1);
                        return true;
                    }
                    return false;
                }
            });
        rvSchedule.setOnTouchListener((v, event) -> gestureDetector.onTouchEvent(event));

        root.findViewById(R.id.btn_prev_week).setOnClickListener(v -> changeWeek(-1));
        root.findViewById(R.id.btn_next_week).setOnClickListener(v -> changeWeek(1));

        // 设置开学日期
        root.findViewById(R.id.btn_setting).setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(requireActivity(), (view, y, m, d) -> {
                Calendar sel = Calendar.getInstance();
                sel.set(y, m, d, 0, 0, 0);
                sel.set(Calendar.MILLISECOND, 0);
                int sdow = sel.get(Calendar.DAY_OF_WEEK);
                int offset = (sdow + 5) % 7;
                sel.add(Calendar.DAY_OF_MONTH, -offset);
                constant.openingDate = sel.getTimeInMillis();
                AppConfig.saveOpeningDate(getContext(), sel.getTimeInMillis());
                Toast.makeText(getContext(),
                    "开学日期: " + new SimpleDateFormat("yyyy-MM-dd 周一", Locale.CHINA).format(sel.getTime()),
                    Toast.LENGTH_SHORT).show();
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        root.findViewById(R.id.btn_import).setOnClickListener(v -> {
            if (Boolean.TRUE.equals(viewModel.isLoading.getValue())) return;
            // 选择要导入的类型
            boolean[] sel = {true, true, true}; // course, grade, exam
            new AlertDialog.Builder(requireActivity())
                .setTitle("选择导入内容")
                .setMultiChoiceItems(new String[]{"课表", "成绩", "考试"}, sel,
                    (d, idx, checked) -> sel[idx] = checked)
                .setPositiveButton("开始导入", (d, w) -> {
                    Intent intent = new Intent(getContext(), LoginActivity.class);
                    intent.putExtra("importCourse", sel[0]);
                    intent.putExtra("importGrade",  sel[1]);
                    intent.putExtra("importExam",   sel[2]);
                    startActivityForResult(intent, 100);
                })
                .setNegativeButton("取消", null)
                .show();
        });

        viewModel.courseList.observe(getViewLifecycleOwner(), courses -> {
            allCourses = (courses != null) ? courses : new ArrayList<>();
            adapter.setCourses(allCourses, currentWeek);
        });
        viewModel.errorMsg.observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty())
                Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
        });

        viewModel.loadFromLocal();
        return root;
    }

    private void showCourseDetail(CourseEntity c) {
        if (getActivity() == null || getActivity().isFinishing()) return;

        View dlg = LayoutInflater.from(getContext())
            .inflate(R.layout.dialog_course_detail, null);

        EditText etName     = dlg.findViewById(R.id.et_name);
        EditText etTeacher  = dlg.findViewById(R.id.et_teacher);
        EditText etTime     = dlg.findViewById(R.id.et_time);
        EditText etPlace    = dlg.findViewById(R.id.et_place);
        EditText etCategory = dlg.findViewById(R.id.et_category);
        EditText etWeeks    = dlg.findViewById(R.id.et_weeks);

        etName.setText(nvl(c.getName()));
        etTeacher.setText(nvl(c.getTeacher()));
        etTime.setText(formatTime(c));
        etPlace.setText((nvl(c.getCoursePlace()) + " " + nvl(c.getClassroom())).trim());
        etCategory.setText(nvl(c.getCategory()));
        etWeeks.setText(weeksDisplay(c.getClassWeek()));

        // 周次位图（可变引用，供弹窗回调修改）
        final String[] classWeek = {c.getClassWeek()};
        etWeeks.setOnClickListener(v2 -> showWeekPicker(classWeek[0], newBitmap -> {
            classWeek[0] = newBitmap;
            etWeeks.setText(weeksDisplay(newBitmap));
        }));

        AlertDialog dialog = new AlertDialog.Builder(requireActivity())
            .setView(dlg)
            .create();

        dlg.findViewById(R.id.btn_confirm).setOnClickListener(v -> {
            c.setName(etName.getText().toString().trim());
            c.setTeacher(etTeacher.getText().toString().trim());
            c.setCategory(etCategory.getText().toString().trim());
            String fullPlace = etPlace.getText().toString().trim();
            int sp = fullPlace.lastIndexOf(" ");
            if (sp > 0) {
                c.setCoursePlace(fullPlace.substring(0, sp));
                c.setClassroom(fullPlace.substring(sp + 1));
            } else {
                c.setCoursePlace(fullPlace);
                c.setClassroom("");
            }
            // 解析时间 "08:00-09:35"
            String timeStr = etTime.getText().toString().trim();
            String[] parts = timeStr.split("-");
            if (parts.length == 2) {
                try {
                    SimpleDateFormat tf = new SimpleDateFormat("HH:mm", Locale.CHINA);
                    c.setStartTime(tf.parse(parts[0].trim()).getTime());
                    c.setEndTime(tf.parse(parts[1].trim()).getTime());
                } catch (Exception ignored) {}
            }
            c.setClassWeek(classWeek[0]);
            viewModel.update(c);
            dialog.dismiss();
        });

        dialog.show();
    }

    /** 周次位图 → 显示字符串，如 "1,2,3,5-8" */
    private String weeksDisplay(String bw) {
        if (bw == null || bw.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        int start = -1;
        for (int i = 0; i < bw.length(); i++) {
            if (bw.charAt(i) == '1') {
                if (start < 0) start = i + 1;
            } else {
                if (start > 0) {
                    if (sb.length() > 0) sb.append(",");
                    int end = i;
                    if (end == start) sb.append(start);
                    else sb.append(start).append("-").append(end);
                    start = -1;
                }
            }
        }
        if (start > 0) {
            if (sb.length() > 0) sb.append(",");
            int end = bw.length();
            if (start == end) sb.append(start);
            else sb.append(start).append("-").append(end);
        }
        return sb.toString();
    }

    /** 3×6 周次选择弹窗，浅蓝色选中 */
    private void showWeekPicker(String bw, Consumer<String> callback) {
        View dlg = LayoutInflater.from(getContext())
            .inflate(R.layout.dialog_week_picker, null);

        LinearLayout row1 = dlg.findViewById(R.id.row_1);
        LinearLayout row2 = dlg.findViewById(R.id.row_2);
        LinearLayout row3 = dlg.findViewById(R.id.row_3);
        LinearLayout[] rows = {row1, row2, row3};

        if (bw == null || bw.length() < 18)
            bw = "000000000000000000";

        boolean[] sel = new boolean[18];
        for (int i = 0; i < 18; i++)
            sel[i] = i < bw.length() && bw.charAt(i) == '1';

        AlertDialog dialog = new AlertDialog.Builder(requireActivity())
            .setView(dlg)
            .setPositiveButton("确定", (d, w) -> {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < 18; i++) sb.append(sel[i] ? '1' : '0');
                while (sb.length() < 24) sb.append('0');
                callback.accept(sb.toString());
            })
            .setNegativeButton("取消", null)
            .create();

        float den = getResources().getDisplayMetrics().density;
        int size = (int)(32 * den);
        int margin = (int)(3 * den);
        int blue = 0xFFBBDEFB;  // 浅蓝选中色
        int gray = 0xFFE8E8E8;  // 未选灰

        for (int i = 0; i < 18; i++) {
            LinearLayout row = rows[i / 6];
            TextView tv = new TextView(getContext());
            tv.setText(String.valueOf(i + 1));
            tv.setGravity(android.view.Gravity.CENTER);
            tv.setTextSize(11);
            tv.setTextColor(0xFF424242);
            tv.setWidth(size);
            tv.setHeight(size);

            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(sel[i] ? blue : gray);
            tv.setBackground(bg);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.setMargins(margin, margin, margin, margin);
            tv.setLayoutParams(lp);

            final int idx = i;
            tv.setOnClickListener(v -> {
                sel[idx] = !sel[idx];
                GradientDrawable bg2 = new GradientDrawable();
                bg2.setShape(GradientDrawable.OVAL);
                bg2.setColor(sel[idx] ? blue : gray);
                tv.setBackground(bg2);
            });

            row.addView(tv);
        }

        dialog.show();
    }

    private String formatTime(CourseEntity c) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.CHINA);
        String start = sdf.format(new Date(c.getStartTime()));
        String end = sdf.format(new Date(c.getEndTime()));
        return " " + start + "-" + end;
    }

    private String nvl(String s) { return s == null ? "" : s; }

    @Override
    public void onActivityResult(int rc, int result, @Nullable Intent d) {
        super.onActivityResult(rc, result, d);
        if (rc == 100 && result == Activity.RESULT_OK) viewModel.loadFromLocal();
    }


    private void changeWeek(int delta) {
        int w = currentWeek + delta;
        if (w < 1 || w > 24) return;
        currentWeek = w;
        tvWeekTitle.setText("第 " + currentWeek + " 周");
        // 确保 allCourses 有效后再刷新，兜底重新加载
        if (allCourses != null && !allCourses.isEmpty()) {
            adapter.setCourses(allCourses, currentWeek);
        } else {
            viewModel.loadFromLocal();
        }
    }
}
