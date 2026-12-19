package com.waqfdev.hisn_almuslim.ui

import com.waqfdev.hisn_almuslim.data.UserSettings

/**
 * Removes Arabic diacritics (harakat/tashkeel: U+064B-U+0652 and
 * U+0670 superscript alef) plus tatweel (U+0640), for the original
 * app's "show full harakat" toggle. Pure function; the stored azkar
 * data is never modified.
 */
fun stripHarakat(text: String): String =
    text.filterNot { it in '\u064B'..'\u0652' || it == '\u0670' || it == '\u0640' }

private val WHITESPACE_RUN = Regex("\\s+")
private val SPACE_BEFORE_MARKER = Regex("\\s+(\\(\\d+\\))")
private val MARKER_AFTER_CLOSER = Regex("([}».)])(\\(\\d+\\))")
private val SPACE_BEFORE_PUNCT = Regex("\\s+([،.؟:؛}»])")
private val SPACE_AFTER_OPENER = Regex("([{«])\\s+")

/**
 * Normalizes azkar text for display. The XML data carries file
 * formatting (embedded newlines + indentation), legacy `$`/`@`
 * highlight markers, and spaces that let footnote reference markers
 * like (1) float alone at a line start. This collapses every
 * whitespace run to a single space, strips the legacy markers, pulls
 * punctuation back against the preceding word, and glues reference
 * markers to what precedes them with a word joiner (U+2060) so they
 * never wrap onto the next line by themselves. Display only - the
 * stored data is untouched.
 */
fun normalizeAzkarText(text: String): String {
    var result = text.replace("$", "").replace("@", "")
    result = WHITESPACE_RUN.replace(result, " ").trim()
    result = SPACE_AFTER_OPENER.replace(result, "$1")
    result = SPACE_BEFORE_PUNCT.replace(result, "$1")
    // Attach "(1)"-style markers: no space before, word joiner so the
    // marker cannot be orphaned at the start of the next line.
    result = SPACE_BEFORE_MARKER.replace(result, "\u2060$1")
    result = MARKER_AFTER_CLOSER.replace(result, "$1\u2060$2")
    return result
}

/** Azkar text/title as it should be displayed under current settings. */
fun displayText(text: String, settings: UserSettings): String {
    val normalized = normalizeAzkarText(text)
    return if (settings.showHarakat) normalized else stripHarakat(normalized)
}

/**
 * Footnote as displayed: each numbered reference keeps its own line
 * (the XML separates them with newlines), with whitespace inside a
 * line normalized the same way as the main text.
 */
fun displayFootnote(text: String, settings: UserSettings): String {
    // Collapse wrapping first, then break before each numbered
    // reference ("2- ...") so every footnote gets its own line even
    // when the XML wrapped it across lines.
    val normalized = normalizeAzkarText(text)
        .replace(Regex("\\s+(\\d+-\\s)"), "\n$1")
    return if (settings.showHarakat) normalized else stripHarakat(normalized)
}

/** Converts Western digits 0-9 to Arabic-Indic digits. */
fun toArabicDigits(text: String): String =
    text.map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")

/** A number as it should be displayed under current settings. */
fun formatNumber(value: Int, settings: UserSettings): String =
    if (settings.useArabicDigits) toArabicDigits(value.toString())
    else value.toString()
