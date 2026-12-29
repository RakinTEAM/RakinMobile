package com.rakin.rakinmobile.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.rakin.rakinmobile.data.WallpaperPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun WallpaperBackground(
    preset: WallpaperPreset,
    customUriString: String?,
    dimAmount: Float,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val customBitmap by produceState<ImageBitmap?>(initialValue = null, customUriString) {
        value = if (customUriString.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    val uri = Uri.parse(customUriString)
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap!!,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            ProceduralWallpaperCanvas(preset = preset)
        }

        // Measured readability scrim controlled by Wallpaper Dim slider
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (preset.isDark || customBitmap != null) {
                        Color.Black.copy(alpha = dimAmount.coerceIn(0f, 0.85f))
                    } else {
                        Color.White.copy(alpha = dimAmount.coerceIn(0f, 0.7f) * 0.5f)
                    }
                )
        )
    }
}

@Composable
fun ProceduralWallpaperCanvas(
    preset: WallpaperPreset,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.linearGradient(colors = preset.gradientColors))
    ) {
        val w = size.width
        val h = size.height

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    preset.accentGlow.copy(alpha = if (preset.isDark) 0.24f else 0.16f),
                    Color.Transparent
                ),
                center = Offset(w * 0.82f, h * 0.16f),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.82f, h * 0.16f)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    preset.accentGlow.copy(alpha = if (preset.isDark) 0.14f else 0.10f),
                    Color.Transparent
                ),
                center = Offset(w * 0.12f, h * 0.78f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.12f, h * 0.78f)
        )

        // Subtle architectural hairline rings
        drawCircle(
            color = if (preset.isDark) Color.White.copy(alpha = 0.045f) else Color.Black.copy(alpha = 0.04f),
            radius = w * 0.48f,
            center = Offset(w * 0.5f, h * 0.28f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
        )
    }
}
