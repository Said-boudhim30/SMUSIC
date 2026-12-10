package com.example.core

import android.content.Context
import android.net.Uri
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.io.File
import java.net.InetAddress
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

/**
 * Sanitizes untrusted strings, track metadata, playlist names, and search queries.
 */
object InputSanitizer {
    private val CONTROL_AND_BIDI_REGEX = Regex("[\\u0000-\\u001F\\u007F\\u202A-\\u202E\\u2066-\\u2069]")
    private val MULTI_SPACE_REGEX = Regex("\\s+")

    fun sanitizeText(input: String?, maxLength: Int = 120, fallback: String = ""): String {
        if (input == null) return fallback
        val stripped = input
            .replace(CONTROL_AND_BIDI_REGEX, " ")
            .replace(MULTI_SPACE_REGEX, " ")
            .trim()
        if (stripped.isEmpty()) return fallback
        return if (stripped.length > maxLength) stripped.substring(0, maxLength).trim() else stripped
    }

    fun sanitizeSearchQuery(query: String?): String {
        return sanitizeText(query, maxLength = 80, fallback = "")
    }

    fun sanitizePlaylistName(name: String?): String {
        return sanitizeText(name, maxLength = 48, fallback = "Untitled Mix")
    }
}

/**
 * Validates URIs and audio file formats against strict allowlists.
 */
object UriValidator {
    val ALLOWED_AUDIO_EXTENSIONS = setOf("mp3", "flac", "wav", "ogg", "m4a", "aac", "opus")
    private val ALLOWED_AUDIO_MIME_PREFIXES = listOf("audio/")

    fun isValidAudioExtension(nameOrPath: String?): Boolean {
        if (nameOrPath.isNullOrBlank()) return false
        val clean = nameOrPath.substringBefore('?').substringBefore('#')
        val ext = clean.substringAfterLast('.', "").lowercase()
        return ext in ALLOWED_AUDIO_EXTENSIONS
    }

    fun isValidAudioMime(mimeType: String?): Boolean {
        if (mimeType.isNullOrBlank()) return false
        val lower = mimeType.lowercase().trim()
        return ALLOWED_AUDIO_MIME_PREFIXES.any { lower.startsWith(it) } ||
            lower == "application/ogg"
    }

    fun isSafeAudioUri(context: Context, uriString: String?): Boolean {
        if (uriString.isNullOrBlank()) return false
        if (uriString.contains("..") || uriString.contains('\u0000')) return false
        val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase() ?: return false
        return when (scheme) {
            "android.resource" -> {
                val authority = uri.authority ?: return false
                authority == context.packageName || authority == AppIdentity.PACKAGE_ID
            }
            "content" -> {
                val authority = uri.authority?.lowercase() ?: return false
                authority == "media" ||
                    authority.startsWith("com.android.externalstorage") ||
                    authority.startsWith("com.android.providers.") ||
                    authority == "${context.packageName}.fileprovider"
            }
            "file" -> {
                val path = uri.path ?: return false
                val targetFile = runCatching { File(path).canonicalFile }.getOrNull() ?: return false
                val allowedDir = runCatching { File(context.filesDir, "smusic_audio").canonicalFile }.getOrNull()
                val cacheDir = runCatching { context.cacheDir.canonicalFile }.getOrNull()
                val isConfined = (allowedDir != null && targetFile.path.startsWith(allowedDir.path + File.separator)) ||
                    (cacheDir != null && targetFile.path.startsWith(cacheDir.path + File.separator))
                isConfined && isValidAudioExtension(targetFile.name)
            }
            "https" -> isSafeRemoteHttpsUri(uri)
            else -> false
        }
    }

    fun isSafeRemoteHttpsUri(uri: Uri): Boolean {
        if (uri.scheme?.lowercase() != "https") return false
        val host = uri.host?.lowercase()?.trim() ?: return false
        if (host.isEmpty() || host == "localhost" || host.endsWith(".local")) return false
        if (host == "127.0.0.1" || host == "::1" || host == "0.0.0.0" || host == "169.254.169.254") {
            return false
        }
        // Reject literal private IP ranges without doing blocking DNS in UI thread
        val isLiteralIp = host.all { it.isDigit() || it == '.' } || host.contains(':')
        if (isLiteralIp) {
            val addr = runCatching { InetAddress.getByName(host) }.getOrNull() ?: return false
            if (addr.isAnyLocalAddress || addr.isLoopbackAddress || addr.isLinkLocalAddress || addr.isSiteLocalAddress) {
                return false
            }
        }
        return true
    }
}

/**
 * Provides HMAC-SHA256 signing and verification backed by AndroidKeyStore to detect
 * and reject tampered local persistence payloads or backup files.
 */
class IntegritySigner(context: Context) {
    private val keyAlias = "smusic_persistence_hmac_v1"
    private val appSalt = "${context.packageName}:${AppIdentity.OWNER_EMAIL}:${AppIdentity.APP_NAME}"

    private fun getOrCreateKey(): SecretKey {
        return runCatching {
            val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val existing = keyStore.getKey(keyAlias, null) as? SecretKey
            if (existing != null) return existing
            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_HMAC_SHA256,
                "AndroidKeyStore"
            )
            val spec = KeyGenParameterSpec.Builder(
                keyAlias,
                KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
            ).build()
            keyGenerator.init(spec)
            keyGenerator.generateKey()
        }.getOrElse {
            // Deterministic fallback only when AndroidKeyStore is unavailable (e.g. JVM unit test)
            val digest = MessageDigest.getInstance("SHA-256").digest(appSalt.toByteArray(Charsets.UTF_8))
            SecretKeySpec(digest, "HmacSHA256")
        }
    }

    fun signPayload(payload: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(getOrCreateKey())
        val raw = mac.doFinal(payload.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(raw, Base64.NO_WRAP)
    }

    fun verifyPayload(payload: String, expectedSignature: String): Boolean {
        if (expectedSignature.isBlank()) return false
        val actual = runCatching { signPayload(payload) }.getOrNull() ?: return false
        return MessageDigest.isEqual(
            actual.toByteArray(Charsets.UTF_8),
            expectedSignature.toByteArray(Charsets.UTF_8)
        )
    }
}
