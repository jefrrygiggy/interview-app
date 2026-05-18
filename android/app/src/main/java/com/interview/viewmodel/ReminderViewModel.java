package com.interview.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.interview.api.ApiClient;
import com.interview.model.Result;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReminderViewModel extends ViewModel {

    private final MutableLiveData<List<Map<String, Object>>> reminders = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> toast = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public LiveData<List<Map<String, Object>>> getReminders() { return reminders; }
    public LiveData<String> getToast() { return toast; }
    public LiveData<String> getError() { return error; }

    public void loadList() {
        ApiClient.getApi().reminderList().enqueue(new Callback<Result<List<Map<String, Object>>>>() {
            @Override
            public void onResponse(Call<Result<List<Map<String, Object>>>> c, Response<Result<List<Map<String, Object>>>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().isSuccess()) {
                    List<Map<String, Object>> list = r.body().getData();
                    reminders.postValue(list != null ? list : new ArrayList<>());
                }
            }
            @Override public void onFailure(Call<Result<List<Map<String, Object>>>> c, Throwable t) {}
        });
    }

    public void create(String title, String content, String remindTime, String repeatType, String repeatDays) {
        Map<String, Object> body = new HashMap<>();
        body.put("title", title);
        body.put("content", content);
        body.put("remindTime", remindTime);
        body.put("repeatType", repeatType);
        body.put("repeatDays", repeatDays);
        ApiClient.getApi().reminderCreate(body).enqueue(new Callback<Result<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<Result<Map<String, Object>>> c, Response<Result<Map<String, Object>>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().isSuccess()) {
                    toast.postValue("提醒已创建");
                    loadList();
                }
            }
            @Override public void onFailure(Call<Result<Map<String, Object>>> c, Throwable t) {}
        });
    }

    public void update(long id, String title, String content, String remindTime) {
        Map<String, Object> body = new HashMap<>();
        body.put("title", title);
        body.put("content", content);
        body.put("remindTime", remindTime);
        ApiClient.getApi().reminderUpdate(id, body).enqueue(new Callback<Result<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<Result<Map<String, Object>>> c, Response<Result<Map<String, Object>>> r) {
                if (r.isSuccessful()) {
                    toast.postValue("已更新");
                    loadList();
                }
            }
            @Override public void onFailure(Call<Result<Map<String, Object>>> c, Throwable t) {}
        });
    }

    public void delete(long id) {
        ApiClient.getApi().reminderDelete(id).enqueue(new Callback<Result<Void>>() {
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

    public void toggle(long id) {
        ApiClient.getApi().reminderToggle(id).enqueue(new Callback<Result<Void>>() {
            @Override
            public void onResponse(Call<Result<Void>> c, Response<Result<Void>> r) {
                if (r.isSuccessful()) loadList();
            }
            @Override public void onFailure(Call<Result<Void>> c, Throwable t) {}
        });
    }
}
