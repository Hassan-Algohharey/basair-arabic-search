package io.github.hassanalgohharey.basair.search

import org.junit.Assert.*
import org.junit.Test

class ArabicSearchTest {
    @Test fun removesMarksAndKashidaAndNormalizesAlefAndMaqsura() {
        assertEquals("الي المكتبة", normalizeArabic("إِلَـى ٱلْمَكْتَبَةِ"))
        assertEquals("ااااي", normalizeArabic("أإآٱى"))
        assertEquals("قهوة", normalizeArabic("قَـهْوَة"))
        assertEquals("مكتبة", normalizeArabic("مكتبة"))
        assertNotEquals(normalizeArabic("مكتبه"), normalizeArabic("مكتبة"))
    }

    @Test fun convertsBothDigitSetsAndKeepsOtherText() {
        assertEquals("unit-1209 / 345678", normalizeArabic("Unit-١2۰٩ / ۳٤5۶۷٨"))
        assertEquals("0123456789", normalizeArabic("٠١٢٣٤٥٦٧٨٩"))
        assertEquals("0123456789", normalizeArabic("۰۱۲۳۴۵۶۷۸۹"))
        assertEquals(" 🛶  بيت! ", normalizeArabic(" 🛶  بَيْت! "))
    }

    @Test fun profilesPreserveTheDifferentBasairRules() {
        val source = "ٱسْأَل مُؤَلِّف café ९"
        assertEquals("اسال مؤلف café ९", normalizeArabic(source, SearchMode.TEXT))
        assertEquals("اسال مؤلف café ९", normalizeArabic(source, SearchMode.MEDIA))
        assertEquals("ٱسال مولف cafe 9", normalizeArabic(source, SearchMode.CATALOG))
        assertEquals("اسال مولف cafe 9", normalizeArabic(source, SearchMode.QURAN))
    }

    @Test fun quranModeStripsAnnotationSigns() {
        val text = "ٱلْبَحْر\u06DE وَٱلنَّهْر\u06E9"
        assertEquals("البحر والنهر", normalizeArabic(text, SearchMode.QURAN))
        assertTrue(normalizeArabic(text, SearchMode.CATALOG).contains('\u06DE'))
    }

    @Test fun matchesAllSubstringsWithinOneItemInAnyOrder() {
        val items = listOf("عِلْم الفَلَك ٢٠٢٦", "الفلك", "علم النبات")
        val index = ArabicSearchIndex(items) { it }
        assertEquals(listOf(items.first()), index.search("فلَك\tعلم\n26"))
        assertTrue(index.search("فلك نبات").isEmpty())
        assertEquals(items.take(2), index.search("الفلك الفلك"))
    }

    @Test fun emptyAndMarksOnlyQueriesRespectTheSelectedMode() {
        val values = listOf("A", "B", "A")
        for (mode in SearchMode.entries) {
            val index = ArabicSearchIndex(values, mode) { it }
            val expected = if (mode == SearchMode.MEDIA || mode == SearchMode.CATALOG) values else emptyList()
            for (query in listOf("", " \t\n ", "ـُّ")) assertEquals(expected, index.search(query))
        }
    }

    @Test fun extractsOnceAndFiltersBeforeTakingTheLimit() {
        data class Note(val id: Int, val title: String)
        val notes = (1..6).map { Note(it, "إضاءة") }.toMutableList()
        var calls = 0
        val index = ArabicSearchIndex(notes) { calls++; it.title }
        val expected = notes[3]
        notes.clear()
        assertSame(expected, index.search("اضاء", limit = 1) { it.id >= 4 }.single())
        assertEquals(6, index.search("اضاءة").size)
        assertEquals(6, calls)
    }

    @Test fun quranModeDefaultsToTheFirstHundredMatches() {
        val index = ArabicSearchIndex(1..120, SearchMode.QURAN) { "ٱلْفَجْر\u06DE $it" }
        assertEquals((1..100).toList(), index.search("الفجر"))
        assertEquals(120, index.search("الفجر", limit = 150).size)
    }

    @Test fun handlesEmptyDataAndValidatesLimits() {
        val index = ArabicSearchIndex(emptyList<String>()) { it }
        assertTrue(index.search("أثر").isEmpty())
        assertTrue(index.search("نص", limit = 0).isEmpty())
        assertThrows(IllegalArgumentException::class.java) { index.search("", limit = -1) }
    }
}
