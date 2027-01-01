package com.suyash.planner2027.notif

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

const val CHANNEL_ID = "planner_reminders"
private const val DAILY_WORK = "daily_reminder"
private const val WEEKLY_WORK = "weekly_review"

class ReminderWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val title = inputData.getString("title") ?: "2027 Planner"
        val text = inputData.getString("text") ?: "Time to check in on your habits."
        val mgr = applicationContext.getSystemService(NotificationManager::class.java)
        val granted = ContextCompat.checkSelfPermission(
            applicationContext, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (granted || android.os.Build.VERSION.SDK_INT < 33) {
            val n = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle(title)
                .setContentText(text)
                .setAutoCancel(true)
                .build()
            mgr.notify(System.currentTimeMillis().toInt(), n)
        }
        return Result.success()
    }
}

private fun initialDelayTo(hour: Int, minute: Int, onlyDayOfWeek: Int? = null): Long {
    var next = LocalDateTime.now().with(LocalTime.of(hour, minute))
    val now = LocalDateTime.now()
    if (!next.isAfter(now)) next = next.plusDays(1)
    if (onlyDayOfWeek != null) {
        while (next.dayOfWeek.value != onlyDayOfWeek) next = next.plusDays(1)
    }
    return Duration.between(now, next).toMillis()
}

fun scheduleReminders(
    context: Context,
    dailyOn: Boolean,
    hour: Int,
    weeklyOn: Boolean
) {
    val wm = WorkManager.getInstance(context)

    if (dailyOn) {
        val daily = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelayTo(hour, 0), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf("title" to "Daily check-in", "text" to "Tick off today's habits and log your study."))
            .build()
        wm.enqueueUniquePeriodicWork(DAILY_WORK, ExistingPeriodicWorkPolicy.UPDATE, daily)
    } else {
        wm.cancelUniqueWork(DAILY_WORK)
    }

    if (weeklyOn) {
        val weekly = PeriodicWorkRequestBuilder<ReminderWorker>(7, TimeUnit.DAYS)
            .setInitialDelay(initialDelayTo(18, 0, onlyDayOfWeek = 7), TimeUnit.MILLISECONDS) // Sunday 6pm
            .setInputData(workDataOf("title" to "Weekly review", "text" to "Review your goals and progress for the week."))
            .build()
        wm.enqueueUniquePeriodicWork(WEEKLY_WORK, ExistingPeriodicWorkPolicy.UPDATE, weekly)
    } else {
        wm.cancelUniqueWork(WEEKLY_WORK)
    }
}
