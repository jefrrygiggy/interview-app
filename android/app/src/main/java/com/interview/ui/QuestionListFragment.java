package com.interview.ui;

import android.app.AlertDialog;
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
import com.interview.model.Question;
import com.interview.viewmodel.QuestionViewModel;
import java.util.List;

import static com.interview.ui.UiUtils.*;

public class QuestionListFragment extends Fragment {

    private QuestionViewModel vm;
    private LinearLayout listContainer, tabBar;
    private TextView tvCount;
    private String currentStatus = null;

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
        titleRow.setPadding(0, 0, 0, 0);

        TextView title = pageTitle("题库", getContext());
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        title.setLayoutParams(tlp);
        titleRow.addView(title);

        TextView btnCreate = actionBtn("+ 添加", PRIMARY, v -> showCreateDialog(), getContext());
        titleRow.addView(btnCreate);
        root.addView(titleRow);

        tvCount = new TextView(getContext());
        tvCount.setText("共 0 题");
        tvCount.setTextSize(12);
        tvCount.setTextColor(TEXT_HINT);
        tvCount.setPadding(dp(4), dp(4), 0, dp(12));
        root.addView(tvCount);

        // Filter tabs
        tabBar = new LinearLayout(getContext());
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setPadding(0, 0, 0, dp(16));
        addFilterTab("全部", null, true);
        addFilterTab("不会", "UNKNOWN", false);
        addFilterTab("学习中", "LEARNING", false);
        addFilterTab("已掌握", "MASTERED", false);
        root.addView(tabBar);

        listContainer = new LinearLayout(getContext());
        listContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(listContainer);

        scroll.addView(root);

        vm = new ViewModelProvider(this).get(QuestionViewModel.class);
        vm.getQuestions().observe(getViewLifecycleOwner(), list -> {
            tvCount.setText("共 " + list.size() + " 题");
            showList(list);
        });
        vm.getToast().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        });
        vm.loadList(null, null);
        return scroll;
    }

    private void addFilterTab(String name, String status, boolean active) {
        View.OnClickListener listener = v -> {
            currentStatus = status;
            vm.loadList(status, null);
            refreshTabs(v);
        };
        tabBar.addView(filterTab(name, active, listener, getContext()));
    }

    private void refreshTabs(View selected) {
        for (int i = 0; i < tabBar.getChildCount(); i++) {
            View child = tabBar.getChildAt(i);
            if (child instanceof TextView) {
                boolean sel = child == selected;
                child.setBackgroundColor(sel ? PRIMARY : SURFACE_VARIANT);
                ((TextView) child).setTextColor(sel ? Color.WHITE : TEXT_SECONDARY);
            }
        }
    }

    private void showList(List<Question> list) {
        listContainer.removeAllViews();
        if (list.isEmpty()) {
            listContainer.addView(emptyState("暂无题目\n去 AI 问答学习新知识吧", "📚", getContext()));
            return;
        }
        for (Question q : list) listContainer.addView(qCard(q));
    }

    private View qCard(Question q) {
        LinearLayout card = card(getContext());

        TextView text = new TextView(getContext());
        text.setText(q.getQuestionText());
        text.setTextSize(15);
        text.setTextColor(TEXT_PRIMARY);
        text.setLineSpacing(dp(4), 1.2f);
        card.addView(text);

        // Chips row
        LinearLayout tags = new LinearLayout(getContext());
        tags.setOrientation(LinearLayout.HORIZONTAL);
        tags.setPadding(0, dp(10), 0, 0);

        String st = q.getStatus();
        if ("MASTERED".equals(st))
            tags.addView(materialChip("已掌握", SUCCESS_LIGHT, SUCCESS, getContext()));
        else if ("LEARNING".equals(st))
            tags.addView(materialChip("学习中", ACCENT_LIGHT, ACCENT, getContext()));
        else
            tags.addView(materialChip("不会", ERROR_LIGHT, ERROR, getContext()));

        if (q.getSource() != null)
            tags.addView(materialChip(q.getSource(), SURFACE_VARIANT, TEXT_HINT, getContext()));

        if (q.getTags() != null) {
            for (String t : q.getTags()) {
                if (t != null && !t.trim().isEmpty())
                    tags.addView(materialChip(t.trim(), PRIMARY_LIGHT, PRIMARY, getContext()));
            }
        }
        card.addView(tags);

        card.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(com.interview.R.id.fragmentContainer, QuestionDetailFragment.newInstance(q.getId()))
                    .addToBackStack(null).commit();
        });
        return card;
    }

    /** Backward-compat static for other fragments */
    static void empty(String msg, LinearLayout parent, android.content.Context ctx) {
        parent.addView(UiUtils.emptyState(msg, "", ctx));
    }

    private void showCreateDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("添加题目");

        LinearLayout form = new LinearLayout(getContext());
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(40), dp(20), dp(40), 0);

        final EditText etQuestion = new EditText(getContext());
        etQuestion.setHint("题干");
        form.addView(etQuestion);

        final EditText etAnswer = new EditText(getContext());
        etAnswer.setHint("我的回答");
        form.addView(etAnswer);

        final EditText etTags = new EditText(getContext());
        etTags.setHint("标签(逗号分隔)");
        form.addView(etTags);

        builder.setView(form);
        builder.setPositiveButton("创建", (d, w) -> {
            String question = etQuestion.getText().toString().trim();
            if (question.isEmpty()) return;
            java.util.Map<String, Object> body = new java.util.HashMap<>();
            body.put("questionText", question);
            body.put("myAnswer", etAnswer.getText().toString().trim());
            body.put("status", "UNKNOWN");
            String tags = etTags.getText().toString().trim();
            if (!tags.isEmpty()) {
                body.put("tags", java.util.Arrays.asList(tags.split(",")));
            }
            vm.createQuestion(body);
        });
        builder.setNegativeButton("取消", null);
        builder.show();
    }
}
