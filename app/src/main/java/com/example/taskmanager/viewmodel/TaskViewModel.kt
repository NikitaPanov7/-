
package com.example.taskmanager.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanager.ReminderScheduler
import com.example.taskmanager.data.Task
import com.example.taskmanager.repository.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(
    private val repository: TaskRepository,
    private val context: Context
) : ViewModel() {

    val tasks = repository.allTasks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun insertTask(
        title: String,
        description: String,
        reminderTime: Long? = null
    ) {
        viewModelScope.launch {
            val task = Task(
                title = title,
                description = description,
                reminderTime = reminderTime
            )

            val newId = repository.insertTask(task)

            ReminderScheduler.schedule(
                context,
                task.copy(id = newId.toInt())
            )
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task)

            if (task.isCompleted) {
                ReminderScheduler.cancel(context, task.id)
            } else {
                ReminderScheduler.schedule(context, task)
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            ReminderScheduler.cancel(context, task.id)
            repository.deleteTask(task)
        }
    }

    // Временное заполнение базы для исследования.
    fun generateTestTasks(count: Int) {
        viewModelScope.launch {
            val testTasks = (1..count).map { number ->
                Task(
                    title = "[TEST] Тестовая задача $number",
                    description = "Автоматически созданная запись для исследования",
                    isCompleted = false,
                    reminderTime = null
                )
            }

            repository.insertTasks(testTasks)
        }
    }

    // Удаляет только записи с префиксом [TEST].
    fun deleteTestTasks() {
        viewModelScope.launch {
            repository.deleteTestTasks()
        }
    }
}

class TaskViewModelFactory(
    private val repository: TaskRepository,
    private val context: Context
) : androidx.lifecycle.ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(repository, context) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
