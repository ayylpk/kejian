package com.example.kejian.common;

import java.util.ArrayList;
import java.util.List;

//用来存放全局变量
public class constant {
    public static String name;
    public static String password;
    public static int currentWeek = 1;
    public static int currentDayOfWeek;
    /** 开学日期（第一周周一 00:00:00 的毫秒值），在 MainActivity 中初始化 */
    public static long openingDate;
    public static List<String> terms = new ArrayList<>();
    public static final String TAG = "ApiClient";
    public static final String BASE_URL = "https://jwxs.tcu.edu.cn";

    public static final String COURSE_URL =
            "https://jwxs.tcu.edu.cn/student/courseSelect/thisSemesterCurriculum/callback";
    public static final String GRADE_URL =
            "https://jwxs.tcu.edu.cn/student/integratedQuery/scoreQuery/156xp25oIY/allPassingScores/callback";
    public static final String EXAM_URL =
            "https://jwxs.tcu.edu.cn/student/examinationManagement/examPlan/detail";

}
