package com.waqfdev.hisn_almuslim.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waqfdev.hisn_almuslim.R
import com.waqfdev.hisn_almuslim.data.AzkarCategory
import com.waqfdev.hisn_almuslim.data.AzkarItem
import com.waqfdev.hisn_almuslim.data.AzkarTextAlign
import com.waqfdev.hisn_almuslim.data.CounterStyle
import com.waqfdev.hisn_almuslim.data.UserSettings
import com.waqfdev.hisn_almuslim.ui.theme.toFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, null))
}

private fun copyText(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("hisn_almuslim", text))
}

private fun shareItemText(item: AzkarItem, settings: UserSettings): String =
    buildString {
        append(displayText(item.text, settings))
        if (settings.shareIncludeFootnote && item.footnote.isNotBlank()) {
            appendLine()
            appendLine()
            append(displayFootnote(item.footnote, settings))
        }
    }

/**
 * Reader: one azkar item per full-screen page in a [HorizontalPager]
 * (horizontal paging, not a vertical list), a Material 3 progress bar
 * under the top bar, and a prominent filled Material "tap to count"
 * button fixed at the bottom. In RTL the pager lays pages out
 * right-to-left automatically: page 0 is shown first, swiping moves
 * to item+1, and animateScrollToPage uses logical indices.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    category: AzkarCategory,
    settings: UserSettings,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onTextSizeChange: (Float) -> Unit,
    onBack: () -> Unit,
    onNextCategory: (() -> Unit)? = null,
    onPreviousCategory: (() -> Unit)? = null
) {
    // Fresh pager + counts for every category (auto-next swaps category
    // in place, so state must not leak across categories).
    key(category.id) {
        ReaderPager(
            category = category,
            settings = settings,
            isBookmarked = isBookmarked,
            onToggleBookmark = onToggleBookmark,
            onTextSizeChange = onTextSizeChange,
            onBack = onBack,
            onNextCategory = onNextCategory,
            onPreviousCategory = onPreviousCategory
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderPager(
    category: AzkarCategory,
    settings: UserSettings,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onTextSizeChange: (Float) -> Unit,
    onBack: () -> Unit,
    onNextCategory: (() -> Unit)?,
    onPreviousCategory: (() -> Unit)?
) {
    val context = LocalContext.current
    val haptics = rememberAppHaptics(settings)
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    // Remaining taps per item index; absent = not started yet.
    val remaining = remember { mutableStateMapOf<Int, Int>() }
    val pageCount = category.items.size
    val pagerState = rememberPagerState(initialPage = 0) { pageCount }
    val currentPage = pagerState.currentPage.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
    val currentItem = category.items.getOrNull(currentPage)

    fun remainingOf(index: Int): Int =
        remaining[index] ?: category.items[index].count

    // Overall progress: count-based (taps done / total taps) while the
    // counter is shown; page-based when the counter is hidden.
    val totalTaps = category.items.sumOf { it.count }
    val doneTaps = category.items.indices.sumOf {
        (category.items[it].count - remainingOf(it)).coerceAtLeast(0)
    }
    val overallProgress = when {
        pageCount == 0 -> 0f
        settings.showCounter && totalTaps > 0 -> doneTaps.toFloat() / totalTaps
        else -> (currentPage + 1).toFloat() / pageCount
    }

    fun goToPage(index: Int) {
        if (index in 0 until pageCount) {
            scope.launch { pagerState.animateScrollToPage(index) }
        }
    }

    fun countTap(index: Int) {
        if (!settings.showCounter) return
        val left = remainingOf(index)
        if (left <= 0) return
        val newLeft = left - 1
        remaining[index] = newLeft
        if (newLeft > 0) {
            haptics.counterTap()
            return
        }
        haptics.completion()
        val allDone = category.items.indices.all { remainingOf(it) == 0 }
        if (allDone) {
            if (settings.autoNext && onNextCategory != null) {
                // Whole category finished: advance after a short pause
                // so the completed state is visible first.
                scope.launch {
                    delay(700)
                    onNextCategory.invoke()
                }
            }
        } else {
            // Auto-advance to the next unfinished page (wrapping around
            // if the user finished a later page first).
            val next = ((index + 1) until pageCount).firstOrNull { remainingOf(it) > 0 }
                ?: (0 until index).firstOrNull { remainingOf(it) > 0 }
            if (next != null) {
                scope.launch {
                    delay(400)
                    pagerState.animateScrollToPage(next)
                }
            }
        }
    }

    BackHandler(onBack = onBack)

    // Volume buttons turn pager pages while the reader is open and the
    // setting is on; consumed only then.
    DisposableEffect(settings.volumeButtons, pageCount) {
        if (settings.volumeButtons) {
            ReaderVolumeKeys.register { next ->
                val target = if (next) pagerState.currentPage + 1
                else pagerState.currentPage - 1
                if (target in 0 until pageCount) {
                    scope.launch { pagerState.animateScrollToPage(target) }
                }
                true
            }
        }
        onDispose { ReaderVolumeKeys.unregister() }
    }

    DisposableEffect(settings.keepScreenOn) {
        val window = (view.context as? android.app.Activity)?.window
        if (settings.keepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CornerDecoration(settings.ornamentStyle)
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column {
                    TopAppBar(
                        title = {
                            Text(
                                text = displayText(category.title, settings),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.back)
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = {
                                onTextSizeChange(
                                    (settings.textSizeSp - 2f).coerceAtLeast(16f)
                                )
                            }) {
                                Icon(Icons.Filled.TextDecrease, contentDescription = stringResource(R.string.settings_text_size))
                            }
                            IconButton(onClick = {
                                onTextSizeChange(
                                    (settings.textSizeSp + 2f).coerceAtMost(40f)
                                )
                            }) {
                                Icon(Icons.Filled.TextIncrease, contentDescription = stringResource(R.string.settings_text_size))
                            }
                            IconButton(onClick = onToggleBookmark) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Filled.Bookmark
                                    else Icons.Outlined.BookmarkBorder,
                                    contentDescription = stringResource(R.string.bookmark)
                                )
                            }
                            IconButton(onClick = {
                                val full = buildString {
                                    appendLine(displayText(category.title, settings))
                                    appendLine()
                                    category.items.forEach { item ->
                                        appendLine(displayText(item.text, settings))
                                        if (settings.shareIncludeFootnote &&
                                            item.footnote.isNotBlank()
                                        ) {
                                            appendLine(
                                                displayFootnote(item.footnote, settings)
                                            )
                                        }
                                        appendLine()
                                    }
                                }
                                shareText(context, full)
                            }) {
                                Icon(
                                    Icons.Filled.Share,
                                    contentDescription = stringResource(R.string.share)
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(
                                alpha = if (settings.blurEnabled && nativeBlurSupported) {
                                    0.72f
                                } else {
                                    1f
                                }
                            )
                        )
                    )
                    if (pageCount > 0) {
                        LinearProgressIndicator(
                            progress = { overallProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp),
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "\u202A" + formatNumber(currentPage + 1, settings) +
                                    " / " + formatNumber(pageCount, settings) + "\u202C",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (settings.showCounter && totalTaps > 0) {
                                Text(
                                    text = "\u202A" + formatNumber(doneTaps, settings) +
                                        " / " + formatNumber(totalTaps, settings) + "\u202C",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (currentItem != null) {
                    ReaderBottomBar(
                        item = currentItem,
                        remaining = remainingOf(currentPage),
                        settings = settings,
                        isFirstPage = currentPage == 0,
                        isLastPage = currentPage == pageCount - 1,
                        onCountTap = { countTap(currentPage) },
                        onReset = { remaining[currentPage] = currentItem.count },
                        onCopy = {
                            copyText(context, shareItemText(currentItem, settings))
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    context.getString(R.string.copied)
                                )
                            }
                        },
                        onShare = {
                            shareText(context, shareItemText(currentItem, settings))
                        },
                        onPreviousPage = { goToPage(currentPage - 1) },
                        onNextPage = { goToPage(currentPage + 1) }
                    )
                }
            }
        ) { padding ->
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                beyondViewportPageCount = 1
            ) { page ->
                val item = category.items[page]
                AzkarPage(
                    item = item,
                    done = settings.showCounter && remainingOf(page) == 0,
                    settings = settings,
                    pageOffset = pagerState.getOffsetDistanceInPages(page),
                    onTap = { countTap(page) }
                )
            }
        }
    }
}

/** One full-screen azkar page: opaque card, text top-aligned. */
@Composable
private fun AzkarPage(
    item: AzkarItem,
    done: Boolean,
    settings: UserSettings,
    pageOffset: Float,
    onTap: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            // Subtle M3 page transition: off-center pages scale/fade a touch.
            .graphicsLayer {
                val fraction = kotlin.math.abs(pageOffset).coerceIn(0f, 1f)
                val scale = 1f - fraction * 0.04f
                scaleX = scale
                scaleY = scale
                alpha = 1f - fraction * 0.25f
            }
            .then(
                if (settings.tapEffect) {
                    Modifier.clickable(onClick = onTap)
                } else {
                    // No ripple/visual pulse when tap effect is off.
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onTap
                    )
                }
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (done) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        ),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        // Long texts scroll vertically inside their page only.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            Text(
                text = displayText(item.text, settings),
                fontFamily = settings.font.toFontFamily(),
                fontSize = settings.textSizeSp.sp,
                lineHeight = (settings.textSizeSp * settings.lineSpacing).sp,
                textAlign = when (settings.textAlign) {
                    AzkarTextAlign.START -> TextAlign.Start
                    AzkarTextAlign.CENTER -> TextAlign.Center
                    AzkarTextAlign.JUSTIFY -> TextAlign.Justify
                },
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )
            if (settings.showFootnote && item.footnote.isNotBlank()) {
                Spacer(Modifier.height(20.dp))
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = displayFootnote(item.footnote, settings),
                    fontSize = settings.footnoteSizeSp.sp,
                    lineHeight = (settings.footnoteSizeSp * 1.7f).sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Fixed bottom controls: counter display (per counter-style setting),
 * reset/copy/share actions, optional prev/next page buttons, and the
 * prominent Material 3 filled "tap to count" button.
 */
@Composable
private fun ReaderBottomBar(
    item: AzkarItem,
    remaining: Int,
    settings: UserSettings,
    isFirstPage: Boolean,
    isLastPage: Boolean,
    onCountTap: () -> Unit,
    onReset: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit
) {
    val done = remaining == 0
    val counted = (item.count - remaining).coerceAtLeast(0)
    val shownNumber = if (settings.showRemainingCount) remaining else counted
    val progress = if (item.count == 0) 1f
    else 1f - (remaining.toFloat() / item.count)

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(
            alpha = if (settings.blurEnabled && nativeBlurSupported) 0.85f else 1f
        )
    ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (settings.showCounter) {
                when (settings.counterStyle) {
                    CounterStyle.CIRCULAR -> {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.size(52.dp),
                                strokeWidth = 5.dp,
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                            )
                            if (done) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = stringResource(R.string.completed),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Text(
                                    text = formatNumber(shownNumber, settings),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    CounterStyle.LINEAR -> {
                        Column(modifier = Modifier.weight(1f)) {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth(),
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (done) {
                                    stringResource(R.string.completed)
                                } else {
                                    "\u202A" + formatNumber(shownNumber, settings) +
                                        " / " + formatNumber(item.count, settings) + "\u202C"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    CounterStyle.NUMBER -> {
                        if (done) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = stringResource(R.string.completed),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                        } else {
                            Text(
                                text = formatNumber(shownNumber, settings),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                if (settings.counterStyle != CounterStyle.LINEAR) {
                    Spacer(Modifier.weight(1f))
                } else {
                    Spacer(Modifier.size(12.dp))
                }
                IconButton(onClick = onReset) {
                    Icon(
                        Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.reset_counter)
                    )
                }
            } else {
                Spacer(Modifier.weight(1f))
            }
            IconButton(onClick = onCopy) {
                Icon(
                    Icons.Filled.ContentCopy,
                    contentDescription = stringResource(R.string.copy)
                )
            }
            IconButton(onClick = onShare) {
                Icon(
                    Icons.Filled.Share,
                    contentDescription = stringResource(R.string.share)
                )
            }
        }

        if (settings.showNavigationButtons) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = onPreviousPage,
                    enabled = !isFirstPage
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(stringResource(R.string.previous_category))
                }
                OutlinedButton(
                    onClick = onNextPage,
                    enabled = !isLastPage
                ) {
                    Text(stringResource(R.string.next_category))
                    Spacer(Modifier.size(6.dp))
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null
                    )
                }
            }
        }

        if (settings.showCounter) {
            Button(
                onClick = onCountTap,
                enabled = !done,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .height(60.dp),
                shape = MaterialTheme.shapes.extraLarge,
                contentPadding = PaddingValues(horizontal = 36.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    disabledContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Icon(
                    imageVector = if (done) Icons.Filled.Check else Icons.Filled.TouchApp,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(Modifier.size(10.dp))
                Text(
                    text = if (done) {
                        stringResource(R.string.completed)
                    } else {
                        stringResource(R.string.tap_to_count) +
                            "  •  " + formatNumber(shownNumber, settings)
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
    }
}
