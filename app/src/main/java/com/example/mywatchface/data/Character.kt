package com.example.mywatchface.data

import android.graphics.Bitmap

data class AnimationFrame(
    val bitmap: Bitmap,
    val duration: Long
)

data class Animation(
    val name: String,
    val frames: List<AnimationFrame>,
    val totalDuration: Long
)

data class Character(
    val name: String,
    val idleBitmap: Bitmap,
    val animations: List<Animation>
)
