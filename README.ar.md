# محرك بحث بصائر العربي

[English](README.md) · [تحميل الإصدار 0.1.0](https://github.com/Hassan-Algohharey/basair-arabic-search/releases/tag/v0.1.0) · [نتائج الاختبارات](https://github.com/Hassan-Algohharey/basair-arabic-search/actions/workflows/ci.yml)

مكتبة للبحث في النصوص العربية بتطبيقات Kotlin وJava وأندرويد. لو كتبت **نجوم اطلس** هتلاقي **أَطْلَس النُّجُوم** بالتشكيل الأصلي، حتى لو اختلف ترتيب الكلمات أو شكل الألف.

المكتبة بتشتغل محليًا على البيانات اللي بتديها لها. بتحتاج مكتبة Kotlin القياسية فقط، ومفيهاش كتب أو وسائط أو واجهات أندرويد.

## جرّب البحث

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

كل كلمات البحث لازم تظهر في نفس النتيجة، بأي ترتيب. البحث بيطابق أجزاء الكلمات وبيحافظ على ترتيب العناصر وتكرارها. اختار النص اللي هيتفهرس من كل عنصر، وممكن تضيف فلتر قبل تحديد عدد النتائج.

```kotlin
data class Article(val title: String, val author: String, val available: Boolean)
val articles = listOf(Article("فن الهندسة", "سَامِي", true))
val catalog = ArabicSearchIndex(articles, SearchMode.CATALOG) { it.title + " " + it.author }
val hits = catalog.search("سامي هندسة", limit = 10) { it.available }
```

## التثبيت

نزّل [ملف المكتبة JAR](https://github.com/Hassan-Algohharey/basair-arabic-search/releases/download/v0.1.0/basair-arabic-search-0.1.0.jar) في مجلد `libs/` داخل وحدة التطبيق. اتأكد من تفعيل Maven Central وأضف الآتي لملف `build.gradle.kts`. لو مشروعك فيه مكتبة Kotlin القياسية بإصدار متوافق، يكفي السطر الأول داخل `dependencies`.

```kotlin
dependencies {
    implementation(files("libs/basair-arabic-search-0.1.0.jar"))
    implementation("org.jetbrains.kotlin:kotlin-stdlib:2.2.10")
}
```

المكتبة بتنتج ملفات متوافقة مع Java 8. لبنائها من المصدر استخدم JDK 17. على ويندوز استبدل `./gradlew` بالأمر `.\gradlew.bat`.

```sh
git clone https://github.com/Hassan-Algohharey/basair-arabic-search.git
cd basair-arabic-search
./gradlew build
./gradlew publishToMavenLocal
```

آخر أمر بيثبّت المكتبة محليًا. لو فعّلت `mavenLocal()` و`mavenCentral()` في المشروع المستهلك تقدر تستخدم `implementation("io.github.hassan-algohharey:basair-arabic-search:0.1.0")` بدل ملف JAR.

## أوضاع البحث

| الوضع | طريقة المطابقة | لو البحث فاضي |
| --- | --- | --- |
| `TEXT` | بيشيل التشكيل والتطويل ويوحّد أشكال الألف والألف المقصورة والأرقام ١٢٣ و۱۲۳ و123 | مفيش نتائج |
| `MEDIA` | نفس قواعد النص العادي | عرض الكل |
| `CATALOG` | بيفك الحروف المركّبة وبيشيل العلامات، بما فيها همزات الواو والياء واللكنات اللاتينية، وبيحتفظ بألف الوصل ٱ | عرض الكل |
| `QURAN` | نفس قواعد الفهرس مع توحيد ألف الوصل وحذف العلامات من U+06D6 إلى U+06ED | مفيش نتائج |

الوضع القرآني بيرجّع أول 100 نتيجة افتراضيًا. تقدر تحدد العدد باستخدام `limit`. الفهرس بيجهّز مفتاح البحث لكل عنصر مرة واحدة وبيفحص المفاتيح بالترتيب لحد ما يجمع العدد المطلوب. أعد بناءه لو غيّرت النصوص. لو البيانات كبيرة في تطبيق أندرويد، شغّل الفهرسة والبحث خارج خيط واجهة المستخدم.

## البحث برقم المقطع

```kotlin
val digest = "ab".repeat(32) // Example metadata
val edition = BookEdition("atlas", digest, pages = 80)
val passage = BookTextEntry("atlas", digest, 42, 7, "vii", "خَريطة الوادي")
val book = BookTextIndex(listOf(passage), listOf(edition))

check(book.search("٤٢ خريطة", bookId = "atlas").single().pdfPage == 7)
check(book.search("٤").isEmpty())
```

لو كتبت رقم لوحده، المكتبة بتطابق رقم المقطع بالكامل. مثلًا ٤ مش هيطابق ٤٢ أو رقم الصفحة. بتستخدم أول 200 وحدة UTF-16 من الاستعلام. لازم معرّف الكتاب وبصمة SHA-256 يتطابقوا مع بيانات الطبعة ورقم الصفحة يكون في نطاقها. التطبيق مسؤول عن التأكد من بصمة الملف قبل تمريرها للمكتبة.

## المصدر والمساهمة

المكتبة مستخرجة من [محرك البحث في بصائر](https://github.com/Hassan-Algohharey/basair/tree/880e30ea8ea9a6a3afcdea768d378f1dbcaf613e/app/src/main/java/com/algohary/basair) ومستقلة عن التطبيق. [ترخيص MIT](LICENSE) خاص بكود المكتبة، والكتب والمحتويات الأصلية خارج التوزيعة. أداة Gradle بتحتفظ بترخيصها الأصلي.

لو لقيت مشكلة في البحث، ابعت مثال قصير ينفع نشره مع وضع البحث والكلمات والنتيجة المتوقعة. عند المساهمة بتعديل، ضيف اختبار للحالة وشغّل `./gradlew build`.
