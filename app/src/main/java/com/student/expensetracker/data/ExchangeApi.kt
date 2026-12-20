package com.student.expensetracker.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

/** JSON returned by the exchange-rate API: {"result":"success","rates":{"USD":0.0035,...}} */
data class RatesResponse(
    val result: String?,
    val rates: Map<String, Double>?
)

/** Retrofit interface: one GET request that returns today's rates for a base currency. */
interface ExchangeApi {
    @GET("v6/latest/{base}")
    suspend fun latest(@Path("base") base: String): RatesResponse
}

/** Single shared Retrofit client (free API, no key needed). */
object ExchangeClient {
    val api: ExchangeApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://open.er-api.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExchangeApi::class.java)
    }
}
