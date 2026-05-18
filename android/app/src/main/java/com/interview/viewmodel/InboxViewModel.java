package com.interview.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.interview.api.ApiClient;
import com.interview.model.Inbox;
import com.interview.model.Result;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InboxViewModel extends ViewModel {

    private final MutableLiveData<List<Inbox>> items = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> toastMsg = new MutableLiveData<>();

    public LiveData<List<Inbox>> getItems() { return items; }
    public LiveData<String> getToastMsg() { return toastMsg; }

    public void loadList() {
        ApiClient.getApi().inboxList().enqueue(new Callback<Result<List<Inbox>>>() {
            @Override
            public void onResponse(Call<Result<List<Inbox>>> call, Response<Result<List<Inbox>>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().isSuccess()) {
                    List<Inbox> list = r.body().getData();
                    items.postValue(list != null ? list : new ArrayList<>());
                }
            }
            @Override
            public void onFailure(Call<Result<List<Inbox>>> call, Throwable t) {}
        });
    }

    public void capture(String content) {
        Map<String, Object> body = new HashMap<>();
        body.put("content", content);
        body.put("sourceTask", "QUICK_CAPTURE");
        ApiClient.getApi().inboxCapture(body).enqueue(new Callback<Result<Inbox>>() {
            @Override
            public void onResponse(Call<Result<Inbox>> call, Response<Result<Inbox>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().isSuccess()) {
                    loadList();
                    toastMsg.postValue("已捕获");
                }
            }
            @Override
            public void onFailure(Call<Result<Inbox>> call, Throwable t) {}
        });
    }

    public void convertToQuestion(long id) {
        Map<String, Object> body = new HashMap<>();
        body.put("convertTo", "QUESTION");
        ApiClient.getApi().inboxConvert(id, body).enqueue(new Callback<Result<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<Result<Map<String, Object>>> call, Response<Result<Map<String, Object>>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().isSuccess()) {
                    loadList();
                    toastMsg.postValue("已转为题目");
                }
            }
            @Override
            public void onFailure(Call<Result<Map<String, Object>>> call, Throwable t) {}
        });
    }

    public void dismiss(long id) {
        ApiClient.getApi().inboxDismiss(id).enqueue(new Callback<Result<Void>>() {
            @Override
            public void onResponse(Call<Result<Void>> call, Response<Result<Void>> r) {
                if (r.isSuccessful()) {
                    loadList();
                }
            }
            @Override
            public void onFailure(Call<Result<Void>> call, Throwable t) {}
        });
    }
}
