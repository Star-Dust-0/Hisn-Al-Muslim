package com.waqfdev.hisn_almuslim.ui

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.waqfdev.hisn_almuslim.data.UserSettings

/** True when the platform supports native RenderEffect blur (API 31+). */
val nativeBlurSupported: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/**
 * Native Android blur via [RenderEffect.createBlurEffect] (API 31+),
 * applied through a graphics layer. Below API 31, or when disabled,
 * this is a no-op and the content renders sharp.
 *
 * Only ever apply this to decorative/background layers, never to text.
 */
fun Modifier.nativeBlur(enabled: Boolean, radiusDp: Float): Modifier {
    if (!enabled || !nativeBlurSupported || radiusDp <= 0f) return this
    return this.graphicsLayer {
        val radiusPx = radiusDp * density
        renderEffect = RenderEffect
            .createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP)
            .asComposeRenderEffect()
    }
}

/**
 * Soft, blurred color wash behind the app content: two large tinted
 * circles blurred with the native RenderEffect. Translucent bars and
 * cards on top of it get a frosted-glass look. When blur is off or
 * unsupported, the circles are simply not drawn.
 */
@Composable
fun BlurredBackdrop(settings: UserSettings, modifier: Modifier = Modifier) {
    if (!settings.blurEnabled || !nativeBlurSupported) return
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    // Blur the whole full-screen layer (not each circle) so the blur is
    // not clipped to a circle's bounds, which left hard rectangular edges.
    Box(
        modifier = modifier
            .fillMaxSize()
            .nativeBlur(enabled = true, radiusDp = settings.blurRadiusDp)
    ) {
        Box(
            modifier = Modifier
                .offset(x = (-90).dp, y = (-70).dp)
                .size(300.dp)
                .background(primary.copy(alpha = 0.22f), CircleShape)
        )
        Box(
            modifier = Modifier
                .offset(x = 220.dp, y = 520.dp)
                .size(340.dp)
                .background(secondary.copy(alpha = 0.18f), CircleShape)
        )
    }
}
