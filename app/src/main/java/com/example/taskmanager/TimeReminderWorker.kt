
package com.example.taskmanager

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters

class TaskReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {

        val taskId = inputData.getInt("task_id", -1)
        val title = inputData.getString("task_title")
        val description = inputData.getString("task_description") ?: ""

        Log.d("TaskReminder", "Worker запущен. ID: $taskId")

        if (taskId == -1 || title.isNullOrBlank()) {
            Log.e("TaskReminder", "Некорректные данные задачи")
            return Result.failure()
        }

        NotificationHelper.createNotificationChannel(applicationContext)

        NotificationHelper.showReminderNotification(
            context = applicationContext,
            taskId = taskId,
            title = title,
            description = description
        )

        Log.d("TaskReminder", "Уведомление отправлено")

        return Result.success()
    }
}

