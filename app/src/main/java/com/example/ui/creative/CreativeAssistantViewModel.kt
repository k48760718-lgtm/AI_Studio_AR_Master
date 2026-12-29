package com.example.ui.creative

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SavedPromptDao
import com.example.data.local.SavedPromptEntity
import com.example.data.remote.CreativeAssistantService
import com.example.data.remote.CreativeOutput
import com.example.data.remote.CreativeToolType
import com.example.data.remote.GeminiAiService
import com.example.data.repository.ChatRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreativeAssistantUiState(
    val selectedTool: CreativeToolType = CreativeToolType.MUSIC_PROMPT,
    val inputPrompt: String = "",
    val sceneCount: Int = 5,
    val customSceneCountText: String = "5",
    val isCustomSceneCount: Boolean = false,
    val isLoading: Boolean = false,
    val output: CreativeOutput? = null,
    val errorMessage: String? = null,
    val statusMessage: String? = null,
    val activeConversationId: Long? = null,
    val lastUsedPrompt: String? = null,
) {
    val effectiveSceneCount: Int
        get() = if (isCustomSceneCount) {
            (customSceneCountText.toIntOrNull() ?: sceneCount).coerceIn(1, 20)
        } else {
            sceneCount.coerceIn(1, 20)
        }
}

class CreativeAssistantViewModel(
    private val creativeAssistantService: CreativeAssistantService,
    private val geminiAiService: GeminiAiService,
    private val savedPromptDao: SavedPromptDao,
    private val chatRepository: ChatRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreativeAssistantUiState())
    val uiState: StateFlow<CreativeAssistantUiState> = _uiState.asStateFlow()

    val savedPrompts: StateFlow<List<SavedPromptEntity>> = savedPromptDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    fun selectTool(tool: CreativeToolType) {
        _uiState.update {
            it.copy(
                selectedTool = tool,
                errorMessage = null,
                statusMessage = null,
            )
        }
    }

    fun updateInput(value: String) {
        _uiState.update { it.copy(inputPrompt = value) }
    }

    fun selectSceneCount(count: Int) {
        val safe = count.coerceIn(1, 20)
        _uiState.update {
            it.copy(
                sceneCount = safe,
                customSceneCountText = safe.toString(),
                isCustomSceneCount = false,
            )
        }
    }

    fun selectCustomSceneCount() {
        _uiState.update { it.copy(isCustomSceneCount = true) }
    }

    fun updateCustomSceneCount(raw: String) {
        val digitsOnly = raw.filter { it.isDigit() }.take(2)
        val parsed = digitsOnly.toIntOrNull()
        _uiState.update {
            it.copy(
                customSceneCountText = digitsOnly,
                sceneCount = parsed?.coerceIn(1, 20) ?: it.sceneCount,
                isCustomSceneCount = true,
            )
        }
    }

    fun generate(isPersian: Boolean) {
        val state = _uiState.value
        val promptText = state.inputPrompt.trim()
        if (promptText.isEmpty() || state.isLoading) {
            if (promptText.isEmpty()) {
                _uiState.update {
                    it.copy(
                        errorMessage = if (isPersian) "لطفاً ایده یا توضیح خود را بنویسید."
                        else "Please enter your idea or description first."
                    )
                }
            }
            return
        }
        runGeneration(
            tool = state.selectedTool,
            promptText = promptText,
            sceneCount = state.effectiveSceneCount,
            isPersian = isPersian,
        )
    }

    fun regenerate(isPersian: Boolean) {
        val state = _uiState.value
        if (state.isLoading) return
        val promptText = state.inputPrompt.trim().ifBlank { state.lastUsedPrompt.orEmpty() }
        if (promptText.isEmpty()) return
        runGeneration(
            tool = state.selectedTool,
            promptText = promptText,
            sceneCount = state.effectiveSceneCount,
            isPersian = isPersian,
        )
    }

    private fun runGeneration(
        tool: CreativeToolType,
        promptText: String,
        sceneCount: Int,
        isPersian: Boolean,
    ) {
        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null,
                statusMessage = null,
                lastUsedPrompt = promptText,
            )
        }

        viewModelScope.launch {
            try {
                val result = creativeAssistantService.generate(
                    tool = tool,
                    userInput = promptText,
                    isPersian = isPersian,
                    sceneCount = sceneCount,
                )
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        output = result,
                        errorMessage = null,
                    )
                }
                persistOutputToHistory(tool, promptText, result, isPersian)
            } catch (e: TimeoutCancellationException) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = geminiAiService.toUserFacingErrorMessage(e, isPersian),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = geminiAiService.toUserFacingErrorMessage(e, isPersian),
                    )
                }
            }
        }
    }

    private suspend fun persistOutputToHistory(
        tool: CreativeToolType,
        promptText: String,
        output: CreativeOutput,
        isPersian: Boolean,
    ) {
        val toolTitle = if (isPersian) tool.labelFa else tool.labelEn
        val convId = _uiState.value.activeConversationId
            ?: chatRepository.createConversation(initialTitle = "$toolTitle: $promptText").also { newId ->
                _uiState.update { it.copy(activeConversationId = newId) }
            }
        chatRepository.addMessage(
            conversationId = convId,
            role = "user",
            text = "[$toolTitle]\n$promptText",
        )
        chatRepository.addMessage(
            conversationId = convId,
            role = "model",
            text = formatOutputSummaryForHistory(output, isPersian),
        )
    }

    fun continueFromWriting(text: String) {
        _uiState.update {
            it.copy(
                selectedTool = CreativeToolType.CONTINUE_STORY,
                inputPrompt = text.trim(),
                errorMessage = null,
                statusMessage = null,
            )
        }
    }

    fun applyEditedOutput(updated: CreativeOutput) {
        _uiState.update { it.copy(output = updated) }
    }

    fun savePrompt(
        toolType: String,
        title: String,
        content: String,
        targetStudio: String,
        isPersian: Boolean,
    ) {
        val cleanContent = content.trim()
        if (cleanContent.isEmpty()) return
        val cleanTitle = title.trim().ifBlank { if (isPersian) "پرامپت ذخیره‌شده" else "Saved Prompt" }
        viewModelScope.launch {
            savedPromptDao.insert(
                SavedPromptEntity(
                    toolType = toolType,
                    title = cleanTitle,
                    content = cleanContent,
                    targetStudio = targetStudio,
                )
            )
            _uiState.update {
                it.copy(
                    statusMessage = if (isPersian) "در پرامپت‌های ذخیره‌شده ثبت شد." else "Saved to your prompts."
                )
            }
        }
    }

    fun updateSavedPrompt(id: Long, title: String, content: String, isPersian: Boolean) {
        if (content.isBlank()) return
        viewModelScope.launch {
            savedPromptDao.update(
                id = id,
                title = title.trim().ifBlank { if (isPersian) "پرامپت ذخیره‌شده" else "Saved Prompt" },
                content = content.trim(),
            )
            _uiState.update {
                it.copy(
                    statusMessage = if (isPersian) "ویرایش ذخیره شد." else "Prompt updated."
                )
            }
        }
    }

    fun deleteSavedPrompt(id: Long, isPersian: Boolean) {
        viewModelScope.launch {
            savedPromptDao.deleteById(id)
            _uiState.update {
                it.copy(
                    statusMessage = if (isPersian) "پرامپت حذف شد." else "Prompt deleted."
                )
            }
        }
    }

    fun startNewSession() {
        _uiState.update {
            CreativeAssistantUiState(
                selectedTool = it.selectedTool,
                sceneCount = it.sceneCount,
                customSceneCountText = it.sceneCount.toString(),
            )
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearStatus() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun formatOutputSummaryForHistory(output: CreativeOutput, isPersian: Boolean): String {
        return when (output) {
            is CreativeOutput.Music -> buildString {
                appendLine(output.data.title)
                if (output.data.detailedPrompt.isNotBlank()) {
                    appendLine(output.data.detailedPrompt)
                }
                if (output.data.lyrics.isNotBlank()) {
                    appendLine()
                    appendLine(output.data.lyrics)
                }
            }.trim()

            is CreativeOutput.Image -> buildString {
                appendLine(output.data.title)
                appendLine(output.data.detailedPrompt)
                if (output.data.cinematicPrompt.isNotBlank()) {
                    appendLine()
                    appendLine(output.data.cinematicPrompt)
                }
            }.trim()

            is CreativeOutput.Video -> buildString {
                appendLine(output.data.title)
                appendLine(output.data.textToVideoPrompt)
                if (output.data.cameraMovement.isNotBlank()) {
                    appendLine(output.data.cameraMovement)
                }
            }.trim()

            is CreativeOutput.Scenes -> buildString {
                appendLine(output.data.title)
                appendLine(output.data.summary)
                appendLine()
                output.data.scenes.forEach { scene ->
                    val label = if (isPersian) "صحنه ${scene.sceneNumber}" else "Scene ${scene.sceneNumber}"
                    appendLine("$label: ${scene.title}")
                    if (scene.dialogue.isNotBlank()) appendLine(scene.dialogue)
                    if (scene.videoPrompt.isNotBlank()) appendLine(scene.videoPrompt)
                    appendLine()
                }
                if (output.data.finalEnding.isNotBlank()) {
                    appendLine(output.data.finalEnding)
                }
            }.trim()

            is CreativeOutput.Writing -> buildString {
                appendLine(output.data.title)
                if (output.data.subtitle.isNotBlank()) appendLine(output.data.subtitle)
                appendLine()
                appendLine(output.data.body)
            }.trim()
        }
    }
}
