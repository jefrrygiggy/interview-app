package com.interview.ui;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.interview.viewmodel.FocusViewModel;

import static com.interview.ui.UiUtils.*;

public class FocusFragment extends Fragment {

    private FocusViewModel vm;
    private TextView tvTimer, tvStatus, tvPomodoro, tvTask;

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
        back.setPadding(0, 0, 0, dp(20));
        back.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());
        root.addView(back);

        // Timer card
        LinearLayout timerCard = card(getContext());
        timerCard.setGravity(Gravity.CENTER);
        timerCard.setPadding(dp(20), dp(30), dp(20), dp(30));

        tvTask = new TextView(getContext());
        tvTask.setText("准备开始专注...");
        tvTask.setTextSize(14);
        tvTask.setTextColor(TEXT_HINT);
        tvTask.setGravity(Gravity.CENTER);
        tvTask.setPadding(0, 0, 0, dp(12));
        timerCard.addView(tvTask);

        tvTimer = new TextView(getContext());
        tvTimer.setText("00:00");
        tvTimer.setTextSize(48);
        tvTimer.setTextColor(PRIMARY);
        tvTimer.setTypeface(null, Typeface.BOLD);
        tvTimer.setGravity(Gravity.CENTER);
        timerCard.addView(tvTimer);

        tvStatus = new TextView(getContext());
        tvStatus.setText("未开始");
        tvStatus.setTextSize(13);
        tvStatus.setTextColor(TEXT_HINT);
        tvStatus.setGravity(Gravity.CENTER);
        tvStatus.setPadding(0, dp(8), 0, 0);
        timerCard.addView(tvStatus);

        tvPomodoro = new TextView(getContext());
        tvPomodoro.setText("× 0");
        tvPomodoro.setTextSize(16);
        tvPomodoro.setTextColor(WARNING);
        tvPomodoro.setGravity(Gravity.CENTER);
        tvPomodoro.setPadding(0, dp(12), 0, 0);
        timerCard.addView(tvPomodoro);
        root.addView(timerCard);

        // Action buttons
        LinearLayout actions = new LinearLayout(getContext());
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setPadding(0, dp(14), 0, 0);

        actions.addView(actionBtn("开始", SUCCESS, v -> {
            vm.start("REVIEW", "专注学习");
            tvTask.setText("复习中...");
        }, getContext()));
        actions.addView(actionBtn("番茄 +1", ACCENT, v -> {
            vm.addPomodoro();
            Toast.makeText(getContext(), "番茄钟 +1", Toast.LENGTH_SHORT).show();
        }, getContext()));
        actions.addView(actionBtn("结束", ERROR, v -> {
            vm.end();
            Toast.makeText(getContext(), "专注结束", Toast.LENGTH_SHORT).show();
        }, getContext()));
        root.addView(actions);

        // Interrupt button
        TextView btnInterrupt = new TextView(getContext());
        btnInterrupt.setText("记录中断");
        btnInterrupt.setTextSize(12);
        btnInterrupt.setTextColor(TEXT_HINT);
        btnInterrupt.setGravity(Gravity.CENTER);
        btnInterrupt.setPadding(0, dp(20), 0, 0);
        btnInterrupt.setOnClickListener(v -> {
            vm.interrupt("REVIEW", "OTHER", "分心");
            Toast.makeText(getContext(), "已记录中断", Toast.LENGTH_SHORT).show();
        });
        root.addView(btnInterrupt);

        // Weekly report
        TextView reportTitle = new TextView(getContext());
        reportTitle.setText("本周专注分析");
        reportTitle.setTextSize(14);
        reportTitle.setTextColor(TEXT_HINT);
        reportTitle.setPadding(0, dp(24), 0, dp(8));
        root.addView(reportTitle);

        TextView tvReport = new TextView(getContext());
        tvReport.setText("生成中...");
        tvReport.setTextSize(13);
        tvReport.setTextColor(TEXT_SECONDARY);
        tvReport.setLineSpacing(dp(4), 1.2f);
        root.addView(tvReport);

        scroll.addView(root);

        vm = new ViewModelProvider(this).get(FocusViewModel.class);
        vm.isRunning().observe(getViewLifecycleOwner(), running -> {});
        vm.getStatus().observe(getViewLifecycleOwner(), s -> tvStatus.setText(s));
        vm.getElapsed().observe(getViewLifecycleOwner(), secs -> {
            int m = secs / 60, s = secs % 60;
            tvTimer.setText(String.format("%02d:%02d", m, s));
        });
        vm.getPomodoro().observe(getViewLifecycleOwner(), cnt -> tvPomodoro.setText("× " + cnt));
        vm.getWeeklyReport().observe(getViewLifecycleOwner(), report -> {
            if (report != null && !report.isEmpty()) tvReport.setText(report);
        });
        vm.loadWeeklyReport();

        return scroll;
    }
}
