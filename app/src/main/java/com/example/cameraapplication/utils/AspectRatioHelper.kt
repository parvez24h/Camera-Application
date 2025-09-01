package com.example.cameraapplication.utils

import android.util.Size
import androidx.camera.core.AspectRatio
import com.example.cameraapplication.models.PhotoType
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object AspectRatioHelper {
    
    private const val RATIO_4_3_VALUE = 4.0 / 3.0
    private const val RATIO_16_9_VALUE = 16.0 / 9.0
    
    fun getCameraAspectRatio(photoType: PhotoType): Int {
        return when (photoType.aspectRatio.ratio) {
            in 1.3f..1.4f -> AspectRatio.RATIO_4_3
            in 1.7f..1.8f -> AspectRatio.RATIO_16_9
            else -> AspectRatio.RATIO_4_3
        }
    }
    
    fun aspectRatio(width: Int, height: Int): Int {
        val previewRatio = max(width, height).toDouble() / min(width, height)
        if (abs(previewRatio - RATIO_4_3_VALUE) <= abs(previewRatio - RATIO_16_9_VALUE)) {
            return AspectRatio.RATIO_4_3
        }
        return AspectRatio.RATIO_16_9
    }
    
    fun computeSize(
        availableWidth: Int,
        availableHeight: Int,
        photoType: PhotoType
    ): Size {
        val targetRatio = photoType.aspectRatio.ratio
        
        val width: Int
        val height: Int
        
        if (availableWidth.toFloat() / availableHeight > targetRatio) {
            height = availableHeight
            width = (height * targetRatio).toInt()
        } else {
            width = availableWidth
            height = (width / targetRatio).toInt()
        }
        
        return Size(width, height)
    }
    
    fun getOptimalPreviewSize(
        sizes: List<Size>,
        targetWidth: Int,
        targetHeight: Int,
        photoType: PhotoType
    ): Size? {
        val targetRatio = photoType.aspectRatio.ratio
        val targetSize = targetWidth * targetHeight
        
        val exactSizes = mutableListOf<Size>()
        val closeRatioSizes = mutableListOf<Size>()
        val differentRatioSizes = mutableListOf<Size>()
        
        sizes.forEach { size ->
            val ratio = size.width.toFloat() / size.height
            when {
                ratio == targetRatio -> exactSizes.add(size)
                abs(ratio - targetRatio) < 0.1 -> closeRatioSizes.add(size)
                else -> differentRatioSizes.add(size)
            }
        }
        
        val preferredSizes = when {
            exactSizes.isNotEmpty() -> exactSizes
            closeRatioSizes.isNotEmpty() -> closeRatioSizes
            else -> differentRatioSizes
        }
        
        return preferredSizes.minByOrNull { size ->
            abs(size.width * size.height - targetSize)
        }
    }
    
    fun calculateFrameDimensions(
        viewWidth: Int,
        viewHeight: Int,
        photoType: PhotoType,
        padding: Int = 40
    ): FrameDimensions {
        val aspectRatio = photoType.aspectRatio.ratio
        val availableWidth = viewWidth - (padding * 2)
        val availableHeight = viewHeight - (padding * 2)
        
        val frameWidth: Float
        val frameHeight: Float
        
        if (availableWidth.toFloat() / availableHeight > aspectRatio) {
            frameHeight = availableHeight.toFloat()
            frameWidth = frameHeight * aspectRatio
        } else {
            frameWidth = availableWidth.toFloat()
            frameHeight = frameWidth / aspectRatio
        }
        
        val left = (viewWidth - frameWidth) / 2
        val top = (viewHeight - frameHeight) / 2
        
        return FrameDimensions(
            left = left,
            top = top,
            width = frameWidth,
            height = frameHeight
        )
    }
    
    data class FrameDimensions(
        val left: Float,
        val top: Float,
        val width: Float,
        val height: Float
    )
}