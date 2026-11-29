package com.example.flashmemo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllCardsScreen(dao: AppDao, onBack: () -> Unit) {
    val cards by dao.getAllCards().collectAsState(initial = emptyList())
    val topics by dao.getAllTopics().collectAsState(initial = emptyList())
    val topicMap = topics.associateBy { it.id }
    val scope = rememberCoroutineScope()
    var showEditDialog by remember { mutableStateOf(false) }
    var cardToEdit by remember { mutableStateOf<Card?>(null) }
    var editName by remember { mutableStateOf("") }
    var editDesc by remember { mutableStateOf("") }
    var editTopic by remember { mutableStateOf<Topic?>(null) }
    var expandedEditTopic by remember { mutableStateOf(false) }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onBack) { Text("←") }
            Text(
                text = "Все карточки (${cards.size})",
                fontSize = 24.sp,
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (cards.isEmpty()) {
            Text("Вы пока не добавили ни одной карточки.", color = MaterialTheme.colorScheme.outline)
        } else {
            LazyColumn {
                items(cards) { card ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        // --- НАЧАЛО НОВОГО БЛОКА ---
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Левая часть (текст)
                            Column(modifier = Modifier.weight(1f)) {
                                // Название и определение в одной строке через дефис
                                Row {
                                    Text(
                                        text = card.name,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                    )
                                    Text(
                                        text = " — ${card.description}", // Добавили тире для разделения
                                        fontSize = 14.sp,
                                        color = Color.DarkGray,
                                        maxLines = 1, // Ограничили ОДНОЙ строкой, чтобы карточка была низкой
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Правая часть (кнопки)
                            Row {
                                IconButton(
                                    onClick = {
                                        cardToEdit = card
                                        editName = card.name
                                        editDesc = card.description
                                        editTopic = topicMap[card.topicId]
                                        showEditDialog = true
                                    },
                                    modifier = Modifier.size(32.dp) // Еще чуть уменьшили контейнер
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Редактировать", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            dao.deleteCard(card)
                                        }
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    // Всплывающее окно редактирования карточки
    if (showEditDialog && cardToEdit != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Редактировать карточку") },
            text = {
                Column {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Название (термин)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editDesc,
                        onValueChange = { editDesc = it },
                        label = { Text("Определение") },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        maxLines = 5
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Выпадающий список тем для редактирования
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
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEditTopic) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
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
                            showEditDialog = false
                        }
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