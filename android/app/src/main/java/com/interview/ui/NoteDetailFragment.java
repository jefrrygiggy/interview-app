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
import com.interview.model.InterviewNote;
import com.interview.viewmodel.NoteViewModel;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import static com.interview.ui.UiUtils.*;

public class NoteDetailFragment extends Fragment {

    private NoteViewModel vm;
    private long noteId;
    private LinearLayout root;
    private TextView tvCompany, tvPosition, tvDate, tvRound, tvDifficulty, tvResult, tvContent;
    private LinearLayout tvReport;
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    public static NoteDetailFragment newInstance(long noteId) {
        NoteDetailFragment f = new NoteDetailFragment();
        Bundle args = new Bundle();
        args.putLong("noteId", noteId);
        f.setArguments(args);
        return f;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            noteId = getArguments().getLong("noteId");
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

        // Title
        root.addView(pageTitle("面经详情", getContext()));

        // Company + Position
        tvCompany = new TextView(getContext());
        tvCompany.setTextSize(18);
        tvCompany.setTextColor(TEXT_PRIMARY);
        tvCompany.setTypeface(null, android.graphics.Typeface.BOLD);
        tvCompany.setPadding(0, dp(16), 0, dp(4));
        root.addView(tvCompany);

        tvPosition = new TextView(getContext());
        tvPosition.setTextSize(14);
        tvPosition.setTextColor(TEXT_SECONDARY);
        root.addView(tvPosition);

        // Info row
        LinearLayout infoRow = new LinearLayout(getContext());
        infoRow.setOrientation(LinearLayout.HORIZONTAL);
        infoRow.setPadding(0, dp(12), 0, dp(12));
        tvDate = infoItem(infoRow, "面试日期", "--");
        tvRound = infoItem(infoRow, "面试轮次", "--");
        tvDifficulty = infoItem(infoRow, "难度", "--");
        tvResult = infoItem(infoRow, "结果", "--");
        root.addView(infoRow);

        // Content section
        TextView contentLabel = sectionTitle("面试详情", getContext());
        root.addView(contentLabel);

        tvContent = new TextView(getContext());
        tvContent.setTextSize(15);
        tvContent.setTextColor(TEXT_PRIMARY);
        tvContent.setLineSpacing(dp(4), 1.3f);
        root.addView(tvContent);

        // Generate Report button
        TextView btnReport = actionBtn("生成复盘报告", PRIMARY, v -> generateReport(), getContext());
        btnReport.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) btnReport.getLayoutParams()).setMargins(0, dp(20), 0, 0);
        btnReport.setGravity(Gravity.CENTER);
        root.addView(btnReport);

        // Report content
        tvReport = new LinearLayout(getContext());
        tvReport.setOrientation(LinearLayout.VERTICAL);
        tvReport.setVisibility(View.GONE);
        root.addView(tvReport);

        // Edit + Delete
        LinearLayout editRow = new LinearLayout(getContext());
        editRow.setOrientation(LinearLayout.HORIZONTAL);
        editRow.setPadding(0, dp(16), 0, 0);

        TextView btnEdit = new TextView(getContext());
        btnEdit.setText("编辑");
        btnEdit.setTextSize(13);
        btnEdit.setTextColor(PRIMARY);
        btnEdit.setBackgroundColor(PRIMARY_LIGHT);
        btnEdit.setPadding(dp(16), dp(10), dp(16), dp(10));
        btnEdit.setGravity(Gravity.CENTER);
        btnEdit.setOnClickListener(v -> showEditDialog());
        editRow.addView(btnEdit);

        TextView btnDelete = new TextView(getContext());
        btnDelete.setText("删除");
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
                        vm.deleteNote(noteId);
                        requireActivity().getSupportFragmentManager().popBackStack();
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });
        editRow.addView(btnDelete);
        root.addView(editRow);

        scroll.addView(root);

        vm = new ViewModelProvider(this).get(NoteViewModel.class);
        vm.getDetail().observe(getViewLifecycleOwner(), this::displayNote);
        vm.getError().observe(getViewLifecycleOwner(), e -> {
            if (e != null) Toast.makeText(getContext(), e, Toast.LENGTH_SHORT).show();
        });
        vm.getToast().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        });
        vm.getReport().observe(getViewLifecycleOwner(), report -> {
            if (report != null && !report.isEmpty()) {
                tvReport.setVisibility(View.VISIBLE);
                tvReport.removeAllViews();
                tvReport.addView(renderMarkdown(report, getContext()));
            }
        });
        vm.loadDetail(noteId);

        return scroll;
    }

    private TextView infoItem(LinearLayout parent, String label, String value) {
        LinearLayout col = new LinearLayout(getContext());
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView v = new TextView(getContext());
        v.setText(value);
        v.setTextSize(14);
        v.setTextColor(TEXT_PRIMARY);
        v.setGravity(Gravity.CENTER);
        col.addView(v);

        TextView l = new TextView(getContext());
        l.setText(label);
        l.setTextSize(11);
        l.setTextColor(TEXT_HINT);
        l.setGravity(Gravity.CENTER);
        col.addView(l);

        parent.addView(col);
        return v;
    }

    private void displayNote(InterviewNote note) {
        tvCompany.setText(note.getCompany() != null ? note.getCompany() : "");
        tvPosition.setText(note.getPosition() != null ? note.getPosition() : "");

        if (note.getInterviewDate() != null) {
            tvDate.setText(note.getInterviewDate().toString());
        }
        if (note.getRound() != null) {
            tvRound.setText("第" + note.getRound() + "轮");
        }
        if (note.getDifficulty() != null) {
            tvDifficulty.setText(note.getDifficulty() + "/5");
        }
        if (note.getResult() != null) {
            tvResult.setText(note.getResult());
            if ("PASS".equals(note.getResult())) {
                tvResult.setTextColor(SUCCESS);
            } else if ("FAIL".equals(note.getResult())) {
                tvResult.setTextColor(ERROR);
            }
        }

        tvContent.setText(note.getContent() != null ? note.getContent() : "(无内容)");
    }

    private void generateReport() {
        tvReport.setVisibility(View.VISIBLE);
        tvReport.removeAllViews();
        TextView loading = new TextView(getContext());
        loading.setText("正在生成复盘报告...");
        loading.setTextSize(14);
        loading.setTextColor(TEXT_HINT);
        tvReport.addView(loading);
        vm.generateReport(noteId);
    }

    private void showEditDialog() {
        InterviewNote current = vm.getDetail().getValue();
        if (current == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("编辑面经");
        LinearLayout form = new LinearLayout(getContext());
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(40), dp(20), dp(40), 0);

        final EditText etCompany = new EditText(getContext());
        etCompany.setHint("公司名");
        etCompany.setText(current.getCompany());
        form.addView(etCompany);

        final EditText etPosition = new EditText(getContext());
        etPosition.setHint("岗位");
        etPosition.setText(current.getPosition());
        form.addView(etPosition);

        final EditText etContent = new EditText(getContext());
        etContent.setHint("面经内容");
        etContent.setMinLines(3);
        etContent.setText(current.getContent());
        form.addView(etContent);

        builder.setView(form);
        builder.setPositiveButton("保存", (d, w) -> {
            Map<String, Object> body = new HashMap<>();
            body.put("company", etCompany.getText().toString().trim());
            body.put("position", etPosition.getText().toString().trim());
            body.put("content", etContent.getText().toString().trim());
            if (current.getInterviewDate() != null) {
                body.put("interviewDate", current.getInterviewDate());
            }
            vm.updateNote(noteId, body);
        });
        builder.setNegativeButton("取消", null);
        builder.show();
    }
}
