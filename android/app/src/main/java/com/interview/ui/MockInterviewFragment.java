package com.interview.ui;

import android.graphics.Color;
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

import com.interview.R;
import com.interview.viewmodel.MockViewModel;

import static com.interview.ui.UiUtils.*;

public class MockInterviewFragment extends Fragment {

    private MockViewModel vm;
    private LinearLayout root, btnPanel;
    private TextView tvProgress, tvQuestion;
    private LinearLayout tvFeedback, tvReport;
    private android.widget.EditText etAnswer;
    private TextView btnStart, btnSubmit, btnNext, btnFinish;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        ScrollView scroll = new ScrollView(getContext());
        scroll.setBackgroundColor(BG);

        root = new LinearLayout(getContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(20), dp(16), dp(24));

        // Header row: title + progress
        LinearLayout headerRow = new LinearLayout(getContext());
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = pageTitle("模拟面试", getContext());
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        title.setLayoutParams(tlp);
        headerRow.addView(title);

        tvProgress = new TextView(getContext());
        tvProgress.setText("");
        tvProgress.setTextSize(13);
        tvProgress.setTextColor(TEXT_HINT);
        headerRow.addView(tvProgress);
        root.addView(headerRow);

        // Question area
        tvQuestion = new TextView(getContext());
        tvQuestion.setText("点击下方按钮开始模拟面试");
        tvQuestion.setTextSize(16);
        tvQuestion.setTextColor(TEXT_PRIMARY);
        tvQuestion.setLineSpacing(dp(4), 1.3f);
        tvQuestion.setPadding(0, dp(20), 0, dp(16));
        root.addView(tvQuestion);

        // Answer input
        etAnswer = new android.widget.EditText(getContext());
        etAnswer.setHint("请在此输入你的回答...");
        etAnswer.setTextSize(15);
        etAnswer.setTextColor(TEXT_PRIMARY);
        etAnswer.setHintTextColor(TEXT_HINT);
        etAnswer.setBackgroundColor(SURFACE_VARIANT);
        etAnswer.setPadding(dp(16), dp(12), dp(16), dp(12));
        etAnswer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(160)));
        etAnswer.setVisibility(View.GONE);
        root.addView(etAnswer);

        // Button panel
        btnPanel = new LinearLayout(getContext());
        btnPanel.setOrientation(LinearLayout.HORIZONTAL);
        btnPanel.setPadding(0, dp(16), 0, 0);

        btnStart = actionBtn("开始面试", PRIMARY, v -> startMock());
        btnPanel.addView(btnStart);

        btnSubmit = actionBtn("提交回答", SUCCESS, v -> submitAnswer());
        btnSubmit.setVisibility(View.GONE);
        btnPanel.addView(btnSubmit);

        btnNext = actionBtn("下一题", PRIMARY, v -> nextQuestion());
        btnNext.setVisibility(View.GONE);
        btnPanel.addView(btnNext);

        btnFinish = actionBtn("结束面试", ERROR, v -> vm.finish());
        btnFinish.setVisibility(View.GONE);
        btnPanel.addView(btnFinish);

        root.addView(btnPanel);

        // AI feedback area
        TextView feedbackLabel = sectionTitle("AI 评价", getContext());
        feedbackLabel.setPadding(0, dp(20), 0, dp(8));
        root.addView(feedbackLabel);

        tvFeedback = new LinearLayout(getContext());
        tvFeedback.setOrientation(LinearLayout.VERTICAL);
        root.addView(tvFeedback);

        // Final report
        tvReport = new LinearLayout(getContext());
        tvReport.setOrientation(LinearLayout.VERTICAL);
        tvReport.setVisibility(View.GONE);
        root.addView(tvReport);

        scroll.addView(root);

        vm = new ViewModelProvider(this).get(MockViewModel.class);
        observeViewModel();

        return scroll;
    }

    private void observeViewModel() {
        vm.currentQuestion.observe(getViewLifecycleOwner(), q -> {
            if (q != null) {
                int p = vm.progress.getValue() != null ? vm.progress.getValue() : 1;
                tvQuestion.setText("第" + p + "题\n\n" + q.getQuestionText());
                etAnswer.setText("");
                etAnswer.setVisibility(View.VISIBLE);
                btnStart.setVisibility(View.GONE);
                btnSubmit.setVisibility(View.VISIBLE);
                btnNext.setVisibility(View.GONE);
                btnFinish.setVisibility(View.GONE);
            }
        });

        vm.aiFeedback.observe(getViewLifecycleOwner(), feedback -> {
            if (feedback != null && !feedback.isEmpty()) {
                tvFeedback.removeAllViews();
                tvFeedback.addView(renderMarkdown(feedback, getContext()));
            }
        });

        vm.canGoNext.observe(getViewLifecycleOwner(), canNext -> {
            if (canNext != null && canNext) {
                btnSubmit.setVisibility(View.GONE);
                btnNext.setVisibility(View.VISIBLE);
                btnFinish.setVisibility(View.VISIBLE);
            }
        });

        vm.progress.observe(getViewLifecycleOwner(), p -> {
            if (p != null && p > 0) {
                tvProgress.setText(p + " / " + vm.getTotalQuestions());
            }
        });

        vm.finalReport.observe(getViewLifecycleOwner(), report -> {
            if (report != null) {
                tvReport.setVisibility(View.VISIBLE);
                tvReport.removeAllViews();
                tvReport.addView(renderMarkdown(report, getContext()));
                tvQuestion.setText("面试已结束");
                etAnswer.setVisibility(View.GONE);
                btnSubmit.setVisibility(View.GONE);
                btnNext.setVisibility(View.GONE);
                btnFinish.setVisibility(View.GONE);
            }
        });

        vm.isFinished.observe(getViewLifecycleOwner(), finished -> {
            if (finished != null && finished) {
                btnStart.setVisibility(View.VISIBLE);
                btnStart.setText("再来一次");
            }
        });

        vm.error.observe(getViewLifecycleOwner(), err -> {
            if (err != null) {
                Toast.makeText(getContext(), err, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startMock() {
        vm.startMock(null, "UNKNOWN", 5);
    }

    private void submitAnswer() {
        String answer = etAnswer.getText().toString().trim();
        if (answer.isEmpty()) {
            Toast.makeText(getContext(), "请先输入回答", Toast.LENGTH_SHORT).show();
            return;
        }
        vm.submitAnswer(answer);
    }

    private void nextQuestion() {
        vm.nextQuestion();
    }
}
