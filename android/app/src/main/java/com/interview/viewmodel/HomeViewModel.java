package com.interview.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.interview.api.ApiClient;
import com.interview.model.BriefVO;
import com.interview.model.Question;
import com.interview.model.Result;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeViewModel extends ViewModel {

    private final MutableLiveData<BriefVO> brief = new MutableLiveData<>();
    private final MutableLiveData<List<Question>> reviews = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public LiveData<BriefVO> getBrief() { return brief; }
    public LiveData<List<Question>> getReviews() { return reviews; }
    public LiveData<String> getError() { return error; }

    public void loadBrief() {
        ApiClient.getApi().statsBrief().enqueue(new Callback<Result<BriefVO>>() {
            @Override
            public void onResponse(Call<Result<BriefVO>> call, Response<Result<BriefVO>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    brief.postValue(response.body().getData());
                } else {
                    error.postValue("加载简报失败");
                }
            }
            @Override
            public void onFailure(Call<Result<BriefVO>> call, Throwable t) {
                error.postValue("网络异常: " + t.getMessage());
            }
        });
    }

    public void loadReviews() {
        ApiClient.getApi().reviewToday().enqueue(new Callback<Result<List<Question>>>() {
            @Override
            public void onResponse(Call<Result<List<Question>>> call, Response<Result<List<Question>>> resp) {
                if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess()) {
                    List<Question> list = resp.body().getData();
                    reviews.postValue(list != null ? list : new ArrayList<>());
                } else {
                    error.postValue("加载复习列表失败");
                }
            }
            @Override
            public void onFailure(Call<Result<List<Question>>> call, Throwable t) {
                error.postValue("网络异常: " + t.getMessage());
            }
        });
    }

    public void reviewDone(long questionId) {
        ApiClient.getApi().reviewDone(questionId).enqueue(new Callback<Result<Void>>() {
            @Override
            public void onResponse(Call<Result<Void>> call, Response<Result<Void>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    loadReviews();
                }
            }
            @Override
            public void onFailure(Call<Result<Void>> call, Throwable t) {}
        });
    }

    public void reviewSkip(long questionId) {
        ApiClient.getApi().reviewSkip(questionId).enqueue(new Callback<Result<Void>>() {
            @Override
            public void onResponse(Call<Result<Void>> call, Response<Result<Void>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    loadReviews();
                }
            }
            @Override
            public void onFailure(Call<Result<Void>> call, Throwable t) {}
        });
    }
}
