package com.example.flashmemo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicsScreen(dao: AppDao, onBack: () -> Unit) {
    // Переменная для ввода текста
    var topicName by remember { mutableStateOf("") }
    // Получаем список тем из базы данных (обновляется автоматически)
    val topics by dao.getAllTopics().collectAsState(initial = emptyList())
    // Корутина для сохранения в базу (нельзя делать тяжелые операции в главном потоке)
    val scope = rememberCoroutineScope()
    var showEditDialog by remember { mutableStateOf(false) }
    var topicToEdit by remember { mutableStateOf<Topic?>(null) }
    var editName by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Заголовок с кнопкой назад
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onBack) { Text("←") }
            Text(
                text = "Управление темами",
                fontSize = 24.sp,
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Поле ввода и кнопка добавления
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = topicName,
                onValueChange = { topicName = it },
                label = { Text("Новая тема") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    val currentText = topicName
                    if (currentText.isNotBlank()) {
                        scope.launch {
                            dao.insertTopic(Topic(name = currentText))
                        }
                        topicName = "" // Очищаем поле после сохранения
                    }
                }
            ) {
                Text("Добавить")
            }
        }


        Spacer(modifier = Modifier.height(20.dp))

        // Список существующих тем
        Text("Ваши темы:",
            fontSize = 18.sp,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp))

        if (topics.isEmpty()) {
            Text("Пока нет ни одной темы. Добавьте первую!", color = MaterialTheme.colorScheme.outline)
        } else {
            LazyColumn {
                items(topics) { topic ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = topic.name,
                            fontSize = 18.sp,
                            color = Color.Black,
                            modifier = Modifier.weight(1f) // Текст занимает всё свободное место
                        )
                            Row {
                                IconButton(onClick = {
                                    topicToEdit = topic
                                    editName = topic.name
                                    showEditDialog = true
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Редактировать")
                                }
                                IconButton(onClick = {
                                    scope.launch {
                                        dao.deleteTopic(topic)
                                    }
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (showEditDialog && topicToEdit != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Редактировать тему") },
            text = {
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("Название") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editName.isNotBlank()) {
                        scope.launch {
                            dao.updateTopic(topicToEdit!!.copy(name = editName))
                        }
                        showEditDialog = false
                    }
                }) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}