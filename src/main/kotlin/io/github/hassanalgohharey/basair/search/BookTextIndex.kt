package io.github.hassanalgohharey.basair.search

/** Metadata from the caller's trusted catalog. The index does not read or hash PDF files. */
data class BookEdition(val bookId: String, val sha256: String, val pages: Int)

/** A numbered passage, retaining its display label and location in the source edition. */
data class BookTextEntry(
    val bookId: String,
    val sha256: String,
    val number: Int,
    val pdfPage: Int,
    val printedPage: String,
    val text: String
)

/**
 * Search numbered text using Basair's edition and page checks. A passage is included only if its
 * book ID and SHA-256 string match a supplied edition and its one-based PDF page is in range.
 */
class BookTextIndex(entries: Iterable<BookTextEntry>, editions: Iterable<BookEdition>) {
    private class Row(val entry: BookTextEntry) {
        val number = entry.number.toString()
        val key = normalizeArabic(number + " " + entry.text)
    }

    private val rows: List<Row>

    init {
        val pageCounts = mutableMapOf<Pair<String, String>, Int>()
        for (edition in editions) {
            val id = edition.bookId to edition.sha256
            pageCounts[id] = maxOf(pageCounts[id] ?: 0, edition.pages)
        }
        rows = entries.mapNotNull { entry ->
            val pages = pageCounts[entry.bookId to entry.sha256] ?: return@mapNotNull null
            if (entry.pdfPage in 1..pages) Row(entry) else null
        }
    }

    /**
     * Uses the first 200 UTF-16 code units of the query. Numeric terms match the whole passage
     * number, never a page number or digits in the body. A null [bookId] searches every book.
     */
    @JvmOverloads
    fun search(query: String, bookId: String? = null, limit: Int = Int.MAX_VALUE): List<BookTextEntry> {
        require(limit >= 0) { "limit must be non-negative" }
        if (limit == 0) return emptyList()
        val words = terms(query.take(200), SearchMode.TEXT)
        if (words.isEmpty()) return emptyList()

        val (numbers, text) = words.partition { it.all(Char::isDigit) }
        val results = mutableListOf<BookTextEntry>()
        for (row in rows) {
            if (bookId != null && row.entry.bookId != bookId) continue
            if (numbers.all { it == row.number } && text.all { it in row.key }) {
                results.add(row.entry)
                if (results.size == limit) break
            }
        }
        return results
    }
}
