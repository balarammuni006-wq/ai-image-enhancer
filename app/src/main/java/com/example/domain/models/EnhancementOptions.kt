package com.example.domain.models

data class EnhancementOptions(
    val strength: Float = 0.5f,        // 0.0 to 1.0 overall enhancement intensity multiplier
    val brightness: Float = 0.0f,      // -100 to 100
    val contrast: Float = 1.0f,        // 0.5 to 2.0
    val saturation: Float = 1.0f,      // 0.0 to 2.0
    val sharpness: Float = 0.0f,       // 0.0 to 1.0
    val noiseReduction: Float = 0.0f,  // 0.0 to 1.0
    val clarity: Float = 0.0f,         // 0.0 to 1.0
    val whiteBalance: Float = 0.0f,    // -50 (Cool) to +50 (Warm)
    val shadowRecovery: Float = 0.0f,  // 0.0 to 1.0
    val highlightRecovery: Float = 0.0f,// 0.0 to 1.0
    val skinSmoothing: Float = 0.0f,   // 0.0 to 1.0
    val upscaleFactor: Int = 1         // 1 (1X), 2 (2X), 4 (4X), 8 (8X)
) {
    companion object {
        val AUTO = EnhancementOptions(
            strength = 0.7f,
            brightness = 5f,
            contrast = 1.15f,
            saturation = 1.1f,
            sharpness = 0.4f,
            noiseReduction = 0.3f,
            clarity = 0.35f,
            whiteBalance = 0f,
            shadowRecovery = 0.3f,
            highlightRecovery = 0.2f,
            skinSmoothing = 0.2f,
            upscaleFactor = 1
        )

        val PORTRAIT = EnhancementOptions(
            strength = 0.6f,
            brightness = 10f,
            contrast = 1.08f,
            saturation = 1.05f,
            sharpness = 0.2f,
            noiseReduction = 0.4f,
            clarity = 0.2f,
            whiteBalance = 5f,
            shadowRecovery = 0.25f,
            highlightRecovery = 0.15f,
            skinSmoothing = 0.6f,
            upscaleFactor = 1
        )

        val LANDSCAPE = EnhancementOptions(
            strength = 0.8f,
            brightness = 0f,
            contrast = 1.25f,
            saturation = 1.3f,
            sharpness = 0.6f,
            noiseReduction = 0.2f,
            clarity = 0.5f,
            whiteBalance = -5f,
            shadowRecovery = 0.4f,
            highlightRecovery = 0.3f,
            skinSmoothing = 0.0f,
            upscaleFactor = 1
        )

        val SHARPEN_PRESET = EnhancementOptions(
            strength = 0.85f,
            sharpness = 0.8f,
            clarity = 0.6f,
            contrast = 1.2f,
            noiseReduction = 0.3f,
            upscaleFactor = 1
        )

        val HDR_PRESET = EnhancementOptions(
            strength = 0.9f,
            contrast = 1.3f,
            saturation = 1.25f,
            clarity = 0.7f,
            shadowRecovery = 0.7f,
            highlightRecovery = 0.6f,
            sharpness = 0.5f,
            upscaleFactor = 1
        )
    }
}

enum class ImageFormat(val extension: String, val mimeType: String) {
    PNG("png", "image/png"),
    JPEG("jpg", "image/jpeg"),
    WEBP("webp", "image/webp"),
    HEIC("heic", "image/heic")
}

enum class SaveMode {
    SAVE_HD,
    ORIGINAL_RESOLUTION,
    OVERWRITE,
    SAVE_COPY
}
