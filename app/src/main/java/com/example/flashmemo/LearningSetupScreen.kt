package com.example.flashmemo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flashmemo.ui.theme.LearningProgressStorage

@Composable
fun LearningSetupScreen(
    dao: AppDao,
    onBack: () -> Unit,
    onStartLearning: (List<Int>, Boolean) -> Unit,
    onContinueLearning: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val topics by dao.getAllTopics().collectAsState(initial = emptyList())
    val selectedTopicIds = remember { mutableStateListOf<Int>() }
    // 1. Добавили состояние для переключателя
    var isRandomOrder by remember { mutableStateOf(false) }
    val hasSavedProgress = remember { LearningProgressStorage.hasProgress(context) }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onBack) { Text("←") }
            Text(
                text = "Настройка обучения",
                fontSize = 24.sp,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        if (hasSavedProgress) {
            Button(
                onClick = onContinueLearning,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Text(text = "▶️ Продолжить обучение", fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
        Text("Выберите темы для тренировки:", fontSize = 18.sp)
        Spacer(modifier = Modifier.height(10.dp))

        if (topics.isEmpty()) {
            Text("У вас пока нет тем. Создайте их в меню!", color = MaterialTheme.colorScheme.error)
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(topics) {topic ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selectedTopicIds.contains(topic.id),
                            onCheckedChange = {isChecked ->
                                if (isChecked){
                                    selectedTopicIds.add(topic.id)
                                } else {
                                    selectedTopicIds.remove(topic.id)
                                }
                            }
                        )
                        Text(text = topic.name, fontSize = 18.sp)
                    }
                }
            }
        }
        // 2. Добавили Row с переключателем перед кнопкой старта
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Случайный порядок", fontSize = 16.sp)
            Switch(
                checked = isRandomOrder,
                onCheckedChange = { isRandomOrder = it }
            )
        }

        // Кнопка старта
        Button(
            onClick = {onStartLearning(selectedTopicIds.toList(), isRandomOrder) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = selectedTopicIds.isNotEmpty()
        ) {
            Text("Начать обучение", fontSize = 18.sp)
        }
    }
}
