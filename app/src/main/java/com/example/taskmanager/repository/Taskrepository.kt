
package com.example.taskmanager.repository

import android.util.Log
import com.example.taskmanager.data.Task
import com.example.taskmanager.data.TaskDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow

class TaskRepository(private val taskDao: TaskDao) {

    companion object {
        private const val TAG = "DB_BENCHMARK"
    }

    val allTasks: Flow<List<Task>> = flow {
        val start = System.nanoTime()
        var firstEmission = true

        taskDao.getAllTasks().collect { tasks ->
            if (firstEmission) {
                val elapsed =
                    (System.nanoTime() - start) / 1_000_000.0

                Log.d(TAG, "READ: first result = %.3f ms".format(elapsed))
                firstEmission = false
            }

            emit(tasks)
        }
    }

    suspend fun insertTask(task: Task): Long {
        val start = System.nanoTime()
        val result = taskDao.insertTask(task)

        Log.d(
            TAG,
            "INSERT: %.3f ms".format(
                (System.nanoTime() - start) / 1_000_000.0
            )
        )

        return result
    }

    suspend fun insertTasks(tasks: List<Task>): List<Long> {
        val start = System.nanoTime()
        val result = taskDao.insertTasks(tasks)

        Log.d(
            TAG,
            "BULK_INSERT (${tasks.size}): %.3f ms".format(
                (System.nanoTime() - start) / 1_000_000.0
            )
        )

        return result
    }

    suspend fun updateTask(task: Task) {
        val start = System.nanoTime()
        taskDao.updateTask(task)

        Log.d(
            TAG,
            "UPDATE: %.3f ms".format(
                (System.nanoTime() - start) / 1_000_000.0
            )
        )
    }

    suspend fun deleteTask(task: Task) {
        val start = System.nanoTime()
        taskDao.deleteTask(task)

        Log.d(
            TAG,
            "DELETE: %.3f ms".format(
                (System.nanoTime() - start) / 1_000_000.0
            )
        )
    }

    suspend fun deleteTestTasks() {
        taskDao.deleteTestTasks()
    }
}
