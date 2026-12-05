package com.example.flashmemo

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign

@Composable
fun QuizScreen(
    dao: AppDao,
    selectedTopicIds: List<Int>,
    isRandomOrder: Boolean,
    onBack: () -> Unit
) {
    var cards by remember { mutableStateOf<List<Card>>(emptyList()) }
    var currentIndex by remember { mutableStateOf(0) }
    var isRevealed by remember { mutableStateOf(false) }
    var hintText by remember { mutableStateOf("") }
    var currentRound by remember { mutableStateOf(1) }

    LaunchedEffect(selectedTopicIds, isRandomOrder) {
        val loadedCard = dao.getCardsForTopics(selectedTopicIds)
        cards = if (isRandomOrder) {
            loadedCard.shuffled()
        } else {
            loadedCard
        }
    }

    // Сбрасываем ответ и подсказку при переходе к новой карточке
    LaunchedEffect(currentIndex) {
        isRevealed = false
        hintText = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Проверка, если карточек нет
        if (cards.isEmpty()) {
            Text("В выбранных темах нет карточек!", fontSize = 20.sp, color = Color.Red)
            Button(onClick = onBack, modifier = Modifier.padding(top = 20.dp)) { Text("Назад") }
            return@Column
        }

        val currentCard = cards[currentIndex]

        // 1. Шапка с кнопкой Назад и прогрессом
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = onBack) { Text("←") }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Круг $currentRound",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Вопрос ${currentIndex + 1} из ${cards.size} · осталось ${cards.size - currentIndex - 1}",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // 2. Сама карточка
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(2f) // Занимает всё свободное место
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Термин
                Text(
                    text = currentCard.name,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Логика отображения (Ответ или Подсказка)
                if (isRevealed) {
                    Text(
                        text = currentCard.description,
                        fontSize = 20.sp,
                        textAlign = TextAlign.Center,
                        color = Color.DarkGray
                    )
                } else if (hintText.isNotEmpty()) {
                    Text(
                        text = "Подсказка: $hintText...",
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // 3. Кнопки управления
        if (!isRevealed) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Кнопка подсказки (берет первые 4 буквы)
                OutlinedButton(
                    onClick = {
                        hintText =
                            if (currentCard.description.length > 4) currentCard.description.take(4) else currentCard.description
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    enabled = hintText.isEmpty()
                ) {
                    Text("💡 Подсказка")
                }

                // Кнопка показать ответ
                Button(
                    onClick = { isRevealed = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Text("Показать ответ")
                }
            }
        } else {
            // Кнопка Далее / Новый круг
            Button(
                onClick = {
                    if (currentIndex < cards.size - 1) {
                        currentIndex++
                    } else {
                        // Начинаем новый круг
                        cards = cards.shuffled()
                        currentIndex = 0
                        currentRound++
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(if (currentIndex < cards.size - 1) "Следующая карточка" else "Начать новый круг")
            }
        }
    }
}