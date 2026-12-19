package com.waqfdev.hisn_almuslim.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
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

private fun copyText(context: Context, text: String, toast: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("hisn_almuslim", text))
    Toast.makeText(context, toast, Toast.LENGTH_SHORT).show()
}

private fun shareItemText(item: AzkarItem, settings: UserSettings): String =
    buildString {
        append(displayText(item.text, settings))
        if (settings.shareIncludeFootnote && item.footnote.isNotBlank()) {
            appendLine()
            appendLine()
            append(displayText(item.footnote, settings))
        }
    }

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
    val context = LocalContext.current
    val haptics = rememberAppHaptics(settings)
    val view = LocalView.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    // Remaining taps per item index; absent = not started yet.
    val remaining = remember(category.id) { mutableStateMapOf<Int, Int>() }
    val completedCount = category.items.indices.count { (remaining[it] ?: -1) == 0 }

    BackHandler(onBack = onBack)

    // Volume buttons turn pages (next/previous category) while the
    // reader is open and the setting is on; consumed only then.
    DisposableEffect(settings.volumeButtons, onNextCategory, onPreviousCategory) {
        if (settings.volumeButtons) {
            ReaderVolumeKeys.register { next ->
                if (next) onNextCategory?.invoke() else onPreviousCategory?.invoke()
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
                            onTextSizeChange((settings.textSizeSp - 2f).coerceAtLeast(16f))
                        }) {
                            Icon(Icons.Filled.TextDecrease, contentDescription = null)
                        }
                        IconButton(onClick = {
                            onTextSizeChange((settings.textSizeSp + 2f).coerceAtMost(40f))
                        }) {
                            Icon(Icons.Filled.TextIncrease, contentDescription = null)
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
                                        appendLine(displayText(item.footnote, settings))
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
                if (category.items.isNotEmpty()) {
                    LinearProgressIndicator(
                        progress = { completedCount.toFloat() / category.items.size },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        bottomBar = {
            if (settings.showNavigationButtons) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = { onPreviousCategory?.invoke() },
                        enabled = onPreviousCategory != null
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(stringResource(R.string.previous_category))
                    }
                    Button(
                        onClick = { onNextCategory?.invoke() },
                        enabled = onNextCategory != null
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
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            itemsIndexed(category.items) { index, item ->
                val left = remaining[index] ?: item.count
                AzkarItemCard(
                    item = item,
                    remaining = left,
                    settings = settings,
                    onTap = {
                        if (settings.showCounter && left > 0) {
                            val newLeft = left - 1
                            remaining[index] = newLeft
                            if (newLeft == 0) {
                                haptics.completion()
                                val allDone = category.items.indices.all {
                                    (remaining[it] ?: category.items[it].count) == 0
                                }
                                if (allDone && settings.autoNext &&
                                    onNextCategory != null
                                ) {
                                    // Whole category finished: advance to
                                    // the next category after a short pause.
                                    scope.launch {
                                        delay(700)
                                        onNextCategory.invoke()
                                    }
                                } else {
                                    // Auto-advance to the next unfinished item.
                                    val next = (index + 1 until category.items.size)
                                        .firstOrNull {
                                            (remaining[it]
                                                ?: category.items[it].count) > 0
                                        }
                                    if (next != null) {
                                        scope.launch {
                                            listState.animateScrollToItem(next)
                                        }
                                    }
                                }
                            } else {
                                haptics.counterTap()
                            }
                        }
                    },
                    onReset = { remaining[index] = item.count },
                    onShare = {
                        shareText(context, shareItemText(item, settings))
                    },
                    onCopy = {
                        copyText(
                            context,
                            shareItemText(item, settings),
                            context.getString(R.string.copied)
                        )
                    }
                )
            }
        }
        }
    }
}

@Composable
private fun AzkarItemCard(
    item: AzkarItem,
    remaining: Int,
    settings: UserSettings,
    onTap: () -> Unit,
    onReset: () -> Unit,
    onShare: () -> Unit,
    onCopy: () -> Unit
) {
    val done = remaining == 0
    val counted = (item.count - remaining).coerceAtLeast(0)
    val shownNumber = if (settings.showRemainingCount) remaining else counted
    val progress = if (item.count == 0) 1f
        else 1f - (remaining.toFloat() / item.count)
    Card(
        modifier = Modifier
            .fillMaxWidth()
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
            containerColor = if (done && settings.showCounter) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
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
                Spacer(Modifier.height(12.dp))
                Text(
                    text = displayText(item.footnote, settings),
                    fontSize = settings.footnoteSizeSp.sp,
                    lineHeight = (settings.footnoteSizeSp * 1.6f).sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(16.dp))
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
                                    modifier = Modifier.size(56.dp),
                                    strokeWidth = 5.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                if (done) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = stringResource(
                                            R.string.completed
                                        ),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Text(
                                        text = formatNumber(shownNumber, settings),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        CounterStyle.LINEAR -> {
                            Column(modifier = Modifier.weight(1f)) {
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (done) {
                                        stringResource(R.string.completed)
                                    } else {
                                        formatNumber(shownNumber, settings) +
                                            " / " + formatNumber(item.count, settings)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.size(12.dp))
                        }
                        CounterStyle.NUMBER -> {
                            if (done) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = stringResource(
                                        R.string.completed
                                    ),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                            } else {
                                Text(
                                    text = formatNumber(shownNumber, settings),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    if (settings.counterStyle != CounterStyle.LINEAR) {
                        Text(
                            text = if (done) stringResource(R.string.completed)
                            else stringResource(R.string.tap_to_count),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.weight(1f))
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
        }
    }
}
