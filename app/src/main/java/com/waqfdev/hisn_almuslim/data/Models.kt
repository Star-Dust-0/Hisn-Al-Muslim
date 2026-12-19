package com.waqfdev.hisn_almuslim.data

/** One azkar category, e.g. أذكار الصباح. [id] is a String because the
 *  original data uses ids like "27.1" and "27.2" for morning/evening. */
data class AzkarCategory(
    val id: String,
    val title: String,
    val titleEn: String,
    val items: List<AzkarItem>
)

/** One text inside a category. [count] is the repetition count from the
 *  original data's count attribute; 1 when the attribute is absent. */
data class AzkarItem(
    val text: String,
    val footnote: String,
    val count: Int = 1
)
