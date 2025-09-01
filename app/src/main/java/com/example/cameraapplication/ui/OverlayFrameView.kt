package com.example.cameraapplication.ui

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.cameraapplication.R
import com.example.cameraapplication.models.PhotoType
import kotlin.math.min

class OverlayFrameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    
    private var photoType: PhotoType = PhotoType.ID_PHOTO
    private val framePaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 8f
        color = ContextCompat.getColor(context, R.color.frame_color)
    }
    
    private val backgroundPaint = Paint().apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.overlay_background)
    }
    
    private val textPaint = Paint().apply {
        color = Color.WHITE
        textSize = 48f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    
    private val guidePaint = Paint().apply {
        color = Color.WHITE
        textSize = 36f
        textAlign = Paint.Align.CENTER
    }
    
    private var frameRect = RectF()
    private var isAligned = false
    
    fun setPhotoType(type: PhotoType) {
        photoType = type
        invalidate()
    }
    
    fun setAlignmentStatus(aligned: Boolean) {
        isAligned = aligned
        framePaint.color = if (aligned) {
            ContextCompat.getColor(context, R.color.frame_aligned)
        } else {
            ContextCompat.getColor(context, R.color.frame_color)
        }
        invalidate()
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        val viewWidth = width.toFloat()
        val viewHeight = height.toFloat()
        
        calculateFrameRect(viewWidth, viewHeight)
        
        drawOverlay(canvas, viewWidth, viewHeight)
        drawFrame(canvas)
        drawAspectRatioText(canvas)
        drawGuideText(canvas)
        
        if (photoType == PhotoType.ID_MEMBER_COMBO) {
            drawComboFrames(canvas)
        }
    }
    
    private fun calculateFrameRect(viewWidth: Float, viewHeight: Float) {
        val aspectRatio = photoType.aspectRatio.ratio
        val padding = 40f
        
        val availableWidth = viewWidth - (padding * 2)
        val availableHeight = viewHeight - (padding * 2) - 200f
        
        val frameWidth: Float
        val frameHeight: Float
        
        if (availableWidth / availableHeight > aspectRatio) {
            frameHeight = availableHeight
            frameWidth = frameHeight * aspectRatio
        } else {
            frameWidth = availableWidth
            frameHeight = frameWidth / aspectRatio
        }
        
        val left = (viewWidth - frameWidth) / 2
        val top = (viewHeight - frameHeight) / 2 - 50f
        
        frameRect.set(left, top, left + frameWidth, top + frameHeight)
    }
    
    private fun drawOverlay(canvas: Canvas, viewWidth: Float, viewHeight: Float) {
        val path = Path().apply {
            addRect(0f, 0f, viewWidth, viewHeight, Path.Direction.CW)
            addRect(frameRect, Path.Direction.CCW)
        }
        path.fillType = Path.FillType.EVEN_ODD
        canvas.drawPath(path, backgroundPaint)
    }
    
    private fun drawFrame(canvas: Canvas) {
        canvas.drawRoundRect(frameRect, 20f, 20f, framePaint)
        
        val cornerLength = 40f
        val cornerPaint = Paint(framePaint).apply {
            strokeWidth = 12f
        }
        
        canvas.drawLine(frameRect.left, frameRect.top, frameRect.left + cornerLength, frameRect.top, cornerPaint)
        canvas.drawLine(frameRect.left, frameRect.top, frameRect.left, frameRect.top + cornerLength, cornerPaint)
        
        canvas.drawLine(frameRect.right - cornerLength, frameRect.top, frameRect.right, frameRect.top, cornerPaint)
        canvas.drawLine(frameRect.right, frameRect.top, frameRect.right, frameRect.top + cornerLength, cornerPaint)
        
        canvas.drawLine(frameRect.left, frameRect.bottom - cornerLength, frameRect.left, frameRect.bottom, cornerPaint)
        canvas.drawLine(frameRect.left, frameRect.bottom, frameRect.left + cornerLength, frameRect.bottom, cornerPaint)
        
        canvas.drawLine(frameRect.right - cornerLength, frameRect.bottom, frameRect.right, frameRect.bottom, cornerPaint)
        canvas.drawLine(frameRect.right, frameRect.bottom - cornerLength, frameRect.right, frameRect.bottom, cornerPaint)
    }
    
    private fun drawComboFrames(canvas: Canvas) {
        val dividerPaint = Paint(framePaint).apply {
            strokeWidth = 4f
            pathEffect = DashPathEffect(floatArrayOf(10f, 10f), 0f)
        }
        
        val centerX = frameRect.centerX()
        canvas.drawLine(centerX, frameRect.top + 20, centerX, frameRect.bottom - 20, dividerPaint)
        
        val leftTextPaint = Paint(guidePaint).apply {
            textSize = 28f
        }
        
        canvas.drawText("ID Card", frameRect.left + frameRect.width() / 4, frameRect.centerY(), leftTextPaint)
        canvas.drawText("Member Photo", frameRect.right - frameRect.width() / 4, frameRect.centerY(), leftTextPaint)
    }
    
    private fun drawAspectRatioText(canvas: Canvas) {
        val text = photoType.aspectRatio.displayText()
        val y = frameRect.top - 20
        canvas.drawText(text, frameRect.centerX(), y, textPaint)
    }
    
    private fun drawGuideText(canvas: Canvas) {
        val guideText = when (photoType) {
            PhotoType.ID_PHOTO -> "Ensure face is centered"
            PhotoType.MEMBER_PHOTO -> "Full face in frame"
            PhotoType.ID_MEMBER_COMBO -> "Place ID card on left, face on right"
        }
        
        val y = frameRect.bottom + 60
        canvas.drawText(guideText, frameRect.centerX(), y, guidePaint)
    }
}