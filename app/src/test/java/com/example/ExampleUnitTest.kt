package com.example

import com.example.core.AppIdentity
import com.example.core.InputSanitizer
import com.example.core.UriValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun immutableIdentityIsValid() {
        assertTrue(AppIdentity.verifyImmutableIdentity())
        assertEquals("SMUSIC", AppIdentity.APP_NAME)
        assertEquals("SAID BOUDHIM", AppIdentity.OWNER_NAME)
        assertEquals("saidboudhim0@gmail.com", AppIdentity.OWNER_EMAIL)
    }

    @Test
    fun inputSanitizerStripsControlAndBidiChars() {
        val dirty = "Morning\u0000 Mix\u202E Evil\nTitle"
        assertEquals("Morning Mix Evil Title", InputSanitizer.sanitizePlaylistName(dirty))
        assertEquals("Untitled Mix", InputSanitizer.sanitizePlaylistName("   "))
    }

    @Test
    fun uriValidatorEnforcesAudioExtensions() {
        assertTrue(UriValidator.isValidAudioExtension("track.flac"))
        assertTrue(UriValidator.isValidAudioExtension("song.mp3"))
        assertTrue(UriValidator.isValidAudioExtension("audio.opus"))
        assertFalse(UriValidator.isValidAudioExtension("payload.apk"))
        assertFalse(UriValidator.isValidAudioExtension("script.js"))
    }
}
