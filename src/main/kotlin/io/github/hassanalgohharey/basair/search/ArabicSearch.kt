@file:JvmName("ArabicSearch")

package io.github.hassanalgohharey.basair.search

import java.text.Normalizer
import java.util.Locale

/** Basair's comparison rules. These transformations are for search keys, never for display. */
enum class SearchMode {
    /** The book text key, with ordinary substring matching for all terms. */
    TEXT,
    /** Same key as TEXT, with an empty query treated as browsing all media. */
    MEDIA,
    /** Decompose Unicode letters and strip all combining marks, including Latin accents. */
    CATALOG,
    /** Catalog normalization plus alef wasla and Quranic annotations. */
    QURAN
}

private val combiningMarks = Regex("\\p{M}+")
private val annotations = Regex("[\\u06D6-\\u06ED]")
private val separators = Regex("\\s+")

/** Returns a search key without trimming or collapsing whitespace. */
@JvmOverloads
fun normalizeArabic(value: String, mode: SearchMode = SearchMode.TEXT): String = when (mode) {
    SearchMode.TEXT, SearchMode.MEDIA -> textKey(value)
    SearchMode.CATALOG -> catalogKey(value)
    SearchMode.QURAN -> catalogKey(value).replace('ٱ', 'ا').replace(annotations, "")
}

private fun textKey(value: String): String = buildString(value.length) {
    for (ch in value.lowercase(Locale.ROOT)) {
        when (ch) {
            in '\u064B'..'\u065F', '\u0670', '\u0640' -> continue
            'أ', 'إ', 'آ', 'ٱ' -> append('ا')
            'ى' -> append('ي')
            in '٠'..'٩' -> append('0' + (ch - '٠'))
            in '۰'..'۹' -> append('0' + (ch - '۰'))
            else -> append(ch)
        }
    }
}

private fun catalogKey(value: String): String {
    val base = Normalizer.normalize(value, Normalizer.Form.NFD)
        .replace(combiningMarks, "")
        .replace("ـ", "")
        .replace('ى', 'ي')
        .lowercase(Locale.ROOT)
    return buildString(base.length) {
        for (ch in base) {
            val digit = Character.digit(ch, 10)
            append(if (digit >= 0) '0' + digit else ch)
        }
    }
}

internal fun terms(query: String, mode: SearchMode): List<String> {
    val key = normalizeArabic(query, mode)
    val trimmed = when (mode) {
        SearchMode.TEXT, SearchMode.MEDIA -> key.trim()
        SearchMode.CATALOG, SearchMode.QURAN -> key
    }
    return trimmed.split(separators).filter(String::isNotBlank)
}

/**
 * Computes search keys once from caller-supplied items. Results contain the original items in
 * input order, including duplicates. Rebuild the index if the searchable fields change.
 */
class ArabicSearchIndex<T> @JvmOverloads constructor(
    items: Iterable<T>,
    val mode: SearchMode = SearchMode.TEXT,
    text: (T) -> String
) {
    private class Row<T>(val item: T, val key: String)

    private val rows = items.map { Row(it, normalizeArabic(text(it), mode)) }

    /**
     * All terms must occur in the same item, in any order. [filter] restricts candidates before
     * the result [limit] is applied. Blank queries match all items only in CATALOG and MEDIA.
     */
    @JvmOverloads
    fun search(
        query: String,
        limit: Int = if (mode == SearchMode.QURAN) 100 else Int.MAX_VALUE,
        filter: (T) -> Boolean = { true }
    ): List<T> {
        require(limit >= 0) { "limit must be non-negative" }
        if (limit == 0) return emptyList()
        val words = terms(query, mode)
        if (words.isEmpty() && mode != SearchMode.CATALOG && mode != SearchMode.MEDIA) {
            return emptyList()
        }
        val results = mutableListOf<T>()
        for (row in rows) {
            if (filter(row.item) && words.all { it in row.key }) {
                results.add(row.item)
                if (results.size == limit) break
            }
        }
        return results
    }
}
