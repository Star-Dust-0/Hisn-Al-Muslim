package com.waqfdev.hisn_almuslim.data

import android.content.Context
import android.util.Xml
import com.waqfdev.hisn_almuslim.R
import org.xmlpull.v1.XmlPullParser

/**
 * Parses res/raw/hisn_almuslim.xml, the original app's data file:
 * 134 <zkr id title title-en> categories holding 299 <content> items,
 * each with <text> and <footnote>; 40 items carry a count attribute.
 * Arabic text is preserved exactly, only surrounding whitespace is trimmed.
 */
object AzkarParser {

    fun parse(context: Context): List<AzkarCategory> {
        val categories = mutableListOf<AzkarCategory>()
        context.resources.openRawResource(R.raw.hisn_almuslim).use { input ->
            val parser = Xml.newPullParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            parser.setInput(input, "UTF-8")

            var event = parser.eventType
            var categoryId = ""
            var categoryTitle = ""
            var categoryTitleEn = ""
            var items = mutableListOf<AzkarItem>()
            var itemCount = 1
            var itemText = ""
            var itemFootnote = ""

            while (event != XmlPullParser.END_DOCUMENT) {
                when (event) {
                    XmlPullParser.START_TAG -> when (parser.name) {
                        "zkr" -> {
                            categoryId = parser.getAttributeValue(null, "id") ?: ""
                            categoryTitle = parser.getAttributeValue(null, "title") ?: ""
                            categoryTitleEn = parser.getAttributeValue(null, "title-en") ?: ""
                            items = mutableListOf()
                        }
                        "content" -> {
                            itemCount = parser.getAttributeValue(null, "count")
                                ?.toIntOrNull()?.coerceAtLeast(1) ?: 1
                            itemText = ""
                            itemFootnote = ""
                        }
                        "text" -> itemText = readText(parser)
                        "footnote" -> itemFootnote = readText(parser)
                    }
                    XmlPullParser.END_TAG -> when (parser.name) {
                        "content" -> items.add(
                            AzkarItem(
                                text = itemText.trim(),
                                footnote = itemFootnote.trim(),
                                count = itemCount
                            )
                        )
                        "zkr" -> categories.add(
                            AzkarCategory(
                                id = categoryId,
                                title = categoryTitle.trim(),
                                titleEn = categoryTitleEn.trim(),
                                items = items
                            )
                        )
                    }
                }
                event = parser.next()
            }
        }
        return categories
    }

    /** Reads the text content of the current element, advancing the parser
     *  to its END_TAG. The azkar XML has no nested elements inside
     *  <text>/<footnote>, so a simple accumulation is enough. */
    private fun readText(parser: XmlPullParser): String {
        val builder = StringBuilder()
        var event = parser.next()
        while (event != XmlPullParser.END_TAG) {
            if (event == XmlPullParser.TEXT) {
                builder.append(parser.text)
            }
            event = parser.next()
        }
        return builder.toString()
    }
}
