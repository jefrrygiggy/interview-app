package com.interview.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.interview.api.ApiClient;
import com.interview.model.Question;
import com.interview.model.Result;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QuestionViewModel extends ViewModel {

    private final MutableLiveData<List<Question>> questions = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public LiveData<List<Question>> getQuestions() { return questions; }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }

    private final MutableLiveData<Question> detail = new MutableLiveData<>();

    public LiveData<Question> getDetail() { return detail; }

    public void loadList(String status, String keyword) {
        loading.setValue(true);
        java.util.Map<String, Object> params = new java.util.HashMap<>();
        params.put("page", 1);
        params.put("size", 50);
        if (status != null && !status.isEmpty()) params.put("status", status);
        if (keyword != null && !keyword.isEmpty()) params.put("keyword", keyword);

        ApiClient.getApi().questionList(params).enqueue(new Callback<Result<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<Result<Map<String, Object>>> call, Response<Result<Map<String, Object>>> resp) {
                loading.postValue(false);
                if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess()) {
                    Object records = resp.body().getData().get("records");
                    if (records instanceof List) {
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> rawList = (List<Map<String, Object>>) records;
                        List<Question> list = new ArrayList<>();
                        for (Map<String, Object> m : rawList) {
                            Question q = new Question();
                            q.setId(toLong(m.get("id")));
                            q.setQuestionText((String) m.get("questionText"));
                            q.setStatus((String) m.get("status"));
                            q.setSource((String) m.get("source"));
                            q.setCreatedAt((String) m.get("createdAt"));
                            Object tagsObj = m.get("tags");
                            if (tagsObj instanceof List) {
                                @SuppressWarnings("unchecked")
                                List<String> tagList = (List<String>) tagsObj;
                                q.setTags(tagList);
                            }
                            list.add(q);
                        }
                        questions.postValue(list);
                    }
                } else {
                    error.postValue("加载失败");
                }
            }

            @Override
            public void onFailure(Call<Result<Map<String, Object>>> call, Throwable t) {
                loading.postValue(false);
                error.postValue("网络异常: " + t.getMessage());
            }
        });
    }

    public void loadDetail(long questionId) {
        ApiClient.getApi().questionDetail(questionId).enqueue(new Callback<Result<Question>>() {
            @Override
            public void onResponse(Call<Result<Question>> call, Response<Result<Question>> resp) {
                if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess()) {
                    detail.postValue(resp.body().getData());
                } else {
                    error.postValue("加载题目详情失败");
                }
            }
            @Override
            public void onFailure(Call<Result<Question>> call, Throwable t) {
                error.postValue("网络异常");
            }
        });
    }

    private final MutableLiveData<List<Question>> related = new MutableLiveData<>();
    private final MutableLiveData<String> toast = new MutableLiveData<>();

    public LiveData<List<Question>> getRelated() { return related; }
    public LiveData<String> getToast() { return toast; }

    public void createQuestion(Map<String, Object> body) {
        ApiClient.getApi().createQuestion(body).enqueue(new Callback<Result<Question>>() {
            @Override
            public void onResponse(Call<Result<Question>> c, Response<Result<Question>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().isSuccess()) {
                    toast.postValue("题目已创建");
                    loadList(null, null);
                } else {
                    error.postValue("创建失败");
                }
            }
            @Override public void onFailure(Call<Result<Question>> c, Throwable t) {
                error.postValue("网络异常");
            }
        });
    }

    public void updateQuestion(long id, Map<String, Object> body) {
        ApiClient.getApi().updateQuestion(id, body).enqueue(new Callback<Result<Question>>() {
            @Override
            public void onResponse(Call<Result<Question>> c, Response<Result<Question>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().isSuccess()) {
                    toast.postValue("已更新");
                    loadDetail(id);
                } else {
                    error.postValue("更新失败");
                }
            }
            @Override public void onFailure(Call<Result<Question>> c, Throwable t) {
                error.postValue("网络异常");
            }
        });
    }

    public void deleteQuestion(long id) {
        ApiClient.getApi().deleteQuestion(id).enqueue(new Callback<Result<Void>>() {
            @Override
            public void onResponse(Call<Result<Void>> c, Response<Result<Void>> r) {
                if (r.isSuccessful()) {
                    toast.postValue("已删除");
                    loadList(null, null);
                } else {
                    error.postValue("删除失败");
                }
            }
            @Override public void onFailure(Call<Result<Void>> c, Throwable t) {
                error.postValue("网络异常");
            }
        });
    }

    public void updateStatus(long id, String status) {
        Map<String, Object> body = new java.util.HashMap<>();
        body.put("status", status);
        ApiClient.getApi().updateQuestionStatus(id, body).enqueue(new Callback<Result<Void>>() {
            @Override
            public void onResponse(Call<Result<Void>> c, Response<Result<Void>> r) {
                if (r.isSuccessful()) {
                    toast.postValue("状态已更新");
                    loadDetail(id);
                }
            }
            @Override public void onFailure(Call<Result<Void>> c, Throwable t) {}
        });
    }

    public void loadRelated(long questionId) {
        ApiClient.getApi().questionRelated(questionId).enqueue(new Callback<Result<List<Question>>>() {
            @Override
            public void onResponse(Call<Result<List<Question>>> c, Response<Result<List<Question>>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().isSuccess()) {
                    related.postValue(r.body().getData());
                }
            }
            @Override public void onFailure(Call<Result<List<Question>>> c, Throwable t) {}
        });
    }

    private Long toLong(Object v) {
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).longValue();
        try { return Long.valueOf(v.toString()); } catch (Exception e) { return null; }
    }
}
