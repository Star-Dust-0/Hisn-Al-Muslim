package com.waqfdev.hisn_almuslim.ui

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer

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
