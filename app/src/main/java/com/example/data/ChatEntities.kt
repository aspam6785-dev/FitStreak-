package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.model.ChatConversation
import com.example.model.ChatMessage
import com.example.model.ChatSender

@Entity(tableName = "chat_conversations")
data class ChatConversationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val previewText: String,
    val messageCount: Int
) {
    fun toDomain(): ChatConversation = ChatConversation(
        id = id,
        title = title,
        createdAt = createdAt,
        updatedAt = updatedAt,
        messageCount = messageCount,
        previewText = previewText
    )
}

@Entity(
    tableName = "chat_messages",
    foreignKeys = [
        ForeignKey(
            entity = ChatConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["conversationId"], name = "index_chat_messages_conversationId")]
)
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val conversationId: Long,
    val sender: String,
    val text: String,
    val timestampMillis: Long,
    val isError: Boolean = false
) {
    fun toDomain(): ChatMessage = ChatMessage(
        id = id,
        conversationId = conversationId,
        sender = ChatSender.fromName(sender),
        text = text,
        timestampMillis = timestampMillis,
        isError = isError
    )

    companion object {
        fun fromDomain(message: ChatMessage): ChatMessageEntity = ChatMessageEntity(
            id = message.id,
            conversationId = message.conversationId,
            sender = message.sender.name,
            text = message.text,
            timestampMillis = message.timestampMillis,
            isError = message.isError
        )
    }
}
