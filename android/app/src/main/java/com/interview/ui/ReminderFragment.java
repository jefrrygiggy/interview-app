package com.interview.ui;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.interview.viewmodel.ReminderViewModel;
import java.util.List;
import java.util.Map;
import static com.interview.ui.UiUtils.*;

public class ReminderFragment extends Fragment {

    private ReminderViewModel vm;
    private LinearLayout list;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c,
                             @Nullable Bundle savedInstanceState) {
        ScrollView scroll = new ScrollView(getContext());
        scroll.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(getContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(20), dp(16), dp(24));

        // Back link
        TextView back = new TextView(getContext());
        back.setText("← 返回");
        back.setTextSize(13);
        back.setTextColor(PRIMARY);
        back.setPadding(0, 0, 0, dp(16));
        back.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());
        root.addView(back);

        // Title row
        LinearLayout titleRow = new LinearLayout(getContext());
        titleRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView title = pageTitle("学习提醒", getContext());
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        title.setLayoutParams(tlp);
        titleRow.addView(title);

        TextView btnCreate = actionBtn("+ 添加", PRIMARY, v -> showCreateDialog(), getContext());
        titleRow.addView(btnCreate);
        root.addView(titleRow);

        root.addView(subtitle("设置每日学习提醒", getContext()));

        list = new LinearLayout(getContext());
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);

        scroll.addView(root);

        vm = new ViewModelProvider(this).get(ReminderViewModel.class);
        vm.getReminders().observe(getViewLifecycleOwner(), this::renderList);
        vm.getToast().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        });
        vm.loadList();
        return scroll;
    }

    private void renderList(List<Map<String, Object>> reminders) {
        list.removeAllViews();
        if (reminders == null || reminders.isEmpty()) {
            list.addView(emptyState("暂无提醒\n添加每日学习提醒吧", "⏰", getContext()));
            return;
        }
        for (Map<String, Object> r : reminders) {
            list.addView(reminderCard(r));
        }
    }

    private View reminderCard(Map<String, Object> r) {
        long id = toLong(r.get("id"));
        String title = (String) r.get("title");
        String time = (String) r.get("remindTime");
        String repeat = (String) r.get("repeatType");
        Boolean active = r.get("isActive") instanceof Boolean ? (Boolean) r.get("isActive") : true;

        LinearLayout card = card(getContext());

        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout info = new LinearLayout(getContext());
        info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        info.setLayoutParams(ilp);

        TextView tvTitle = new TextView(getContext());
        tvTitle.setText(title != null ? title : "未命名");
        tvTitle.setTextSize(14);
        tvTitle.setTextColor(TEXT_PRIMARY);
        info.addView(tvTitle);

        TextView tvMeta = new TextView(getContext());
        tvMeta.setText((time != null ? time : "") + " · " + (repeat != null ? repeat : "DAILY"));
        tvMeta.setTextSize(11);
        tvMeta.setTextColor(TEXT_HINT);
        tvMeta.setPadding(0, dp(4), 0, 0);
        info.addView(tvMeta);
        row.addView(info);

        // Toggle button
        TextView btnToggle = new TextView(getContext());
        btnToggle.setText(active ? "ON" : "OFF");
        btnToggle.setTextSize(11);
        btnToggle.setTextColor(active ? Color.WHITE : TEXT_SECONDARY);
        btnToggle.setBackgroundColor(active ? SUCCESS : SURFACE_VARIANT);
        btnToggle.setPadding(dp(12), dp(6), dp(12), dp(6));
        btnToggle.setOnClickListener(v -> vm.toggle(id));
        row.addView(btnToggle);

        // Edit button
        TextView btnEdit = smallButton("编辑", PRIMARY_LIGHT, PRIMARY, v ->
                showEditDialog(id, title, time), getContext());
        row.addView(btnEdit);

        // Delete button
        TextView btnDel = new TextView(getContext());
        btnDel.setText("✕");
        btnDel.setTextSize(12);
        btnDel.setTextColor(ERROR);
        btnDel.setPadding(dp(8), dp(6), dp(8), dp(6));
        btnDel.setOnClickListener(v -> {
            new AlertDialog.Builder(getContext())
                    .setTitle("删除提醒")
                    .setPositiveButton("删除", (d, w) -> vm.delete(id))
                    .setNegativeButton("取消", null)
                    .show();
        });
        row.addView(btnDel);

        card.addView(row);
        return card;
    }

    private void showCreateDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("添加提醒");

        LinearLayout form = new LinearLayout(getContext());
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(40), dp(20), dp(40), 0);

        final EditText etTitle = new EditText(getContext());
        etTitle.setHint("提醒标题");
        form.addView(etTitle);

        final EditText etContent = new EditText(getContext());
        etContent.setHint("提醒内容");
        form.addView(etContent);

        final TextView tvTime = new TextView(getContext());
        tvTime.setText("时间: 08:00 (点击修改)");
        tvTime.setTextSize(13);
        tvTime.setTextColor(PRIMARY);
        tvTime.setPadding(0, dp(12), 0, dp(12));
        final String[] selectedTime = {"08:00"};
        tvTime.setOnClickListener(v -> {
            TimePickerDialog tpd = new TimePickerDialog(getContext(), (view, h, m) -> {
                selectedTime[0] = String.format("%02d:%02d", h, m);
                tvTime.setText("时间: " + selectedTime[0] + " (点击修改)");
            }, 8, 0, true);
            tpd.show();
        });
        form.addView(tvTime);

        builder.setView(form);
        builder.setPositiveButton("创建", (d, w) -> {
            String t = etTitle.getText().toString().trim();
            if (t.isEmpty()) return;
            vm.create(t, etContent.getText().toString().trim(), selectedTime[0], "DAILY", null);
        });
        builder.setNegativeButton("取消", null);
        builder.show();
    }

    private void showEditDialog(long id, String currentTitle, String currentTime) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("编辑提醒");

        LinearLayout form = new LinearLayout(getContext());
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(40), dp(20), dp(40), 0);

        final EditText etTitle = new EditText(getContext());
        etTitle.setHint("提醒标题");
        etTitle.setText(currentTitle);
        form.addView(etTitle);

        final String[] selectedTime = {currentTime != null ? currentTime : "08:00"};
        final TextView tvTime = new TextView(getContext());
        tvTime.setText("时间: " + selectedTime[0] + " (点击修改)");
        tvTime.setTextSize(13);
        tvTime.setTextColor(PRIMARY);
        tvTime.setPadding(0, dp(12), 0, dp(12));
        tvTime.setOnClickListener(v -> {
            String[] parts = selectedTime[0].split(":");
            int h = Integer.parseInt(parts[0]);
            int m = Integer.parseInt(parts[1]);
            TimePickerDialog tpd = new TimePickerDialog(getContext(), (view, hour, min) -> {
                selectedTime[0] = String.format("%02d:%02d", hour, min);
                tvTime.setText("时间: " + selectedTime[0] + " (点击修改)");
            }, h, m, true);
            tpd.show();
        });
        form.addView(tvTime);

        builder.setView(form);
        builder.setPositiveButton("保存", (d, w) -> {
            vm.update(id, etTitle.getText().toString().trim(), "", selectedTime[0]);
        });
        builder.setNegativeButton("取消", null);
        builder.show();
    }

    private long toLong(Object v) {
        if (v == null) return 0;
        if (v instanceof Number) return ((Number) v).longValue();
        try { return Long.parseLong(v.toString()); } catch (Exception e) { return 0; }
    }
}
