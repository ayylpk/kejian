package com.example.kejian.ui.course;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kejian.R;
import com.example.kejian.data.local.entity.CourseEntity;

import java.util.ArrayList;
import java.util.List;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.VH> {

    private static final int COLORS[] = {
        0xFFB3D9FF, 0xFFBCE0C8, 0xFFFFF2B2, 0xFFFFD1C1, 0xFFE3C9F1,
        0xFFB2EBF2, 0xFFFFE0C2, 0xFFE6D5CA, 0xFFDFF0C1, 0xFFFFC8D6,
        0xFFC5CAE9, 0xFFFFDAB9, 0xFFD1C4E9, 0xFFFFF9C4, 0xFFC8E6C9,
        0xFFFFCCBC, 0xFFE1BEE7, 0xFFB3E5FC, 0xFFDCEDC8, 0xFFFFECB3,
    };

    private static final int COLS = 7;
    private static final int ROWS = 5;

    private final List<Cell> cells = new ArrayList<>();
    private final float density;
    private int cellHeight;

    public ScheduleAdapter(float density) {
        this.density = density;
        for (int i = 0; i < COLS * ROWS; i++) cells.add(new Cell());
    }

    public void setCellHeight(int height) {
        if (height > 0 && height != cellHeight) {
            cellHeight = height;
            notifyDataSetChanged();
        }
    }

    public void setCourses(List<CourseEntity> courses, int currentWeek) {
        for (Cell c : cells) c.clear();

        for (CourseEntity ce : courses) {
            String bw = ce.getClassWeek();
            if (bw == null || bw.length() < currentWeek || bw.charAt(currentWeek - 1) != '1')
                continue;

            int day;
            try { day = Integer.parseInt(ce.getDayOfWeek()) - 1; }
            catch (NumberFormatException e) { continue; }
            if (day < 0 || day >= COLS) continue;

            int start = (ce.getClassSessions() - 1) / 2;
            int span  = ce.getContinuingSession() / 2;
            if (span < 1) span = 1;
            if (start < 0 || start >= ROWS) continue;
            if (start + span > ROWS) span = ROWS - start;

            int color = getColor(ce.getName());
            String loc = nvl(ce.getCoursePlace()) + " " + nvl(ce.getClassroom());

            for (int r = start; r < start + span; r++) {
                Cell cell = cells.get(r * COLS + day);
                cell.bgColor = color;
                cell.occupied = true;
                cell.name = ce.getName();
                cell.location = loc.trim();
                cell.courseRef = ce;
            }
        }

        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
        View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_schedule_cell, p, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Cell cell = cells.get(pos);

        if (cellHeight > 0) {
            ViewGroup.LayoutParams lp = h.itemView.getLayoutParams();
            lp.height = cellHeight;
            h.itemView.setLayoutParams(lp);
        }

        if (!cell.occupied) {
            h.itemView.setBackgroundColor(0xFFF0F0F0);
            h.tvName.setText("");
            h.tvLoc.setText("");
            h.itemView.setOnClickListener(null);
            return;
        }

        float r = 4 * density;
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cell.bgColor);
        bg.setCornerRadius(r);
        bg.setStroke((int)(0.5f * density), 0x18000000);
        h.itemView.setBackground(bg);

        h.tvName.setText(cell.name);
        h.tvLoc.setText(cell.location);
        h.itemView.setOnClickListener(cell.courseRef != null && onCourseClickListener != null
            ? v -> onCourseClickListener.onClick(cell.courseRef) : null);
    }

    @Override public int getItemCount() { return cells.size(); }


    static class Cell {
        String name, location;
        int bgColor;
        boolean occupied;
        CourseEntity courseRef;
        void clear() { name = location = null; bgColor = 0; occupied = false; courseRef = null; }
    }


    public interface OnCourseClickListener { void onClick(CourseEntity course); }
    private OnCourseClickListener onCourseClickListener;
    public void setOnCourseClickListener(OnCourseClickListener l) { onCourseClickListener = l; }

    private int getColor(String name) {
        if (name == null || name.isEmpty()) return COLORS[0];
        return COLORS[Math.abs(name.hashCode()) % COLORS.length];
    }
    private String nvl(String s) { return s == null ? "" : s; }


    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvLoc;
        VH(View v) {
            super(v);
            tvName = v.findViewById(R.id.tv_course_name);
            tvLoc  = v.findViewById(R.id.tv_course_loc);
        }
    }
}
