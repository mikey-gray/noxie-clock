package com.example.mywatchface

import android.view.SurfaceHolder
import androidx.wear.watchface.ComplicationSlotsManager
import androidx.wear.watchface.WatchFace
import androidx.wear.watchface.WatchFaceService
import androidx.wear.watchface.WatchFaceType
import androidx.wear.watchface.WatchState
import androidx.wear.watchface.style.CurrentUserStyleRepository
import androidx.wear.watchface.style.UserStyleSchema
import androidx.wear.watchface.ComplicationSlot
import androidx.wear.watchface.complications.ComplicationSlotBounds
import androidx.wear.watchface.complications.DefaultComplicationDataSourcePolicy
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.rendering.CanvasComplicationDrawable
import androidx.wear.watchface.complications.rendering.ComplicationDrawable
import android.graphics.RectF
import androidx.wear.watchface.complications.SystemDataSources
import androidx.wear.watchface.style.UserStyleSetting
import androidx.wear.watchface.style.WatchFaceLayer
import com.example.mywatchface.data.CharacterManager

class MyWatchFaceService : WatchFaceService() {

    companion object {
        const val CHARACTER_SETTING_ID = "character_setting"
        const val TIME_FORMAT_SETTING_ID = "time_format_setting"
    }

    override fun createUserStyleSchema(): UserStyleSchema {
        val charManager = CharacterManager(applicationContext)
        val characters = charManager.getAvailableCharacters()

        val charOptions = characters.map { name ->
            val displayName = name.replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }

            UserStyleSetting.ListUserStyleSetting.ListOption(
                UserStyleSetting.Option.Id(name),
                displayName,
                displayName,
                null
            )
        }

        // If no characters found (should rely on assets), add a fallback
        val finalCharOptions = if (charOptions.isEmpty()) {
            listOf(
                UserStyleSetting.ListUserStyleSetting.ListOption(
                    UserStyleSetting.Option.Id("noxie"),
                    "Noxie",
                    "Noxie",
                    null
                )
            )
        } else charOptions

        val characterSetting = UserStyleSetting.ListUserStyleSetting(
            UserStyleSetting.Id(CHARACTER_SETTING_ID),
            resources,
            R.string.character_setting_title,
            R.string.character_setting_description,
            null,
            finalCharOptions,
            listOf(WatchFaceLayer.BASE)
        )

        val timeFormatSetting = UserStyleSetting.BooleanUserStyleSetting(
            UserStyleSetting.Id(TIME_FORMAT_SETTING_ID),
            resources,
            R.string.time_format_setting_title,
            R.string.time_format_setting_description,
            null,
            listOf(WatchFaceLayer.BASE),
            true // default 24h
        )

        return UserStyleSchema(listOf(characterSetting, timeFormatSetting))
    }

    override fun createComplicationSlotsManager(
        currentUserStyleRepository: CurrentUserStyleRepository
    ): ComplicationSlotsManager {

        val factory = androidx.wear.watchface.CanvasComplicationFactory { watchState, listener ->
            val drawable = ComplicationDrawable.getDrawable(applicationContext, R.drawable.complication_style)!!
            CanvasComplicationDrawable(drawable, watchState, listener)
        }

        val leftSlotId = 100
        val rightSlotId = 101

        val leftBounds = ComplicationSlotBounds(RectF(0.2f, 0.4f, 0.4f, 0.6f))
        val rightBounds = ComplicationSlotBounds(RectF(0.6f, 0.4f, 0.8f, 0.6f))

        val leftSlot = ComplicationSlot.createRoundRectComplicationSlotBuilder(
            leftSlotId,
            factory,
            listOf(ComplicationType.SHORT_TEXT, ComplicationType.SMALL_IMAGE, ComplicationType.RANGED_VALUE),
            DefaultComplicationDataSourcePolicy(
                SystemDataSources.DATA_SOURCE_STEP_COUNT,
                ComplicationType.SHORT_TEXT
            ),
            leftBounds
        ).build()

        val rightSlot = ComplicationSlot.createRoundRectComplicationSlotBuilder(
            rightSlotId,
            factory,
            listOf(ComplicationType.SHORT_TEXT, ComplicationType.SMALL_IMAGE, ComplicationType.RANGED_VALUE),
            DefaultComplicationDataSourcePolicy(
                SystemDataSources.DATA_SOURCE_WATCH_BATTERY,
                ComplicationType.SHORT_TEXT
            ),
            rightBounds
        ).build()

        return ComplicationSlotsManager(
            listOf(leftSlot, rightSlot),
            currentUserStyleRepository
        )
    }

    override suspend fun createWatchFace(
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): WatchFace {
        val renderer = MyRenderer(
            applicationContext,
            surfaceHolder,
            watchState,
            complicationSlotsManager,
            currentUserStyleRepository,
            WatchFaceType.DIGITAL
        )

        return WatchFace(
            WatchFaceType.DIGITAL,
            renderer
        )
    }
}
