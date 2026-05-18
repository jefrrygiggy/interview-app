package com.interview.viewmodel;

import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.interview.api.ApiClient;
import com.interview.model.FocusSession;
import com.interview.model.Result;
import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FocusViewModel extends ViewModel {

    private final MutableLiveData<Long> sessionId = new MutableLiveData<>();
    private final MutableLiveData<Integer> elapsedSeconds = new MutableLiveData<>(0);
    private final MutableLiveData<Boolean> running = new MutableLiveData<>(false);
    private final MutableLiveData<String> status = new MutableLiveData<>("未开始");
    private final MutableLiveData<Integer> pomodoroCount = new MutableLiveData<>(0);
    private String currentTaskType = "REVIEW";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;

    public LiveData<Long> getSessionId() { return sessionId; }
    public LiveData<Integer> getElapsed() { return elapsedSeconds; }
    public LiveData<Boolean> isRunning() { return running; }
    public LiveData<String> getStatus() { return status; }
    public LiveData<Integer> getPomodoro() { return pomodoroCount; }

    public void startTimer() {
        running.setValue(true);
        status.setValue("专注中...");
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (!Boolean.TRUE.equals(running.getValue())) return;
                Integer cur = elapsedSeconds.getValue();
                elapsedSeconds.setValue((cur != null ? cur : 0) + 1);
                handler.postDelayed(this, 1000);
            }
        };
        handler.postDelayed(timerRunnable, 1000);
    }

    public void stopTimer() {
        running.setValue(false);
        if (timerRunnable != null) {
            handler.removeCallbacks(timerRunnable);
            timerRunnable = null;
        }
    }

    public void start(String taskType, String taskDesc) {
        this.currentTaskType = taskType;
        Map<String, Object> body = new HashMap<>();
        body.put("taskType", taskType);
        body.put("taskDesc", taskDesc);
        ApiClient.getApi().focusStart(body).enqueue(new Callback<Result<FocusSession>>() {
            @Override public void onResponse(Call<Result<FocusSession>> c, Response<Result<FocusSession>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().isSuccess()) {
                    sessionId.postValue(r.body().getData().getId());
                }
            }
            @Override public void onFailure(Call<Result<FocusSession>> c, Throwable t) {}
        });
        startTimer();
    }

    public void interrupt(String from, String to, String reason) {
        Long sid = sessionId.getValue();
        if (sid == null) return;
        Map<String, Object> body = new HashMap<>();
        body.put("sessionId", sid);
        body.put("fromTask", from);
        body.put("toTask", to);
        body.put("reason", reason);
        ApiClient.getApi().focusInterrupt(body).enqueue(new Callback<Result<Void>>() {
            @Override public void onResponse(Call<Result<Void>> c, Response<Result<Void>> r) {}
            @Override public void onFailure(Call<Result<Void>> c, Throwable t) {}
        });
    }

    public void end() {
        stopTimer();
        Long sid = sessionId.getValue();
        if (sid == null) return;
        int pc = pomodoroCount.getValue() != null ? pomodoroCount.getValue() : 0;
        Map<String, Object> body = new HashMap<>();
        body.put("sessionId", sid);
        body.put("pomodoroCount", pc);
        ApiClient.getApi().focusEnd(body).enqueue(new Callback<Result<Void>>() {
            @Override public void onResponse(Call<Result<Void>> c, Response<Result<Void>> r) {
                status.postValue("已完成");
            }
            @Override public void onFailure(Call<Result<Void>> c, Throwable t) {}
        });
    }

    private final MutableLiveData<String> weeklyReport = new MutableLiveData<>();

    public LiveData<String> getWeeklyReport() { return weeklyReport; }

    public void addPomodoro() {
        Integer c = pomodoroCount.getValue();
        pomodoroCount.postValue((c != null ? c : 0) + 1);
    }

    public void loadWeeklyReport() {
        ApiClient.getApi().focusWeeklyReport().enqueue(new Callback<Result<String>>() {
            @Override
            public void onResponse(Call<Result<String>> c, Response<Result<String>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().isSuccess()) {
                    weeklyReport.postValue(r.body().getData());
                }
            }
            @Override public void onFailure(Call<Result<String>> c, Throwable t) {}
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        stopTimer();
    }
}
