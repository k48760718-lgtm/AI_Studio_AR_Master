package com.example.ui.studio

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CreationEntity
import com.example.data.local.CreationType
import com.example.data.local.ImageStorageHelper
import com.example.data.local.MediaStorageHelper
import com.example.data.local.StudioPreferences
import com.example.data.remote.GeminiAiService
import com.example.data.remote.StudioBackendClient
import com.example.data.remote.VideoGenerationRequest
import com.example.data.repository.CreationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class VideoStudioUiState(
    val prompt: String = "",
    val selectedRatio: String = "16:9",
    val referenceImageUri: Uri? = null,
    val isGenerating: Boolean = false,
    val progressPercent: Int = 0,
    val isWritingStoryboard: Boolean = false,
    val storyboardText: String = "",
    val generatedCreation: CreationEntity? = null,
    val errorMessage: String? = null,
    val statusMessage: String? = null,
)

class VideoStudioViewModel(
    private val backendClient: StudioBackendClient,
    private val studioPreferences: StudioPreferences,
    private val imageStorageHelper: ImageStorageHelper,
    private val mediaStorageHelper: MediaStorageHelper,
    private val creationRepository: CreationRepository,
    private val geminiAiService: GeminiAiService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(VideoStudioUiState())
    val uiState: StateFlow<VideoStudioUiState> = _uiState.asStateFlow()

    fun setPrompt(text: String) {
        _uiState.update { it.copy(prompt = text, errorMessage = null) }
    }

    fun selectRatio(ratio: String) {
        _uiState.update { it.copy(selectedRatio = ratio) }
    }

    fun setReferenceImage(uri: Uri?) {
        _uiState.update { it.copy(referenceImageUri = uri, errorMessage = null) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun craftStoryboardWithGemini(isPersian: Boolean) {
        val prompt = _uiState.value.prompt.trim()
        if (prompt.isEmpty() || _uiState.value.isWritingStoryboard) return

        _uiState.update { it.copy(isWritingStoryboard = true, storyboardText = "", errorMessage = null) }
        viewModelScope.launch {
            try {
                val instruction = "Create a concise 3-shot cinematic video storyboard and camera motion prompt in the same language as the user (Persian if Persian, English if English). Idea: $prompt"
                val text = geminiAiService.craftStudioAssistantText(instruction) { partial ->
                    _uiState.update { it.copy(storyboardText = partial) }
                }
                _uiState.update { it.copy(isWritingStoryboard = false, storyboardText = text) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isWritingStoryboard = false,
                        errorMessage = geminiAiService.toUserFacingErrorMessage(e, isPersian),
                    )
                }
            }
        }
    }

    fun generateVideo(isPersian: Boolean) {
        val state = _uiState.value
        val prompt = state.prompt.trim()
        if (prompt.isEmpty() || state.isGenerating) return

        val baseUrl = studioPreferences.backendBaseUrl.value
        if (baseUrl.isBlank()) {
            _uiState.update {
                it.copy(
                    errorMessage = if (isPersian) {
                        "سرور امن تولید ویدیو هنوز تنظیم نشده است. برای حفظ امنیت، کلیدهای API داخل فایل APK قرار نمی‌گیرند. لطفاً آدرس HTTPS سرور بک‌اند را در پروفایل وارد کنید."
                    } else {
                        "Video generation backend is not configured. API keys stay strictly on your HTTPS server. Configure the backend URL in Profile Settings."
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
                val refBytes = state.referenceImageUri?.let { uri ->
                    val savedPath = imageStorageHelper.savePickedImage(uri)
                    withContext(Dispatchers.IO) { File(savedPath).readBytes() }
                }

                val targetFile = mediaStorageHelper.createTargetVideoFile()
                backendClient.requestVideoGeneration(
                    baseUrl = baseUrl,
                    requestData = VideoGenerationRequest(
                        prompt = prompt,
                        aspectRatio = state.selectedRatio,
                        referenceImageBytes = refBytes,
                    ),
                    onProgress = { pct ->
                        _uiState.update { it.copy(progressPercent = pct) }
                    },
                    outputFile = targetFile,
                )

                val creation = creationRepository.saveCreation(
                    type = CreationType.VIDEO,
                    title = prompt.take(36),
                    prompt = prompt,
                    styleOrGenre = state.selectedRatio,
                    filePath = targetFile.absolutePath,
                    mimeType = "video/mp4",
                )

                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        progressPercent = 100,
                        generatedCreation = creation,
                        statusMessage = if (isPersian) "ویدیوی واقعی تولید و در گالری ذخیره شد." else "Real video generated and saved to Gallery.",
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        errorMessage = if (isPersian) "خطا در ارتباط با سرور ویدیو: ${e.localizedMessage}" else "Video backend error: ${e.localizedMessage}",
                    )
                }
            }
        }
    }

    fun exportVideo(creation: CreationEntity, isPersian: Boolean) {
        viewModelScope.launch {
            mediaStorageHelper.exportToDeviceGallery(creation).onSuccess { name ->
                _uiState.update {
                    it.copy(
                        statusMessage = if (isPersian) "در پوشه Movies ذخیره شد: $name" else "Saved to Movies: $name"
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
