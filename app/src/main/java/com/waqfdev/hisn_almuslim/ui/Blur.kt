package com.waqfdev.hisn_almuslim.ui

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.waqfdev.hisn_almuslim.R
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

/**
 * The original app's arabesque ornament (deco_window) anchored to the
 * bottom-left corner, like decoration_bottom_left_view in the 2016 app.
 * Mohamed rejected a blurred color-glow background on 2026-12-19 and
 * asked for this corner decoration instead. Tinted with the theme's
 * primary color at low alpha so it follows the chosen palette.
 */
@Composable
fun CornerDecoration(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.deco_window),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            colorFilter = ColorFilter.tint(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            ),
            modifier = Modifier
                .align(AbsoluteAlignment.BottomLeft)
                .fillMaxWidth(0.92f)
        )
    }
}
