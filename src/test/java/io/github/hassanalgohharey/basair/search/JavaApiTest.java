package io.github.hassanalgohharey.basair.search;

import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class JavaApiTest {
    @Test public void javaCallersCanUseDefaultAndExplicitModes() {
        assertEquals("ادب 4", ArabicSearch.normalizeArabic("أَدَب ٤"));
        ArabicSearchIndex<String> books = new ArabicSearchIndex<>(
                Arrays.asList("الطَّريق", "المدينة"), SearchMode.CATALOG, title -> title);
        assertEquals(Collections.singletonList("الطَّريق"), books.search("طريق", 1));
        assertEquals(2, books.search("").size());
    }
}
