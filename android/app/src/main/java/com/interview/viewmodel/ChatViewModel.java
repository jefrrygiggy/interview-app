package com.interview.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.interview.api.ApiClient;
import com.interview.api.SseClient;
import com.interview.model.ChatMessage;
import com.interview.model.ChatSession;
import com.interview.model.Result;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import okhttp3.sse.EventSource;
import okhttp3.sse.EventSourceListener;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatViewModel extends ViewModel {

    private final MutableLiveData<List<ChatMessage>> messages = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> streamingText = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> isStreaming = new MutableLiveData<>(false);
    private final MutableLiveData<String> info = new MutableLiveData<>();
    private Long sessionId;
    private EventSource currentEventSource;

    public LiveData<List<ChatMessage>> getMessages() { return messages; }
    public LiveData<String> getStreamingText() { return streamingText; }
    public LiveData<Boolean> isStreaming() { return isStreaming; }
    public LiveData<String> getInfo() { return info; }
    public boolean hasSession() { return sessionId != null; }

    public void createSession() {
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("sessionType", "FREE");
        ApiClient.getApi().createSession(body).enqueue(new Callback<Result<ChatSession>>() {
            @Override
            public void onResponse(Call<Result<ChatSession>> c, Response<Result<ChatSession>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().isSuccess()) {
                    sessionId = r.body().getData().getId();
                    info.postValue("开始提问吧");
                }
            }
            @Override public void onFailure(Call<Result<ChatSession>> c, Throwable t) {}
        });
    }

    public void sendMessage(String text) {
        if (sessionId == null) return;
        List<ChatMessage> list = new ArrayList<>(messages.getValue());
        ChatMessage user = new ChatMessage();
        user.setRole("user");
        user.setContent(text);
        list.add(user);
        messages.postValue(list);

        streamingText.postValue("");
        isStreaming.postValue(true);
        StringBuilder full = new StringBuilder();

        currentEventSource = SseClient.askStream(sessionId, text, new EventSourceListener() {
            private long lastUpdate = 0;
            private String lastText = "";

            @Override
            public void onEvent(EventSource es, String id, String type, String data) {
                if ("[DONE]".equals(data)) {
                    isStreaming.postValue(false);
                    ChatMessage assistant = new ChatMessage();
                    assistant.setRole("assistant");
                    assistant.setContent(full.toString());
                    List<ChatMessage> updated = new ArrayList<>(messages.getValue());
                    updated.add(assistant);
                    messages.postValue(updated);
                    streamingText.postValue("");
                    return;
                }
                full.append(data);
                long now = System.currentTimeMillis();
                if (now - lastUpdate > 200) {
                    lastUpdate = now;
                    String text = full.toString();
                    if (!text.equals(lastText)) {
                        lastText = text;
                        streamingText.postValue(text);
                    }
                }
            }
            @Override
            public void onFailure(EventSource es, Throwable t, okhttp3.Response r) {
                isStreaming.postValue(false);
                if (full.length() > 0) {
                    ChatMessage assistant = new ChatMessage();
                    assistant.setRole("assistant");
                    assistant.setContent(full.toString());
                    List<ChatMessage> updated = new ArrayList<>(messages.getValue());
                    updated.add(assistant);
                    messages.postValue(updated);
                }
                streamingText.postValue("");
            }
        });
    }

    public void loadHistory() {
        if (sessionId == null) return;
        ApiClient.getApi().chatHistory(sessionId).enqueue(new Callback<Result<List<ChatMessage>>>() {
            @Override
            public void onResponse(Call<Result<List<ChatMessage>>> c, Response<Result<List<ChatMessage>>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().isSuccess()) {
                    messages.postValue(r.body().getData());
                }
            }
            @Override public void onFailure(Call<Result<List<ChatMessage>>> c, Throwable t) {}
        });
    }

    public void markUnknown() {
        markUnknownWithText(null);
    }

    public void markUnknownWithText(String questionText) {
        if (sessionId == null) return;
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("sessionId", sessionId);
        if (questionText != null && !questionText.isEmpty()) {
            body.put("questionText", questionText);
        }
        ApiClient.getApi().markUnknown(body).enqueue(new Callback<Result<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<Result<Map<String, Object>>> c, Response<Result<Map<String, Object>>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().isSuccess()) {
                    info.postValue("已加入复习队列");
                }
            }
            @Override public void onFailure(Call<Result<Map<String, Object>>> c, Throwable t) {}
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (currentEventSource != null) currentEventSource.cancel();
    }
}
