package com.example.flashmemo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllCardsScreen(dao: AppDao, onBack: () -> Unit) {
    val cards by dao.getAllCards().collectAsState(initial = emptyList())
    val topics by dao.getAllTopics().collectAsState(initial = emptyList())
    val topicMap = topics.associateBy { it.id }

    var selectedTopicId by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()

    // Состояния для диалога редактирования
    var showEditCardDialog by remember { mutableStateOf(false) }
    var cardToEdit by remember { mutableStateOf<Card?>(null) }
    var editName by remember { mutableStateOf("") }
    var editDesc by remember { mutableStateOf("") }
    var editTopic by remember { mutableStateOf<Topic?>(null) }
    var expandedEditTopic by remember { mutableStateOf(false) }


    // --- Состояния для диалога редактирования ТЕМЫ ---
    var showEditTopicDialog by remember { mutableStateOf(false) }
    var topicToEdit by remember { mutableStateOf<Topic?>(null) }
    var editTopicName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // --- ШАПКА ---
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = {
                if (selectedTopicId != null) {
                    selectedTopicId = null // Возвращаемся к выбору темы
                } else {
                    onBack() // Выходим в главное меню
                }
            }) { Text("←") }

            Text(
                text = if (selectedTopicId == null) "Выберите тему" else "Карточки темы",
                fontSize = 24.sp,
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- ЛОГИКА ОТОБРАЖЕНИЯ ---
        if (selectedTopicId == null) {
            // ЭКРАН 1: СПИСОК ТЕМ
            if (topics.isEmpty()) {
                Text("Вы пока не создали ни одной темы.", color = MaterialTheme.colorScheme.outline)
            } else {
                LazyColumn {
                    items(topics, key = { it.id }) { topic ->
                        var showTopicMenu by remember { mutableStateOf(false) }
                        val count = cards.count { it.topicId == topic.id }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            onClick = { selectedTopicId = topic.id }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = topic.name,
                                    fontSize = 18.sp,
                                    color = Color.Black,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                )
                                Text(
                                    text = "$count шт.",
                                    fontSize = 14.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // ЭКРАН 2: СПИСОК КАРТОЧЕК ВЫБРАННОЙ ТЕМЫ
            val filteredCards = cards.filter { it.topicId == selectedTopicId }

            if (filteredCards.isEmpty()) {
                Text("В этой теме пока нет карточек.", color = MaterialTheme.colorScheme.outline)
            } else {
                LazyColumn {
                    items(filteredCards, key = { it.id }) { card ->
                        var showCardMenu by remember { mutableStateOf(false) }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Текст карточки
                                Column(modifier = Modifier.weight(1f)) {
                                    Row {
                                        Text(
                                            text = card.name,
                                            fontSize = 16.sp,
                                            color = Color.Black,
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                        )
                                        Text(
                                            text = " — ${card.description}",
                                            fontSize = 14.sp,
                                            color = Color.DarkGray,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                // Меню карточки
                                Row {
                                    IconButton(
                                        onClick = {
                                            showCardMenu = true
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.MoreVert, contentDescription = "Меню")
                                    }

                                    // Само выпадающее меню
                                    DropdownMenu(
                                        expanded = showCardMenu,
                                        onDismissRequest = { showCardMenu = false }
                                    ) {
                                        // Редактировать
                                        DropdownMenuItem(
                                            text = { Text("Редактировать") },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Default.Edit,
                                                    contentDescription = null
                                                )
                                            },
                                            onClick = {
                                                cardToEdit = card
                                                editName = card.name
                                                editDesc = card.description
                                                editTopic = topicMap[card.topicId]
                                                showEditCardDialog = true
                                                showCardMenu = false
                                            }
                                        )
                                        // Дублировать (пока просто копирует текст в поля добавления)
                                        DropdownMenuItem(
                                            text = { Text("Дублировать") },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Default.Add,
                                                    contentDescription = null
                                                )
                                            },
                                            onClick = {
                                                scope.launch {
                                                    val duplicatedCard = card.copy(id = 0, name = "${card.name} (копия)")
                                                    dao.insertCard(duplicatedCard)
                                                }
                                                showCardMenu = false

                                            }
                                        )
                                        // Удалить
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    "Удалить",
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            },
                                            onClick = {
                                                scope.launch {
                                                    dao.deleteCard(card)
                                                }
                                                showCardMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }


            // --- ДИАЛОГ РЕДАКТИРОВАНИЯ ---
            if (showEditCardDialog && cardToEdit != null) {
                AlertDialog(
                    onDismissRequest = { showEditCardDialog = false },
                    title = { Text("Редактировать карточку") },
                    text = {
                        Column {
                            OutlinedTextField(
                                value = editName,
                                onValueChange = { editName = it },
                                label = { Text("Название (термин)") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = editDesc,
                                onValueChange = { editDesc = it },
                                label = { Text("Определение") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp),
                                maxLines = 5,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            ExposedDropdownMenuBox(
                                expanded = expandedEditTopic,
                                onExpandedChange = { expandedEditTopic = it },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = editTopic?.name ?: "Выберите тему",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Тема") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(
                                            expanded = expandedEditTopic
                                        )
                                    },
                                    // Если menuAnchor будет красным, замените на: .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor()
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedEditTopic,
                                    onDismissRequest = { expandedEditTopic = false }
                                ) {
                                    topics.forEach { topic ->
                                        DropdownMenuItem(
                                            text = { Text(topic.name) },
                                            onClick = {
                                                editTopic = topic
                                                expandedEditTopic = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            if (editName.isNotBlank() && editDesc.isNotBlank() && editTopic != null) {
                                scope.launch {
                                    val updatedCard = cardToEdit!!.copy(
                                        name = editName,
                                        description = editDesc,
                                        topicId = editTopic!!.id
                                    )
                                    dao.updateCard(updatedCard)
                                    showEditCardDialog = false
                                }
                            }
                        }) {
                            Text("Сохранить")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showEditCardDialog = false }) {
                            Text("Отмена")
                        }
                    }
                )
            }
            // --- ДИАЛОГ РЕДАКТИРОВАНИЯ ТЕМЫ ---
            if (showEditTopicDialog && topicToEdit != null) {
                AlertDialog(
                    onDismissRequest = { showEditTopicDialog = false },
                    title = { Text("Переименовать тему") },
                    text = {
                        OutlinedTextField(
                            value = editTopicName,
                            onValueChange = { editTopicName = it },
                            label = { Text("Название темы") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            if (editTopicName.isNotBlank()) {
                                scope.launch {
                                    val updatedTopic = topicToEdit!!.copy(name = editTopicName)
                                    dao.updateTopic(updatedTopic)
                                    showEditTopicDialog = false
                                }
                            }
                        }) { Text("Сохранить") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showEditTopicDialog = false }) { Text("Отмена") }
                    }
                )
            }
        }
    }
}
