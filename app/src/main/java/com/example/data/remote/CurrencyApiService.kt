package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class CbrDailyResponse(
    @Json(name = "Date") val date: String? = null,
    @Json(name = "Valute") val valute: Map<String, CbrValuteItem>? = null
)

@JsonClass(generateAdapter = true)
data class CbrValuteItem(
    @Json(name = "CharCode") val charCode: String = "",
    @Json(name = "Nominal") val nominal: Int = 1,
    @Json(name = "Value") val value: Double = 0.0
)

interface CurrencyApiService {
    @GET("daily_json.js")
    suspend fun getDailyRates(): CbrDailyResponse

    companion object {
        private const val BASE_URL = "https://www.cbr-xml-daily.ru/"

        fun create(): CurrencyApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val client = OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(8, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(CurrencyApiService::class.java)
        }
    }
}
