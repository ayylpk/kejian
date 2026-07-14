package com.example.kejian.parser;

import com.example.kejian.data.local.entity.CourseEntity;
import com.example.kejian.data.local.entity.ExamEntity;
import com.example.kejian.data.local.entity.GradeEntity;
import com.example.kejian.network.ApiClient;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static com.example.kejian.common.constant.*;

/**
 * 天津城建大学 正方教务解析器
 *
 * 只做一件事：调 ApiClient 拿 JSON → 解析 → 返回 Entity 列表
 */
public class ZhengfangParser {

    // ==================== API 地址 ===================

    private final ApiClient api = new ApiClient();
    private final Gson gson = new Gson();
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA);

    // ==================== 课程 ====================

    /** 仅请求 JSON，不解析 */
    public String fetchCourseJson(String url) throws IOException {
        return api.get(url);
    }

    /** 解析课表 JSON → Entity 列表 */
    public List<CourseEntity> parseCourses(String json) {
        JsonObject root = gson.fromJson(json, JsonObject.class);
        JsonElement xkxxElement = root.get("xkxx");
        if (xkxxElement == null || !xkxxElement.isJsonArray()) {
            return new ArrayList<>(); // 无数据或格式不对
        }
        JsonArray xkxx = xkxxElement.getAsJsonArray();

        List<CourseEntity> list = new ArrayList<>();
        for (JsonElement item : xkxx) {
            JsonObject courseMap = item.getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : courseMap.entrySet()) {
                JsonObject course = entry.getValue().getAsJsonObject();

                String name = str(course, "courseName");
                double credit = course.get("unit").getAsDouble();
                String teacher = str(course, "attendClassTeacher");
                String category = str(course, "courseCategoryName");

                JsonArray timeList = course.getAsJsonArray("timeAndPlaceList");
                if (timeList == null) continue;

                for (JsonElement te : timeList) {
                    JsonObject t = te.getAsJsonObject();
                    CourseEntity entity = new CourseEntity();
                    entity.setName(name);
                    entity.setCredit(credit);
                    entity.setTeacher(teacher);
                    entity.setCategory(category);
                    entity.setDayOfWeek(String.valueOf(t.get("classDay").getAsInt()));
                    entity.setClassSessions(t.get("classSessions").getAsInt());
                    entity.setStartTimeByPeriod(t.get("classSessions").getAsInt());
                    entity.calcEndTime();
                    entity.setContinuingSession(t.get("continuingSession").getAsInt());
                    entity.setClassroom(str(t, "classroomName"));
                    entity.setClassWeek(str(t, "classWeek"));
                    entity.setCoursePlace(str(t, "teachingBuildingName"));
                    list.add(entity);
                }
            }
        }
        return list;
    }

    /** 获取并解析课表（便捷方法） */
    public List<CourseEntity> fetchAndParseCourses() throws IOException {
        return parseCourses(api.get(COURSE_URL));
    }

    // ==================== 成绩 ====================

    /** 解析成绩 JSON（LoginActivity 用） */
    public List<GradeEntity> parseGradesJson(String json) {
        JsonObject root = gson.fromJson(json, JsonObject.class);
        JsonElement lnEl = root.get("lnList");
        if (lnEl == null || !lnEl.isJsonArray()) return new ArrayList<>();
        JsonArray lnList = lnEl.getAsJsonArray();
        List<GradeEntity> list = new ArrayList<>();
        for (JsonElement le : lnList) {
            JsonObject term = le.getAsJsonObject();
            JsonArray cjList = term.getAsJsonArray("cjList");
            if (cjList == null) continue;
            for (JsonElement ce : cjList) {
                JsonObject c = ce.getAsJsonObject();
                GradeEntity entity = new GradeEntity();
                entity.setCourseName(str(c, "courseName"));
                entity.setScore(c.get("courseScore").getAsDouble());
                entity.setCredit(Double.parseDouble(str(c, "credit")));
                entity.setGPA(c.get("gradePointScore").getAsDouble());
                entity.setCategory(str(c, "courseAttributeName"));
                entity.setSemester(str(term, "cjlx"));
                list.add(entity);
            }
        }
        return list;
    }

    /** 获取并解析成绩（便捷方法） */
    public List<GradeEntity> fetchAndParseGrades() throws IOException {
        return parseGradesJson(api.get(GRADE_URL));
    }

    // ==================== 考试 ====================

    /** 解析考试 JSON（LoginActivity 用） */
    public List<ExamEntity> parseExamsJson(String json) {
        List<ExamJson> rawList = gson.fromJson(json,
                new TypeToken<List<ExamJson>>(){}.getType());
        if (rawList == null) return new ArrayList<>();
        List<ExamEntity> list = new ArrayList<>();
        for (ExamJson ej : rawList) {
            ExamEntity entity = new ExamEntity();
            entity.setStart(ej.start);
            entity.setEnd(ej.end);
            String[] parts = ej.title.split("\n");
            entity.setCourseName(parts.length > 0 ? parts[0].trim() : "");
            String location = "";
            if (parts.length > 2) location += parts[2].trim();
            if (parts.length > 3) location += " " + parts[3].trim();
            if (parts.length > 4) location += " " + parts[4].trim();
            entity.setLocation(location.trim());
            try { entity.setExamDate(sdf.parse(ej.start).getTime()); }
            catch (ParseException e) { entity.setExamDate(0); }
            list.add(entity);
        }
        return list;
    }

    /** 获取并解析考试（便捷方法） */
    public List<ExamEntity> fetchAndParseExams() throws IOException {
        return parseExamsJson(api.get(EXAM_URL));
    }

    // ==================== 工具 ====================

    private String str(JsonObject obj, String key) {
        JsonElement e = obj.get(key);
        return e == null || e.isJsonNull() ? "" : e.getAsString().trim();
    }

    /** 考试 JSON 映射 */
    private static class ExamJson {
        String title;
        String start;
        String end;
    }
}
