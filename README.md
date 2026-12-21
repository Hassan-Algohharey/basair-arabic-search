# Basair Arabic Search

[العربية](README.ar.md) · [Try the demo](https://hassan-algohharey.github.io/basair-arabic-search/) · [Install](#install) · [Kotlin example](example/) · [Build and tests](https://github.com/Hassan-Algohharey/basair-arabic-search/actions/workflows/ci.yml)

Search Arabic text on the JVM or Android while keeping the original spelling for display. A query such as **نجوم اطلس** finds **أَطْلَس النُّجُوم** even with different word order, diacritics and alef forms.

The library works offline on your own data. It depends only on the Kotlin standard library and contains no books, media, Android UI or network client.

## Try it in Kotlin

```kotlin
import io.github.hassanalgohharey.basair.search.*

fun main() {
    val titles = listOf("أَطْلَس النُّجُوم ٢٠٢٦", "دليل المدن", "أطلس البحار")
    val index = ArabicSearchIndex(titles) { it }
    check(index.search("۲۰۲۶ اطلس") == listOf(titles.first()))
    println(index.search("نجوم اطلس"))
    // [أَطْلَس النُّجُوم ٢٠٢٦]
}
```

For your own models, supply the searchable fields once. Use a predicate to narrow the results before applying the limit.

```kotlin
data class Article(val title: String, val author: String, val available: Boolean)
val articles = listOf(Article("فن الهندسة", "سَامِي", true))
val catalog = ArabicSearchIndex(articles, SearchMode.CATALOG) { it.title + " " + it.author }
val hits = catalog.search("سامي هندسة", limit = 10) { it.available }
```

Java callers can use `ArabicSearch.normalizeArabic("أَدَب ٤")` and `new ArabicSearchIndex<String>(titles, title -> title)`. See the [Java test](src/test/java/io/github/hassanalgohharey/basair/search/JavaApiTest.java).

## Install

### Gradle

Basair is published in a public Maven repository on GitHub Pages. In `settings.gradle.kts`, add its repository to your existing block. Keep any other repositories your app needs, such as `google()` on Android.

```kotlin
dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven("https://hassan-algohharey.github.io/basair-arabic-search/maven/") {
            content { includeGroup("io.github.hassan-algohharey") }
        }
    }
}
```

In your module’s `build.gradle.kts`, add the dependency.

```kotlin
dependencies {
    implementation("io.github.hassan-algohharey:basair-arabic-search:0.1.0")
}
```

### Standalone JAR

Download the [library JAR](https://github.com/Hassan-Algohharey/basair-arabic-search/releases/download/v0.1.0/basair-arabic-search-0.1.0.jar) to your module's `libs/` directory. In `build.gradle.kts` with Maven Central configured, add the following dependencies. Kotlin projects that already provide a compatible standard library can omit the second line.

```kotlin
dependencies {
    implementation(files("libs/basair-arabic-search-0.1.0.jar"))
    implementation("org.jetbrains.kotlin:kotlin-stdlib:2.2.10")
}
```

### Run a sample or build from source

The library targets Java 8 bytecode. Building the project uses JDK 17 and the included Gradle wrapper. Windows users can run `.\gradlew.bat` in place of `./gradlew`.

```sh
git clone https://github.com/Hassan-Algohharey/basair-arabic-search.git
cd basair-arabic-search
./gradlew -p example run
./gradlew build
./gradlew publishToMavenLocal
```

The [catalog example](example/src/main/kotlin/Catalog.kt) downloads the released library, runs four checks, and searches the in-stock items. Try `./gradlew -p example run --args="ازرق"` to match a notebook and a pen. The final two commands build the source and optionally install it to your local Maven repository.

## Search behavior

All whitespace-separated terms must appear as substrings in the same item, in any order. Results preserve input order and duplicates. Keys are computed once, so rebuild the index after changing the searchable fields. A lookup scans the keys until the requested limit is reached. For a large collection on Android, build and search the index off the UI thread.

| Mode | Normalization | Blank query | Default limit |
| --- | --- | --- | --- |
| `TEXT` (default) | Strips Arabic vowel marks and tatweel. Folds أ إ آ ٱ to ا, ى to ي, and both Arabic digit sets to 0–9. | No matches | All |
| `MEDIA` | Same as TEXT | Browse all | All |
| `CATALOG` | Unicode NFD, removes combining marks and tatweel, folds ى and decimal digits. Keeps ٱ. | Browse all | All |
| `QURAN` | CATALOG plus folding ٱ and removing annotations U+06D6–U+06ED | No matches | 100 |

All modes lowercase text. CATALOG and QURAN also remove Latin accents and hamza marks on waw and ya. Use `normalizeArabic(value, mode)` to inspect a key. Matching is literal after normalization, with no stemming or fuzzy ranking.

## Search numbered passages

```kotlin
val digest = "ab".repeat(32) // Example metadata
val edition = BookEdition("atlas", digest, pages = 80)
val passage = BookTextEntry("atlas", digest, 42, 7, "vii", "خَريطة الوادي")
val book = BookTextIndex(listOf(passage), listOf(edition))

check(book.search("٤٢ خريطة", bookId = "atlas").single().pdfPage == 7)
check(book.search("٤").isEmpty())
```

`BookTextIndex` uses TEXT normalization and reads the first 200 UTF-16 units of the query. A digits-only term must equal the full passage number. Page labels and numbers in the passage body cannot satisfy it. Supply matching book IDs, SHA-256 strings and one-based PDF pages. Entries outside the declared edition or page range are skipped. The caller is responsible for verifying the original file and providing trusted edition metadata.

## Origin and contributions

Adapted from [Basair at 880e30e](https://github.com/Hassan-Algohharey/basair/tree/880e30ea8ea9a6a3afcdea768d378f1dbcaf613e/app/src/main/java/com/algohary/basair) using the matching rules in `BookTextSearch.kt`, `MediaScreen.kt`, `Catalog.kt` and `QuranRepository.kt`. The library is independent of the app. Its [MIT license](LICENSE) covers this library's code. The Gradle wrapper retains its upstream license. Original book files and app content remain outside this distribution.

For a search bug, include a short, shareable input, the mode, the query and expected results. Contributions should include a regression test. Run `./gradlew build` before submitting a change.

Using Basair in an app? [Share a use case or a search problem](https://github.com/Hassan-Algohharey/basair-arabic-search/issues/new). A short description of what you searched and how it worked helps guide development. Only include examples you can share publicly.
