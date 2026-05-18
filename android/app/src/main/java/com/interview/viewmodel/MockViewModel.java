package com.interview.viewmodel;

import androidx.lifecycle.*;
import com.interview.api.ApiClient;
import com.interview.api.SseClient;
import com.interview.model.Question;
import com.interview.model.Result;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.sse.EventSource;
import okhttp3.sse.EventSourceListener;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MockViewModel extends ViewModel {

    public MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    public MutableLiveData<String> error = new MutableLiveData<>();
    public MutableLiveData<Map<String, Object>> sessionData = new MutableLiveData<>();
    public MutableLiveData<Question> currentQuestion = new MutableLiveData<>();
    public MutableLiveData<String> aiFeedback = new MutableLiveData<>();
    public MutableLiveData<String> finalReport = new MutableLiveData<>();
    public MutableLiveData<Boolean> isFinished = new MutableLiveData<>(false);
    public MutableLiveData<Integer> progress = new MutableLiveData<>(0);
    public MutableLiveData<Boolean> canGoNext = new MutableLiveData<>(false);

    private Long sessionId;
    private List<Long> questionIds = new ArrayList<>();
    private int currentIndex = 0;
    private int totalQuestions = 0;
    private EventSource currentEventSource;

    public void startMock(List<String> tags, String statusFilter, int questionCount) {
        loading.setValue(true);
        error.setValue(null);
        aiFeedback.setValue("");
        finalReport.setValue(null);
        isFinished.setValue(false);
        canGoNext.setValue(false);
        progress.setValue(0);

        Map<String, Object> body = new HashMap<>();
        if (tags != null && !tags.isEmpty()) {
            body.put("tags", tags);
        }
        if (statusFilter != null) {
            body.put("statusFilter", statusFilter);
        }
        body.put("questionCount", questionCount);

        ApiClient.getApi().mockStart(body).enqueue(new Callback<Result<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<Result<Map<String, Object>>> call, Response<Result<Map<String, Object>>> resp) {
                loading.postValue(false);
                if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess()) {
                    Map<String, Object> data = resp.body().getData();
                    sessionData.postValue(data);
                    sessionId = ((Number) data.get("sessionId")).longValue();
                    totalQuestions = ((Number) data.get("totalQuestions")).intValue();

                    // firstQuestion comes as LinkedTreeMap, need Gson conversion
                    Object rawQ = data.get("firstQuestion");
                    Question firstQ = new Gson().fromJson(new Gson().toJsonTree(rawQ), Question.class);
                    currentQuestion.postValue(firstQ);

                    Object rawIds = data.get("questionIds");
                    questionIds.clear();
                    if (rawIds instanceof List) {
                        for (Object id : (List<?>) rawIds) {
                            questionIds.add(((Number) id).longValue());
                        }
                    }
                    currentIndex = 0;
                    progress.postValue(1);
                    canGoNext.postValue(false);
                } else {
                    error.postValue("启动失败");
                }
            }

            @Override
            public void onFailure(Call<Result<Map<String, Object>>> call, Throwable t) {
                loading.postValue(false);
                error.postValue("网络异常: " + t.getMessage());
            }
        });
    }

    public void submitAnswer(String answer) {
        if (sessionId == null || currentQuestion.getValue() == null) return;

        loading.setValue(true);
        aiFeedback.setValue("");
        canGoNext.setValue(false);

        currentEventSource = SseClient.mockAnswerStream(
                sessionId,
                currentQuestion.getValue().getId(),
                answer,
                new EventSourceListener() {
                    private final StringBuilder buf = new StringBuilder();
                    private long lastUpdate = 0;
                    private String lastText = "";

                    @Override
                    public void onEvent(EventSource eventSource, String id, String type, String data) {
                        if ("[DONE]".equals(data)) return;
                        buf.append(data);
                        long now = System.currentTimeMillis();
                        if (now - lastUpdate > 200) {
                            lastUpdate = now;
                            String text = buf.toString();
                            if (!text.equals(lastText)) {
                                lastText = text;
                                aiFeedback.postValue(text);
                            }
                        }
                    }

                    @Override
                    public void onFailure(EventSource eventSource, Throwable t, okhttp3.Response response) {
                        loading.postValue(false);
                        error.postValue("评价失败: " + t.getMessage());
                    }

                    @Override
                    public void onClosed(EventSource eventSource) {
                        aiFeedback.postValue(buf.toString());
                        loading.postValue(false);
                        boolean hasNext = currentIndex + 1 < questionIds.size();
                        canGoNext.postValue(hasNext);
                    }
                }
        );
    }

    public void nextQuestion() {
        currentIndex++;
        if (currentIndex >= questionIds.size()) {
            finish();
            return;
        }
        long qid = questionIds.get(currentIndex);
        loading.setValue(true);
        canGoNext.setValue(false);

        ApiClient.getApi().questionDetail(qid).enqueue(new Callback<Result<Question>>() {
            @Override
            public void onResponse(Call<Result<Question>> call, Response<Result<Question>> resp) {
                loading.postValue(false);
                if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess()) {
                    currentQuestion.postValue(resp.body().getData());
                    aiFeedback.postValue("");
                    progress.postValue(currentIndex + 1);
                } else {
                    error.postValue("加载下一题失败");
                }
            }

            @Override
            public void onFailure(Call<Result<Question>> call, Throwable t) {
                loading.postValue(false);
                error.postValue("加载下一题失败: " + t.getMessage());
            }
        });
    }

    public void finish() {
        if (sessionId == null) return;

        loading.setValue(true);
        Map<String, Object> body = new HashMap<>();
        body.put("sessionId", sessionId);
        ApiClient.getApi().mockFinish(body).enqueue(new Callback<Result<String>>() {
            @Override
            public void onResponse(Call<Result<String>> call, Response<Result<String>> resp) {
                loading.postValue(false);
                if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess()) {
                    finalReport.postValue(resp.body().getData());
                    isFinished.postValue(true);
                }
            }
            @Override
            public void onFailure(Call<Result<String>> call, Throwable t) {
                loading.postValue(false);
                error.postValue("获取报告失败: " + t.getMessage());
            }
        });
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (currentEventSource != null) {
            currentEventSource.cancel();
        }
    }
}
