package com.copsiitbhu.quidgametasks_android.worker


import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.PendingIntentCompat.getActivity
import androidx.core.app.PendingIntentCompat
import androidx.core.app.PendingIntentCompat.getActivity
import com.copsiitbhu.quidgametasks_android.MainActivity
import java.lang.Exception
import androidx.work.WorkerParameters
import androidx.work.CoroutineWorker
import androidx.work.workDataOf
import com.copsiitbhu.quidgametasks_android.R

class NotificationWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        try {
            val taskId = inputData.getString("taskId") ?: return Result.success()
            val title = inputData.getString("title") ?: "Task Reminder"
            val percent = inputData.getInt("percent", 0)
            showNotificationForTask(taskId, title, percent)
            return Result.success()
        } catch (e: Exception) {
            return Result.failure()
        }
    }

    private fun showNotificationForTask(taskId: String, title: String, percent: Int) {
        val channelId = "squidgame_tasks_channel"
        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Task reminders", NotificationManager.IMPORTANCE_HIGH)
            nm.createNotificationChannel(channel)
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            action = "com.copsiitbhu.quidgametasks_android.ACTION_SHOW_DO_DENY"
            putExtra("taskId", taskId)
            putExtra("percent", percent)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pending = PendingIntent.getActivity(
            applicationContext,
            (taskId + percent).hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Reminder: $title")
            .setContentText("Progress: $percent% — Tap to respond")
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
            .setContentIntent(pending)

        nm.notify((taskId + percent).hashCode(), builder.build())
    }
}
