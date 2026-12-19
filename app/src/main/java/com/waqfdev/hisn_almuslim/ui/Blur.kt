package com.waqfdev.hisn_almuslim.ui

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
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
 * No decorative backdrop: Mohamed reviewed the blurred color-glow
 * background on 2026-12-19 and rejected it ("شكله وحش"), so the app
 * background stays clean. Native blur now only frosts the bars
 * (translucent surface over scrolling content). Kept as a no-op
 * composable so call sites stay unchanged.
 */
@Composable
fun BlurredBackdrop(settings: UserSettings, modifier: Modifier = Modifier) {
    // Intentionally empty.
}
