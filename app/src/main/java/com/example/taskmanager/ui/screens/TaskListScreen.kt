
package com.example.taskmanager.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.taskmanager.data.Task
import com.example.taskmanager.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.taskmanager.R
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    viewModel: TaskViewModel,
    onTestNotification: () -> Unit
) {
    val tasks by viewModel.tasks.collectAsState()

    var selectedFilter by remember { mutableStateOf("Все") }
    var showDialog by remember { mutableStateOf(false) }
    var showTestDataDialog by remember {
        mutableStateOf(false)
    }

    var newTitle by remember { mutableStateOf("") }
    var newDescription by remember { mutableStateOf("") }

    var editingTask by remember { mutableStateOf<Task?>(null) }
    var selectedReminderTime by remember { mutableStateOf<Long?>(null) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pendingDate by remember { mutableStateOf<java.time.LocalDate?>(null) }

    val datePickerState = rememberDatePickerState()
    val timePickerState = rememberTimePickerState()

    val filteredTasks = remember(tasks, selectedFilter) {
        when (selectedFilter) {
            "Активные" -> tasks.filter { !it.isCompleted }
            "Выполненные" -> tasks.filter { it.isCompleted }
            else -> tasks
        }
    }

    val dateFormatter = remember {
        SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTask = null
                    newTitle = ""
                    newDescription = ""
                    selectedReminderTime = null
                    showDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Добавить задачу"
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Мои задачи",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(6.dp))

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedButton(
                onClick = onTestNotification,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Тестовое уведомление")
            }
            OutlinedButton(
                onClick = {
                    showTestDataDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Управление тестовыми данными")
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Все", "Активные", "Выполненные").forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.empty_tasks),
                            contentDescription = "Нет задач",
                            modifier = Modifier
                                .size(220.dp)
                                .padding(bottom = 16.dp),
                            contentScale = ContentScale.Fit
                        )
                        Text(
                            text = "Задач пока нет",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Нажмите +, чтобы добавить первую задачу",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(
                        items = filteredTasks,
                        key = { it.id }
                    ) { task ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = task.isCompleted,
                                    onCheckedChange = { checked ->
                                        viewModel.updateTask(
                                            task.copy(isCompleted = checked)
                                        )
                                    }
                                )

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 8.dp)
                                ) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (task.isCompleted)
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        else
                                            MaterialTheme.colorScheme.onSurface
                                    )

                                    if (task.description.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = task.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    if (task.reminderTime != null) {
                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(
                                            text = "Напоминание: ${
                                                dateFormatter.format(
                                                    Date(task.reminderTime)
                                                )
                                            }",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                Column(
                                    horizontalAlignment = Alignment.End
                                ) {
                                    IconButton(
                                        onClick = {
                                            editingTask = task
                                            newTitle = task.title
                                            newDescription = task.description
                                            selectedReminderTime = task.reminderTime
                                            showDialog = true
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Изменить",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            viewModel.deleteTask(task)
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Удалить",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }


    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                editingTask = null
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = if (editingTask == null)
                        "Новая задача"
                    else
                        "Редактирование задачи",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Название задачи") },
                        placeholder = { Text("Например, подготовить отчёт") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        isError = newTitle.isBlank()
                    )

                    OutlinedTextField(
                        value = newDescription,
                        onValueChange = { newDescription = it },
                        label = { Text("Описание") },
                        placeholder = { Text("Дополнительная информация...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp)
                    )

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Text(
                        text = "Напоминание",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (selectedReminderTime == null)
                                    "Напоминание не установлено"
                                else
                                    dateFormatter.format(
                                        Date(selectedReminderTime!!)
                                    ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedButton(
                                onClick = {
                                    showDatePicker = true
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    if (selectedReminderTime == null)
                                        "Установить дату и время"
                                    else
                                        "Изменить напоминание"
                                )
                            }

                            if (selectedReminderTime != null) {
                                TextButton(
                                    onClick = {
                                        selectedReminderTime = null
                                    },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text(
                                        "Убрать напоминание",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTitle.isNotBlank()) {
                            val currentTask = editingTask

                            if (currentTask == null) {
                                viewModel.insertTask(
                                    newTitle.trim(),
                                    newDescription.trim(),
                                    selectedReminderTime
                                )
                            } else {
                                viewModel.updateTask(
                                    currentTask.copy(
                                        title = newTitle.trim(),
                                        description = newDescription.trim(),
                                        reminderTime = selectedReminderTime
                                    )
                                )
                            }

                            newTitle = ""
                            newDescription = ""
                            selectedReminderTime = null
                            editingTask = null
                            showDialog = false
                        }
                    },
                    enabled = newTitle.isNotBlank(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        if (editingTask == null) "Добавить"
                        else "Сохранить"
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                        editingTask = null
                        newTitle = ""
                        newDescription = ""
                        selectedReminderTime = null
                    }
                ) {
                    Text("Отмена")
                }
            }
        )
    }


    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis

                        if (millis != null) {
                            pendingDate = java.time.Instant
                                .ofEpochMilli(millis)
                                .atZone(java.time.ZoneOffset.UTC)
                                .toLocalDate()

                            showDatePicker = false
                            showTimePicker = true
                        }
                    }
                ) {
                    Text("Далее")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Отмена")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Выберите время") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val date = pendingDate

                        if (date != null) {
                            val dateTime = java.time.LocalDateTime.of(
                                date,
                                java.time.LocalTime.of(
                                    timePickerState.hour,
                                    timePickerState.minute
                                )
                            )

                            selectedReminderTime = dateTime
                                .atZone(java.time.ZoneId.systemDefault())
                                .toInstant()
                                .toEpochMilli()
                        }

                        showTimePicker = false
                    }
                ) {
                    Text("Готово")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Отмена")
                }
            }
        )
    }
    if (showTestDataDialog) {
        AlertDialog(
            onDismissRequest = {
                showTestDataDialog = false
            },
            title = {
                Text("Тестовые данные")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Выбери количество тестовых задач:")

                    Button(
                        onClick = {
                            viewModel.generateTestTasks(10)
                            showTestDataDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Создать 10 задач")
                    }

                    Button(
                        onClick = {
                            viewModel.generateTestTasks(100)
                            showTestDataDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Создать 100 задач")
                    }

                    Button(
                        onClick = {
                            viewModel.generateTestTasks(500)
                            showTestDataDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Создать 500 задач")
                    }

                    HorizontalDivider()

                    OutlinedButton(
                        onClick = {
                            viewModel.deleteTestTasks()
                            showTestDataDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Удалить тестовые задачи")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showTestDataDialog = false
                    }
                ) {
                    Text("Закрыть")
                }
            }
        )
    }
}
