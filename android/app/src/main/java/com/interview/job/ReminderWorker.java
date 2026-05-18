package com.interview.job;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.interview.R;
import com.interview.api.ApiClient;
import com.interview.ui.MainActivity;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import retrofit2.Response;

public class ReminderWorker extends Worker {

    private static final String CHANNEL_ID = "reminder_channel";
    private static final String CHANNEL_NAME = "学习提醒";

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        createNotificationChannel();
        try {
            Response<com.interview.model.Result<List<Map<String, Object>>>> response =
                    ApiClient.getApi().reminderList().execute();
            if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                List<Map<String, Object>> reminders = response.body().getData();
                if (reminders != null) {
                    for (Map<String, Object> r : reminders) {
                        Boolean active = r.get("isActive") instanceof Boolean
                                ? (Boolean) r.get("isActive") : true;
                        if (active != null && active) {
                            showNotification((String) r.get("title"), (String) r.get("content"));
                        }
                    }
                }
            }
        } catch (IOException e) {
            return Result.retry();
        }
        // Also check for due reviews
        try {
            Response<com.interview.model.Result<List<com.interview.model.Question>>> reviewResp =
                    ApiClient.getApi().reviewToday().execute();
            if (reviewResp.isSuccessful() && reviewResp.body() != null && reviewResp.body().isSuccess()) {
                List<com.interview.model.Question> due = reviewResp.body().getData();
                if (due != null && !due.isEmpty()) {
                    showNotification("📖 今日有" + due.size() + "道题待复习", "打开青衿面途开始复习吧");
                }
            }
        } catch (IOException ignored) {}

        return Result.success();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("学习提醒通知");
            NotificationManager manager = getApplicationContext()
                    .getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void showNotification(String title, String content) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (getApplicationContext().checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }
        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pending = PendingIntent.getActivity(
                getApplicationContext(), 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                getApplicationContext(), CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(content != null ? content : "")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pending)
                .setAutoCancel(true);

        NotificationManagerCompat.from(getApplicationContext()).notify((int) System.currentTimeMillis(), builder.build());
    }
}
