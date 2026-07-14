package com.example.kejian.ui.reminder;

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
import com.example.kejian.data.local.entity.ReminderEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** 提醒页 */
public class ReminderFragment extends Fragment {

    private ReminderViewModel viewModel;
    private ReminderAdapter adapter;
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA);
    private final SimpleDateFormat showFmt = new SimpleDateFormat("M月d日  HH:mm", Locale.CHINA);

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c,
                             @Nullable Bundle savedInstanceState) {
        View root = i.inflate(R.layout.fragment_reminder, c, false);
        viewModel = new ViewModelProvider(this).get(ReminderViewModel.class);

        Button btnAdd = root.findViewById(R.id.btn_add_reminder);
        RecyclerView rv = root.findViewById(R.id.rv_reminders);

        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ReminderAdapter(new ArrayList<>());
        rv.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> showAddDialog());

        viewModel.reminderList.observe(getViewLifecycleOwner(), reminders -> adapter.setData(reminders));
        viewModel.loadFromLocal();
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        viewModel.loadFromLocal();
    }

    // ==================== 新增弹窗 ====================

    private void showAddDialog() {
        View dlg = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_reminder, null);

        EditText etTitle = dlg.findViewById(R.id.et_dialog_title);
        EditText etYear  = dlg.findViewById(R.id.et_dialog_year);
        EditText etMon   = dlg.findViewById(R.id.et_dialog_month);
        EditText etDay   = dlg.findViewById(R.id.et_dialog_day);
        EditText etHour  = dlg.findViewById(R.id.et_dialog_hour);
        EditText etMin   = dlg.findViewById(R.id.et_dialog_minute);
        EditText etDesc  = dlg.findViewById(R.id.et_dialog_desc);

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

                ReminderEntity r = new ReminderEntity();
                r.setTitle(etTitle.getText().toString().trim());
                r.setDatetime(sdf.parse(dateStr).getTime());
                r.setDescription(etDesc.getText().toString().trim());
                viewModel.insert(r);
                dialog.dismiss();
            } catch (Exception ex) {
                Toast.makeText(getContext(), "请填写完整时间", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    // ==================== Adapter ====================

    private class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.VH> {
        private List<ReminderEntity> list;
        ReminderAdapter(List<ReminderEntity> list) { this.list = list; }
        void setData(List<ReminderEntity> data) {
            if (data != null) {
                data.sort((a, b) -> Long.compare(a.getDatetime(), b.getDatetime()));
            }
            this.list = data != null ? data : new ArrayList<>();
            notifyDataSetChanged();
        }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            View card = LayoutInflater.from(p.getContext())
                .inflate(R.layout.item_reminder_card, p, false);
            return new VH(card);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            ReminderEntity r = list.get(pos);

            // 统一蓝色顶栏
            h.barTop.setBackgroundColor(0xFF1976D2);

            h.tvTitle.setText(r.getTitle());
            h.tvTime.setText(showFmt.format(new Date(r.getDatetime())));

            if (r.getDescription() != null && !r.getDescription().isEmpty()) {
                h.tvDesc.setText(r.getDescription());
                h.tvDesc.setVisibility(View.VISIBLE);
            } else {
                h.tvDesc.setVisibility(View.GONE);
            }

            h.tvAlarm.setVisibility(View.GONE);

            h.tvDelete.setOnClickListener(v -> viewModel.delete(r));
        }

        @Override
        public int getItemCount() { return list.size(); }

        class VH extends RecyclerView.ViewHolder {
            View barTop;
            TextView tvTitle, tvTime, tvDesc, tvAlarm, tvDelete;
            VH(View v) {
                super(v);
                barTop = v.findViewById(R.id.bar_top);
                tvTitle = v.findViewById(R.id.tv_title);
                tvTime = v.findViewById(R.id.tv_time);
                tvDesc = v.findViewById(R.id.tv_desc);
                tvAlarm = v.findViewById(R.id.tv_alarm);
                tvDelete = v.findViewById(R.id.tv_delete);
            }
        }
    }
}
