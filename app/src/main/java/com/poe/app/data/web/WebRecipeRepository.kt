package com.poe.app.data.web

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import java.io.ByteArrayInputStream
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Ищет подробный рецепт по названию блюда, перебирая сайты по очереди.
 * Единственная сетевая функция помимо обновления цен; без сети — честная ошибка.
 */
class WebRecipeRepository(private val sites: List<RecipeSite>) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val userAgent =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/126.0 Safari/537.36"

    suspend fun findDetailedRecipe(query: String): WebRecipe = withContext(Dispatchers.IO) {
        var lastError: Exception? = null
        for (site in sites) {
            try {
                val searchDoc = fetch(site.searchUrl(query))
                val urls = site.parseSearchResults(searchDoc, query)
                for (url in urls) {
                    try {
                        val recipe = site.parseRecipe(fetch(url), url)
                        if (recipe != null) return@withContext recipe
                    } catch (e: Exception) {
                        lastError = e
                    }
                }
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("Похожий рецепт на сайте не найден")
    }

    private fun fetch(url: String): Document {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", userAgent)
            .header("Accept-Language", "ru-RU,ru;q=0.9")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code} для $url")
            val bytes = response.body?.bytes() ?: throw IOException("Пустой ответ")
            // charset=null — jsoup сам определит кодировку из meta (russianfood — windows-1251)
            return Jsoup.parse(ByteArrayInputStream(bytes), null, url)
        }
    }
}
