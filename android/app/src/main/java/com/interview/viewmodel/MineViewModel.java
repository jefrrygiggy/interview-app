package com.interview.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.interview.api.ApiClient;
import com.interview.model.BriefVO;
import com.interview.model.DailyLog;
import com.interview.model.Result;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MineViewModel extends ViewModel {

    private final MutableLiveData<BriefVO> brief = new MutableLiveData<>();
    private final MutableLiveData<DailyLog> dailyLog = new MutableLiveData<>();
    private final MutableLiveData<List<DailyLog>> history = new MutableLiveData<>();
    private final MutableLiveData<List<Map<String, Object>>> tagTrend = new MutableLiveData<>();
    private final MutableLiveData<List<Map<String, Object>>> mockScores = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public LiveData<BriefVO> getBrief() { return brief; }
    public LiveData<DailyLog> getDailyLog() { return dailyLog; }
    public LiveData<List<DailyLog>> getHistory() { return history; }
    public LiveData<List<Map<String, Object>>> getTagTrend() { return tagTrend; }
    public LiveData<List<Map<String, Object>>> getMockScores() { return mockScores; }
    public LiveData<String> getError() { return error; }

    public void loadAll() {
        loadBrief();
        loadDaily();
        loadHistory();
        loadTagTrend();
        loadMockScores();
    }

    private void loadBrief() {
        ApiClient.getApi().statsBrief().enqueue(new Callback<Result<BriefVO>>() {
            @Override
            public void onResponse(Call<Result<BriefVO>> call, Response<Result<BriefVO>> resp) {
                if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess()) {
                    brief.postValue(resp.body().getData());
                }
            }
            @Override public void onFailure(Call<Result<BriefVO>> call, Throwable t) {}
        });
    }

    private void loadDaily() {
        ApiClient.getApi().statsDaily().enqueue(new Callback<Result<DailyLog>>() {
            @Override
            public void onResponse(Call<Result<DailyLog>> call, Response<Result<DailyLog>> resp) {
                if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess()) {
                    dailyLog.postValue(resp.body().getData());
                }
            }
            @Override public void onFailure(Call<Result<DailyLog>> call, Throwable t) {}
        });
    }

    private void loadHistory() {
        ApiClient.getApi().statsHistory().enqueue(new Callback<Result<List<DailyLog>>>() {
            @Override
            public void onResponse(Call<Result<List<DailyLog>>> call, Response<Result<List<DailyLog>>> resp) {
                if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess()) {
                    history.postValue(resp.body().getData());
                }
            }
            @Override public void onFailure(Call<Result<List<DailyLog>>> call, Throwable t) {}
        });
    }

    private void loadTagTrend() {
        ApiClient.getApi().statsTrend().enqueue(new Callback<Result<List<Map<String, Object>>>>() {
            @Override
            public void onResponse(Call<Result<List<Map<String, Object>>>> call,
                                   Response<Result<List<Map<String, Object>>>> resp) {
                if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess()) {
                    tagTrend.postValue(resp.body().getData());
                }
            }
            @Override public void onFailure(Call<Result<List<Map<String, Object>>>> call, Throwable t) {}
        });
    }

    private void loadMockScores() {
        ApiClient.getApi().statsMockScores().enqueue(new Callback<Result<List<Map<String, Object>>>>() {
            @Override
            public void onResponse(Call<Result<List<Map<String, Object>>>> call,
                                   Response<Result<List<Map<String, Object>>>> resp) {
                if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess()) {
                    mockScores.postValue(resp.body().getData());
                }
            }
            @Override public void onFailure(Call<Result<List<Map<String, Object>>>> call, Throwable t) {}
        });
    }
}
