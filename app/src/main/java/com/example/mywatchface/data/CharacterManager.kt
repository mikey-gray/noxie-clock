package com.example.mywatchface.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import kotlin.random.Random

class CharacterManager(private val context: Context) {

    private var currentCharacter: Character? = null
    private var nextAnimationTime: Long = 0
    private var currentAnimation: Animation? = null
    private var animationStartTime: Long = 0

    // Random interval between 5 and 15 seconds for animation trigger
    private val minInterval = 5000L
    private val maxInterval = 15000L

    suspend fun loadCharacter(characterName: String) = withContext(Dispatchers.IO) {
        try {
            val assetPath = "characters/$characterName"
            val configStream = context.assets.open("$assetPath/config.json")
            val jsonString = configStream.bufferedReader().use { it.readText() }
            val json = JSONObject(jsonString)

            val name = json.getString("name")
            val idlePath = json.getString("idle")
            val idleBitmap = BitmapFactory.decodeStream(context.assets.open("$assetPath/$idlePath"))

            val animationsJson = json.getJSONArray("animations")
            val animations = mutableListOf<Animation>()

            for (i in 0 until animationsJson.length()) {
                val animJson = animationsJson.getJSONObject(i)
                val animName = animJson.getString("name")
                val duration = animJson.getLong("duration")
                val framesJson = animJson.getJSONArray("frames")
                val frames = mutableListOf<AnimationFrame>()
                var totalDuration = 0L

                for (j in 0 until framesJson.length()) {
                    val framePath = framesJson.getString(j)
                    val bitmap = BitmapFactory.decodeStream(context.assets.open("$assetPath/$framePath"))
                    // "duration" in JSON is per frame duration
                    frames.add(AnimationFrame(bitmap, duration))
                    totalDuration += duration
                }
                animations.add(Animation(animName, frames, totalDuration))
            }

            currentCharacter = Character(name, idleBitmap, animations)
            scheduleNextAnimation(System.currentTimeMillis())

        } catch (e: Exception) {
            e.printStackTrace()
            // In a real app, handle error (e.g., load default fallback)
        }
    }

    private fun scheduleNextAnimation(now: Long) {
        nextAnimationTime = now + Random.nextLong(minInterval, maxInterval)
    }

    fun update(now: Long): Bitmap? {
        val char = currentCharacter ?: return null

        if (currentAnimation != null) {
            val anim = currentAnimation!!
            val elapsed = now - animationStartTime
            if (elapsed >= anim.totalDuration) {
                // Animation finished
                currentAnimation = null
                scheduleNextAnimation(now)
                return char.idleBitmap
            } else {
                // Determine frame
                var currentFrameTime = 0L
                for (frame in anim.frames) {
                    currentFrameTime += frame.duration
                    if (elapsed < currentFrameTime) {
                        return frame.bitmap
                    }
                }
                return char.idleBitmap // Should not happen
            }
        } else {
            // Check if we should start animation
            if (now >= nextAnimationTime && char.animations.isNotEmpty()) {
                currentAnimation = char.animations.random()
                animationStartTime = now
                // Return first frame of new animation
                return update(now)
            }
            return char.idleBitmap
        }
    }

    fun getAvailableCharacters(): List<String> {
        return try {
            context.assets.list("characters")?.toList() ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
