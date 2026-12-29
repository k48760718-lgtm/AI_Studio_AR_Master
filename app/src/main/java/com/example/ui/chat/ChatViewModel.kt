package com.example.ui.chat

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ConversationEntity
import com.example.data.local.ImageStorageHelper
import com.example.data.local.MessageEntity
import com.example.data.remote.ChatTurn
import com.example.data.remote.GeminiAiService
import com.example.data.repository.ChatRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "ChatViewModel"

data class ChatUiState(
    val conversationId: Long? = null,
    val conversationTitle: String = "",
    val messages: List<MessageEntity> = emptyList(),
    val inputText: String = "",
    val selectedImageUri: Uri? = null,
    val isLoading: Boolean = false,
    val streamingText: String = "",
    val errorMessage: String? = null,
    val lastFailedPrompt: String? = null,
    val lastFailedImagePath: String? = null,
)

class ChatViewModel(
    private val chatRepository: ChatRepository,
    private val imageStorageHelper: ImageStorageHelper,
    private val geminiAiService: GeminiAiService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    val conversations: StateFlow<List<ConversationEntity>> =
        chatRepository.conversations.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    private var messagesObserverJob: Job? = null
    private var generationJob: Job? = null

    fun openConversation(conversationId: Long) {
        if (_uiState.value.conversationId == conversationId && messagesObserverJob?.isActive == true) {
            return
        }
        generationJob?.cancel()
        messagesObserverJob?.cancel()
        _uiState.value = ChatUiState(conversationId = conversationId)

        viewModelScope.launch {
            chatRepository.getConversationById(conversationId)?.let { conv ->
                _uiState.update { it.copy(conversationTitle = conv.title) }
            }
        }

        messagesObserverJob = viewModelScope.launch {
            chatRepository.observeMessages(conversationId).collect { list ->
                _uiState.update { it.copy(messages = list) }
            }
        }
    }

    fun startNewChat() {
        generationJob?.cancel()
        messagesObserverJob?.cancel()
        _uiState.value = ChatUiState()
    }

    fun deleteConversation(id: Long) {
        viewModelScope.launch {
            chatRepository.deleteConversation(id)
            if (_uiState.value.conversationId == id) {
                startNewChat()
            }
        }
    }

    fun updateInput(text: String) {
        _uiState.update { it.copy(inputText = text, errorMessage = null) }
    }

    fun selectImage(uri: Uri?) {
        _uiState.update { it.copy(selectedImageUri = uri, errorMessage = null) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun sendQuickPrompt(prompt: String, isPersian: Boolean) {
        _uiState.update { it.copy(inputText = prompt) }
        sendMessage(isPersian)
    }

    fun sendMessage(isPersian: Boolean) {
        val currentState = _uiState.value
        if (currentState.isLoading) return

        val prompt = currentState.inputText.trim()
        val imageUri = currentState.selectedImageUri
        if (prompt.isEmpty() && imageUri == null) return

        _uiState.update {
            it.copy(
                inputText = "",
                selectedImageUri = null,
                isLoading = true,
                streamingText = "",
                errorMessage = null,
                lastFailedPrompt = null,
                lastFailedImagePath = null,
            )
        }

        generationJob?.cancel()
        generationJob = viewModelScope.launch {
            var activeConversationId = currentState.conversationId
            var savedImagePath: String? = null

            try {
                if (imageUri != null) {
                    savedImagePath = imageStorageHelper.savePickedImage(imageUri)
                }

                val displayPrompt = if (prompt.isNotEmpty()) prompt else {
                    if (isPersian) "این تصویر را تحلیل کن." else "Analyze this image."
                }

                if (activeConversationId == null) {
                    val createdId = chatRepository.createConversation(
                        initialTitle = displayPrompt,
                        hasImage = savedImagePath != null,
                    )
                    activeConversationId = createdId
                    _uiState.update {
                        it.copy(
                            conversationId = createdId,
                            conversationTitle = displayPrompt.take(36),
                        )
                    }
                    messagesObserverJob?.cancel()
                    messagesObserverJob = viewModelScope.launch {
                        chatRepository.observeMessages(createdId).collect { list ->
                            _uiState.update { state -> state.copy(messages = list) }
                        }
                    }
                }

                val priorHistory = chatRepository.getMessagesSnapshot(activeConversationId)
                    .map { ChatTurn(role = it.role, text = it.text) }

                chatRepository.addMessage(
                    conversationId = activeConversationId,
                    role = "user",
                    text = displayPrompt,
                    imagePath = savedImagePath,
                )

                val bitmap = savedImagePath?.let { imageStorageHelper.loadBitmapForAi(it) }
                val finalReply = geminiAiService.streamChatReply(
                    history = priorHistory,
                    userPrompt = displayPrompt,
                    image = bitmap,
                    onChunk = { accumulated ->
                        _uiState.update { it.copy(streamingText = accumulated) }
                    }
                )
                bitmap?.recycle()

                chatRepository.addMessage(
                    conversationId = activeConversationId,
                    role = "model",
                    text = finalReply,
                )

                _uiState.update { it.copy(isLoading = false, streamingText = "", errorMessage = null) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat sendMessage failed", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        streamingText = "",
                        errorMessage = geminiAiService.toUserFacingErrorMessage(e, isPersian),
                        lastFailedPrompt = prompt.ifEmpty {
                            if (isPersian) "این تصویر را تحلیل کن." else "Analyze this image."
                        },
                        lastFailedImagePath = savedImagePath,
                    )
                }
            }
        }
    }

    fun retryLastFailed(isPersian: Boolean) {
        val state = _uiState.value
        val prompt = state.lastFailedPrompt ?: return
        val convId = state.conversationId ?: return
        if (state.isLoading) return

        _uiState.update { it.copy(isLoading = true, streamingText = "", errorMessage = null) }
        generationJob?.cancel()
        generationJob = viewModelScope.launch {
            try {
                val snapshot = chatRepository.getMessagesSnapshot(convId)
                val historyWithoutCurrent = if (snapshot.lastOrNull()?.role == "user") {
                    snapshot.dropLast(1)
                } else snapshot
                val bitmap = state.lastFailedImagePath?.let { imageStorageHelper.loadBitmapForAi(it) }
                val finalReply = geminiAiService.streamChatReply(
                    history = historyWithoutCurrent.map { ChatTurn(it.role, it.text) },
                    userPrompt = prompt,
                    image = bitmap,
                    onChunk = { accumulated -> _uiState.update { it.copy(streamingText = accumulated) } },
                )
                bitmap?.recycle()
                chatRepository.addMessage(conversationId = convId, role = "model", text = finalReply)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        streamingText = "",
                        lastFailedPrompt = null,
                        lastFailedImagePath = null,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        streamingText = "",
                        errorMessage = geminiAiService.toUserFacingErrorMessage(e, isPersian),
                    )
                }
            }
        }
    }
}
