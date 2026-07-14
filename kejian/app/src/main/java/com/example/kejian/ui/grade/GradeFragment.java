package com.example.kejian.ui.grade;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kejian.R;
import com.example.kejian.data.local.entity.GradeEntity;

import java.util.ArrayList;
import java.util.List;

/** 成绩页 */
public class GradeFragment extends Fragment {

    private GradeViewModel viewModel;
    private GradeAdapter adapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c,
                             @Nullable Bundle savedInstanceState) {
        View root = i.inflate(R.layout.fragment_grade, c, false);
        viewModel = new ViewModelProvider(this).get(GradeViewModel.class);

        // 拿控件
        EditText etSearch = root.findViewById(R.id.et_search);
        AutoCompleteTextView spSemester = root.findViewById(R.id.spinner_semester);
        Button btnSearch = root.findViewById(R.id.btn_search);
        Button btnReset = root.findViewById(R.id.btn_reset);
        RecyclerView rv = root.findViewById(R.id.rv_grades);

        // RecyclerView
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new GradeAdapter(new ArrayList<>());
        rv.setAdapter(adapter);

        // 学期下拉 → 填充数据
        viewModel.semesters.observe(getViewLifecycleOwner(), sems -> {
            ArrayAdapter<String> aa = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, sems);
            spSemester.setAdapter(aa);
        });

        // 事件：学期选中 → 搜索失效
        spSemester.setOnItemClickListener((parent, view, pos, id) -> {
            String sem = (String) parent.getItemAtPosition(pos);
            etSearch.setText("");
            viewModel.filterBySemester(sem);
        });

        // 事件：搜索 → 学期清除
        btnSearch.setOnClickListener(v -> {
            String kw = etSearch.getText().toString().trim();
            spSemester.setText("", false);
            if (kw.isEmpty()) viewModel.reset();
            else viewModel.search(kw);
        });

        // 事件：重置
        btnReset.setOnClickListener(v -> {
            etSearch.setText("");
            spSemester.setText("", false);
            viewModel.reset();
        });


        viewModel.gradeList.observe(getViewLifecycleOwner(), grades -> adapter.setData(grades));

        viewModel.loadFromLocal();
        return root;
    }

    @Override public void onResume() {
        super.onResume();
        viewModel.loadFromLocal();
    }


    private class GradeAdapter extends RecyclerView.Adapter<GradeAdapter.VH> {

        private List<GradeEntity> list;

        GradeAdapter(List<GradeEntity> list) { this.list = list; }

        void setData(List<GradeEntity> data) {
            list = data;
            notifyDataSetChanged();
        }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View card = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_grade_card, parent, false);
            return new VH(card);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            GradeEntity g = list.get(pos);
            h.tvName.setText(g.getCourseName());
            h.tvMeta.setText((g.getCategory() != null ? g.getCategory() : "")
                + "  ·  学分 " + g.getCredit()
                + "  ·  绩点 " + g.getGPA());
            double score = g.getScore();
            h.tvScore.setText(String.valueOf((int) score));
            h.tvScore.setTextColor(score >= 60 ? 0xFF4CAF50 : 0xFFE53935);
        }

        @Override public int getItemCount() { return list.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvMeta, tvScore;
            VH(View v) {
                super(v);
                tvName  = v.findViewById(R.id.tv_name);
                tvMeta  = v.findViewById(R.id.tv_meta);
                tvScore = v.findViewById(R.id.tv_score);
            }
        }
    }
}
