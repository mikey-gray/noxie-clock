package com.example.mywatchface

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.view.SurfaceHolder
import androidx.wear.watchface.ComplicationSlotsManager
import androidx.wear.watchface.Renderer
import androidx.wear.watchface.WatchState
import androidx.wear.watchface.style.CurrentUserStyleRepository
import androidx.wear.watchface.style.UserStyle
import androidx.wear.watchface.style.UserStyleSetting
import com.example.mywatchface.data.CharacterManager
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MyRenderer(
    private val context: Context,
    surfaceHolder: SurfaceHolder,
    watchState: WatchState,
    private val complicationSlotsManager: ComplicationSlotsManager,
    currentUserStyleRepository: CurrentUserStyleRepository,
    canvasType: Int
) : Renderer.CanvasRenderer(
    surfaceHolder,
    currentUserStyleRepository,
    watchState,
    canvasType,
    16L // Frame delay in interactive mode (60fps)
) {
    private val characterManager = CharacterManager(context)
    private val timePaint = Paint().apply {
        color = Color.WHITE
        textSize = 60f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var is24Hour = true

    init {
        // Load default character
        scope.launch {
            characterManager.loadCharacter("noxie")

            currentUserStyleRepository.userStyle.collect { userStyle ->
                updateStyle(userStyle)
            }
        }
    }

    private fun updateStyle(userStyle: UserStyle) {
        val charSetting = userStyle[UserStyleSetting.Id(MyWatchFaceService.CHARACTER_SETTING_ID)] as? UserStyleSetting.ListUserStyleSetting.ListOption
        val charName = charSetting?.id?.toString() ?: "noxie"

        scope.launch {
            characterManager.loadCharacter(charName)
        }

        val timeSetting = userStyle[UserStyleSetting.Id(MyWatchFaceService.TIME_FORMAT_SETTING_ID)] as? UserStyleSetting.BooleanUserStyleSetting.BooleanOption
        is24Hour = timeSetting?.value ?: true
    }

    override fun render(
        canvas: Canvas,
        bounds: Rect,
        zonedDateTime: ZonedDateTime
    ) {
        // Draw background (Black)
        canvas.drawColor(Color.BLACK)

        // Update and draw character
        val now = System.currentTimeMillis()
        val characterBitmap = characterManager.update(now)

        if (characterBitmap != null) {
            // Scale and center character
            // Assuming character is designed for the screen or we fit it
            // For now, draw centered
            val left = (bounds.width() - characterBitmap.width) / 2f
            val top = (bounds.height() - characterBitmap.height) / 2f
            canvas.drawBitmap(characterBitmap, left, top, null)
        }

        // Draw Time (Digital)
        val formatPattern = if (is24Hour) "HH:mm" else "hh:mm a"
        val timeText = zonedDateTime.format(DateTimeFormatter.ofPattern(formatPattern))
        canvas.drawText(timeText, bounds.centerX().toFloat(), bounds.height() * 0.2f, timePaint)

        // Draw Complications
        for ((_, slot) in complicationSlotsManager.complicationSlots) {
             if (slot.enabled) {
                 slot.render(canvas, zonedDateTime, renderParameters)
             }
        }
    }

    override fun renderHighlightLayer(
        canvas: Canvas,
        bounds: Rect,
        zonedDateTime: ZonedDateTime
    ) {
        // Handle highlight layer for complications if needed
        for ((_, slot) in complicationSlotsManager.complicationSlots) {
            if (slot.enabled) {
                slot.renderHighlightLayer(canvas, zonedDateTime, renderParameters)
            }
        }
    }
}
