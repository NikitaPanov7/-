
package com.example.taskmanager

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.taskmanager.data.TaskDatabase
import com.example.taskmanager.repository.TaskRepository
import com.example.taskmanager.ui.screens.TaskListScreen
import com.example.taskmanager.ui.theme.TaskManagerTheme
import com.example.taskmanager.viewmodel.TaskViewModel
import com.example.taskmanager.viewmodel.TaskViewModelFactory

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                NotificationHelper.showTestNotification(this)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        NotificationHelper.createNotificationChannel(this)

        val database = TaskDatabase.getDatabase(applicationContext)
        val repository = TaskRepository(database.taskDao())

        val factory = TaskViewModelFactory(
            repository,
            applicationContext
        )

        setContent {
            TaskManagerTheme {
                val taskViewModel: TaskViewModel = viewModel(
                    factory = factory
                )

                TaskListScreen(
                    viewModel = taskViewModel,
                    onTestNotification = {
                        if (Build.VERSION.SDK_INT >= 33) {
                            val permission =
                                Manifest.permission.POST_NOTIFICATIONS

                            if (
                                ContextCompat.checkSelfPermission(
                                    this,
                                    permission
                                ) == PackageManager.PERMISSION_GRANTED
                            ) {
                                NotificationHelper.showTestNotification(this)
                            } else {
                                requestPermissionLauncher.launch(permission)
                            }
                        } else {
                            NotificationHelper.showTestNotification(this)
                        }
                    }
                )
            }
        }
    }
}
