package com.interview.ui;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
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
import com.interview.model.InterviewNote;
import com.interview.viewmodel.NoteViewModel;
import java.util.List;

import static com.interview.ui.UiUtils.*;

public class NoteListFragment extends Fragment {

    private NoteViewModel vm;
    private LinearLayout list;
    private LinearLayout aiAnswerView;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c,
                             @Nullable Bundle savedInstanceState) {
        ScrollView scroll = new ScrollView(getContext());
        scroll.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(getContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(20), dp(16), dp(24));

        // Title row
        LinearLayout titleRow = new LinearLayout(getContext());
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setPadding(0, 0, 0, dp(8));

        TextView title = pageTitle("面经", getContext());
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        title.setLayoutParams(tlp);
        titleRow.addView(title);

        TextView btnCreate = actionBtn("+ 添加", PRIMARY, v -> showCreateDialog(), getContext());
        titleRow.addView(btnCreate);
        root.addView(titleRow);

        root.addView(subtitle("面试复盘记录", getContext()));

        // AI Answer entry
        TextView btnAiAnswer = actionBtn("AI 智能解答", SECONDARY, v -> showAiAnswerDialog(), getContext());
        LinearLayout.LayoutParams aiLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        aiLp.setMargins(0, 0, 0, dp(12));
        btnAiAnswer.setLayoutParams(aiLp);
        root.addView(btnAiAnswer);

        list = new LinearLayout(getContext());
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);

        scroll.addView(root);

        vm = new ViewModelProvider(this).get(NoteViewModel.class);
        vm.getNotes().observe(getViewLifecycleOwner(), this::showList);
        vm.getToast().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        });
        vm.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null) Toast.makeText(getContext(), err, Toast.LENGTH_SHORT).show();
        });
        vm.getAiAnswer().observe(getViewLifecycleOwner(), answer -> {
            if (answer != null && !answer.isEmpty() && aiAnswerView != null) {
                aiAnswerView.setVisibility(View.VISIBLE);
                aiAnswerView.removeAllViews();
                aiAnswerView.addView(renderMarkdown(answer, getContext()));
            }
        });
        vm.loadList();
        return scroll;
    }

    private void showList(List<InterviewNote> notes) {
        list.removeAllViews();
        if (notes.isEmpty()) {
            QuestionListFragment.empty("暂无面经记录\n去添加面试复盘吧", list, getContext());
            return;
        }
        for (InterviewNote n : notes) list.addView(nCard(n));
    }

    private View nCard(InterviewNote n) {
        LinearLayout mCard = card(getContext());

        // Company + Result
        LinearLayout row1 = new LinearLayout(getContext());
        row1.setOrientation(LinearLayout.HORIZONTAL);

        TextView company = new TextView(getContext());
        company.setText(n.getCompany());
        company.setTextSize(16);
        company.setTextColor(TEXT_PRIMARY);
        company.setTypeface(null, Typeface.BOLD);
        row1.addView(company);

        if (n.getResult() != null) {
            boolean pass = "PASS".equalsIgnoreCase(n.getResult());
            row1.addView(chip(pass ? "通过" : "未通过",
                    pass ? SUCCESS_LIGHT : ERROR_LIGHT,
                    pass ? SUCCESS : ERROR, getContext()));
        }
        mCard.addView(row1);

        // Position + Difficulty
        LinearLayout row2 = new LinearLayout(getContext());
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.setPadding(0, dp(6), 0, 0);

        if (n.getPosition() != null) {
            TextView pos = new TextView(getContext());
            pos.setText(n.getPosition());
            pos.setTextSize(13);
            pos.setTextColor(TEXT_SECONDARY);
            row2.addView(pos);
        }

        if (n.getDifficulty() != null) {
            StringBuilder sb = new StringBuilder("  ");
            int d = n.getDifficulty();
            for (int i = 0; i < 5; i++) sb.append(i < d ? "★" : "☆");
            TextView diff = new TextView(getContext());
            diff.setText(sb.toString());
            diff.setTextSize(11);
            diff.setTextColor(ACCENT);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dlp.setMargins(dp(14), 0, 0, 0);
            diff.setLayoutParams(dlp);
            row2.addView(diff);
        }
        mCard.addView(row2);

        mCard.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(com.interview.R.id.fragmentContainer, NoteDetailFragment.newInstance(n.getId()))
                    .addToBackStack(null).commit();
        });

        if (n.getContent() != null && !n.getContent().isEmpty()) {
            TextView content = new TextView(getContext());
            String ct = n.getContent();
            content.setText(ct.length() > 60 ? ct.substring(0, 60) + "..." : ct);
            content.setTextSize(12);
            content.setTextColor(TEXT_HINT);
            content.setPadding(0, dp(8), 0, 0);
            content.setLineSpacing(dp(3), 1.1f);
            mCard.addView(content);
        }
        return mCard;
    }

    private void showCreateDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("添加面经");

        LinearLayout form = new LinearLayout(getContext());
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(40), dp(20), dp(40), 0);

        final EditText etCompany = new EditText(getContext());
        etCompany.setHint("公司名");
        form.addView(etCompany);

        final EditText etPosition = new EditText(getContext());
        etPosition.setHint("岗位");
        form.addView(etPosition);

        final EditText etContent = new EditText(getContext());
        etContent.setHint("面经内容");
        etContent.setMinLines(3);
        form.addView(etContent);

        builder.setView(form);
        builder.setPositiveButton("创建", (d, w) -> {
            String company = etCompany.getText().toString().trim();
            if (company.isEmpty()) return;
            java.util.Map<String, Object> body = new java.util.HashMap<>();
            body.put("company", company);
            body.put("position", etPosition.getText().toString().trim());
            body.put("content", etContent.getText().toString().trim());
            body.put("result", "PENDING");
            body.put("interviewDate", java.time.LocalDate.now().toString());
            vm.createNote(body);
        });
        builder.setNegativeButton("取消", null);
        builder.show();
    }

    private void showAiAnswerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("AI 智能解答");

        LinearLayout form = new LinearLayout(getContext());
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(40), dp(20), dp(40), 0);

        final EditText etQuestion = new EditText(getContext());
        etQuestion.setHint("输入面试问题，AI 将为你生成详细答案");
        etQuestion.setMinLines(2);
        form.addView(etQuestion);

        aiAnswerView = new LinearLayout(getContext());
        aiAnswerView.setOrientation(LinearLayout.VERTICAL);
        aiAnswerView.setPadding(0, dp(12), 0, 0);
        aiAnswerView.setVisibility(View.GONE);
        form.addView(aiAnswerView);

        builder.setView(form);
        builder.setPositiveButton("生成答案", (d, w) -> {
            String question = etQuestion.getText().toString().trim();
            if (question.isEmpty()) return;
            aiAnswerView.setVisibility(View.VISIBLE);
            aiAnswerView.removeAllViews();
            TextView loading = new TextView(getContext());
            loading.setText("正在生成答案...");
            loading.setTextSize(14);
            loading.setTextColor(TEXT_HINT);
            aiAnswerView.addView(loading);
            vm.generateAiAnswer(question);
        });
        builder.setNegativeButton("关闭", null);
        builder.show();
    }
}
