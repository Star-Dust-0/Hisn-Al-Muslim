package com.waqfdev.hisn_almuslim.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.waqfdev.hisn_almuslim.R
import com.waqfdev.hisn_almuslim.data.AzkarCategory
import com.waqfdev.hisn_almuslim.data.AzkarParser
import com.waqfdev.hisn_almuslim.data.UserPreferences
import com.waqfdev.hisn_almuslim.data.StartingList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Material 3 navigation bar: filled icon + secondaryContainer indicator
// pill when selected, outlined icon when not.
private enum class Tab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    AZKAR(R.string.tab_azkar, Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    FAVORITES(R.string.tab_favorites, Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
    TASBEEH(R.string.tab_tasbeeh, Icons.Filled.TouchApp, Icons.Outlined.TouchApp),
    SETTINGS(R.string.tab_settings, Icons.Filled.Settings, Icons.Outlined.Settings)
}

/**
 * Root composable. Navigation is simple state (no navigation library):
 * a bottom bar for the four tabs, and the reader shown full-screen
 * when a category is open.
 *
 * @param openCategoryId category to open on launch (from a reminder
 *        notification: "27.1" morning, "27.2" evening), or null.
 */
@Composable
fun HisnApp(openCategoryId: String? = null) {
    val context = LocalContext.current
    val preferences = remember { UserPreferences(context.applicationContext) }
    val scope = rememberCoroutineScope()

    val loadedSettings by preferences.settings
        .collectAsStateWithLifecycle(initialValue = null)
    val bookmarks by preferences.bookmarks
        .collectAsStateWithLifecycle(initialValue = emptySet())
    val recents by preferences.recents
        .collectAsStateWithLifecycle(initialValue = emptyList())

    var categories by remember { mutableStateOf<List<AzkarCategory>?>(null) }
    var selectedTab by remember { mutableStateOf(Tab.AZKAR) }
    var openCategory by remember { mutableStateOf<AzkarCategory?>(null) }
    var startingListApplied by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val loaded = withContext(Dispatchers.IO) {
            AzkarParser.parse(context.applicationContext)
        }
        categories = loaded
        if (openCategoryId != null) {
            openCategory = loaded.firstOrNull { it.id == openCategoryId }
        }
    }

    val settings = loadedSettings
    val loadedCategories = categories
    if (loadedCategories == null || settings == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(trackColor = MaterialTheme.colorScheme.surfaceContainerHighest)
        }
        return
    }

    val haptics = rememberAppHaptics(settings)

    // Starting list: applied once, when real settings first load.
    LaunchedEffect(settings.startingList) {
        if (!startingListApplied) {
            startingListApplied = true
            selectedTab = when (settings.startingList) {
                StartingList.AZKAR -> Tab.AZKAR
                StartingList.FAVORITES -> Tab.FAVORITES
                StartingList.TASBEEH -> Tab.TASBEEH
            }
        }
    }

    fun open(category: AzkarCategory) {
        openCategory = category
        scope.launch { preferences.markRecent(category.id) }
    }

    val currentCategory = openCategory
    if (currentCategory != null) {
        ReaderScreen(
            category = currentCategory,
            settings = settings,
            isBookmarked = currentCategory.id in bookmarks,
            onToggleBookmark = {
                haptics.uiTap()
                scope.launch { preferences.toggleBookmark(currentCategory.id) }
            },
            onTextSizeChange = { size ->
                scope.launch { preferences.setTextSize(size) }
            },
            onBack = { openCategory = null },
            onNextCategory = loadedCategories
                .getOrNull(loadedCategories.indexOf(currentCategory) + 1)
                ?.let { next -> { open(next) } },
            onPreviousCategory = loadedCategories
                .getOrNull(loadedCategories.indexOf(currentCategory) - 1)
                ?.let { previous -> { open(previous) } }
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CornerDecoration(settings.ornamentStyle)
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            bottomBar = {
                NavigationBar(
                    // M3 navigation bar container is surfaceContainer.
                    containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(
                        alpha = if (settings.blurEnabled && nativeBlurSupported) 0.72f else 1f
                    )
                ) {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = {
                                if (selectedTab != tab) haptics.uiTap()
                                selectedTab = tab
                            },
                        icon = {
                            Icon(
                                imageVector = if (selectedTab == tab) {
                                    tab.selectedIcon
                                } else {
                                    tab.unselectedIcon
                                },
                                contentDescription = stringResource(tab.labelRes)
                            )
                        },
                            label = { Text(stringResource(tab.labelRes)) }
                        )
                    }
                }
            }
        ) { padding ->
        val contentModifier = Modifier.padding(padding)
        when (selectedTab) {
            Tab.AZKAR -> HomeScreen(
                categories = loadedCategories,
                bookmarks = bookmarks,
                recents = recents,
                settings = settings,
                onOpenCategory = { open(it) },
                onToggleBookmark = { id ->
                    haptics.uiTap()
                    scope.launch { preferences.toggleBookmark(id) }
                },
                modifier = contentModifier
            )
            Tab.FAVORITES -> FavoritesScreen(
                categories = loadedCategories,
                bookmarks = bookmarks,
                settings = settings,
                onOpenCategory = { open(it) },
                onToggleBookmark = { id ->
                    haptics.uiTap()
                    scope.launch { preferences.toggleBookmark(id) }
                },
                modifier = contentModifier
            )
            Tab.TASBEEH -> TasbeehScreen(
                settings = settings,
                modifier = contentModifier
            )
            Tab.SETTINGS -> SettingsScreen(
                settings = settings,
                onThemeModeChange = { scope.launch { preferences.setThemeMode(it) } },
                onDynamicColorChange = {
                    scope.launch { preferences.setDynamicColor(it) }
                },
                onFontChange = { scope.launch { preferences.setFont(it) } },
                onTextSizeChange = { scope.launch { preferences.setTextSize(it) } },
                onKeepScreenOnChange = {
                    scope.launch { preferences.setKeepScreenOn(it) }
                },
                onAccentPaletteChange = {
                    haptics.uiTap()
                    scope.launch { preferences.setAccentPalette(it) }
                },
                onHapticsEnabledChange = {
                    scope.launch { preferences.setHapticsEnabled(it) }
                },
                onHapticsCounterChange = {
                    scope.launch { preferences.setHapticsCounter(it) }
                },
                onHapticsCompletionChange = {
                    scope.launch { preferences.setHapticsCompletion(it) }
                },
                onHapticsUiChange = {
                    scope.launch { preferences.setHapticsUi(it) }
                },
                onBlurEnabledChange = {
                    scope.launch { preferences.setBlurEnabled(it) }
                },
                onBlurRadiusChange = {
                    scope.launch { preferences.setBlurRadius(it) }
                },
                onOrnamentStyleChange = {
                    haptics.uiTap()
                    scope.launch { preferences.setOrnamentStyle(it) }
                },
                onRemindersChange = {
                    scope.launch { preferences.setRemindersEnabled(it) }
                },
                onMorningMinutesChange = {
                    scope.launch { preferences.setMorningMinutes(it) }
                },
                onEveningMinutesChange = {
                    scope.launch { preferences.setEveningMinutes(it) }
                },
                onShowFootnoteChange = {
                    scope.launch { preferences.setShowFootnote(it) }
                },
                onShowHarakatChange = {
                    scope.launch { preferences.setShowHarakat(it) }
                },
                onFootnoteSizeChange = {
                    scope.launch { preferences.setFootnoteSize(it) }
                },
                onLineSpacingChange = {
                    scope.launch { preferences.setLineSpacing(it) }
                },
                onTextAlignChange = {
                    scope.launch { preferences.setTextAlign(it) }
                },
                onShowCounterChange = {
                    scope.launch { preferences.setShowCounter(it) }
                },
                onCounterStyleChange = {
                    scope.launch { preferences.setCounterStyle(it) }
                },
                onShowRemainingCountChange = {
                    scope.launch { preferences.setShowRemainingCount(it) }
                },
                onTapEffectChange = {
                    scope.launch { preferences.setTapEffect(it) }
                },
                onAutoNextChange = {
                    scope.launch { preferences.setAutoNext(it) }
                },
                onShowNavigationButtonsChange = {
                    scope.launch { preferences.setShowNavigationButtons(it) }
                },
                onVolumeButtonsChange = {
                    scope.launch { preferences.setVolumeButtons(it) }
                },
                onUseArabicDigitsChange = {
                    scope.launch { preferences.setUseArabicDigits(it) }
                },
                onShareIncludeFootnoteChange = {
                    scope.launch { preferences.setShareIncludeFootnote(it) }
                },
                onStartingListChange = {
                    scope.launch { preferences.setStartingList(it) }
                },
                onSleepingReminderChange = {
                    scope.launch { preferences.setSleepingReminderEnabled(it) }
                },
                onSleepingMinutesChange = {
                    scope.launch { preferences.setSleepingMinutes(it) }
                },
                modifier = contentModifier
            )
        }
    }
    }
}

