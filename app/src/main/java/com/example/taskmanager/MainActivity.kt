package com.example.taskmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.taskmanager.data.AppDatabase
import com.example.taskmanager.data.TaskRepository
import com.example.taskmanager.ui.TaskListScreen
import com.example.taskmanager.ui.theme.TaskManagerTheme
import com.example.taskmanager.ui.viewmodel.TaskViewModel
import com.example.taskmanager.ui.viewmodel.TaskViewModelFactory

class MainActivity : ComponentActivity() {

    private val database by lazy { AppDatabase.getDatabase(this) }
    private val repository by lazy { TaskRepository(database.taskDao()) }

    private val taskViewModel: TaskViewModel by lazy {
        ViewModelProvider(this, TaskViewModelFactory(repository))[TaskViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            TaskManagerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { _ ->
                    TaskListScreen(viewModel = taskViewModel)
                }
            }
        }
    }
}

