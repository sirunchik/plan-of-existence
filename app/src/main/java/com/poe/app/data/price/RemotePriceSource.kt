package com.poe.app.data.price

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

class RemotePriceSource : PriceSource {

    private interface PriceApi {
        @GET
        suspend fun getPrices(@Url url: String): PriceFile
    }

    private val api: PriceApi = Retrofit.Builder()
        .baseUrl("https://localhost/") // реальный адрес передаётся через @Url
        .client(
            OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()
        )
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(PriceApi::class.java)

    override suspend fun fetchPrices(url: String): PriceFile = api.getPrices(url)
}
