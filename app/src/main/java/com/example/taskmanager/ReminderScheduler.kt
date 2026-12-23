
package com.example.taskmanager

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.taskmanager.data.Task
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    private fun workName(taskId: Int): String {
        return "task_reminder_$taskId"
    }

    fun schedule(context: Context, task: Task) {
        cancel(context, task.id)

        val reminderTime = task.reminderTime

        if (reminderTime == null || task.isCompleted) {
            return
        }

        val delay = reminderTime - System.currentTimeMillis()

        if (delay <= 0) {
            return
        }

        val inputData = Data.Builder()
            .putInt("task_id", task.id)
            .putString("task_title", task.title)
            .putString("task_description", task.description)
            .build()

        val request = OneTimeWorkRequestBuilder<TaskReminderWorker>()
            .setInputData(inputData)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            workName(task.id),
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancel(context: Context, taskId: Int) {
        WorkManager.getInstance(context)
            .cancelUniqueWork(workName(taskId))
    }
}
