package com.example.ui.studio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CreationEntity
import com.example.data.local.CreationType
import com.example.data.local.MediaStorageHelper
import com.example.data.local.StudioPreferences
import com.example.data.remote.BackendNotConfiguredException
import com.example.data.remote.GeminiAiService
import com.example.data.remote.MusicGenerationRequest
import com.example.data.remote.StudioBackendClient
import com.example.data.repository.CreationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MusicStudioUiState(
    val prompt: String = "",
    val selectedGenre: String = "Pop",
    val vocalMode: String = "instrumental", // instrumental, male, female
    val isGenerating: Boolean = false,
    val progressPercent: Int = 0,
    val isWritingLyrics: Boolean = false,
    val lyricsAssistantText: String = "",
    val generatedCreation: CreationEntity? = null,
    val errorMessage: String? = null,
    val statusMessage: String? = null,
)

class MusicStudioViewModel(
    private val backendClient: StudioBackendClient,
    private val studioPreferences: StudioPreferences,
    private val mediaStorageHelper: MediaStorageHelper,
    private val creationRepository: CreationRepository,
    private val geminiAiService: GeminiAiService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MusicStudioUiState())
    val uiState: StateFlow<MusicStudioUiState> = _uiState.asStateFlow()

    fun setPrompt(text: String) {
        _uiState.update { it.copy(prompt = text, errorMessage = null) }
    }

    fun selectGenre(genre: String) {
        _uiState.update { it.copy(selectedGenre = genre) }
    }

    fun selectVocalMode(mode: String) {
        _uiState.update { it.copy(vocalMode = mode) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun craftLyricsWithGemini(isPersian: Boolean) {
        val prompt = _uiState.value.prompt.trim()
        if (prompt.isEmpty() || _uiState.value.isWritingLyrics) return

        _uiState.update { it.copy(isWritingLyrics = true, lyricsAssistantText = "", errorMessage = null) }
        viewModelScope.launch {
            try {
                val instruction = "Write original song lyrics and arrangement cues matching this idea in the same language as the prompt (Persian if Persian, English if English). Genre: ${_uiState.value.selectedGenre}, Vocal: ${_uiState.value.vocalMode}. Idea: $prompt"
                val text = geminiAiService.craftStudioAssistantText(instruction) { partial ->
                    _uiState.update { it.copy(lyricsAssistantText = partial) }
                }
                _uiState.update { it.copy(isWritingLyrics = false, lyricsAssistantText = text) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isWritingLyrics = false,
                        errorMessage = geminiAiService.toUserFacingErrorMessage(e, isPersian),
                    )
                }
            }
        }
    }

    fun generateMusic(isPersian: Boolean) {
        val state = _uiState.value
        val prompt = state.prompt.trim()
        if (prompt.isEmpty() || state.isGenerating) return

        val baseUrl = studioPreferences.backendBaseUrl.value
        if (baseUrl.isBlank()) {
            _uiState.update {
                it.copy(
                    errorMessage = if (isPersian) {
                        "سرور امن تولید موزیک هنوز تنظیم نشده است. برای امنیت، کلیدهای API داخل اپلیکیشن قرار نمی‌گیرند. لطفاً آدرس HTTPS سرور بک‌اند را از تنظیمات پروفایل وارد کنید."
                    } else {
                        "Music generation backend is not configured. API keys are never embedded inside the APK. Configure your HTTPS backend server URL in Profile Settings."
                    }
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isGenerating = true,
                progressPercent = 5,
                errorMessage = null,
                statusMessage = null,
                generatedCreation = null,
            )
        }

        viewModelScope.launch {
            try {
                val targetFile = mediaStorageHelper.createTargetAudioFile()
                backendClient.requestMusicGeneration(
                    baseUrl = baseUrl,
                    requestData = MusicGenerationRequest(
                        prompt = prompt,
                        genre = state.selectedGenre,
                        vocalMode = state.vocalMode,
                    ),
                    onProgress = { pct ->
                        _uiState.update { it.copy(progressPercent = pct) }
                    },
                    outputFile = targetFile,
                )

                val creation = creationRepository.saveCreation(
                    type = CreationType.MUSIC,
                    title = prompt.take(36),
                    prompt = prompt,
                    styleOrGenre = "${state.selectedGenre} · ${state.vocalMode}",
                    filePath = targetFile.absolutePath,
                    mimeType = "audio/mpeg",
                )

                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        progressPercent = 100,
                        generatedCreation = creation,
                        statusMessage = if (isPersian) "فایل صوتی واقعی تولید و در گالری ذخیره شد." else "Real audio track generated and saved to Gallery.",
                    )
                }
            } catch (e: BackendNotConfiguredException) {
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        errorMessage = if (isPersian) "آدرس سرور تولید موزیک تنظیم نشده است." else "Backend URL not configured.",
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        errorMessage = if (isPersian) "خطا در ارتباط با سرور موزیک: ${e.localizedMessage}" else "Music backend error: ${e.localizedMessage}",
                    )
                }
            }
        }
    }

    fun exportTrack(creation: CreationEntity, isPersian: Boolean) {
        viewModelScope.launch {
            mediaStorageHelper.exportToDeviceGallery(creation).onSuccess { name ->
                _uiState.update {
                    it.copy(
                        statusMessage = if (isPersian) "در پوشه Music ذخیره شد: $name" else "Saved to Music: $name"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(errorMessage = err.localizedMessage ?: "Export failed.")
                }
            }
        }
    }
}
