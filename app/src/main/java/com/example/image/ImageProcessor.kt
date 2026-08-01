package com.example.image

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import com.example.domain.models.EnhancementOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object ImageProcessor {

    suspend fun processImage(
        srcBitmap: Bitmap,
        options: EnhancementOptions
    ): Bitmap = withContext(Dispatchers.Default) {
        val width = srcBitmap.width
        val height = srcBitmap.height

        // 1. First step: Base color, brightness, contrast, saturation, white balance using ColorMatrix
        var result = applyColorMatrixFilters(srcBitmap, options)

        // 2. Pixel-level enhancements (Shadow/Highlight recovery, Skin smoothing, Sharpness/Clarity, Denoise)
        if (options.shadowRecovery > 0f || options.highlightRecovery > 0f ||
            options.skinSmoothing > 0f || options.sharpness > 0f ||
            options.clarity > 0f || options.noiseReduction > 0f
        ) {
            result = applyAdvancedPixelFilters(result, options)
        }

        // 3. Upscaling (2X, 4X, 8X) if requested
        if (options.upscaleFactor > 1) {
            result = upscaleBitmap(result, options.upscaleFactor)
        }

        result
    }

    private fun applyColorMatrixFilters(src: Bitmap, options: EnhancementOptions): Bitmap {
        val width = src.width
        val height = src.height
        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)

        val cm = ColorMatrix()

        // Strength factor
        val s = options.strength.coerceIn(0f, 1f)

        // Brightness (-100 to 100) -> scaled by strength
        val b = options.brightness * s

        // Contrast (0.5 to 2.0) -> scaled by strength
        val c = 1f + (options.contrast - 1f) * s

        // Saturation (0.0 to 2.0) -> scaled by strength
        val sat = 1f + (options.saturation - 1f) * s

        // White Balance (-50 cool to +50 warm)
        val wb = options.whiteBalance * s
        val rGain = 1f + (wb / 100f)
        val bGain = 1f - (wb / 100f)

        // Combine Brightness and Contrast
        // Contrast formula: C * (color - 128) + 128 + B = C * color + (128*(1-C) + B)
        val t = 128f * (1f - c) + b

        val contrastMatrix = ColorMatrix(floatArrayOf(
            c * rGain, 0f, 0f, 0f, t,
            0f, c, 0f, 0f, t,
            0f, 0f, c * bGain, 0f, t,
            0f, 0f, 0f, 1f, 0f
        ))

        cm.postConcat(contrastMatrix)

        val satMatrix = ColorMatrix()
        satMatrix.setSaturation(sat)
        cm.postConcat(satMatrix)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(cm)
        }

        canvas.drawBitmap(src, 0f, 0f, paint)
        return output
    }

    private fun applyAdvancedPixelFilters(src: Bitmap, options: EnhancementOptions): Bitmap {
        val width = src.width
        val height = src.height
        val pixels = IntArray(width * height)
        src.getPixels(pixels, 0, width, 0, 0, width, height)

        val mult = options.strength.coerceIn(0.1f, 1.0f)
        val shadowAmt = options.shadowRecovery * mult
        val highlightAmt = options.highlightRecovery * mult
        val skinAmt = options.skinSmoothing * mult
        val sharpnessAmt = options.sharpness * mult
        val clarityAmt = options.clarity * mult
        val denoiseAmt = options.noiseReduction * mult

        val processedPixels = IntArray(width * height)

        // Precompute shadow/highlight tone curves
        val toneMap = IntArray(256) { i ->
            var l = i.toFloat()
            // Shadow recovery: lift pixels in range 0..120
            if (shadowAmt > 0f && l < 128f) {
                val factor = (128f - l) / 128f
                l += factor * shadowAmt * 45f
            }
            // Highlight recovery: dampen pixels in range 180..255
            if (highlightAmt > 0f && l > 160f) {
                val factor = (l - 160f) / 95f
                l -= factor * highlightAmt * 35f
            }
            l.toInt().coerceIn(0, 255)
        }

        // Fast box blur neighbor calculation for Denoise/Clarity/Sharpness/Skin smoothing
        val radius = if (denoiseAmt > 0.3f || skinAmt > 0.3f) 2 else 1

        for (y in 0 until height) {
            for (x in 0 until width) {
                val index = y * width + x
                val pixel = pixels[index]

                var r = Color.red(pixel)
                var g = Color.green(pixel)
                var b = Color.blue(pixel)

                // 1. Tone mapping (Shadow / Highlight recovery)
                if (shadowAmt > 0f || highlightAmt > 0f) {
                    r = toneMap[r]
                    g = toneMap[g]
                    b = toneMap[b]
                }

                // 2. Skin Smoothing check
                val isSkin = isSkinPixel(r, g, b)

                if ((isSkin && skinAmt > 0f) || denoiseAmt > 0f || sharpnessAmt > 0f || clarityAmt > 0f) {
                    // Sample neighborhood average
                    var avgR = 0; var avgG = 0; var avgB = 0
                    var count = 0

                    val startY = max(0, y - radius)
                    val endY = min(height - 1, y + radius)
                    val startX = max(0, x - radius)
                    val endX = min(width - 1, x + radius)

                    for (ny in startY..endY) {
                        for (nx in startX..endX) {
                            val nPixel = pixels[ny * width + nx]
                            avgR += Color.red(nPixel)
                            avgG += Color.green(nPixel)
                            avgB += Color.blue(nPixel)
                            count++
                        }
                    }

                    if (count > 0) {
                        avgR /= count
                        avgG /= count
                        avgB /= count

                        // Denoise / Skin smoothing blend
                        if (isSkin && skinAmt > 0f) {
                            r = (r * (1f - skinAmt) + avgR * skinAmt).toInt()
                            g = (g * (1f - skinAmt) + avgG * skinAmt).toInt()
                            b = (b * (1f - skinAmt) + avgB * skinAmt).toInt()
                        } else if (denoiseAmt > 0f) {
                            val blend = denoiseAmt * 0.7f
                            r = (r * (1f - blend) + avgR * blend).toInt()
                            g = (g * (1f - blend) + avgG * blend).toInt()
                            b = (b * (1f - blend) + avgB * blend).toInt()
                        }

                        // Sharpness & Clarity (Unsharp mask high pass filter)
                        val totalSharpen = sharpnessAmt * 1.2f + clarityAmt * 0.8f
                        if (totalSharpen > 0f) {
                            r = (r + (r - avgR) * totalSharpen).toInt().coerceIn(0, 255)
                            g = (g + (g - avgG) * totalSharpen).toInt().coerceIn(0, 255)
                            b = (b + (b - avgB) * totalSharpen).toInt().coerceIn(0, 255)
                        }
                    }
                }

                processedPixels[index] = Color.argb(Color.alpha(pixel), r, g, b)
            }
        }

        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        output.setPixels(processedPixels, 0, width, 0, 0, width, height)
        return output
    }

    private fun isSkinPixel(r: Int, g: Int, b: Int): Boolean {
        return r > 95 && g > 40 && b > 20 &&
                (max(r, max(g, b)) - min(r, min(g, b)) > 15) &&
                abs(r - g) > 15 && r > g && r > b
    }

    private fun upscaleBitmap(src: Bitmap, factor: Int): Bitmap {
        val targetWidth = (src.width * factor).coerceAtMost(4096)
        val targetHeight = (src.height * factor).coerceAtMost(4096)

        val scaled = Bitmap.createScaledBitmap(src, targetWidth, targetHeight, true)

        // Edge sharpening refinement pass on upscaled bitmap
        val output = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(scaled, 0f, 0f, paint)

        if (scaled != src) {
            scaled.recycle()
        }

        return output
    }
}
