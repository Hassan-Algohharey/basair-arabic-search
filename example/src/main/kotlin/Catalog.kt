import io.github.hassanalgohharey.basair.search.ArabicSearchIndex
import io.github.hassanalgohharey.basair.search.SearchMode

private data class Product(val sku: String, val title: String, val inStock: Boolean)

fun main(args: Array<String>) {
    val products = listOf(
        Product("N-01", "دَفْتَر أَحْمَر ١٢٠ صفحة", false),
        Product("N-02", "دَفْتَر أَزْرَق ١٢٠ صفحة", true),
        Product("N-03", "دَفْتَر أَخْضَر ٨٠ صفحة", true),
        Product("P-04", "قَلَم أَزْرَق", true)
    )
    val catalog = ArabicSearchIndex(products, SearchMode.CATALOG) { "${it.sku} ${it.title}" }
    fun available(query: String, limit: Int = 10) = catalog.search(query, limit) { it.inStock }

    check(available("۱۲۰ دفتر") == available("دَفْتَر 120"))
    check(available("١٢٠", limit = 1).single().sku == "N-02")
    check(available("ازرق n-٠٢").single().sku == "N-02")
    check(available("احمر").isEmpty())

    val query = if (args.isEmpty()) "۱۲۰ دفتر" else args.joinToString(" ")
    val results = available(query)
    if (results.isEmpty()) println("لا توجد منتجات متاحة")
    results.forEach { println("${it.sku} · ${it.title}") }
}
