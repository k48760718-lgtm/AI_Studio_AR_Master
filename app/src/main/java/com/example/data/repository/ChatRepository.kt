package com.example.data.repository

import com.example.data.local.ChatDao
import com.example.data.local.ConversationEntity
import com.example.data.local.ImageStorageHelper
import com.example.data.local.MessageEntity
import kotlinx.coroutines.flow.Flow

class ChatRepository(
    private val chatDao: ChatDao,
    private val imageStorageHelper: ImageStorageHelper,
) {
    val conversations: Flow<List<ConversationEntity>> = chatDao.observeConversations()

    fun observeMessages(conversationId: Long): Flow<List<MessageEntity>> =
        chatDao.observeMessages(conversationId)

    suspend fun getMessagesSnapshot(conversationId: Long): List<MessageEntity> =
        chatDao.getMessagesSnapshot(conversationId)

    suspend fun getConversationById(id: Long): ConversationEntity? =
        chatDao.getConversationById(id)

    suspend fun createConversation(initialTitle: String, hasImage: Boolean = false): Long {
        val cleanTitle = makeShortTitle(initialTitle, hasImage)
        val now = System.currentTimeMillis()
        return chatDao.insertConversation(
            ConversationEntity(
                title = cleanTitle,
                lastMessagePreview = "",
                hasImage = hasImage,
                messageCount = 0,
                createdAt = now,
                updatedAt = now,
            )
        )
    }

    suspend fun addMessage(
        conversationId: Long,
        role: String,
        text: String,
        imagePath: String? = null,
        isVoiceInput: Boolean = false,
    ): Long {
        val now = System.currentTimeMillis()
        val id = chatDao.insertMessage(
            MessageEntity(
                conversationId = conversationId,
                role = role,
                text = text,
                imagePath = imagePath,
                isVoiceInput = isVoiceInput,
                timestamp = now,
            )
        )
        val existing = chatDao.getConversationById(conversationId)
        val count = chatDao.countMessages(conversationId)
        val hasImage = (existing?.hasImage == true) || !imagePath.isNullOrBlank()
        val preview = text.replace("\n", " ").trim().take(90)
        val title = if (existing == null || existing.title == DEFAULT_CHAT_TITLE) {
            if (role == "user") makeShortTitle(text, !imagePath.isNullOrBlank()) else existing?.title ?: DEFAULT_CHAT_TITLE
        } else {
            existing.title
        }
        chatDao.updateConversationSummary(
            id = conversationId,
            title = title,
            preview = preview,
            hasImage = hasImage,
            count = count,
            updatedAt = now,
        )
        return id
    }

    suspend fun deleteConversation(conversationId: Long) {
        val imagePaths = chatDao.getImagePathsForConversation(conversationId)
        chatDao.deleteConversationById(conversationId)
        imageStorageHelper.deleteImageFiles(imagePaths)
    }

    suspend fun clearAllConversations() {
        val allImages = chatDao.getAllImagePaths()
        chatDao.clearAllConversations()
        imageStorageHelper.deleteImageFiles(allImages)
        imageStorageHelper.clearAllImages()
    }

    private fun makeShortTitle(text: String, hasImage: Boolean): String {
        val cleaned = text.replace("\n", " ").trim()
        return when {
            cleaned.isNotEmpty() -> if (cleaned.length > 36) cleaned.take(36) + "…" else cleaned
            hasImage -> "سؤال از روی تصویر"
            else -> DEFAULT_CHAT_TITLE
        }
    }

    companion object {
        const val DEFAULT_CHAT_TITLE = "گفت‌وگوی جدید"
    }
}
