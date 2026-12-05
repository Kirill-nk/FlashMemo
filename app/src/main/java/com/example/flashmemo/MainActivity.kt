package com.example.flashmemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign


// --- ТОЧКА ВХОДА ---
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                FlashMemoApp()
            }
        }
    }
}

// Главный контроллер навигации
@Composable
fun FlashMemoApp() {
    var currentScreen by remember { mutableStateOf("home") }
    var selectedTopicsForLearning by remember { mutableStateOf<List<Int>>(emptyList()) }
    var isRandomOrderForLearning by remember { mutableStateOf(false) }
    val db = AppDatabase.getDatabase(LocalContext.current)
    val dao = db.appDao()

    when (currentScreen) {
        "home" -> HomeScreen(
            onNavigateToLearning = { currentScreen = "learning" },
            onNavigateToTesting = { currentScreen = "testing" },
            onNavigateToTopics = { currentScreen = "topics" },
            onNavigateToAddCard = { currentScreen = "add_card" },
            onNavigateToAllCards = { currentScreen = "all_cards" },
            onNavigateToStats = { currentScreen = "stats" }
        )

        "learning" -> LearningSetupScreen(
            dao = dao,
            onBack = { currentScreen = "home" },
            onStartLearning = { topicIds, isRandom ->
                selectedTopicsForLearning = topicIds
                isRandomOrderForLearning = isRandom
                currentScreen = "quiz"
            }
        )

        "all_cards" -> AllCardsScreen(dao = dao, onBack = { currentScreen = "home" })

        "quiz" -> QuizScreen(
            dao = dao,
            selectedTopicIds = selectedTopicsForLearning,
            isRandomOrder = isRandomOrderForLearning,
            onBack = { currentScreen = "home" }
        )

        "testing" -> PlaceholderScreen("Тестирование", onBack = { currentScreen = "home" })
        "topics" -> TopicsScreen(dao = dao, onBack = { currentScreen = "home" })
        "add_card" -> AddCardScreen(dao, onBack = { currentScreen = "home" })
        "stats" -> PlaceholderScreen("Статистика", onBack = { currentScreen = "home" })
    }
}


// Экран главного меню
@Composable
fun HomeScreen(
    onNavigateToLearning: () -> Unit,
    onNavigateToTesting: () -> Unit,
    onNavigateToTopics: () -> Unit,
    onNavigateToAddCard: () -> Unit,
    onNavigateToAllCards: () -> Unit,
    onNavigateToStats: () -> Unit

) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        //verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Шапка: Логотип слева, Текст справа
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 24.dp, start = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Логотип FlashMemo",
                modifier = Modifier.height(80.dp),
                contentScale = ContentScale.Fit
            )

            Text(
                text = "FlashMemo",
                fontSize = 32.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 40.dp),
                textAlign = TextAlign.Center
            )
        }

        // --- БЛОК С КРУГЛЫМИ КНОПКАМИ ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Кнопка Обучение
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Button(
                    onClick = onNavigateToLearning,
                    modifier = Modifier.size(140.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(text = "📖", fontSize = 90.sp)
                }
                Text(text = "Обучение", fontSize = 16.sp, modifier = Modifier.padding(top = 8.dp))
            }

            // Кнопка Тестирование
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Button(
                    onClick = onNavigateToTesting,
                    modifier = Modifier.size(120.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(text = "⏱️", fontSize = 70.sp)
                }
                Text(text = "Тест", fontSize = 16.sp, modifier = Modifier.padding(top = 8.dp))
            }
        }
        // Немного отступа перед большой кнопкой
        Spacer(modifier = Modifier.height(20.dp))

        // --- БОЛЬШАЯ КРУГЛАЯ КНОПКА (Добавить карточку) ---
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(
                onClick = onNavigateToAddCard,
                modifier = Modifier.size(150.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Text(text = "➕", fontSize = 70.sp) // Большой плюс
            }
            Text(
                text = "Добавить карточку",
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))


        // Блок нижних кнопок
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            MenuButton("📋 Все карточки", onNavigateToAllCards)
            MenuButton("🗂️ Управление темами", onNavigateToTopics)
            MenuButton("📊 Статистика", onNavigateToStats)
        }
    }
}

    // Второстепенная кнопка для главного меню
    @Composable
    fun MenuButton(text: String, onClick: () -> Unit) {
        Button(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .height(50.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        ) {
            Text(text = text, fontSize = 16.sp)
        }
    }

    // Заглушка для остальных экранов
    @Composable
    fun PlaceholderScreen(title: String, onBack: () -> Unit) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 28.sp, modifier = Modifier.padding(bottom = 30.dp))
            Button(onClick = onBack) {
                Text("Назад в меню")
            }
        }
    }
