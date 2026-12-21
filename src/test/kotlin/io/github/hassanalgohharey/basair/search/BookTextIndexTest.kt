package io.github.hassanalgohharey.basair.search

import org.junit.Assert.*
import org.junit.Test

class BookTextIndexTest {
    private val hash = "a1".repeat(32)
    private val editions = listOf(BookEdition("alpha", hash, 10), BookEdition("beta", hash, 9))
    private val first = BookTextEntry("alpha", hash, 42, 10, "105", "أَنْهَار المدينة ١٩٧٠")
    private val second = BookTextEntry("beta", hash, 4, 1, "iv", "خَريطة الأنهار")
    private val index = BookTextIndex(listOf(first, second), editions)

    @Test fun numbersTargetPassageIdsOnly() {
        assertEquals(listOf(second), index.search("٤"))
        assertEquals(listOf(first), index.search("۴٢ انهار"))
        assertEquals(listOf(first), index.search("انهار 42 ٤٢"))
        for (query in listOf("042", "105", "10", "1970", "٤ ٢", "42 خريطة")) {
            assertTrue(query, index.search(query).isEmpty())
        }
    }

    @Test fun requiresEditionAndInRangePdfPage() {
        val invalid = listOf(first.copy(sha256 = "c3".repeat(32)), first.copy(bookId = "missing"),
            first.copy(pdfPage = 0), first.copy(pdfPage = 11))
        val checked = BookTextIndex(invalid + first + second, editions)
        assertEquals(listOf(first, second), checked.search("انهار"))
        assertTrue(BookTextIndex(listOf(first), emptyList()).search("42").isEmpty())
    }

    @Test fun filteringPrecedesLimitingAndKeepsOriginalMetadata() {
        assertSame(second, index.search("انْهَار", bookId = "beta", limit = 1).single())
        assertEquals("105", index.search("المدينة", "alpha").single().printedPage)
        assertTrue(index.search("٤٢", "beta").isEmpty())
        assertTrue(index.search("انهار", "other").isEmpty())
    }

    @Test fun repeatedEditionsUseAnyValidMatchAndDoNotDuplicateResults() {
        val catalog = editions + BookEdition("alpha", hash, 1)
        val checked = BookTextIndex(listOf(first, second, first), catalog)
        assertEquals(listOf(first, second, first), checked.search("أنهار"))
    }

    @Test fun truncatesRawQueryBeforeNormalization() {
        assertEquals(listOf(first), index.search("ـ".repeat(198) + "42x"))
        assertEquals(listOf(second), index.search(" ".repeat(199) + "42"))
        assertTrue(index.search(" ".repeat(200) + "42").isEmpty())
    }

    @Test fun emptyQueriesAndLimitsAreExplicit() {
        assertTrue(index.search("ـُّ  ").isEmpty())
        assertTrue(index.search("انهار", limit = 0).isEmpty())
        assertThrows(IllegalArgumentException::class.java) { index.search("٤", limit = -2) }
    }
}
