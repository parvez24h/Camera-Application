package com.example.cameraapplication.models

import androidx.annotation.DrawableRes
import com.example.cameraapplication.R

enum class PhotoType(
    val displayName: String,
    val description: String,
    val aspectRatio: AspectRatio,
    @DrawableRes val iconRes: Int
) {
    ID_PHOTO(
        displayName = "ID Photo",
        description = "Headshot-style ID image",
        aspectRatio = AspectRatio(3, 2),
        iconRes = R.drawable.ic_id_photo
    ),
    MEMBER_PHOTO(
        displayName = "Member Photo",
        description = "Full-face member photo",
        aspectRatio = AspectRatio(4, 3),
        iconRes = R.drawable.ic_member_photo
    ),
    ID_MEMBER_COMBO(
        displayName = "ID + Member Combo",
        description = "Combined layout (dual frame)",
        aspectRatio = AspectRatio(16, 9),
        iconRes = R.drawable.ic_combo_photo
    )
}

data class AspectRatio(
    val width: Int,
    val height: Int
) {
    val ratio: Float = width.toFloat() / height.toFloat()
    
    fun displayText(): String = "$width:$height"
    
    fun getWidthForHeight(height: Int): Int {
        return (height * ratio).toInt()
    }
    
    fun getHeightForWidth(width: Int): Int {
        return (width / ratio).toInt()
    }
}