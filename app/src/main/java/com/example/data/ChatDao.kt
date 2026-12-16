package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_conversations ORDER BY updatedAt DESC, id DESC")
    fun observeConversations(): Flow<List<ChatConversationEntity>>

    @Query("SELECT * FROM chat_messages WHERE conversationId = :conversationId ORDER BY timestampMillis ASC, id ASC")
    fun observeMessages(conversationId: Long): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages WHERE conversationId = :conversationId ORDER BY timestampMillis ASC, id ASC")
    suspend fun getMessagesOnce(conversationId: Long): List<ChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(entity: ChatConversationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(entity: ChatMessageEntity): Long

    @Query(
        "UPDATE chat_conversations SET title = :title, updatedAt = :updatedAt, previewText = :previewText, messageCount = :messageCount WHERE id = :conversationId"
    )
    suspend fun updateConversationMeta(
        conversationId: Long,
        title: String,
        updatedAt: Long,
        previewText: String,
        messageCount: Int
    )

    @Query("DELETE FROM chat_messages WHERE id = :messageId")
    suspend fun deleteMessageById(messageId: Long)

    @Query("DELETE FROM chat_messages WHERE conversationId = :conversationId")
    suspend fun deleteMessagesByConversation(conversationId: Long)

    @Query("DELETE FROM chat_conversations WHERE id = :conversationId")
    suspend fun deleteConversationById(conversationId: Long)

    @Transaction
    suspend fun deleteConversationAndMessages(conversationId: Long) {
        deleteMessagesByConversation(conversationId)
        deleteConversationById(conversationId)
    }

    @Query("DELETE FROM chat_messages")
    suspend fun deleteAllMessages()

    @Query("DELETE FROM chat_conversations")
    suspend fun deleteAllConversations()

    @Transaction
    suspend fun clearAllChatHistory() {
        deleteAllMessages()
        deleteAllConversations()
    }
}
