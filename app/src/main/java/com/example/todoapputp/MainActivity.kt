package com.example.todoapputp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TodoApp()
        }
    }
}

@Composable
fun TodoApp() {
    val navController = rememberNavController()

    val taskList = remember { mutableStateListOf<Task>() }
    var selectedTask by remember { mutableStateOf<Task?>(null) }

    NavHost(navController = navController, startDestination = "home") {

        composable("home") {
            HomeScreen(
                tasks = taskList,
                onAdd = { title ->
                    taskList.add(Task(taskList.size + 1, title))
                },
                onDelete = { task ->
                    taskList.remove(task)
                },
                onClick = { task ->
                    selectedTask = task
                    navController.navigate("detail")
                }
            )
        }

        composable("detail") {
            selectedTask?.let {
                DetailScreen(
                    task = it,
                    onDone = {
                        it.isDone = true
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    tasks: List<Task>,
    onAdd: (String) -> Unit,
    onDelete: (Task) -> Unit,
    onClick: (Task) -> Unit
) {
    var input by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {

        Row {
            TextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Tambah tugas") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                if (input.isNotEmpty()) {
                    onAdd(input)
                    input = ""
                }
            }) {
                Text("Tambah")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(tasks) { task ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onClick(task) }
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(task.title + if (task.isDone) " (Done)" else "")
                    Button(onClick = { onDelete(task) }) {
                        Text("Delete")
                    }
                }
            }
        }
    }
}

@Composable
fun DetailScreen(
    task: Task,
    onDone: () -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {

        Text(text = "Detail Tugas", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Judul: ${task.title}")
        Text(text = "Status: ${if (task.isDone) "Selesai" else "Belum"}")

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onDone) {
            Text("Tandai Selesai")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = onBack) {
            Text("Kembali")
        }
    }
}