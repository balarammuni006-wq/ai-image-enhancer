package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.history.AppDatabase
import com.example.data.history.HistoryItem
import com.example.data.history.HistoryRepository
import com.example.data.settings.AppSettingsRepository
import com.example.domain.models.EnhancementOptions
import com.example.domain.models.ImageFormat
import com.example.image.ImageProcessor
import com.example.image.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class ProcessingState {
    object Idle : ProcessingState()
    data class Processing(val progressText: String) : ProcessingState()
    object Done : ProcessingState()
    data class Error(val message: String) : ProcessingState()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val historyRepository = HistoryRepository(db.historyDao())
    val settingsRepository = AppSettingsRepository(application)

    // History Flow
    val allHistory: StateFlow<List<HistoryItem>> = historyRepository.allHistory
        .stateInViewModel(emptyList())

    val recentHistory: StateFlow<List<HistoryItem>> = historyRepository.getRecentHistory(5)
        .stateInViewModel(emptyList())

    // Settings
    val themeMode: StateFlow<Int> = settingsRepository.themeMode.stateInViewModel(0)
    val imageQuality: StateFlow<Int> = settingsRepository.imageQuality.stateInViewModel(95)
    val defaultPreset: StateFlow<String> = settingsRepository.defaultPreset.stateInViewModel("Auto")
    val saveFolder: StateFlow<String> = settingsRepository.saveFolder.stateInViewModel("AIImageEnhancer")

    // Current Image State
    private val _originalImageUri = MutableStateFlow<Uri?>(null)
    val originalImageUri: StateFlow<Uri?> = _originalImageUri.asStateFlow()

    private val _originalBitmap = MutableStateFlow<Bitmap?>(null)
    val originalBitmap: StateFlow<Bitmap?> = _originalBitmap.asStateFlow()

    private val _workingBitmap = MutableStateFlow<Bitmap?>(null)
    val workingBitmap: StateFlow<Bitmap?> = _workingBitmap.asStateFlow()

    private val _enhancedBitmap = MutableStateFlow<Bitmap?>(null)
    val enhancedBitmap: StateFlow<Bitmap?> = _enhancedBitmap.asStateFlow()

    private val _processingState = MutableStateFlow<ProcessingState>(ProcessingState.Idle)
    val processingState: StateFlow<ProcessingState> = _processingState.asStateFlow()

    private val _enhancementOptions = MutableStateFlow(EnhancementOptions())
    val enhancementOptions: StateFlow<EnhancementOptions> = _enhancementOptions.asStateFlow()

    // Rewarded Ad unlock state
    private val _isRewardUnlocked = MutableStateFlow(false)
    val isRewardUnlocked: StateFlow<Boolean> = _isRewardUnlocked.asStateFlow()

    // Save notification message
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun clearToastMessage() {
        _toastMessage.value = null
    }

    fun setSelectedImageUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            _processingState.value = ProcessingState.Processing("Loading image...")
            val bitmap = ImageUtils.loadBitmapFromUri(getApplication(), uri)
            if (bitmap != null) {
                _originalImageUri.value = uri
                _originalBitmap.value = bitmap
                _workingBitmap.value = bitmap.copy(Bitmap.Config.ARGB_8888, true)
                _enhancedBitmap.value = null
                _isRewardUnlocked.value = false
                _enhancementOptions.value = EnhancementOptions()
                _processingState.value = ProcessingState.Idle
            } else {
                _processingState.value = ProcessingState.Error("Failed to load image format or file corrupt.")
            }
        }
    }

    fun updateEnhancementOptions(options: EnhancementOptions) {
        _enhancementOptions.value = options
    }

    fun applyPreset(presetName: String) {
        val preset = when (presetName) {
            "Portrait" -> EnhancementOptions.PORTRAIT
            "Landscape" -> EnhancementOptions.LANDSCAPE
            "Sharpen" -> EnhancementOptions.SHARPEN_PRESET
            "HDR" -> EnhancementOptions.HDR_PRESET
            else -> EnhancementOptions.AUTO
        }
        _enhancementOptions.value = preset
    }

    fun processEnhancement() {
        val src = _workingBitmap.value ?: _originalBitmap.value ?: return
        viewModelScope.launch(Dispatchers.Default) {
            _processingState.value = ProcessingState.Processing("Applying offline AI enhancement...")
            try {
                val enhanced = ImageProcessor.processImage(src, _enhancementOptions.value)
                _enhancedBitmap.value = enhanced
                _processingState.value = ProcessingState.Done
            } catch (e: OutOfMemoryError) {
                _processingState.value = ProcessingState.Error("Out of memory. Try reducing upscale factor.")
            } catch (e: Exception) {
                _processingState.value = ProcessingState.Error("Enhancement failed: ${e.localizedMessage}")
            }
        }
    }

    fun unlockReward() {
        _isRewardUnlocked.value = true
    }

    fun resetProcessingState() {
        _processingState.value = ProcessingState.Idle
    }

    fun rotateImage(degrees: Float) {
        val current = _workingBitmap.value ?: return
        viewModelScope.launch(Dispatchers.Default) {
            val rotated = ImageUtils.rotateBitmap(current, degrees)
            _workingBitmap.value = rotated
            _enhancedBitmap.value = null
        }
    }

    fun flipImage(horizontal: Boolean, vertical: Boolean) {
        val current = _workingBitmap.value ?: return
        viewModelScope.launch(Dispatchers.Default) {
            val flipped = ImageUtils.flipBitmap(current, horizontal, vertical)
            _workingBitmap.value = flipped
            _enhancedBitmap.value = null
        }
    }

    fun resetImage() {
        val orig = _originalBitmap.value ?: return
        _workingBitmap.value = orig.copy(Bitmap.Config.ARGB_8888, true)
        _enhancedBitmap.value = null
        _enhancementOptions.value = EnhancementOptions()
        _isRewardUnlocked.value = false
    }

    fun saveEnhancedImage(
        format: ImageFormat = ImageFormat.JPEG,
        onSuccess: (Uri) -> Unit
    ) {
        val bitmapToSave = _enhancedBitmap.value ?: _workingBitmap.value ?: return
        val origBitmap = _originalBitmap.value ?: bitmapToSave

        viewModelScope.launch(Dispatchers.IO) {
            _processingState.value = ProcessingState.Processing("Saving image...")
            try {
                val quality = imageQuality.value
                val folder = saveFolder.value
                val uri = ImageUtils.saveBitmapToGallery(
                    context = getApplication(),
                    bitmap = bitmapToSave,
                    filenamePrefix = "Enhanced",
                    format = format,
                    quality = quality,
                    subFolder = folder
                )

                if (uri != null) {
                    // Save thumbnail to cache
                    val cacheFile = ImageUtils.saveBitmapToAppCache(
                        getApplication(),
                        bitmapToSave,
                        "thumb"
                    )

                    val origRes = "${origBitmap.width}x${origBitmap.height}"
                    val enhRes = "${bitmapToSave.width}x${bitmapToSave.height}"
                    val fileSize = ImageUtils.formatFileSize(cacheFile.length())

                    val historyItem = HistoryItem(
                        title = "Enhanced Photo ${System.currentTimeMillis() % 10000}",
                        originalImagePath = _originalImageUri.value?.toString() ?: "",
                        enhancedImagePath = uri.toString(),
                        thumbnailPath = cacheFile.absolutePath,
                        originalResolution = origRes,
                        enhancedResolution = enhRes,
                        fileSizeFormatted = fileSize,
                        presetUsed = defaultPreset.value
                    )

                    historyRepository.addHistory(historyItem)
                    _processingState.value = ProcessingState.Idle
                    _toastMessage.value = "Image saved to Gallery successfully!"
                    withContext(Dispatchers.Main) {
                        onSuccess(uri)
                    }
                } else {
                    _processingState.value = ProcessingState.Error("Failed to save image to gallery.")
                }
            } catch (e: Exception) {
                _processingState.value = ProcessingState.Error("Save failed: ${e.localizedMessage}")
            }
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            historyRepository.deleteHistory(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            historyRepository.clearHistory()
        }
    }

    private fun <T> kotlinx.coroutines.flow.Flow<T>.stateInViewModel(initialValue: T): StateFlow<T> {
        val flow = this
        val state = MutableStateFlow(initialValue)
        viewModelScope.launch {
            flow.collectLatest { state.value = it }
        }
        return state.asStateFlow()
    }
}
