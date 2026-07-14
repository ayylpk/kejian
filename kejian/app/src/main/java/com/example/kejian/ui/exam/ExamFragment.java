package com.example.kejian.ui.exam;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kejian.R;
import com.example.kejian.data.local.entity.ExamEntity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** 考试页 */
public class ExamFragment extends Fragment {

    private ExamViewModel viewModel;
    private ExamAdapter adapter;
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA);
    private final SimpleDateFormat dayFmt = new SimpleDateFormat("M月d日  EEEE", Locale.CHINA);
    private final SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", Locale.CHINA);

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c,
                             @Nullable Bundle savedInstanceState) {
        View root = i.inflate(R.layout.fragment_exam, c, false);
        viewModel = new ViewModelProvider(this).get(ExamViewModel.class);

        EditText etSearch = root.findViewById(R.id.et_search);
        Button btnSearch   = root.findViewById(R.id.btn_search);
        Button btnInsert   = root.findViewById(R.id.btn_add_exam);
        RecyclerView rv    = root.findViewById(R.id.rv_exams);

        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ExamAdapter(new ArrayList<>());
        rv.setAdapter(adapter);

        // 搜索
        btnSearch.setOnClickListener(v -> {
            String kw = etSearch.getText().toString().trim();
            viewModel.search(kw);
        });

        // 新增
        btnInsert.setOnClickListener(v -> showAddDialog());

        // 数据
        viewModel.examList.observe(getViewLifecycleOwner(), exams -> adapter.setData(exams));
        viewModel.loadFromLocal();
        return root;
    }

    @Override public void onResume() {
        super.onResume();
        viewModel.loadFromLocal();
    }

    // ==================== 新增弹窗 ====================

    private void showAddDialog() {
        View dlg = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_exam, null);

        EditText etName = dlg.findViewById(R.id.et_dialog_name);
        EditText etYear = dlg.findViewById(R.id.et_dialog_year);
        EditText etMon  = dlg.findViewById(R.id.et_dialog_month);
        EditText etDay  = dlg.findViewById(R.id.et_dialog_day);
        EditText etHour = dlg.findViewById(R.id.et_dialog_hour);
        EditText etMin  = dlg.findViewById(R.id.et_dialog_minute);
        EditText etLoc  = dlg.findViewById(R.id.et_dialog_location);

        AlertDialog dialog = new AlertDialog.Builder(requireActivity())
            .setView(dlg)
            .create();

        dlg.findViewById(R.id.btn_dialog_cancel).setOnClickListener(v -> dialog.dismiss());

        dlg.findViewById(R.id.btn_dialog_confirm).setOnClickListener(v -> {
            try {
                String dateStr = String.format("%04d-%02d-%02d %02d:%02d",
                    Integer.parseInt(etYear.getText().toString()),
                    Integer.parseInt(etMon.getText().toString()),
                    Integer.parseInt(etDay.getText().toString()),
                    Integer.parseInt(etHour.getText().toString()),
                    Integer.parseInt(etMin.getText().toString()));

                ExamEntity e = new ExamEntity();
                e.setCourseName(etName.getText().toString().trim());
                e.setStart(dateStr);
                e.setEnd(dateStr);
                e.setLocation(etLoc.getText().toString().trim());
                e.setExamDate(sdf.parse(dateStr).getTime());
                viewModel.insert(e);
                dialog.dismiss();
            } catch (Exception ex) {
                Toast.makeText(getContext(), "请填写完整时间", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }


    private class ExamAdapter extends RecyclerView.Adapter<ExamAdapter.VH> {
        private List<ExamEntity> list;
        ExamAdapter(List<ExamEntity> list) { this.list = list; }
        void setData(List<ExamEntity> data) { list = data; notifyDataSetChanged(); }

        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            View card = LayoutInflater.from(p.getContext()).inflate(R.layout.item_exam_card, p, false);
            return new VH(card);
        }

        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            ExamEntity e = list.get(pos);
            long now = System.currentTimeMillis();
            int barColor;
            long daysLeft = e.getExamDate() - now;

            if(daysLeft <= 0){
                barColor = 0xFFBDBDBD;
            }else{
                daysLeft /= (1000*60*60*24);
                barColor = daysLeft <= 1 ? 0xFFE53935 : daysLeft <= 3 ? 0xFFFFC107 : 0xFF1976D2;
            }

            h.barTop.setBackgroundColor(barColor);

            h.tvName.setText(e.getCourseName());
            h.tvDate.setText(dayFmt.format(new Date(e.getExamDate())));
            try { h.tvTime.setText(timeFmt.format(sdf.parse(e.getStart())) + " - " + timeFmt.format(sdf.parse(e.getEnd()))); } catch (ParseException ignored) {}
            if (e.getLocation() != null && !e.getLocation().isEmpty()) h.tvLocation.setText(e.getLocation());
            else h.tvLocation.setVisibility(View.GONE);

            if (daysLeft < 0) h.tvCd.setText("已结束");
            else h.tvCd.setText("-剩" + daysLeft + "天");
            h.tvCd.setTextColor(daysLeft <= 1 ? 0xFFE53935 : daysLeft <= 3 ? 0xFFFF8F00 : 0xFF1976D2);

            h.tvDelete.setOnClickListener(v -> viewModel.delete(e));
        }

        @Override public int getItemCount() { return list.size(); }

        class VH extends RecyclerView.ViewHolder {
            View barTop; TextView tvName, tvDate, tvTime, tvLocation, tvCd, tvDelete;
            VH(View v) {
                super(v);
                barTop = v.findViewById(R.id.bar_top);
                tvName = v.findViewById(R.id.tv_name);
                tvDate = v.findViewById(R.id.tv_date);
                tvTime = v.findViewById(R.id.tv_time);
                tvLocation = v.findViewById(R.id.tv_location);
                tvCd = v.findViewById(R.id.tv_countdown);
                tvDelete = v.findViewById(R.id.tv_delete);
            }
        }
    }
}
