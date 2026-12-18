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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import com.example.flashmemo.ui.theme.LearningProgressStorage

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
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf("home") }
    var savedCardIndex by remember { mutableStateOf(0) }
    var savedRound by remember { mutableStateOf(1) }
    var savedCards by remember { mutableStateOf<List<Card>>(emptyList()) }
    var selectedTopicsForLearning by remember { mutableStateOf<List<Int>>(emptyList()) }
    var isRandomOrderForLearning by remember { mutableStateOf(false) }

    val db = AppDatabase.getDatabase(context)
    val dao = db.appDao()

    when (currentScreen) {
        "home" -> HomeScreen(
            onNavigateToLearning = { currentScreen = "learning" },
            onNavigateToTesting = { currentScreen = "testing" },
            onNavigateToTopics = { currentScreen = "topics" },
            onNavigateToAddCard = { currentScreen = "add_card" },
            onNavigateToAllCards = { currentScreen = "all_cards" },
            onNavigateToStats = { currentScreen = "stats" },
            onExportDatabase = { exportDatabase(context) }

        )

        "learning" -> LearningSetupScreen(
            dao = dao,
            onBack = { currentScreen = "home" },
            onStartLearning = { topicIds, isRandom ->
                selectedTopicsForLearning = topicIds
                isRandomOrderForLearning = isRandom
                savedCardIndex = 0
                savedRound = 1
                savedCards = emptyList()
                LearningProgressStorage.clear(context)
                currentScreen = "quiz"
            },
            onContinueLearning = {
                val progress = LearningProgressStorage.load(context)
                if (progress != null) {
                    savedCardIndex = progress.cardIndex
                    savedRound = progress.round
                    savedCards = progress.cards
                    selectedTopicsForLearning = progress.topicIds
                    isRandomOrderForLearning = progress.isRandomOrder
                    currentScreen = "quiz"
                }
            }
        )

        "all_cards" -> AllCardsScreen(dao = dao, onBack = { currentScreen = "home" })

        "quiz" -> QuizScreen(
            dao = dao,
            selectedTopicIds = selectedTopicsForLearning,
            isRandomOrder = isRandomOrderForLearning,
            initialIndex = savedCardIndex,
            initialRound = savedRound,
            initialCards = savedCards,
            onProgressUpdate = { index, round, cards ->
                savedCardIndex = index
                savedRound = round
                savedCards = cards
                LearningProgressStorage.save(
                    context,
                    LearningProgressStorage.Progress(
                        cardIndex = index,
                        round = round,
                        cards = cards,
                        topicIds = selectedTopicsForLearning,
                        isRandomOrder = isRandomOrderForLearning
                    )
                )
            },
            onBack = { currentScreen = "learning" }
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
    onNavigateToStats: () -> Unit,
    onExportDatabase: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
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
                Text(text = "➕", fontSize = 70.sp)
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
            MenuButton("💾 Экспорт базы (Бэкап)", onExportDatabase)
        }
    } // <--- ЗАКРЫВАЕТ COLUMN И HOMESCREEN
} // <--- ЗАКРЫВАЕТ HOMESCREEN. ДАЛЬШЕ ВСЁ БЕЗ ОТСТУПОВ

// ==========================================
// Второстепенная кнопка для главного меню
// ==========================================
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

// ==========================================
// Заглушка для остальных экранов
// ==========================================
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

// ==========================================
// Функция экспорта базы данных
// ==========================================
fun exportDatabase(context: android.content.Context) {
    val dbFile = context.getDatabasePath("flashmemo_database")
    if (!dbFile.exists()) {
        android.widget.Toast.makeText(context, "База данных не найдена!", android.widget.Toast.LENGTH_SHORT).show()
        return
    }

    try {
        // 1. Сохраняем во временную папку с ПРАВИЛЬНЫМ расширением
        val tempFile = java.io.File(context.cacheDir, "FlashMemo_Backup.db")

        val inputStream = java.io.FileInputStream(dbFile)
        val outputStream = java.io.FileOutputStream(tempFile)
        inputStream.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }

        // 2. Проверяем размер
        val sizeKb = tempFile.length() / 1024
        android.widget.Toast.makeText(context, "Копирование: $sizeKb КБ", android.widget.Toast.LENGTH_SHORT).show()

        // 3. Открываем окно сохранения
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )

        val intent = android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(android.content.Intent.CATEGORY_OPENABLE)
            type = "application/x-sqlite3"
            // ВАЖНО: принудительно добавляем .db в имя файла
            putExtra(android.content.Intent.EXTRA_TITLE, "FlashMemo_Backup.db")
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(intent)
        android.widget.Toast.makeText(context, "Выберите папку для сохранения...", android.widget.Toast.LENGTH_LONG).show()

    } catch (e: Exception) {
        android.widget.Toast.makeText(context, "Ошибка: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
    }
}