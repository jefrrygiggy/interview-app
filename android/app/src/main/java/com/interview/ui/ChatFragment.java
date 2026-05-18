package com.interview.ui;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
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
import com.google.android.material.card.MaterialCardView;
import com.interview.model.ChatMessage;
import com.interview.viewmodel.ChatViewModel;
import java.util.List;

import static com.interview.ui.UiUtils.*;

public class ChatFragment extends Fragment {

    private ChatViewModel vm;
    private LinearLayout msgList;
    private EditText input;
    private ScrollView scroll;
    private TextView tvStreaming;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c,
                             @Nullable Bundle savedInstanceState) {
        LinearLayout root = new LinearLayout(getContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        // Header bar
        LinearLayout header = new LinearLayout(getContext());
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setBackgroundColor(SURFACE);
        header.setPadding(dp(16), dp(12), dp(16), dp(12));
        header.setElevation(dp(2));
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(getContext());
        title.setText("AI 问答");
        title.setTextSize(18);
        title.setTextColor(TEXT_PRIMARY);
        title.setTypeface(null, Typeface.BOLD);
        header.addView(title);

        // Spacer
        LinearLayout spacer = new LinearLayout(getContext());
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        spacer.setLayoutParams(alp);
        header.addView(spacer);

        // "Mark unknown" button
        TextView btnUnknown = new TextView(getContext());
        btnUnknown.setText("标记不会");
        btnUnknown.setTextSize(12);
        btnUnknown.setTextColor(ERROR);
        btnUnknown.setPadding(dp(14), dp(6), dp(14), dp(6));
        btnUnknown.setBackgroundColor(ERROR_LIGHT);
        btnUnknown.setOnClickListener(v -> {
            vm.markUnknown();
            Toast.makeText(getContext(), "已加入复习队列", Toast.LENGTH_SHORT).show();
        });
        header.addView(btnUnknown);
        root.addView(header);

        // Message area (scrollable, fills remaining space)
        scroll = new ScrollView(getContext());
        scroll.setBackgroundColor(BG);
        msgList = new LinearLayout(getContext());
        msgList.setOrientation(LinearLayout.VERTICAL);
        msgList.setPadding(dp(12), dp(12), dp(12), dp(12));
        scroll.addView(msgList);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scroll.setLayoutParams(slp);
        root.addView(scroll);

        // Input bar (pinned to bottom)
        LinearLayout inputBar = new LinearLayout(getContext());
        inputBar.setOrientation(LinearLayout.HORIZONTAL);
        inputBar.setBackgroundColor(SURFACE);
        inputBar.setPadding(dp(12), dp(10), dp(12), dp(10));
        inputBar.setElevation(dp(4));
        inputBar.setGravity(Gravity.CENTER_VERTICAL);

        input = new EditText(getContext());
        input.setHint("输入你的问题...");
        input.setTextSize(14);
        input.setTextColor(TEXT_PRIMARY);
        input.setHintTextColor(TEXT_HINT);
        input.setBackgroundColor(SURFACE_VARIANT);
        input.setPadding(dp(16), dp(12), dp(16), dp(12));
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_SEND);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ilp.setMargins(0, 0, dp(10), 0);
        input.setLayoutParams(ilp);
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMsg();
                return true;
            }
            return false;
        });
        inputBar.addView(input);

        TextView btnSend = new TextView(getContext());
        btnSend.setText("发送");
        btnSend.setTextSize(14);
        btnSend.setTextColor(Color.WHITE);
        btnSend.setBackgroundColor(PRIMARY);
        btnSend.setPadding(dp(20), dp(12), dp(20), dp(12));
        btnSend.setTypeface(null, Typeface.BOLD);
        btnSend.setOnClickListener(v -> sendMsg());
        inputBar.addView(btnSend);
        root.addView(inputBar);

        vm = new ViewModelProvider(this).get(ChatViewModel.class);
        vm.getMessages().observe(getViewLifecycleOwner(), this::renderMessages);
        vm.getStreamingText().observe(getViewLifecycleOwner(), this::updateStreaming);
        vm.isStreaming().observe(getViewLifecycleOwner(), streaming -> {
            btnSend.setEnabled(!streaming);
            btnSend.setText(streaming ? "..." : "发送");
            if (!streaming) input.setEnabled(true);
        });

        if (!vm.hasSession()) vm.createSession();
        return root;
    }

    private void sendMsg() {
        String text = input.getText().toString().trim();
        if (TextUtils.isEmpty(text)) return;
        input.setEnabled(false);
        input.setText("");
        vm.sendMessage(text);
    }

    private void renderMessages(List<ChatMessage> msgs) {
        msgList.removeAllViews();
        tvStreaming = null;
        for (ChatMessage m : msgs) {
            boolean isUser = "user".equals(m.getRole());
            msgList.addView(buildBubble(m.getContent(), isUser, isUser ? "你" : "AI"));
        }
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    private void updateStreaming(String text) {
        if (text == null || text.isEmpty()) {
            if (tvStreaming != null) {
                msgList.removeView(tvStreaming);
                tvStreaming = null;
            }
            return;
        }
        if (tvStreaming == null) {
            LinearLayout wrapper = new LinearLayout(getContext());
            wrapper.setOrientation(LinearLayout.VERTICAL);
            wrapper.setPadding(dp(4), dp(4), dp(4), dp(4));
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            wlp.setMargins(0, dp(4), dp(8), dp(4));
            wlp.gravity = Gravity.START;
            wrapper.setLayoutParams(wlp);

            MaterialCardView bubble = new MaterialCardView(getContext());
            bubble.setRadius(dp(16));
            bubble.setCardElevation(0);
            bubble.setStrokeWidth(dp(1));
            bubble.setStrokeColor(PRIMARY_LIGHT);
            bubble.setCardBackgroundColor(SURFACE);
            bubble.setContentPadding(dp(14), dp(10), dp(14), dp(10));
            bubble.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            tvStreaming = new TextView(getContext());
            tvStreaming.setTextSize(14);
            tvStreaming.setTextColor(TEXT_PRIMARY);
            tvStreaming.setLineSpacing(dp(4), 1.2f);
            bubble.addView(tvStreaming);
            wrapper.addView(bubble);

            TextView roleLabel = new TextView(getContext());
            roleLabel.setText("AI 输入中...");
            roleLabel.setTextSize(10);
            roleLabel.setTextColor(PRIMARY);
            roleLabel.setPadding(0, dp(4), 0, 0);
            wrapper.addView(roleLabel);

            msgList.addView(wrapper);
        }
        tvStreaming.setText(text);
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    private LinearLayout buildBubble(String content, boolean isUser, String roleLabel) {
        LinearLayout wrapper = new LinearLayout(getContext());
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setPadding(dp(4), dp(4), dp(4), dp(4));
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.setMargins(isUser ? dp(40) : 0, dp(4), isUser ? 0 : dp(8), dp(4));
        wlp.gravity = isUser ? Gravity.END : Gravity.START;
        wrapper.setLayoutParams(wlp);

        MaterialCardView bubble = new MaterialCardView(getContext());
        bubble.setRadius(dp(16));
        bubble.setCardElevation(0);
        if (isUser) {
            bubble.setCardBackgroundColor(PRIMARY_LIGHT);
            bubble.setStrokeWidth(0);
        } else {
            bubble.setStrokeWidth(dp(1));
            bubble.setStrokeColor(SURFACE_VARIANT);
            bubble.setCardBackgroundColor(SURFACE);
        }
        bubble.setContentPadding(dp(14), dp(10), dp(14), dp(10));
        bubble.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (isUser) {
            TextView tv = new TextView(getContext());
            tv.setText(content);
            tv.setTextSize(14);
            tv.setTextColor(TEXT_PRIMARY);
            tv.setLineSpacing(dp(4), 1.2f);
            bubble.addView(tv);
        } else {
            bubble.addView(renderMarkdown(content, getContext()));
        }
        wrapper.addView(bubble);

        TextView role = new TextView(getContext());
        role.setText(roleLabel);
        role.setTextSize(10);
        role.setTextColor(isUser ? PRIMARY : TEXT_HINT);
        role.setPadding(dp(4), dp(4), 0, 0);
        wrapper.addView(role);

        // 长按气泡 → 弹出编辑对话框标记不会
        View.OnLongClickListener longClick = v -> {
            showMarkUnknownDialog(content);
            return true;
        };
        bubble.setLongClickable(true);
        bubble.setOnLongClickListener(longClick);
        // 子 View 也要设，否则拦截事件后 bubble 收不到
        for (int i = 0; i < bubble.getChildCount(); i++) {
            View child = bubble.getChildAt(i);
            child.setLongClickable(true);
            child.setOnLongClickListener(longClick);
            if (child instanceof ViewGroup) {
                ViewGroup childGroup = (ViewGroup) child;
                for (int j = 0; j < childGroup.getChildCount(); j++) {
                    View grandChild = childGroup.getChildAt(j);
                    grandChild.setLongClickable(true);
                    grandChild.setOnLongClickListener(longClick);
                }
            }
        }

        return wrapper;
    }

    private void showMarkUnknownDialog(String content) {
        EditText editText = new EditText(getContext());
        editText.setText(content);
        editText.setTextSize(14);
        editText.setTextColor(TEXT_PRIMARY);
        editText.setLineSpacing(dp(4), 1.2f);
        editText.setPadding(dp(16), dp(16), dp(16), dp(16));
        editText.setBackgroundColor(SURFACE_VARIANT);
        editText.setSelection(0, content.length());

        new android.app.AlertDialog.Builder(getContext())
                .setTitle("选取内容标记不会")
                .setMessage("编辑要标记的内容，删除不需要的部分：")
                .setView(editText)
                .setPositiveButton("标记不会", (dialog, which) -> {
                    String text = editText.getText().toString().trim();
                    if (!text.isEmpty()) {
                        vm.markUnknownWithText(text);
                        Toast.makeText(getContext(), "已加入复习队列", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }
}
