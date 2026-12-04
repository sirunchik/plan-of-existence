package com.poe.app.data.price

import com.google.gson.annotations.SerializedName

/**
 * Файл цен: {"updated_at": "...", "stores": {"<store_id>": {"<product_id>": <цена за фасовку>}}}
 */
data class PriceFile(
    @SerializedName("updated_at") val updatedAt: String,
    val stores: Map<String, Map<String, Double>>
)

/**
 * Источник цен. Реализация по умолчанию — JSON по HTTPS (RemotePriceSource).
 * Позже можно добавить парсер сайта магазина или их API, не меняя остальной код.
 */
interface PriceSource {
    suspend fun fetchPrices(url: String): PriceFile
}
