package com.hisn.almuslim.ui

import android.media.MediaPlayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hisn.almuslim.R
import com.hisn.almuslim.data.UserSettings
import com.hisn.almuslim.ui.theme.toFontFamily

private data class TasbeehPhrase(val text: String, val soundRes: Int)

/** Phrases with the original app's recorded sounds (mp3 files in res/raw). */
private val phrases = listOf(
    TasbeehPhrase("سُبْحَانَ الله", R.raw.glory_be_to_allah),
    TasbeehPhrase("الْحَمْدُ لِلَّه", R.raw.praise_be_to_allah),
    TasbeehPhrase("اللهُ أَكْبَر", R.raw.allah_is_most_great),
    TasbeehPhrase("لَا إِلَهَ إِلَّا الله", R.raw.there_is_no_god_but_allah),
    TasbeehPhrase("أَسْتَغْفِرُ الله", R.raw.great_allah_forgive_my_sin)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TasbeehScreen(settings: UserSettings, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val haptics = rememberAppHaptics(settings)
    var phraseIndex by remember { mutableIntStateOf(0) }
    var count by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    var target by remember { mutableIntStateOf(33) }
    var soundOn by remember { mutableStateOf(false) }
    val player = remember { MediaPlayer() }

    DisposableEffect(Unit) {
        onDispose { player.release() }
    }

    fun playSound(resId: Int) {
        runCatching {
            player.reset()
            val afd = context.resources.openRawResourceFd(resId) ?: return
            player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            player.prepare()
            player.start()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = OneUiPageTitleTop, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.tab_tasbeeh),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(24.dp))

        // Phrase picker: M3 filter chips in a flow row.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            phrases.forEachIndexed { index, phrase ->
                FilterChip(
                    selected = phraseIndex == index,
                    onClick = {
                        haptics.uiTap()
                        phraseIndex = index
                        count = 0
                    },
                    label = { Text(displayText(phrase.text, settings)) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.tasbeeh_target),
                style = MaterialTheme.typography.labelLarge
            )
            listOf(33, 100, 500, 1000).forEach { value ->
                FilterChip(
                    selected = target == value,
                    onClick = { haptics.uiTap(); target = value },
                    label = { Text(formatNumber(value, settings)) }
                )
            }
            FilledIconToggleButton(
                checked = soundOn,
                onCheckedChange = { soundOn = it }
            ) {
                Icon(
                    imageVector = if (soundOn) Icons.Filled.VolumeUp
                    else Icons.Filled.VolumeOff,
                    contentDescription = stringResource(R.string.tasbeeh_sound)
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Text(
            text = displayText(phrases[phraseIndex].text, settings),
            style = MaterialTheme.typography.displaySmall.copy(
                fontFamily = settings.font.toFontFamily()
            ),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = formatNumber(count, settings),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "${stringResource(R.string.tasbeeh_total)}: " +
                formatNumber(total, settings),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { if (target == 0) 0f else count.toFloat() / target },
            modifier = Modifier
                .widthIn(max = 280.dp)
                .fillMaxWidth(),
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                count++
                total++
                if (soundOn) playSound(phrases[phraseIndex].soundRes)
                if (count >= target) {
                    haptics.completion()
                    count = 0
                    // Move to the next phrase, like a real tasbeeh round.
                    phraseIndex = (phraseIndex + 1) % phrases.size
                } else {
                    haptics.counterTap()
                }
            },
            modifier = Modifier.size(160.dp),
            shape = CircleShape
        ) {
            Text(
                text = displayText(phrases[phraseIndex].text, settings),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = settings.font.toFontFamily()
                ),
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = { count = 0; total = 0 }) {
            Icon(Icons.Filled.Refresh, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text(stringResource(R.string.tasbeeh_reset))
        }
        Spacer(Modifier.weight(1f))
    }
}
