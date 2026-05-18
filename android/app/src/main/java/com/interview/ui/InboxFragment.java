package com.interview.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.interview.model.Inbox;
import com.interview.viewmodel.InboxViewModel;
import java.util.List;

import static com.interview.ui.UiUtils.*;

public class InboxFragment extends Fragment {

    private InboxViewModel vm;
    private LinearLayout list;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c,
                             @Nullable Bundle savedInstanceState) {
        ScrollView scroll = new ScrollView(getContext());
        scroll.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(getContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(20), dp(16), dp(24));

        vm = new ViewModelProvider(this).get(InboxViewModel.class);
        vm.getItems().observe(getViewLifecycleOwner(), this::renderList);
        vm.getToastMsg().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        });

        // Back link
        TextView back = new TextView(getContext());
        back.setText("← 返回");
        back.setTextSize(13);
        back.setTextColor(PRIMARY);
        back.setPadding(0, 0, 0, dp(16));
        back.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());
        root.addView(back);

        root.addView(title("稍后队列", getContext()));
        root.addView(subtitle("快速捕获想法，稍后处理", getContext()));

        // Input bar
        LinearLayout inputBar = new LinearLayout(getContext());
        inputBar.setOrientation(LinearLayout.HORIZONTAL);
        inputBar.setBackgroundColor(SURFACE);
        inputBar.setPadding(dp(12), dp(10), dp(12), dp(10));
        inputBar.setElevation(dp(2));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ilp.setMargins(0, 0, 0, dp(14));
        inputBar.setLayoutParams(ilp);

        EditText input = new EditText(getContext());
        input.setHint("输入想法...");
        input.setTextSize(14);
        input.setHintTextColor(TEXT_HINT);
        input.setBackgroundColor(SURFACE_VARIANT);
        input.setPadding(dp(14), dp(10), dp(14), dp(10));
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        elp.setMargins(0, 0, dp(10), 0);
        input.setLayoutParams(elp);
        inputBar.addView(input);

        TextView btnAdd = actionBtn("捕获", PRIMARY, v -> {
            String text = input.getText().toString().trim();
            if (TextUtils.isEmpty(text)) return;
            vm.capture(text);
            input.setText("");
        }, getContext());
        inputBar.addView(btnAdd);
        root.addView(inputBar);

        list = new LinearLayout(getContext());
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);

        scroll.addView(root);

        vm.loadList();
        return scroll;
    }

    private void renderList(List<Inbox> items) {
        list.removeAllViews();
        if (items == null || items.isEmpty()) {
            list.addView(emptyState("暂无待处理想法", "📥", getContext()));
            return;
        }
        boolean hasPending = false;
        for (Inbox item : items) {
            if ("PENDING".equals(item.getStatus())) {
                list.addView(inboxCard(item));
                hasPending = true;
            }
        }
        if (!hasPending) {
            list.addView(emptyState("暂无待处理想法", "📥", getContext()));
        }
    }

    private View inboxCard(Inbox item) {
        LinearLayout card = card(getContext());

        TextView content = new TextView(getContext());
        content.setText(item.getContent());
        content.setTextSize(14);
        content.setTextColor(TEXT_PRIMARY);
        content.setLineSpacing(dp(4), 1.2f);
        card.addView(content);

        if (item.getSourceTask() != null) {
            TextView src = new TextView(getContext());
            src.setText("来源: " + item.getSourceTask());
            src.setTextSize(10);
            src.setTextColor(TEXT_HINT);
            src.setPadding(0, dp(4), 0, 0);
            card.addView(src);
        }

        LinearLayout btns = new LinearLayout(getContext());
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setPadding(0, dp(8), 0, 0);

        btns.addView(smallButton("转题目", PRIMARY, Color.WHITE, v -> vm.convertToQuestion(item.getId()), getContext()));
        btns.addView(smallButton("忽略", SURFACE_VARIANT, TEXT_HINT, v -> vm.dismiss(item.getId()), getContext()));

        card.addView(btns);
        return card;
    }
}
