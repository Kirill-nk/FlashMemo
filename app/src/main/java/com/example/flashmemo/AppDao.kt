package com.example.flashmemo

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Insert
    suspend fun insertTopic(topic: Topic)

    @Query("SELECT * FROM topics")
    fun getAllTopics(): Flow<List<Topic>>

    @Insert
    suspend fun insertCard(card: Card)

    @Query("SELECT * FROM cards WHERE topicId = :topicId")
    fun getCardsByTopic(topicId: Int): Flow<List<Card>>

    @Update
    suspend fun updateTopic(topic: Topic)

    @Delete
    suspend fun deleteTopic(topic: Topic)

    @Query("SELECT * FROM cards WHERE topicId IN (:topicIds)")
    suspend fun getCardsForTopics(topicIds: List<Int>): List<Card>

    @Query("SELECT * FROM cards")
    fun getAllCards(): Flow<List<Card>>

    @Update
    suspend fun updateCard(card: Card)

    @Delete
    suspend fun deleteCard(card: Card)
}