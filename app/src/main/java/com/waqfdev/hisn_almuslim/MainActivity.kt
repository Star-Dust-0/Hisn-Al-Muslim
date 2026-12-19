package com.waqfdev.hisn_almuslim

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.waqfdev.hisn_almuslim.data.UserPreferences
import com.waqfdev.hisn_almuslim.data.UserSettings
import com.waqfdev.hisn_almuslim.notifications.ReminderScheduler
import com.waqfdev.hisn_almuslim.ui.HisnApp
import com.waqfdev.hisn_almuslim.ui.theme.HisnAlMuslimTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Reminder notifications open morning ("27.1") / evening ("27.2") azkar.
        val openCategoryId = when (intent?.getStringExtra(ReminderScheduler.EXTRA_KIND)) {
            ReminderScheduler.KIND_MORNING -> "27.1"
            ReminderScheduler.KIND_EVENING -> "27.2"
            else -> null
        }

        val preferences = UserPreferences(applicationContext)
        setContent {
            val settings by preferences.settings
                .collectAsStateWithLifecycle(initialValue = UserSettings())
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
}
