package com.waqfdev.hisn_almuslim.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import com.waqfdev.hisn_almuslim.data.UserSettings

/**
 * Central haptics, gated by the user's switches:
 * master ([UserSettings.hapticsEnabled]) plus one switch per event kind.
 * Light taps go through Compose [HapticFeedback]; the stronger completion
 * pattern uses the platform [Vibrator] directly.
 */
class AppHaptics(
    private val settings: UserSettings,
    private val feedback: HapticFeedback,
    private val context: Context
) {
    /** Light tick for each counter tap (reader + tasbeeh). */
    fun counterTap() {
        if (settings.hapticsEnabled && settings.hapticsCounter) {
            feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    /** Stronger double-pulse when a count or tasbeeh goal completes. */
    fun completion() {
        if (!settings.hapticsEnabled || !settings.hapticsCompletion) return
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                ?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        // createWaveform is API 26+, which is our minSdk.
        vibrator?.vibrate(
            VibrationEffect.createWaveform(
                longArrayOf(0, 60, 50, 130),
                intArrayOf(0, 160, 0, 255),
                -1
            )
        )
    }

    /** Subtle tick for UI interactions (tabs, bookmarks, chips). */
    fun uiTap() {
        if (settings.hapticsEnabled && settings.hapticsUi) {
            feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }
}

@Composable
fun rememberAppHaptics(settings: UserSettings): AppHaptics {
    val feedback = LocalHapticFeedback.current
    val context = LocalContext.current
    return remember(settings, feedback, context) {
        AppHaptics(settings, feedback, context.applicationContext)
    }
}
