package com.example.flashmemo

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCardScreen(dao: AppDao, onBack: () -> Unit) {
    // Состояния для полей ввода
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    // Получаем список тем из базы данных
    val topics by dao.getAllTopics().collectAsState(initial = emptyList())

    // Состояния для выпадающего списка
    var expanded by remember { mutableStateOf(false) }
    var selectedTopic by remember { mutableStateOf<Topic?>(null) }


    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Заголовок с кнопкой назад
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onBack) { Text("←") }
            Text(
                text = "Новая карточка",
                fontSize = 24.sp,
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Поле для названия (термина)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Название (термин)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Поле для определения
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Определение") },
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp), // Делаем поле выше
            maxLines = 10
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Выпадающий список тем
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedTopic?.name ?: "Выберите тему",
                onValueChange = {},
                readOnly = true, // Запрещаем вводить текст вручную
                label = { Text("Тема") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor() // Важно для работы выпадающего списка
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                if (topics.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("Сначала создайте тему!") },
                        onClick = { expanded = false }
                    )
                } else {
                    topics.forEach { topic ->
                        DropdownMenuItem(
                            text = { Text(topic.name) },
                            onClick = {
                                selectedTopic = topic
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f)) // Отталкиваем кнопку сохранения в самый низ

        // Кнопка сохранения
        Button(
            onClick = {
                // Проверка, что все поля заполнены
                if (name.isNotBlank() && description.isNotBlank() && selectedTopic != null) {
                    // ИСПРАВЛЕНИЕ: Сохраняем текст в переменные ДО запуска корутины, чтобы избежать Race Condition
                    val currentName = name
                    val currentDesc = description
                    val currentTopicId = selectedTopic!!.id

                    val newCard = Card(
                        name = currentName,
                        description = currentDesc,
                        topicId = currentTopicId
                    )
                    scope.launch {
                        dao.insertCard(newCard)
                        name = ""
                        description = ""

                        Toast.makeText(context, "Карточка сохранена!", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            // Кнопка неактивна, пока все поля не заполнены
            enabled = name.isNotBlank() && description.isNotBlank() && selectedTopic != null
        ) {
            Text("Сохранить", fontSize = 18.sp)
        }
    }
}