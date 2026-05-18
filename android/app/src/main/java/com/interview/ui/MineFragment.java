package com.interview.ui;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.interview.model.DailyLog;
import com.interview.viewmodel.MineViewModel;
import java.util.List;

import static com.interview.ui.UiUtils.*;

public class MineFragment extends Fragment {

    private MineViewModel vm;
    private LinearLayout metricRow, historyList;
    private TextView tvFocus, tvReview, tvNewQ, tvInterrupt, tvAiText;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c,
                             @Nullable Bundle savedInstanceState) {
        ScrollView scroll = new ScrollView(getContext());
        scroll.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(getContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(20), dp(16), dp(24));

        root.addView(pageTitle("我的", getContext()));

        // Today data card
        LinearLayout today = card(getContext());

        TextView todayTitle = new TextView(getContext());
        todayTitle.setText("今日数据");
        todayTitle.setTextSize(14);
        todayTitle.setTextColor(TEXT_HINT);
        today.addView(todayTitle);

        metricRow = new LinearLayout(getContext());
        metricRow.setOrientation(LinearLayout.HORIZONTAL);
        metricRow.setPadding(0, dp(14), 0, 0);
        tvFocus = addMetric(metricRow, "0", "专注(分)", PRIMARY);
        tvReview = addMetric(metricRow, "0", "复习题", PRIMARY_DARK);
        tvNewQ = addMetric(metricRow, "0", "新题", WARNING);
        tvInterrupt = addMetric(metricRow, "0", "中断", ERROR);
        today.addView(metricRow);
        root.addView(today);

        // AI comment card
        LinearLayout aiCard = card(getContext());
        aiCard.setBackgroundColor(PRIMARY_LIGHT);

        TextView aiTitle = new TextView(getContext());
        aiTitle.setText("AI 点评");
        aiTitle.setTextSize(13);
        aiTitle.setTextColor(PRIMARY);
        aiTitle.setTypeface(null, Typeface.BOLD);
        aiCard.addView(aiTitle);

        tvAiText = new TextView(getContext());
        tvAiText.setText("加载中...");
        tvAiText.setTextSize(13);
        tvAiText.setTextColor(TEXT_SECONDARY);
        tvAiText.setLineSpacing(dp(4), 1.2f);
        tvAiText.setPadding(0, dp(8), 0, 0);
        aiCard.addView(tvAiText);
        root.addView(aiCard);

        // Shortcut entries
        LinearLayout shortcuts = new LinearLayout(getContext());
        shortcuts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.setMargins(0, dp(16), 0, 0);
        shortcuts.setLayoutParams(slp);

        shortcuts.addView(shortcutBtn("稍后队列", v ->
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(com.interview.R.id.fragmentContainer, new InboxFragment())
                        .addToBackStack(null).commit()));
        shortcuts.addView(shortcutBtn("学习提醒", v ->
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(com.interview.R.id.fragmentContainer, new ReminderFragment())
                        .addToBackStack(null).commit()));
        root.addView(shortcuts);

        // History section
        TextView histTitle = new TextView(getContext());
        histTitle.setText("最近记录");
        histTitle.setTextSize(14);
        histTitle.setTextColor(TEXT_HINT);
        histTitle.setPadding(dp(4), dp(20), 0, dp(8));
        root.addView(histTitle);

        historyList = new LinearLayout(getContext());
        historyList.setOrientation(LinearLayout.VERTICAL);
        root.addView(historyList);

        scroll.addView(root);

        vm = new ViewModelProvider(this).get(MineViewModel.class);
        vm.getDailyLog().observe(getViewLifecycleOwner(), log -> {
            if (log != null) {
                tvFocus.setText(nz(log.getFocusMinutes()));
                tvReview.setText(nz(log.getReviewCount()));
                tvNewQ.setText(nz(log.getNewQuestionCount()));
                tvInterrupt.setText(nz(log.getInterruptCount()));
                tvAiText.setText(log.getAiComment() != null && !log.getAiComment().isEmpty()
                        ? log.getAiComment() : "暂无 AI 点评");
            }
        });
        vm.getHistory().observe(getViewLifecycleOwner(), this::showHistory);
        vm.loadAll();
        return scroll;
    }

    private void showHistory(List<DailyLog> logs) {
        historyList.removeAllViews();
        if (logs == null || logs.isEmpty()) {
            historyList.addView(emptyState("暂无历史数据", "📅", getContext()));
            return;
        }
        for (DailyLog l : logs) historyList.addView(logRow(l));
    }

    private View logRow(DailyLog l) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setBackgroundColor(SURFACE);
        row.setPadding(dp(14), dp(10), dp(14), dp(10));
        row.setElevation(dp(1));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.setMargins(0, 0, 0, dp(4));
        row.setLayoutParams(rlp);

        String ds = l.getLogDate();
        TextView dt = new TextView(getContext());
        dt.setText(ds != null && ds.length() >= 10 ? ds.substring(5) : ds);
        dt.setTextSize(12);
        dt.setTextColor(TEXT_HINT);
        row.addView(dt);

        LinearLayout nums = new LinearLayout(getContext());
        nums.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        nlp.setMargins(dp(14), 0, 0, 0);
        nums.setLayoutParams(nlp);

        nums.addView(mini("专注" + nz(l.getFocusMinutes()) + "m", PRIMARY));
        nums.addView(mini("复习" + nz(l.getReviewCount()), PRIMARY_DARK));
        nums.addView(mini("新题" + nz(l.getNewQuestionCount()), WARNING));
        row.addView(nums);
        return row;
    }

    private TextView addMetric(LinearLayout parent, String val, String label, int color) {
        return (TextView) metricColumn(val, label, color, getContext()).getChildAt(0);
    }

    private TextView mini(String text, int color) {
        TextView tv = new TextView(getContext());
        tv.setText(text);
        tv.setTextSize(10);
        tv.setTextColor(color);
        tv.setPadding(0, 0, dp(14), 0);
        return tv;
    }

    private String nz(Integer n) { return n == null ? "0" : String.valueOf(n); }

    private TextView shortcutBtn(String text, View.OnClickListener listener) {
        TextView tv = new TextView(getContext());
        tv.setText(text);
        tv.setTextSize(14);
        tv.setTextColor(PRIMARY);
        tv.setBackgroundColor(PRIMARY_LIGHT);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(10));
        tv.setLayoutParams(lp);
        tv.setOnClickListener(listener);
        return tv;
    }
}
