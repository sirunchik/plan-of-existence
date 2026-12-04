package com.poe.app.data.web

import org.jsoup.nodes.Document
import java.net.URLEncoder

/**
 * Парсер russianfood.com.
 *
 * Поиск: GET /search/simple/index.php?ssgrtype=bytype&sskw_title=<query>
 * ВАЖНО: сайт принимает запрос в windows-1251 URL-кодировке (UTF-8 даёт «ничего не найдено»).
 * Результаты: td.rcp_wi_title a (название + ссылка recipe.php?rid=...).
 * Страница рецепта (windows-1251, jsoup определяет по meta):
 *   название — h1.title
 *   ингредиенты — tr[class^=ingr_tr] td span ("Название - количество")
 *   шаги — div.step_images_n > div.step_n > p
 */
class RussianFoodSite : RecipeSite {
    override val name = "russianfood.com"
    override val baseUrl = "https://www.russianfood.com"

    override fun searchUrl(query: String): String =
        "$baseUrl/search/simple/index.php?ssgrtype=bytype&sskw_title=" +
                URLEncoder.encode(query, "windows-1251")

    override fun parseSearchResults(doc: Document, query: String): List<String> {
        val words = query.lowercase()
            .split(Regex("[^а-яёa-z0-9]+"))
            .filter { it.length > 2 }
        // Только блок результатов (td.rcp_wi_title), сайдбар «Новые рецепты» игнорируем
        val results = doc.select("td.rcp_wi_title a[href*=recipe.php?rid=]")
            .map { a ->
                val title = a.text().lowercase()
                val score = words.count { title.contains(it) }
                a.attr("abs:href") to score
            }
            .filter { it.first.isNotBlank() }
            .distinctBy { it.first }
        // Берём только релевантные (хотя бы одно значимое слово совпало)
        return results
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }
            .take(3)
    }

    override fun parseRecipe(doc: Document, url: String): WebRecipe? {
        val title = doc.selectFirst("h1.title")?.text()?.trim().orEmpty()
        val ingredients = doc.select("tr[class^=ingr_tr] td span")
            .map { it.text().trim() }
            .filter { it.isNotBlank() }
        val steps = doc.select("div.step_images_n > div.step_n")
            .mapNotNull { step -> step.selectFirst("p")?.text()?.trim() }
            .filter { it.isNotBlank() }
        if (title.isEmpty() || (ingredients.isEmpty() && steps.isEmpty())) return null
        return WebRecipe(
            title = title,
            url = url,
            sourceName = name,
            ingredients = ingredients,
            steps = steps
        )
    }
}
