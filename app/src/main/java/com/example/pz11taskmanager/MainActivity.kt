package com.example.pz11taskmanager

import android.content.Intent
import android.os.Bundle
import android.provider.CalendarContract
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pz11taskmanager.ui.theme.TaskManagerTheme

data class Task(
    val id: Int,
    val title: String,
    val completed: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TaskManagerTheme { TaskScreen() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var taskName by remember { mutableStateOf("") }
    val tasks = remember { mutableStateListOf<Task>() }
    var nextId by remember { mutableIntStateOf(1) }
    var message by remember { mutableStateOf<String?>(null) }

    val completedCount = tasks.count { it.completed }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            message = null
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Мои задачи", fontWeight = FontWeight.Bold) },
                actions = {
                    Text(
                        text = "${tasks.size}",
                        modifier = Modifier.padding(end = 18.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)
        ) {
            Text(
                text = "Планируй свой день",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = taskName,
                onValueChange = { if (it.length <= 60) taskName = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Введите задачу") },
                supportingText = { Text("${taskName.length}/60 символов") },
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    if (taskName.isBlank()) {
                        message = "Введите название задачи"
                    } else {
                        tasks.add(Task(id = nextId++, title = taskName.trim()))
                        taskName = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Добавить задачу")
            }

            Spacer(Modifier.height(18.dp))
            Card(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Выполнено", style = MaterialTheme.typography.labelLarge)
                        Text(
                            "$completedCount из ${tasks.size}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        if (tasks.isEmpty()) "Пока нет задач"
                        else "${tasks.size - completedCount} осталось",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            if (tasks.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Добавьте первую задачу")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(tasks, key = { it.id }) { task ->
                        TaskItem(
                            task = task,
                            onCheckedChange = { checked ->
                                val index = tasks.indexOfFirst { it.id == task.id }
                                if (index != -1) tasks[index] = task.copy(completed = checked)
                            },
                            onDelete = { tasks.removeAll { it.id == task.id } },
                            onCalendar = { title ->
                                val intent = Intent(Intent.ACTION_INSERT).apply {
                                    data = CalendarContract.Events.CONTENT_URI
                                    putExtra(CalendarContract.Events.TITLE, title)
                                    putExtra(
                                        CalendarContract.EXTRA_EVENT_BEGIN_TIME,
                                        System.currentTimeMillis() + 60 * 60 * 1000
                                    )
                                    putExtra(
                                        CalendarContract.EXTRA_EVENT_END_TIME,
                                        System.currentTimeMillis() + 2 * 60 * 60 * 1000
                                    )
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    message = "Не удалось открыть календарь"
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onCalendar: (String) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = task.completed, onCheckedChange = onCheckedChange)
            Text(
                text = task.title,
                modifier = Modifier.weight(1f).padding(start = 4.dp),
                textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
                color = if (task.completed) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface
            )
            IconButton(onClick = { onCalendar(task.title) }) {
                Icon(Icons.Default.CalendarMonth, contentDescription = "Добавить в календарь")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Удалить")
            }
        }
    }
}
