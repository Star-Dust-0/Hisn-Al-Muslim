package com.waqfdev.hisn_almuslim.ui

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.animation.animateColorAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.waqfdev.hisn_almuslim.R
import com.waqfdev.hisn_almuslim.data.AccentPalette
import com.waqfdev.hisn_almuslim.data.AzkarTextAlign
import com.waqfdev.hisn_almuslim.data.CounterStyle
import com.waqfdev.hisn_almuslim.data.StartingList
import com.waqfdev.hisn_almuslim.data.AzkarFont
import com.waqfdev.hisn_almuslim.data.ThemeMode
import com.waqfdev.hisn_almuslim.data.UserSettings
import com.waqfdev.hisn_almuslim.notifications.ReminderScheduler
import com.waqfdev.hisn_almuslim.ui.theme.seedColor
import com.waqfdev.hisn_almuslim.ui.theme.toFontFamily
import java.util.Locale

private fun formatMinutes(minutes: Int): String =
    String.format(Locale.US, "%02d:%02d", minutes / 60, minutes % 60)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onFontChange: (AzkarFont) -> Unit,
    onTextSizeChange: (Float) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onAccentPaletteChange: (AccentPalette) -> Unit,
    onHapticsEnabledChange: (Boolean) -> Unit,
    onHapticsCounterChange: (Boolean) -> Unit,
    onHapticsCompletionChange: (Boolean) -> Unit,
    onHapticsUiChange: (Boolean) -> Unit,
    onBlurEnabledChange: (Boolean) -> Unit,
    onBlurRadiusChange: (Float) -> Unit,
    onOrnamentStyleChange: (Int) -> Unit,
    onRemindersChange: (Boolean) -> Unit,
    onMorningMinutesChange: (Int) -> Unit,
    onEveningMinutesChange: (Int) -> Unit,
    onShowFootnoteChange: (Boolean) -> Unit,
    onShowHarakatChange: (Boolean) -> Unit,
    onFootnoteSizeChange: (Float) -> Unit,
    onLineSpacingChange: (Float) -> Unit,
    onTextAlignChange: (AzkarTextAlign) -> Unit,
    onShowCounterChange: (Boolean) -> Unit,
    onCounterStyleChange: (CounterStyle) -> Unit,
    onShowRemainingCountChange: (Boolean) -> Unit,
    onTapEffectChange: (Boolean) -> Unit,
    onAutoNextChange: (Boolean) -> Unit,
    onShowNavigationButtonsChange: (Boolean) -> Unit,
    onVolumeButtonsChange: (Boolean) -> Unit,
    onUseArabicDigitsChange: (Boolean) -> Unit,
    onShareIncludeFootnoteChange: (Boolean) -> Unit,
    onStartingListChange: (StartingList) -> Unit,
    onSleepingReminderChange: (Boolean) -> Unit,
    onSleepingMinutesChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* If denied, reminders simply won't show; setting stays as chosen. */ }

    fun enableReminders(enabled: Boolean) {
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        onRemindersChange(enabled)
        if (enabled) {
            ReminderScheduler.schedule(
                context, settings.morningMinutes, settings.eveningMinutes
            )
        } else {
            ReminderScheduler.cancel(context)
        }
    }

    fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    fun pickTime(currentMinutes: Int, onPicked: (Int) -> Unit) {
        TimePickerDialog(
            context,
            { _, hour, minute -> onPicked(hour * 60 + minute) },
            currentMinutes / 60,
            currentMinutes % 60,
            true
        ).show()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.tab_settings),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        SettingsSection(title = stringResource(R.string.settings_appearance), icon = Icons.Filled.Palette) {
            Text(
                text = stringResource(R.string.settings_theme),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))
            SegmentedChoice(
                options = listOf(
                    ThemeMode.SYSTEM to stringResource(R.string.theme_system),
                    ThemeMode.LIGHT to stringResource(R.string.theme_light),
                    ThemeMode.DARK to stringResource(R.string.theme_dark)
                ),
                selected = settings.themeMode,
                onSelect = onThemeModeChange
            )
            Spacer(Modifier.height(8.dp))
            SwitchRow(
                title = stringResource(R.string.settings_dynamic_color),
                subtitle = stringResource(R.string.settings_dynamic_color_desc),
                checked = settings.dynamicColor,
                onCheckedChange = onDynamicColorChange
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.settings_accent_color),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(R.string.settings_accent_color_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            AccentPalettePicker(
                selected = settings.accentPalette,
                // Dimmed while dynamic color wins; tapping a color still
                // works and turns dynamic color off (see UserPreferences).
                dimmed = settings.dynamicColor,
                onSelect = onAccentPaletteChange
            )
            Spacer(Modifier.height(12.dp))
            SwitchRow(
                title = stringResource(R.string.settings_blur),
                subtitle = stringResource(
                    if (nativeBlurSupported) R.string.settings_blur_desc
                    else R.string.settings_blur_unsupported
                ),
                checked = settings.blurEnabled && nativeBlurSupported,
                enabled = nativeBlurSupported,
                onCheckedChange = onBlurEnabledChange
            )
            if (settings.blurEnabled && nativeBlurSupported) {
                SliderLabel(
                    stringResource(R.string.settings_blur_intensity),
                    formatNumber(settings.blurRadiusDp.toInt(), settings)
                )
                Slider(
                    value = settings.blurRadiusDp,
                    onValueChange = onBlurRadiusChange,
                    valueRange = 4f..32f,
                    steps = 13
                )
            }
        }

        SettingsSection(title = stringResource(R.string.settings_ornament), icon = Icons.Outlined.AutoAwesome) {
            OrnamentPicker(
                selected = settings.ornamentStyle,
                onSelect = onOrnamentStyleChange
            )
        }

        SettingsSection(title = stringResource(R.string.settings_reading), icon = Icons.Filled.MenuBook) {
            Text(
                text = stringResource(R.string.settings_font),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AzkarFont.entries.forEach { font ->
                    FilterChip(
                        selected = settings.font == font,
                        onClick = { onFontChange(font) },
                        label = {
                            Text(
                                text = font.displayName,
                                fontFamily = font.toFontFamily()
                            )
                        }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            SliderLabel(
                stringResource(R.string.settings_text_size),
                formatNumber(settings.textSizeSp.toInt(), settings)
            )
            Slider(
                value = settings.textSizeSp,
                onValueChange = onTextSizeChange,
                valueRange = 16f..40f,
                steps = 11
            )
            Text(
                text = displayText("بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ", settings),
                fontFamily = settings.font.toFontFamily(),
                fontSize = settings.textSizeSp.sp,
                lineHeight = (settings.textSizeSp * settings.lineSpacing).sp
            )
            Spacer(Modifier.height(8.dp))
            SwitchRow(
                title = stringResource(R.string.settings_show_harakat),
                subtitle = stringResource(R.string.settings_show_harakat_desc),
                checked = settings.showHarakat,
                onCheckedChange = onShowHarakatChange
            )
            SwitchRow(
                title = stringResource(R.string.settings_show_footnote),
                checked = settings.showFootnote,
                onCheckedChange = onShowFootnoteChange
            )
            if (settings.showFootnote) {
                SliderLabel(
                    stringResource(R.string.settings_footnote_size),
                    formatNumber(settings.footnoteSizeSp.toInt(), settings)
                )
                Slider(
                    value = settings.footnoteSizeSp,
                    onValueChange = onFootnoteSizeChange,
                    valueRange = 12f..24f,
                    steps = 11
                )
            }
            SliderLabel(
                stringResource(R.string.settings_line_spacing),
                String.format(Locale.US, "%.1f", settings.lineSpacing)
            )
            Slider(
                value = settings.lineSpacing,
                onValueChange = onLineSpacingChange,
                valueRange = 1.2f..2.2f,
                steps = 9
            )
            Text(
                text = stringResource(R.string.settings_text_align),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))
            SegmentedChoice(
                options = listOf(
                    AzkarTextAlign.START to stringResource(R.string.align_start),
                    AzkarTextAlign.CENTER to stringResource(R.string.align_center),
                    AzkarTextAlign.JUSTIFY to stringResource(R.string.align_justify)
                ),
                selected = settings.textAlign,
                onSelect = onTextAlignChange
            )
            Spacer(Modifier.height(8.dp))
            SwitchRow(
                title = stringResource(R.string.settings_keep_screen_on),
                checked = settings.keepScreenOn,
                onCheckedChange = onKeepScreenOnChange
            )
        }


        SettingsSection(title = stringResource(R.string.settings_counter), icon = Icons.Filled.TouchApp) {
            SwitchRow(
                title = stringResource(R.string.settings_show_counter),
                checked = settings.showCounter,
                onCheckedChange = onShowCounterChange
            )
            if (settings.showCounter) {
                Text(
                    text = stringResource(R.string.settings_counter_style),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(8.dp))
                SegmentedChoice(
                    options = listOf(
                        CounterStyle.CIRCULAR to stringResource(R.string.counter_circular),
                        CounterStyle.LINEAR to stringResource(R.string.counter_linear),
                        CounterStyle.NUMBER to stringResource(R.string.counter_number)
                    ),
                    selected = settings.counterStyle,
                    onSelect = onCounterStyleChange
                )
                SwitchRow(
                    title = stringResource(R.string.settings_show_remaining),
                    subtitle = stringResource(R.string.settings_show_remaining_desc),
                    checked = settings.showRemainingCount,
                    onCheckedChange = onShowRemainingCountChange
                )
            }
            SwitchRow(
                title = stringResource(R.string.settings_tap_effect),
                subtitle = stringResource(R.string.settings_tap_effect_desc),
                checked = settings.tapEffect,
                onCheckedChange = onTapEffectChange
            )
            SwitchRow(
                title = stringResource(R.string.settings_auto_next),
                subtitle = stringResource(R.string.settings_auto_next_desc),
                checked = settings.autoNext,
                onCheckedChange = onAutoNextChange
            )
        }

        SettingsSection(title = stringResource(R.string.settings_haptics), icon = Icons.Filled.Vibration) {
            SwitchRow(
                title = stringResource(R.string.settings_haptics_master),
                checked = settings.hapticsEnabled,
                onCheckedChange = onHapticsEnabledChange
            )
            SwitchRow(
                title = stringResource(R.string.settings_haptics_counter),
                subtitle = stringResource(R.string.settings_haptics_counter_desc),
                checked = settings.hapticsCounter,
                enabled = settings.hapticsEnabled,
                onCheckedChange = onHapticsCounterChange
            )
            SwitchRow(
                title = stringResource(R.string.settings_haptics_completion),
                subtitle = stringResource(R.string.settings_haptics_completion_desc),
                checked = settings.hapticsCompletion,
                enabled = settings.hapticsEnabled,
                onCheckedChange = onHapticsCompletionChange
            )
            SwitchRow(
                title = stringResource(R.string.settings_haptics_ui),
                subtitle = stringResource(R.string.settings_haptics_ui_desc),
                checked = settings.hapticsUi,
                enabled = settings.hapticsEnabled,
                onCheckedChange = onHapticsUiChange
            )
        }

        SettingsSection(title = stringResource(R.string.settings_notifications), icon = Icons.Filled.Notifications) {
            SwitchRow(
                title = stringResource(R.string.settings_reminders),
                checked = settings.remindersEnabled,
                onCheckedChange = { enableReminders(it) }
            )
            if (settings.remindersEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.settings_morning_time),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalButton(onClick = {
                        pickTime(settings.morningMinutes) { minutes ->
                            onMorningMinutesChange(minutes)
                            ReminderScheduler.schedule(
                                context, minutes, settings.eveningMinutes
                            )
                        }
                    }) {
                        Icon(Icons.Filled.Schedule, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text(formatMinutes(settings.morningMinutes))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.settings_evening_time),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalButton(onClick = {
                        pickTime(settings.eveningMinutes) { minutes ->
                            onEveningMinutesChange(minutes)
                            ReminderScheduler.schedule(
                                context, settings.morningMinutes, minutes
                            )
                        }
                    }) {
                        Icon(Icons.Filled.Schedule, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text(formatMinutes(settings.eveningMinutes))
                    }
                }
            }
            SwitchRow(
                title = stringResource(R.string.settings_sleeping_reminder),
                checked = settings.sleepingReminderEnabled,
                onCheckedChange = { enabled ->
                    if (enabled) requestNotificationPermissionIfNeeded()
                    onSleepingReminderChange(enabled)
                    if (enabled) {
                        ReminderScheduler.scheduleSleeping(
                            context, settings.sleepingMinutes
                        )
                    } else {
                        ReminderScheduler.cancelSleeping(context)
                    }
                }
            )
            if (settings.sleepingReminderEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.settings_sleeping_time),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalButton(onClick = {
                        pickTime(settings.sleepingMinutes) { minutes ->
                            onSleepingMinutesChange(minutes)
                            ReminderScheduler.scheduleSleeping(context, minutes)
                        }
                    }) {
                        Icon(Icons.Filled.Schedule, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text(formatMinutes(settings.sleepingMinutes))
                    }
                }
            }
        }

        SettingsSection(title = stringResource(R.string.settings_other), icon = Icons.Filled.Tune) {
            Text(
                text = stringResource(R.string.settings_starting_list),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))
            SegmentedChoice(
                options = listOf(
                    StartingList.AZKAR to stringResource(R.string.tab_azkar),
                    StartingList.FAVORITES to stringResource(R.string.tab_favorites),
                    StartingList.TASBEEH to stringResource(R.string.tab_tasbeeh)
                ),
                selected = settings.startingList,
                onSelect = onStartingListChange
            )
            Spacer(Modifier.height(8.dp))
            SwitchRow(
                title = stringResource(R.string.settings_arabic_digits),
                subtitle = stringResource(R.string.settings_arabic_digits_desc),
                checked = settings.useArabicDigits,
                onCheckedChange = onUseArabicDigitsChange
            )
            SwitchRow(
                title = stringResource(R.string.settings_share_footnote),
                subtitle = stringResource(R.string.settings_share_footnote_desc),
                checked = settings.shareIncludeFootnote,
                onCheckedChange = onShareIncludeFootnoteChange
            )
            SwitchRow(
                title = stringResource(R.string.settings_nav_buttons),
                subtitle = stringResource(R.string.settings_nav_buttons_desc),
                checked = settings.showNavigationButtons,
                onCheckedChange = onShowNavigationButtonsChange
            )
            SwitchRow(
                title = stringResource(R.string.settings_volume_buttons),
                subtitle = stringResource(R.string.settings_volume_buttons_desc),
                checked = settings.volumeButtons,
                onCheckedChange = onVolumeButtonsChange
            )
        }

        SettingsSection(title = stringResource(R.string.about), icon = Icons.Filled.Info) {
            Text(
                text = stringResource(R.string.about_text),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * M3 settings section: tonal surfaceContainerLow card, section header
 * with a leading icon in primary, titleMedium label.
 */
@Composable
private fun SettingsSection(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.size(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

/** Single-choice M3 segmented button row for 2-4 mutually exclusive options. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> SegmentedChoice(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, (value, label) ->
            SegmentedButton(
                selected = value == selected,
                onClick = { onSelect(value) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = options.size
                ),
                icon = {
                    if (value == selected) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(SegmentedButtonDefaults.IconSize)
                        )
                    }
                },
                label = { Text(label, maxLines = 1) }
            )
        }
    }
}

/** Slider label row: title on one side, current value in primary. */
@Composable
private fun SliderLabel(title: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

/**
 * M3 settings switch row: whole row toggles (48dp+ touch target),
 * headline bodyLarge + supporting bodyMedium, switch with check thumb.
 */
@Composable
private fun SwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 8.dp)
            .alpha(if (enabled) 1f else 0.45f),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.size(16.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            thumbContent = if (checked) {
                {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccentPalettePicker(
    selected: AccentPalette,
    dimmed: Boolean,
    onSelect: (AccentPalette) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.alpha(if (dimmed) 0.45f else 1f)
    ) {
        AccentPalette.entries.forEach { palette ->
            val isSelected = palette == selected
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(palette.seedColor())
                        .then(
                            if (isSelected) {
                                Modifier.border(
                                    width = 3.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clickable { onSelect(palette) },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = palette.displayName,
                            tint = Color.White
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = palette.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Ornament style picker like Mohamed's reference screenshot: a 3x3 grid
 * of rounded-square pattern tiles (styles 1,2,بدون / 3,4,5 / 6,7,8),
 * each with a live gray mini-preview; the selected tile gets a primary
 * border. Forced LTR so the grid order matches the reference exactly.
 */
@Composable
private fun OrnamentPicker(
    selected: Int,
    onSelect: (Int) -> Unit
) {
    val rows = listOf(
        listOf(1, 2, 0),
        listOf(3, 4, 5),
        listOf(6, 7, 8)
    )
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { style ->
                        OrnamentTile(
                            style = style,
                            isSelected = style == selected,
                            onClick = { onSelect(style) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrnamentTile(
    style: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = MaterialTheme.shapes.large
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.outlineVariant,
        label = "ornamentTileBorder"
    )
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = borderColor,
                shape = shape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (style == 0) {
            Text(
                text = stringResource(R.string.ornament_none),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            OrnamentPreview(style = style, modifier = Modifier.fillMaxSize())
        }
    }
}
