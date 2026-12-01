package com.minimal.launcher.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import java.io.File
import java.io.FileOutputStream

enum class LauncherWallpaper(
    val id: String,
    val title: String,
    val subtitle: String
) {
    SYSTEM("system", "Device Wallpaper", "Uses your current Android wallpaper"),
    CUSTOM_IMAGE("custom_image", "Custom Image", "Pick any photo or wallpaper from your phone"),
    PURE_BLACK("pure_black", "Pure Black", "True AMOLED black without wallpaper");

    companion object {
        fun fromId(id: String?): LauncherWallpaper =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

object WallpaperStorage {
    private const val FILE_NAME = "custom_wallpaper.jpg"

    fun customWallpaperFile(context: Context): File = File(context.filesDir, FILE_NAME)

    fun hasCustomWallpaper(context: Context): Boolean = customWallpaperFile(context).exists()

    fun saveFromUri(context: Context, uri: Uri): Boolean {
        return try {
            val target = customWallpaperFile(context)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(target).use { output ->
                    input.copyTo(output)
                }
            } ?: return false
            true
        } catch (_: Exception) {
            false
        }
    }

    fun loadCustomBitmap(context: Context): ImageBitmap? {
        val file = customWallpaperFile(context)
        if (!file.exists()) return null
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
            val sampleSize = if (maxDim > 2160) (maxDim / 1440).coerceAtLeast(1) else 1
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    fun createSystemWallpaperPickerIntent(): Intent =
        Intent(Intent.ACTION_SET_WALLPAPER)
}

@Composable
fun WallpaperBackground(
    wallpaper: LauncherWallpaper,
    revision: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    when (wallpaper) {
        LauncherWallpaper.SYSTEM -> {
            // Transparent window lets Android's real system/live wallpaper show through;
            // light scrim keeps white text legible on bright wallpapers.
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
            )
        }

        LauncherWallpaper.CUSTOM_IMAGE -> {
            val bitmap = remember(wallpaper, revision) {
                WallpaperStorage.loadCustomBitmap(context)
            }
            if (bitmap != null) {
                Box(modifier = modifier.fillMaxSize()) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = "Custom Wallpaper",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.30f))
                    )
                }
            } else {
                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f))
                )
            }
        }

        LauncherWallpaper.PURE_BLACK -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color(0xFF000000))
            )
        }
    }
}
