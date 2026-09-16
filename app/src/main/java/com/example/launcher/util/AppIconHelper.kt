package com.example.launcher.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

object AppIconHelper {
    private val iconCache = mutableMapOf<String, ImageBitmap>()

    fun getIconImageBitmap(packageName: String, drawable: Drawable?): ImageBitmap? {
        if (drawable == null) return null
        iconCache[packageName]?.let { return it }

        return try {
            val bitmap = if (drawable is BitmapDrawable && drawable.bitmap != null) {
                drawable.bitmap
            } else {
                val w = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 128
                val h = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 128
                val bmp = Bitmap.createBitmap(
                    w.coerceIn(48, 256),
                    h.coerceIn(48, 256),
                    Bitmap.Config.ARGB_8888
                )
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                bmp
            }
            val imgBitmap = bitmap.asImageBitmap()
            iconCache[packageName] = imgBitmap
            imgBitmap
        } catch (_: Throwable) {
            null
        }
    }
}
