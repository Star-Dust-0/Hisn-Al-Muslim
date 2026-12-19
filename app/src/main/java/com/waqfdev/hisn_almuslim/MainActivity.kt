package com.waqfdev.hisn_almuslim

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.waqfdev.hisn_almuslim.data.UserPreferences
import com.waqfdev.hisn_almuslim.data.ThemeMode
import com.waqfdev.hisn_almuslim.data.UserSettings
import com.waqfdev.hisn_almuslim.notifications.ReminderScheduler
import com.waqfdev.hisn_almuslim.ui.HisnApp
import com.waqfdev.hisn_almuslim.ui.ReaderVolumeKeys
import com.waqfdev.hisn_almuslim.ui.theme.HisnAlMuslimTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Reminder notifications open morning ("27.1") / evening ("27.2") /
        // sleeping ("28", أذكار النوم) azkar.
        val openCategoryId = when (intent?.getStringExtra(ReminderScheduler.EXTRA_KIND)) {
            ReminderScheduler.KIND_MORNING -> "27.1"
            ReminderScheduler.KIND_EVENING -> "27.2"
            ReminderScheduler.KIND_SLEEPING -> "28"
            else -> null
        }

        val preferences = UserPreferences(applicationContext)
        setContent {
            val settings by preferences.settings
                .collectAsStateWithLifecycle(initialValue = UserSettings())
            // Status/navigation bar icon contrast follows the APP theme,
            // not just the system theme (edge-to-edge transparent bars).
            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            val view = LocalView.current
            SideEffect {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
            HisnAlMuslimTheme(
                themeMode = settings.themeMode,
                dynamicColor = settings.dynamicColor,
                accentPalette = settings.accentPalette
            ) {
                // Arabic-first app: force RTL layout.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        HisnApp(openCategoryId = openCategoryId)
                    }
                }
            }
        }
    }

    /**
     * Volume buttons turn reader pages when that setting is on and the
     * reader is open (it registers a handler in ReaderVolumeKeys);
     * otherwise keys behave normally.
     */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP ->
                    if (ReaderVolumeKeys.handle(next = true)) return true
                KeyEvent.KEYCODE_VOLUME_DOWN ->
                    if (ReaderVolumeKeys.handle(next = false)) return true
            }
        }
        return super.dispatchKeyEvent(event)
    }
}
