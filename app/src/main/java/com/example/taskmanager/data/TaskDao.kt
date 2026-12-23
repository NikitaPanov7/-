
package com.example.taskmanager.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY id DESC")
    fun getAllTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE reminderTime IS NOT NULL")
    suspend fun getTasksWithReminders(): List<Task>

    @Insert
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Insert
    suspend fun insertTasks(tasks: List<Task>): List<Long>

    @Query("DELETE FROM tasks WHERE substr(title, 1, 7) = '[TEST] '")
    suspend fun deleteTestTasks()
}
