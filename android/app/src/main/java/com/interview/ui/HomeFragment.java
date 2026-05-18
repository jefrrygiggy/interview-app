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
import com.interview.model.BriefVO;
import com.interview.model.Question;
import com.interview.viewmodel.HomeViewModel;
import java.util.List;

import static com.interview.ui.UiUtils.*;

public class HomeFragment extends Fragment {

    private HomeViewModel vm;
    private LinearLayout root, reviewList;
    private TextView tvTodayReview, tvDaysUntil, tvNewUnknown, tvAiSuggestion;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c,
                             @Nullable Bundle savedInstanceState) {
        ScrollView scroll = new ScrollView(getContext());
        scroll.setBackgroundColor(BG);

        root = new LinearLayout(getContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(20), dp(16), dp(24));

        // === Daily Brief Card ===
        LinearLayout card = card(getContext());

        TextView cardTitle = new TextView(getContext());
        cardTitle.setText("今日简报");
        cardTitle.setTextSize(16);
        cardTitle.setTextColor(TEXT_PRIMARY);
        cardTitle.setTypeface(null, Typeface.BOLD);
        card.addView(cardTitle);

        // 3-column metrics
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(16), 0, dp(8));
        tvTodayReview = addMetric(row, "0", "待复习", PRIMARY);
        tvDaysUntil = addMetric(row, "--", "距面试", PRIMARY_DARK);
        tvNewUnknown = addMetric(row, "0", "新不会", WARNING);
        card.addView(row);

        // AI suggestion
        LinearLayout aiBox = new LinearLayout(getContext());
        aiBox.setBackgroundColor(PRIMARY_LIGHT);
        aiBox.setPadding(dp(12), dp(10), dp(12), dp(10));
        aiBox.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tvAiSuggestion = new TextView(getContext());
        tvAiSuggestion.setText("加载中...");
        tvAiSuggestion.setTextSize(13);
        tvAiSuggestion.setTextColor(TEXT_SECONDARY);
        tvAiSuggestion.setLineSpacing(dp(4), 1.2f);
        aiBox.addView(tvAiSuggestion);
        card.addView(aiBox);
        root.addView(card);

        // === Quick Actions ===
        LinearLayout quick = new LinearLayout(getContext());
        quick.setOrientation(LinearLayout.HORIZONTAL);
        quick.setPadding(0, dp(12), 0, dp(16));

        quick.addView(actionBtn("开始复习", PRIMARY, v -> vm.loadReviews()));
        quick.addView(actionBtn("模拟面试", PRIMARY_DARK, v ->
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(com.interview.R.id.fragmentContainer, new MockInterviewFragment())
                        .addToBackStack(null).commit()));
        quick.addView(actionBtn("开始专注", SECONDARY, v ->
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(com.interview.R.id.fragmentContainer, new FocusFragment())
                        .addToBackStack(null).commit()));
        root.addView(quick);

        // === Today's Review ===
        TextView reviewTitle = sectionTitle("今日待复习", getContext());
        reviewTitle.setPadding(dp(4), 0, 0, dp(8));
        root.addView(reviewTitle);

        reviewList = new LinearLayout(getContext());
        reviewList.setOrientation(LinearLayout.VERTICAL);
        root.addView(reviewList);

        scroll.addView(root);

        vm = new ViewModelProvider(this).get(HomeViewModel.class);
        vm.getBrief().observe(getViewLifecycleOwner(), this::updateBrief);
        vm.getReviews().observe(getViewLifecycleOwner(), this::updateReviews);
        vm.getError().observe(getViewLifecycleOwner(), e -> {
            if (e != null) Toast.makeText(getContext(), e, Toast.LENGTH_SHORT).show();
        });
        vm.loadBrief();
        vm.loadReviews();

        return scroll;
    }

    private void updateReviews(List<Question> list) {
        reviewList.removeAllViews();
        if (list == null || list.isEmpty()) {
            reviewList.addView(emptyState("今天没有待复习的题目\n去 AI 问答学习新题吧", "", getContext()));
            return;
        }
        for (Question q : list) {
            reviewList.addView(reviewCard(q));
        }
    }

    private View reviewCard(Question q) {
        LinearLayout mCard = card(getContext());

        TextView text = new TextView(getContext());
        text.setText(q.getQuestionText());
        text.setTextSize(14);
        text.setTextColor(TEXT_PRIMARY);
        text.setLineSpacing(dp(4), 1.2f);
        mCard.addView(text);

        // Action buttons
        LinearLayout btns = new LinearLayout(getContext());
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setPadding(0, dp(10), 0, 0);

        TextView btnDone = actionBtn("完成", SUCCESS, v -> {
            vm.reviewDone(q.getId());
            Toast.makeText(getContext(), "已完成", Toast.LENGTH_SHORT).show();
        });
        btns.addView(btnDone);

        TextView btnSkip = new TextView(getContext());
        btnSkip.setText("跳过");
        btnSkip.setTextSize(12);
        btnSkip.setTextColor(TEXT_HINT);
        btnSkip.setPadding(dp(14), dp(6), dp(14), dp(6));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.setMargins(dp(10), 0, 0, 0);
        btnSkip.setLayoutParams(slp);
        btnSkip.setOnClickListener(v -> {
            vm.reviewSkip(q.getId());
            Toast.makeText(getContext(), "已跳过，明天见", Toast.LENGTH_SHORT).show();
        });
        btns.addView(btnSkip);
        mCard.addView(btns);
        return mCard;
    }

    private TextView addMetric(LinearLayout parent, String val, String label, int color) {
        LinearLayout mc = new LinearLayout(getContext());
        mc.setOrientation(LinearLayout.VERTICAL);
        mc.setGravity(Gravity.CENTER);
        mc.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tv = new TextView(getContext());
        tv.setText(val);
        tv.setTextSize(26);
        tv.setTextColor(color);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setGravity(Gravity.CENTER);
        mc.addView(tv);

        TextView lb = new TextView(getContext());
        lb.setText(label);
        lb.setTextSize(11);
        lb.setTextColor(TEXT_HINT);
        lb.setGravity(Gravity.CENTER);
        mc.addView(lb);
        parent.addView(mc);
        return tv;
    }

    private void updateBrief(BriefVO brief) {
        if (brief == null) return;
        tvTodayReview.setText(String.valueOf(brief.getTodayReviewCount() != null ? brief.getTodayReviewCount() : 0));
        tvDaysUntil.setText(brief.getDaysUntilInterview() != null ? String.valueOf(brief.getDaysUntilInterview()) : "--");
        tvNewUnknown.setText(String.valueOf(brief.getYesterdayNewUnknown() != null ? brief.getYesterdayNewUnknown() : 0));
        tvAiSuggestion.setText(brief.getAiSuggestedPath() != null ? brief.getAiSuggestedPath() : "暂无建议");
    }
}
