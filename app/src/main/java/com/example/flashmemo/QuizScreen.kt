package com.example.flashmemo

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.gestures.detectDragGestures

@Composable
fun QuizScreen(
    dao: AppDao,
    selectedTopicIds: List<Int>,
    isRandomOrder: Boolean,
    initialIndex: Int = 0,
    initialRound: Int = 1,
    initialCards: List<Card> = emptyList(),
    onProgressUpdate: (Int, Int, List<Card>) -> Unit,
    onBack: () -> Unit

) {
    var cards by remember { mutableStateOf(initialCards) }
    var currentIndex by remember { mutableStateOf(initialIndex) }
    var isRevealed by remember { mutableStateOf(false) }
    var hintText by remember { mutableStateOf("") }
    var currentRound by remember { mutableStateOf(initialRound) }
    var dragOffset by remember { mutableStateOf(0f) }
    val threshold = with(LocalDensity.current) { 40.dp.toPx() } // Порог срабатывания свайпа
    var dragX by remember { mutableStateOf(0f) }
    var dragY by remember { mutableStateOf(0f) }
    var isGoingBackward by remember { mutableStateOf(false) }

    LaunchedEffect(selectedTopicIds, isRandomOrder) {
        if (cards.isEmpty()) {
            val loadedCards = dao.getCardsForTopics(selectedTopicIds)
            cards = if (isRandomOrder) loadedCards.shuffled() else loadedCards
        }
    }


    // Сбрасываем ответ и подсказку при переходе к новой карточке
    LaunchedEffect(currentIndex) {
        if (!isGoingBackward) {
            isRevealed = false
        }
        hintText = ""
        isGoingBackward = false // Сбрасываем флаг после использования
    }

    val onNextCard = {
        val nextIndex = if (currentIndex < cards.size - 1) currentIndex + 1 else 0
        val nextRound = if (currentIndex < cards.size - 1) currentRound else currentRound + 1

        // Если начинаем новый круг и включен случайный порядок — перемешиваем
        val nextCards = if (currentIndex >= cards.size - 1 && isRandomOrder) {
            cards.shuffled()
        } else {
            cards
        }

        // 1. Сохраняем прогресс СИНХРОННО (наверх в MainActivity)
        onProgressUpdate(nextIndex, nextRound, nextCards)

        // 2. Обновляем состояние экрана
        currentIndex = nextIndex
        currentRound = nextRound
        cards = nextCards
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
            Button(onClick = {
                onProgressUpdate(currentIndex, currentRound, cards)
                onBack()
            }   , modifier = Modifier.padding(top = 20.dp)) { Text("Назад") }
            return@Column
        }

        val currentCard = cards[currentIndex]

        // 1. Шапка
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = {
                // Сохраняем прогресс перед выходом
                onProgressUpdate(currentIndex, currentRound, cards)
                onBack()
            }) { Text("←") }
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

        // --- 2. ОБЛАСТЬ СВАЙПА (только карточка) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f) // Занимает всё пространство над кнопками
                .pointerInput(currentIndex, isRevealed, cards.size) {
                    detectDragGestures(
                        onDragEnd = {
                            val isHorizontal = kotlin.math.abs(dragX) > kotlin.math.abs(dragY)
                            val isForward = if (isHorizontal) dragX < -threshold else dragY < -threshold
                            val isBackward = if (isHorizontal) dragX > threshold else dragY > threshold

                            if (isForward) {
                                if (!isRevealed) {
                                    isRevealed = true
                                } else {
                                    onNextCard()
                                }
                            } else if (isBackward) {
                                if (currentIndex > 0) {
                                    isGoingBackward = true
                                    currentIndex--
                                    isRevealed = true
                                    onProgressUpdate(currentIndex, currentRound, cards)
                                }
                            }
                            dragX = 0f
                            dragY = 0f
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragX += dragAmount.x
                            dragY += dragAmount.y
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // Сама карточка
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.9f)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = currentCard.name,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(24.dp))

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
        } // <--- ЗАКРЫВАЕТСЯ ОБЛАСТЬ СВАЙПА (Box)

        // --- 3. КНОПКИ (ВНЕ области свайпа, внизу главного Column) ---
        Spacer(modifier = Modifier.height(16.dp))

        if (!isRevealed) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        hintText = if (currentCard.description.length > 4) currentCard.description.take(10) else currentCard.description
                    },
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    enabled = hintText.isEmpty()
                ) {
                    Text("💡")
                }

                Button(
                    onClick = { isRevealed = true },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Показать ответ", fontSize = 18.sp)
                }
            }
        } else {
            Button(
                onClick = { onNextCard() },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(if (currentIndex < cards.size - 1) "Следующая карточка" else "Начать новый круг")
            }
        }
    } // <--- ЗАКРЫВАЕТСЯ ГЛАВНЫЙ COLUMN
} // <--- ЗАКРЫВАЕТСЯ ФУНКЦИЯ QuizScreen