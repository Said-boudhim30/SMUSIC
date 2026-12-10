package com.example.data

import android.content.ContentUris
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.MediaStore
import android.provider.OpenableColumns
import com.example.core.InputSanitizer
import com.example.core.UriValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object LocalMediaScanner {

    suspend fun scanDeviceMediaStore(context: Context): List<LocalTrackEntity> = withContext(Dispatchers.IO) {
        val discovered = mutableListOf<LocalTrackEntity>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DISPLAY_NAME
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

        runCatching {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                null,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndex(MediaStore.Audio.Media._ID)
                if (idCol < 0) return@use
                val titleCol = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM)
                val durCol = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION)
                val mimeCol = cursor.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE)
                val nameCol = cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME)

                while (cursor.moveToNext() && discovered.size < 250) {
                    val id = cursor.getLong(idCol)
                    val mime = if (mimeCol >= 0) cursor.getString(mimeCol) else null
                    val displayName = if (nameCol >= 0) cursor.getString(nameCol) else null
                    if (!UriValidator.isValidAudioMime(mime) && !UriValidator.isValidAudioExtension(displayName)) {
                        continue
                    }
                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        id
                    ).toString()
                    if (!UriValidator.isSafeAudioUri(context, contentUri)) continue

                    val duration = if (durCol >= 0) cursor.getLong(durCol).coerceAtLeast(1000L) else 180_000L
                    val format = displayName?.substringAfterLast('.', "MP3")?.uppercase()?.take(6) ?: "AUDIO"

                    discovered.add(
                        LocalTrackEntity(
                            id = "loc_$id",
                            title = InputSanitizer.sanitizeText(if (titleCol >= 0) cursor.getString(titleCol) else null, 80, "Local Track"),
                            artist = InputSanitizer.sanitizeText(if (artistCol >= 0) cursor.getString(artistCol) else null, 60, "Unknown Artist"),
                            album = InputSanitizer.sanitizeText(if (albumCol >= 0) cursor.getString(albumCol) else null, 60, "Local Library"),
                            durationMs = duration,
                            uri = contentUri,
                            format = format,
                            bitrateKbps = if (format == "FLAC" || format == "WAV") 1411 else 320
                        )
                    )
                }
            }
        }
        discovered
    }

    suspend fun inspectPickedAudioUri(context: Context, uri: Uri): LocalTrackEntity? = withContext(Dispatchers.IO) {
        val uriString = uri.toString()
        if (!UriValidator.isSafeAudioUri(context, uriString)) return@withContext null

        val mime = context.contentResolver.getType(uri)
        var displayName = "Audio File"
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                displayName = c.getString(0) ?: displayName
            }
        }
        if (!UriValidator.isValidAudioMime(mime) && !UriValidator.isValidAudioExtension(displayName)) {
            return@withContext null
        }

        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }

        var title = displayName.substringBeforeLast('.')
        var artist = "Local Artist"
        var album = "Device Audio"
        var duration = 180_000L

        val retriever = MediaMetadataRetriever()
        runCatching {
            retriever.setDataSource(context, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)?.let { title = it }
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)?.let { artist = it }
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)?.let { album = it }
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()?.let {
                duration = it.coerceAtLeast(1000L)
            }
        }
        runCatching { retriever.release() }

        val ext = displayName.substringAfterLast('.', "MP3").uppercase().take(6)
        LocalTrackEntity(
            id = "saf_${uriString.hashCode().toUInt()}",
            title = InputSanitizer.sanitizeText(title, 80, "Imported Audio"),
            artist = InputSanitizer.sanitizeText(artist, 60, "Local Artist"),
            album = InputSanitizer.sanitizeText(album, 60, "Device Folder"),
            durationMs = duration,
            uri = uriString,
            format = ext,
            bitrateKbps = if (ext == "FLAC" || ext == "WAV") 1411 else 320
        )
    }
}
