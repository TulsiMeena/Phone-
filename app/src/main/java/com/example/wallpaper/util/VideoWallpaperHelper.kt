package com.example.wallpaper.util

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import java.io.File
import java.io.FileOutputStream

data class VideoInfo(
    val filePath: String,
    val title: String,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val sizeBytes: Long,
    val thumbnail: Bitmap? = null
)

object VideoWallpaperHelper {

    private const val TAG = "VideoWallpaperHelper"
    const val TARGET_VIDEO_FILENAME = "custom_live_wallpaper_video.mp4"

    /**
     * Copies any selected video URI into the app's internal private storage
     * so that the LiveWallpaperService always has continuous, permanent read access.
     */
    fun saveVideoToInternalStorage(context: Context, videoUri: Uri): VideoInfo? {
        return try {
            val contentResolver = context.contentResolver
            val targetFile = File(context.filesDir, TARGET_VIDEO_FILENAME)

            // Query original display name
            var originalName = "Live_Wallpaper.mp4"
            try {
                contentResolver.query(videoUri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1 && cursor.moveToFirst()) {
                        val name = cursor.getString(nameIndex)
                        if (!name.isNullOrBlank()) {
                            originalName = name
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to resolve display name", e)
            }

            contentResolver.openInputStream(videoUri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            getVideoInfo(context, targetFile.absolutePath, originalName)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to copy video to internal storage", e)
            null
        }
    }

    /**
     * Inspects a video file and retrieves its metadata (duration, width, height, thumbnail).
     */
    fun getVideoInfo(context: Context, filePath: String, customTitle: String? = null): VideoInfo? {
        val file = File(filePath)
        if (!file.exists() || file.length() == 0L) return null

        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(filePath)
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val durationMs = durationStr?.toLongOrNull() ?: 0L
            val widthStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
            val width = widthStr?.toIntOrNull() ?: 1080
            val heightStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
            val height = heightStr?.toIntOrNull() ?: 1920
            val thumbnail = try {
                retriever.getFrameAtTime(500_000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            } catch (_: Exception) {
                null
            }

            val title = customTitle ?: file.nameWithoutExtension.replace('_', ' ')

            VideoInfo(
                filePath = filePath,
                title = title,
                durationMs = durationMs,
                width = width,
                height = height,
                sizeBytes = file.length(),
                thumbnail = thumbnail
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to retrieve video metadata for $filePath", e)
            VideoInfo(
                filePath = filePath,
                title = customTitle ?: file.name,
                durationMs = 0L,
                width = 1080,
                height = 1920,
                sizeBytes = file.length()
            )
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {}
        }
    }

    const val OCEAN_PRESET_FILENAME = "ocean_background.mp4"

    /**
     * Extracts the embedded ocean waves raw resource into the app's internal filesDir
     * so that it has a direct local filesystem path that MediaPlayer, VideoView, and WallpaperService
     * can reliably open without authority/package-name URI lookup errors.
     */
    fun getOrExtractOceanVideoFile(context: Context): File {
        val targetFile = File(context.filesDir, OCEAN_PRESET_FILENAME)
        val rawSize = try {
            context.resources.openRawResourceFd(com.example.R.raw.ocean_background)?.use { it.length } ?: 0L
        } catch (_: Exception) { 0L }

        // Re-extract if file doesn't exist, is old synthetic version (<1MB), or doesn't match raw resource size
        if (!targetFile.exists() || targetFile.length() < 1_000_000L || (rawSize > 0L && targetFile.length() != rawSize)) {
            try {
                context.resources.openRawResource(com.example.R.raw.ocean_background).use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to extract raw ocean video", e)
            }
        }
        return targetFile
    }

    /**
     * Returns a guaranteed local absolute file path for the ocean preset video.
     */
    fun getOceanVideoPath(context: Context): String {
        return getOrExtractOceanVideoFile(context).absolutePath
    }

    /**
     * Safely sets MediaPlayer data source supporting raw resources, direct files,
     * content URIs, and resource URIs with graceful fallbacks.
     */
    fun setupMediaPlayerDataSource(context: Context, mediaPlayer: MediaPlayer, videoPath: String?): Boolean {
        return try {
            mediaPlayer.reset()
            if (videoPath.isNullOrBlank() || videoPath.contains("ocean_background") || videoPath == "ocean_preset") {
                val oceanFile = getOrExtractOceanVideoFile(context)
                if (oceanFile.exists() && oceanFile.length() > 0) {
                    mediaPlayer.setDataSource(oceanFile.absolutePath)
                    return true
                }
                val afd = context.resources.openRawResourceFd(com.example.R.raw.ocean_background)
                if (afd != null) {
                    mediaPlayer.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                    return true
                }
            }

            if (videoPath != null && videoPath.startsWith("content://")) {
                mediaPlayer.setDataSource(context, Uri.parse(videoPath))
                return true
            }

            if (videoPath != null && videoPath.startsWith("android.resource://")) {
                val uri = if (videoPath.contains("com.example") && context.packageName != "com.example") {
                    Uri.parse(videoPath.replace("com.example", context.packageName))
                } else {
                    Uri.parse(videoPath)
                }
                try {
                    mediaPlayer.setDataSource(context, uri)
                    return true
                } catch (_: Exception) {
                    val afd = context.resources.openRawResourceFd(com.example.R.raw.ocean_background)
                    if (afd != null) {
                        mediaPlayer.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        afd.close()
                        return true
                    }
                }
            }

            if (videoPath != null) {
                val file = File(videoPath)
                if (file.exists() && file.length() > 0) {
                    mediaPlayer.setDataSource(videoPath)
                    return true
                }
            }

            // Fallback to ocean background
            val fallbackOcean = getOrExtractOceanVideoFile(context)
            if (fallbackOcean.exists()) {
                mediaPlayer.setDataSource(fallbackOcean.absolutePath)
                return true
            }
            false
        } catch (e: Exception) {
            Log.e(TAG, "Failed to setup MediaPlayer data source: $videoPath", e)
            try {
                mediaPlayer.reset()
                val afd = context.resources.openRawResourceFd(com.example.R.raw.ocean_background)
                if (afd != null) {
                    mediaPlayer.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                    return true
                }
            } catch (_: Exception) {}
            false
        }
    }

    /**
     * Checks if a custom video file is available in app internal storage or raw assets.
     */
    fun getExistingVideoInfo(context: Context): VideoInfo? {
        val internalFile = File(context.filesDir, TARGET_VIDEO_FILENAME)
        if (internalFile.exists() && internalFile.length() > 0L) {
            return getVideoInfo(context, internalFile.absolutePath)
        }
        return null
    }

    /**
     * Formats duration in mm:ss format.
     */
    fun formatDuration(durationMs: Long): String {
        val totalSec = durationMs / 1000
        val min = totalSec / 60
        val sec = totalSec % 60
        return String.format("%02d:%02d", min, sec)
    }

    /**
     * Formats file size in MB.
     */
    fun formatFileSize(bytes: Long): String {
        val mb = bytes.toDouble() / (1024.0 * 1024.0)
        return String.format("%.1f MB", mb)
    }
}
