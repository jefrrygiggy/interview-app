package com.interview;

import android.app.Application;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import com.interview.job.ReminderWorker;
import java.util.concurrent.TimeUnit;

public class InterviewApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // 初始化 UI 工具类（dp 转 px 需要）
        com.interview.ui.UiUtils.init(this);

        // 每15分钟检查一次提醒（国内设备保活方案）
        Constraints constraints = new Constraints.Builder()
                .setRequiresBatteryNotLow(false)
                .build();

        PeriodicWorkRequest reminderWork = new PeriodicWorkRequest.Builder(
                ReminderWorker.class, 15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "reminder_check",
                ExistingPeriodicWorkPolicy.KEEP,
                reminderWork);
    }
}
