package com.example.mywatchface.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], manifest = Config.NONE)
class CharacterManagerTest {

    private lateinit var characterManager: CharacterManager
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        characterManager = CharacterManager(context)
    }

    @Test
    fun testLoadCharacter() = runBlocking {
        // Robolectric uses src/main/assets by default if configured
        characterManager.loadCharacter("noxie")

        // Assert loaded by checking update returns something
        // It might be null if assets are not found
        // We'll check assertNotNull
        val bitmap = characterManager.update(System.currentTimeMillis())
        assertNotNull("Character should be loaded and return a bitmap. Check if assets are available to Robolectric.", bitmap)
    }

    @Test
    fun testGetAvailableCharacters() {
        val chars = characterManager.getAvailableCharacters()
        // We expect at least "noxie"
        assertEquals("Should have at least 1 character", true, chars.contains("noxie"))
        assertEquals("Should have megsie character", true, chars.contains("megsie"))
    }

    @Test
    fun testLoadMegsie() = runBlocking {
        characterManager.loadCharacter("megsie")
        val bitmap = characterManager.update(System.currentTimeMillis())
        assertNotNull("Megsie should be loaded", bitmap)
    }

    @Test
    fun testLoadInvalidCharacter() = runBlocking {
        characterManager.loadCharacter("invalid_char")
        // Should not crash, but current character might be null or default
        // In our impl, we catch exception and do nothing, so currentCharacter remains what it was (null initially)
        // or if we loaded noxie before, it stays noxie.

        // Let's ensure it doesn't crash
    }
}
