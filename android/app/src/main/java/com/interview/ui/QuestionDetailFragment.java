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
import com.google.android.material.card.MaterialCardView;
import com.interview.model.Question;
import com.interview.viewmodel.QuestionViewModel;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static com.interview.ui.UiUtils.*;

public class QuestionDetailFragment extends Fragment {

    private QuestionViewModel vm;
    private long questionId;
    private LinearLayout root;
    private TextView tvQuestion, tvMyAnswer, tvAiAnswer, tvStatus, tvTags;
    private Question currentQuestion;

    public static QuestionDetailFragment newInstance(long questionId) {
        QuestionDetailFragment f = new QuestionDetailFragment();
        Bundle args = new Bundle();
        args.putLong("questionId", questionId);
        f.setArguments(args);
        return f;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            questionId = getArguments().getLong("questionId");
        }
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        ScrollView scroll = new ScrollView(getContext());
        scroll.setBackgroundColor(BG);

        root = new LinearLayout(getContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(20), dp(16), dp(24));

        // Back link
        TextView back = new TextView(getContext());
        back.setText("← 题库");
        back.setTextSize(13);
        back.setTextColor(PRIMARY);
        back.setPadding(0, 0, 0, dp(16));
        back.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());
        root.addView(back);

        // Status badge
        tvStatus = new TextView(getContext());
        tvStatus.setTextSize(12);
        tvStatus.setTextColor(Color.WHITE);
        tvStatus.setPadding(dp(12), dp(4), dp(12), dp(4));
        tvStatus.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(tvStatus);

        // Tags
        tvTags = new TextView(getContext());
        tvTags.setTextSize(12);
        tvTags.setTextColor(TEXT_HINT);
        tvTags.setPadding(0, dp(8), 0, dp(8));
        root.addView(tvTags);

        // Action button row
        LinearLayout actionRow = new LinearLayout(getContext());
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        actionRow.setPadding(0, 0, 0, dp(16));

        actionRow.addView(smallButton("标记学习中", PRIMARY_LIGHT, PRIMARY, v ->
                vm.updateStatus(questionId, "LEARNING"), getContext()));
        actionRow.addView(smallButton("已掌握", SUCCESS_LIGHT, SUCCESS, v ->
                vm.updateStatus(questionId, "MASTERED"), getContext()));

        root.addView(actionRow);

        // Question card
        MaterialCardView qCard = materialCard(getContext());
        TextView qLabel = new TextView(getContext());
        qLabel.setText("题目");
        qLabel.setTextSize(11);
        qLabel.setTextColor(PRIMARY);
        qLabel.setPadding(0, 0, 0, dp(8));
        qCard.addView(qLabel);

        tvQuestion = new TextView(getContext());
        tvQuestion.setTextSize(15);
        tvQuestion.setTextColor(TEXT_PRIMARY);
        tvQuestion.setLineSpacing(dp(4), 1.2f);
        qCard.addView(tvQuestion);
        root.addView(qCard);

        // My Answer section
        addSection("我的回答", tvMyAnswer = new TextView(getContext()));

        // AI Answer card (highlighted)
        MaterialCardView aiCard = highlightCard(getContext());
        TextView aiLabel = new TextView(getContext());
        aiLabel.setText("AI 参考答案");
        aiLabel.setTextSize(11);
        aiLabel.setTextColor(PRIMARY);
        aiLabel.setPadding(0, 0, 0, dp(8));
        aiCard.addView(aiLabel);

        tvAiAnswer = new TextView(getContext());
        tvAiAnswer.setTextSize(15);
        tvAiAnswer.setTextColor(TEXT_PRIMARY);
        tvAiAnswer.setLineSpacing(dp(4), 1.2f);
        aiCard.addView(tvAiAnswer);
        root.addView(aiCard);

        // Edit + Delete buttons
        LinearLayout editRow = new LinearLayout(getContext());
        editRow.setOrientation(LinearLayout.HORIZONTAL);
        editRow.setPadding(0, dp(16), 0, 0);

        TextView btnEdit = new TextView(getContext());
        btnEdit.setText("✎ 编辑");
        btnEdit.setTextSize(13);
        btnEdit.setTextColor(PRIMARY);
        btnEdit.setBackgroundColor(PRIMARY_LIGHT);
        btnEdit.setPadding(dp(16), dp(10), dp(16), dp(10));
        btnEdit.setGravity(Gravity.CENTER);
        btnEdit.setOnClickListener(v -> showEditDialog());
        editRow.addView(btnEdit);

        TextView btnDelete = new TextView(getContext());
        btnDelete.setText("✕ 删除");
        btnDelete.setTextSize(13);
        btnDelete.setTextColor(ERROR);
        btnDelete.setBackgroundColor(ERROR_LIGHT);
        btnDelete.setPadding(dp(16), dp(10), dp(16), dp(10));
        btnDelete.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.setMargins(dp(10), 0, 0, 0);
        btnDelete.setLayoutParams(dlp);
        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(getContext())
                    .setTitle("确认删除")
                    .setMessage("删除后数据不可恢复")
                    .setPositiveButton("删除", (d, w) -> {
                        vm.deleteQuestion(questionId);
                        requireActivity().getSupportFragmentManager().popBackStack();
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });
        editRow.addView(btnDelete);
        root.addView(editRow);

        // Related questions
        TextView relatedLabel = new TextView(getContext());
        relatedLabel.setText("关联题目");
        relatedLabel.setTextSize(12);
        relatedLabel.setTextColor(TEXT_HINT);
        relatedLabel.setPadding(0, dp(20), 0, dp(8));
        root.addView(relatedLabel);

        LinearLayout relatedList = new LinearLayout(getContext());
        relatedList.setOrientation(LinearLayout.VERTICAL);
        root.addView(relatedList);

        scroll.addView(root);

        vm = new ViewModelProvider(this).get(QuestionViewModel.class);
        vm.getDetail().observe(getViewLifecycleOwner(), q -> {
            currentQuestion = q;
            displayQuestion(q);
        });
        vm.getError().observe(getViewLifecycleOwner(), e -> {
            if (e != null) Toast.makeText(getContext(), e, Toast.LENGTH_SHORT).show();
        });
        vm.getToast().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        });
        vm.getRelated().observe(getViewLifecycleOwner(), rels -> {
            relatedList.removeAllViews();
            if (rels == null || rels.isEmpty()) {
                TextView none = new TextView(getContext());
                none.setText("暂无关联题目");
                none.setTextSize(12);
                none.setTextColor(TEXT_HINT);
                relatedList.addView(none);
                return;
            }
            for (Question rel : rels) {
                relatedList.addView(relatedCard(rel));
            }
        });
        vm.loadDetail(questionId);
        vm.loadRelated(questionId);

        return scroll;
    }

    private void addSection(String label, TextView content) {
        TextView labelView = new TextView(getContext());
        labelView.setText(label);
        labelView.setTextSize(14);
        labelView.setTextColor(TEXT_HINT);
        labelView.setPadding(0, dp(16), 0, dp(8));
        root.addView(labelView);

        content.setTextSize(15);
        content.setTextColor(TEXT_PRIMARY);
        content.setLineSpacing(dp(4), 1.2f);
        root.addView(content);
    }

    private void displayQuestion(Question q) {
        if (q == null) return;

        String st = q.getStatus() != null ? q.getStatus() : "UNKNOWN";
        tvStatus.setText(st.equals("MASTERED") ? "已掌握" : st.equals("LEARNING") ? "学习中" : "不会");
        if ("MASTERED".equals(st)) tvStatus.setBackgroundColor(SUCCESS);
        else if ("LEARNING".equals(st)) tvStatus.setBackgroundColor(PRIMARY);
        else tvStatus.setBackgroundColor(WARNING);

        tvQuestion.setText(q.getQuestionText() != null ? q.getQuestionText() : "(无题干)");

        String myAnswer = q.getMyAnswer();
        tvMyAnswer.setText(myAnswer != null && !myAnswer.isEmpty() ? myAnswer : "(未填写)");

        String aiAnswer = q.getAiAnswer();
        tvAiAnswer.setText(aiAnswer != null && !aiAnswer.isEmpty() ? aiAnswer : "(暂无AI答案)");

        if (q.getTags() != null && !q.getTags().isEmpty()) {
            tvTags.setText("标签: " + String.join(", ", q.getTags()));
        } else {
            tvTags.setVisibility(View.GONE);
        }
    }

    private void showEditDialog() {
        if (currentQuestion == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("编辑题目");

        LinearLayout form = new LinearLayout(getContext());
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(40), dp(20), dp(40), 0);

        EditText etQuestion = new EditText(getContext());
        etQuestion.setHint("题干");
        etQuestion.setText(currentQuestion.getQuestionText());
        form.addView(etQuestion);

        EditText etMyAnswer = new EditText(getContext());
        etMyAnswer.setHint("我的回答");
        etMyAnswer.setText(currentQuestion.getMyAnswer());
        form.addView(etMyAnswer);

        EditText etTags = new EditText(getContext());
        etTags.setHint("标签(逗号分隔)");
        if (currentQuestion.getTags() != null) {
            etTags.setText(String.join(",", currentQuestion.getTags()));
        }
        form.addView(etTags);

        builder.setView(form);
        builder.setPositiveButton("保存", (d, w) -> {
            Map<String, Object> body = new HashMap<>();
            body.put("questionText", etQuestion.getText().toString());
            body.put("myAnswer", etMyAnswer.getText().toString());
            String tags = etTags.getText().toString().trim();
            if (!tags.isEmpty()) {
                body.put("tags", tags.split(","));
            }
            vm.updateQuestion(questionId, body);
        });
        builder.setNegativeButton("取消", null);
        builder.show();
    }

    private View relatedCard(Question q) {
        MaterialCardView mCard = highlightCard(getContext());
        mCard.setContentPadding(dp(14), dp(10), dp(14), dp(10));

        TextView tv = new TextView(getContext());
        tv.setText(q.getQuestionText());
        tv.setTextSize(13);
        tv.setTextColor(TEXT_PRIMARY);
        tv.setLineSpacing(dp(3), 1.2f);
        mCard.addView(tv);

        mCard.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(com.interview.R.id.fragmentContainer, QuestionDetailFragment.newInstance(q.getId()))
                    .addToBackStack(null).commit();
        });
        return mCard;
    }
}
