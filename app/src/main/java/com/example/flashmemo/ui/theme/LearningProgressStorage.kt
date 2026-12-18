package com.example.flashmemo.ui.theme


import android.content.Context
import com.example.flashmemo.Card
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Хранилище прогресса обучения в SharedPreferences.
 * Сохраняет индекс карточки, круг, порядок карточек, выбранные темы и флаг случайного порядка.
 */
object LearningProgressStorage {

    private const val PREFS_NAME = "learning_progress"
    private const val KEY_INDEX = "card_index"
    private const val KEY_ROUND = "round"
    private const val KEY_CARDS = "cards_json"
    private const val KEY_TOPIC_IDS = "topic_ids_json"
    private const val KEY_RANDOM = "is_random"
    private const val KEY_HAS_PROGRESS = "has_progress"

    private val gson = Gson()

    data class Progress(
        val cardIndex: Int,
        val round: Int,
        val cards: List<Card>,
        val topicIds: List<Int>,
        val isRandomOrder: Boolean
    )

    fun save(context: Context, progress: Progress) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putInt(KEY_INDEX, progress.cardIndex)
            .putInt(KEY_ROUND, progress.round)
            .putString(KEY_CARDS, gson.toJson(progress.cards))
            .putString(KEY_TOPIC_IDS, gson.toJson(progress.topicIds))
            .putBoolean(KEY_RANDOM, progress.isRandomOrder)
            .putBoolean(KEY_HAS_PROGRESS, true)
            .apply()
    }

    fun load(context: Context): Progress? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_HAS_PROGRESS, false)) return null

        val cardsJson = prefs.getString(KEY_CARDS, null) ?: return null
        val topicIdsJson = prefs.getString(KEY_TOPIC_IDS, null) ?: return null

        return try {
            val cardsType = object : TypeToken<List<Card>>() {}.type
            val topicsType = object : TypeToken<List<Int>>() {}.type
            Progress(
                cardIndex = prefs.getInt(KEY_INDEX, 0),
                round = prefs.getInt(KEY_ROUND, 1),
                cards = gson.fromJson(cardsJson, cardsType),
                topicIds = gson.fromJson(topicIdsJson, topicsType),
                isRandomOrder = prefs.getBoolean(KEY_RANDOM, false)
            )
        } catch (e: Exception) {
            null
        }
    }

    fun clear(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }

    fun hasProgress(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_HAS_PROGRESS, false)
    }
}