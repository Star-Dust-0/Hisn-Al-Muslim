package com.waqfdev.hisn_almuslim.ui

import com.waqfdev.hisn_almuslim.data.UserSettings

/**
 * Removes Arabic diacritics (harakat/tashkeel: U+064B–U+0652 and
 * U+0670 superscript alef) plus tatweel (U+0640), for the original
 * app's "show full harakat" toggle. Pure function; the stored azkar
 * data is never modified.
 */
fun stripHarakat(text: String): String =
    text.filterNot { it in '\u064B'..'\u0652' || it == '\u0670' || it == '\u0640' }

/** Azkar text/title as it should be displayed under current settings. */
fun displayText(text: String, settings: UserSettings): String =
    if (settings.showHarakat) text else stripHarakat(text)

/** Converts Western digits 0-9 to Arabic-Indic digits ٠١٢٣٤٥٦٧٨٩. */
fun toArabicDigits(text: String): String =
    text.map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")

/** A number as it should be displayed under current settings. */
fun formatNumber(value: Int, settings: UserSettings): String =
    if (settings.useArabicDigits) toArabicDigits(value.toString())
    else value.toString()
