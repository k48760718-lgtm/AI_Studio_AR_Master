package com.example.ui.studio

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CreationEntity
import com.example.data.local.CreationType
import com.example.data.local.ImageStorageHelper
import com.example.data.local.MediaStorageHelper
import com.example.data.remote.GeminiAiService
import com.example.data.remote.StudioAspectRatio
import com.example.data.repository.CreationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "ImageStudioViewModel"

data class ImageStudioUiState(
    val prompt: String = "",
    val selectedStyle: String = "Cinematic",
    val selectedRatio: StudioAspectRatio = StudioAspectRatio.SQUARE,
    val referenceImageUri: Uri? = null,
    val isGenerating: Boolean = false,
    val isEnhancingPrompt: Boolean = false,
    val generatedCreation: CreationEntity? = null,
    val errorMessage: String? = null,
    val statusMessage: String? = null,
)

class ImageStudioViewModel(
    private val geminiAiService: GeminiAiService,
    private val imageStorageHelper: ImageStorageHelper,
    private val mediaStorageHelper: MediaStorageHelper,
    private val creationRepository: CreationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ImageStudioUiState())
    val uiState: StateFlow<ImageStudioUiState> = _uiState.asStateFlow()

    private var job: Job? = null

    fun setPrompt(text: String) {
        _uiState.update { it.copy(prompt = text, errorMessage = null) }
    }

    fun selectStyle(style: String) {
        _uiState.update { it.copy(selectedStyle = style) }
    }

    fun selectRatio(ratio: StudioAspectRatio) {
        _uiState.update { it.copy(selectedRatio = ratio) }
    }

    fun setReferenceImage(uri: Uri?) {
        _uiState.update { it.copy(referenceImageUri = uri, errorMessage = null) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearStatus() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun enhancePromptWithGemini(isPersian: Boolean) {
        val raw = _uiState.value.prompt.trim()
        if (raw.isEmpty() || _uiState.value.isEnhancingPrompt) return

        _uiState.update { it.copy(isEnhancingPrompt = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val instruction = "Improve this AI image generation prompt into a vivid, studio-grade description in English (concise, max 45 words, no preamble or quotes): $raw"
                val enhanced = geminiAiService.craftStudioAssistantText(instruction) {}
                _uiState.update {
                    it.copy(
                        prompt = enhanced.trim(),
                        isEnhancingPrompt = false,
                        statusMessage = if (isPersian) "پرامپت با Gemini بهینه شد." else "Prompt enhanced with Gemini.",
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isEnhancingPrompt = false,
                        errorMessage = geminiAiService.toUserFacingErrorMessage(e, isPersian),
                    )
                }
            }
        }
    }

    fun generateImage(isPersian: Boolean) {
        val state = _uiState.value
        val prompt = state.prompt.trim()
        if (prompt.isEmpty() || state.isGenerating) return

        _uiState.update {
            it.copy(
                isGenerating = true,
                errorMessage = null,
                statusMessage = null,
                generatedCreation = null,
            )
        }

        job?.cancel()
        job = viewModelScope.launch {
            try {
                val refBitmap = state.referenceImageUri?.let { uri ->
                    val savedRef = imageStorageHelper.savePickedImage(uri)
                    imageStorageHelper.loadBitmapForAi(savedRef)
                }

                val generatedBitmap = geminiAiService.generateRealImage(
                    prompt = prompt,
                    styleTag = state.selectedStyle,
                    ratio = state.selectedRatio,
                    referenceImage = refBitmap,
                )
                refBitmap?.recycle()

                val savedFile = mediaStorageHelper.saveGeneratedBitmap(generatedBitmap)
                generatedBitmap.recycle()

                val creation = creationRepository.saveCreation(
                    type = CreationType.IMAGE,
                    title = prompt.take(36),
                    prompt = prompt,
                    styleOrGenre = state.selectedStyle,
                    filePath = savedFile.absolutePath,
                    mimeType = "image/png",
                )

                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        generatedCreation = creation,
                        statusMessage = if (isPersian) "تصویر واقعی با موفقیت ساخته و در گالری ذخیره شد." else "Real image generated and saved to Gallery.",
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Real image generation failed", e)
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        errorMessage = geminiAiService.toUserFacingErrorMessage(e, isPersian),
                    )
                }
            }
        }
    }

    fun saveToDeviceGallery(creation: CreationEntity, isPersian: Boolean) {
        viewModelScope.launch {
            val result = mediaStorageHelper.exportToDeviceGallery(creation)
            result.onSuccess { name ->
                _uiState.update {
                    it.copy(
                        statusMessage = if (isPersian) "در گالری گوشی ذخیره شد: $name" else "Saved to device Pictures: $name"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        errorMessage = if (isPersian) "خطا در ذخیره فایل: ${err.localizedMessage}" else "Export failed: ${err.localizedMessage}"
                    )
                }
            }
        }
    }
}
