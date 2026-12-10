package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.AppIdentity
import com.example.core.InputSanitizer
import com.example.core.IntegritySigner
import com.example.core.UriValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun appIdentityAndStringsMatchSmusic() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("SMUSIC", context.getString(R.string.app_name))
        assertTrue(AppIdentity.verifyImmutableIdentity())
        assertEquals("SAID BOUDHIM", AppIdentity.OWNER_NAME)
        assertEquals("saidboudhim0@gmail.com", AppIdentity.OWNER_EMAIL)
    }

    @Test
    fun inputSanitizerStripsControlAndBidiCharacters() {
        val dirty = "My\u0000 Mix\u202E Evil\nTitle"
        val clean = InputSanitizer.sanitizePlaylistName(dirty)
        assertEquals("My Mix Evil Title", clean)
    }

    @Test
    fun uriValidatorRejectsUnsafeSchemesAndNonAudioFiles() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertFalse(UriValidator.isSafeAudioUri(context, "http://example.com/song.mp3"))
        assertFalse(UriValidator.isSafeAudioUri(context, "https://127.0.0.1/song.mp3"))
        assertFalse(UriValidator.isSafeAudioUri(context, "javascript:alert(1)"))
        assertFalse(UriValidator.isSafeAudioUri(context, "file:///sdcard/../etc/passwd"))
        assertFalse(UriValidator.isValidAudioExtension("malware.apk"))
        assertTrue(UriValidator.isValidAudioExtension("session.flac"))
        assertTrue(UriValidator.isSafeAudioUri(context, "https://stream.radioparadise.com/aac-320"))
    }

    @Test
    fun integritySignerRejectsTamperedPayloads() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val signer = IntegritySigner(context)
        val payload = "{\"themeMode\":\"AMOLED\"}"
        val sig = signer.signPayload(payload)
        assertTrue(signer.verifyPayload(payload, sig))
        assertFalse(signer.verifyPayload("{\"themeMode\":\"TAMPERED\"}", sig))
    }
}
