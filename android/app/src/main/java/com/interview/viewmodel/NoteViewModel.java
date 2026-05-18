package com.interview.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.interview.api.ApiClient;
import com.interview.api.SseClient;
import com.interview.model.InterviewNote;
import com.interview.model.Result;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import okhttp3.sse.EventSource;
import okhttp3.sse.EventSourceListener;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NoteViewModel extends ViewModel {

    private final MutableLiveData<List<InterviewNote>> notes = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);

    public LiveData<List<InterviewNote>> getNotes() { return notes; }
    public LiveData<Boolean> getLoading() { return loading; }

    private final MutableLiveData<InterviewNote> detail = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public LiveData<InterviewNote> getDetail() { return detail; }
    public LiveData<String> getError() { return error; }

    public void loadList() {
        loading.setValue(true);
        java.util.Map<String, Object> params = new java.util.HashMap<>();
        params.put("page", 1);
        params.put("size", 50);

        ApiClient.getApi().noteList(params).enqueue(new Callback<Result<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<Result<Map<String, Object>>> call, Response<Result<Map<String, Object>>> resp) {
                loading.postValue(false);
                if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess()) {
                    Object records = resp.body().getData().get("records");
                    if (records instanceof List) {
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> rawList = (List<Map<String, Object>>) records;
                        List<InterviewNote> list = new ArrayList<>();
                        for (Map<String, Object> m : rawList) {
                            InterviewNote n = new InterviewNote();
                            n.setId(toLong(m.get("id")));
                            n.setCompany((String) m.get("company"));
                            n.setPosition((String) m.get("position"));
                            n.setInterviewDate(m.get("interviewDate") != null ? m.get("interviewDate").toString() : null);
                            n.setRound(toInt(m.get("round")));
                            n.setResult((String) m.get("result"));
                            n.setDifficulty(toInt(m.get("difficulty")));
                            n.setContent((String) m.get("content"));
                            list.add(n);
                        }
                        notes.postValue(list);
                    }
                }
            }

            @Override
            public void onFailure(Call<Result<Map<String, Object>>> call, Throwable t) {
                loading.postValue(false);
            }
        });
    }

    public void loadDetail(long noteId) {
        ApiClient.getApi().noteDetail(noteId).enqueue(new Callback<Result<InterviewNote>>() {
            @Override
            public void onResponse(Call<Result<InterviewNote>> call, Response<Result<InterviewNote>> resp) {
                if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess()) {
                    detail.postValue(resp.body().getData());
                } else {
                    error.postValue("加载面经详情失败");
                }
            }
            @Override
            public void onFailure(Call<Result<InterviewNote>> call, Throwable t) {
                error.postValue("网络异常");
            }
        });
    }

    private final MutableLiveData<String> report = new MutableLiveData<>();
    private final MutableLiveData<String> toast = new MutableLiveData<>();
    private EventSource currentEventSource;

    private final MutableLiveData<String> aiAnswer = new MutableLiveData<>();
    private final MutableLiveData<Boolean> aiAnswerLoading = new MutableLiveData<>(false);
    private EventSource aiAnswerEventSource;

    public LiveData<String> getReport() { return report; }
    public LiveData<String> getToast() { return toast; }
    public LiveData<String> getAiAnswer() { return aiAnswer; }
    public LiveData<Boolean> getAiAnswerLoading() { return aiAnswerLoading; }

    public void generateReport(long noteId) {
        report.setValue("");
        StringBuilder reportBuilder = new StringBuilder();

        currentEventSource = SseClient.noteReportStream(noteId, new EventSourceListener() {
            private long lastUpdate = 0;
            private String lastText = "";

            @Override
            public void onEvent(EventSource es, String id, String type, String data) {
                if ("[DONE]".equals(data)) return;
                if ("[ERROR]".equals(data)) {
                    report.postValue(reportBuilder.length() > 0
                            ? reportBuilder.toString() : "生成失败，请重试");
                    return;
                }
                reportBuilder.append(data);
                long now = System.currentTimeMillis();
                if (now - lastUpdate > 200) {
                    lastUpdate = now;
                    String text = reportBuilder.toString();
                    if (!text.equals(lastText)) {
                        lastText = text;
                        report.postValue(text);
                    }
                }
            }

            @Override
            public void onFailure(EventSource es, Throwable t, okhttp3.Response r) {
                report.postValue("生成失败: " + t.getMessage());
            }

            @Override
            public void onClosed(EventSource es) {
                report.postValue(reportBuilder.toString());
            }
        });
    }

    public void createNote(Map<String, Object> body) {
        ApiClient.getApi().noteCreate(body).enqueue(new Callback<Result<InterviewNote>>() {
            @Override
            public void onResponse(Call<Result<InterviewNote>> c, Response<Result<InterviewNote>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().isSuccess()) {
                    toast.postValue("面经已创建");
                    loadList();
                } else {
                    error.postValue("创建失败");
                }
            }
            @Override public void onFailure(Call<Result<InterviewNote>> c, Throwable t) {
                error.postValue("网络异常");
            }
        });
    }

    public void updateNote(long id, Map<String, Object> body) {
        ApiClient.getApi().noteUpdate(id, body).enqueue(new Callback<Result<InterviewNote>>() {
            @Override
            public void onResponse(Call<Result<InterviewNote>> c, Response<Result<InterviewNote>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().isSuccess()) {
                    toast.postValue("已更新");
                    loadDetail(id);
                } else {
                    error.postValue("更新失败");
                }
            }
            @Override public void onFailure(Call<Result<InterviewNote>> c, Throwable t) {
                error.postValue("网络异常");
            }
        });
    }

    public void deleteNote(long id) {
        ApiClient.getApi().noteDelete(id).enqueue(new Callback<Result<Void>>() {
            @Override
            public void onResponse(Call<Result<Void>> c, Response<Result<Void>> r) {
                if (r.isSuccessful()) {
                    toast.postValue("已删除");
                    loadList();
                }
            }
            @Override public void onFailure(Call<Result<Void>> c, Throwable t) {}
        });
    }

    public void debrief(long noteId, Map<String, Object> body) {
        ApiClient.getApi().noteDebrief(noteId, body).enqueue(new Callback<Result<Void>>() {
            @Override
            public void onResponse(Call<Result<Void>> c, Response<Result<Void>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().isSuccess()) {
                    toast.postValue("复盘已提交");
                }
            }
            @Override public void onFailure(Call<Result<Void>> c, Throwable t) {}
        });
    }

    public void generateAiAnswer(String question) {
        aiAnswer.setValue("");
        aiAnswerLoading.setValue(true);
        StringBuilder answerBuilder = new StringBuilder();

        aiAnswerEventSource = SseClient.noteAiAnswerStream(question, new EventSourceListener() {
            private long lastUpdate = 0;
            private String lastText = "";

            @Override
            public void onEvent(EventSource es, String id, String type, String data) {
                if ("[DONE]".equals(data)) return;
                answerBuilder.append(data);
                long now = System.currentTimeMillis();
                if (now - lastUpdate > 200) {
                    lastUpdate = now;
                    String text = answerBuilder.toString();
                    if (!text.equals(lastText)) {
                        lastText = text;
                        aiAnswer.postValue(text);
                    }
                }
            }

            @Override
            public void onFailure(EventSource es, Throwable t, okhttp3.Response r) {
                aiAnswerLoading.postValue(false);
                error.postValue("AI解答失败: " + t.getMessage());
            }

            @Override
            public void onClosed(EventSource es) {
                aiAnswer.postValue(answerBuilder.toString());
                aiAnswerLoading.postValue(false);
            }
        });
    }

    private Long toLong(Object v) {
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).longValue();
        try { return Long.valueOf(v.toString()); } catch (Exception e) { return null; }
    }

    private Integer toInt(Object v) {
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).intValue();
        try { return Integer.valueOf(v.toString()); } catch (Exception e) { return null; }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (currentEventSource != null) {
            currentEventSource.cancel();
        }
        if (aiAnswerEventSource != null) {
            aiAnswerEventSource.cancel();
        }
    }
}
