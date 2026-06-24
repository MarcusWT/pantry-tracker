package com.example.pantry.core.network

import com.example.pantry.core.network.openfoodfacts.OpenFoodFactsApi
import com.example.pantry.core.network.themealdb.TheMealDbApi
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

object NetworkFactory {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private fun buildOkHttpClient(enableLogging: Boolean): OkHttpClient {
        return OkHttpClient.Builder()
            .apply {
                if (enableLogging) {
                    addInterceptor(
                        HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BODY
                        }
                    )
                }
            }
            .build()
    }

    fun createOpenFoodFactsApi(enableLogging: Boolean = false): OpenFoodFactsApi {
        return Retrofit.Builder()
            .baseUrl(OpenFoodFactsApi.BASE_URL)
            .client(buildOkHttpClient(enableLogging))
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(OpenFoodFactsApi::class.java)
    }

    fun createTheMealDbApi(enableLogging: Boolean = false): TheMealDbApi {
        return Retrofit.Builder()
            .baseUrl(TheMealDbApi.BASE_URL)
            .client(buildOkHttpClient(enableLogging))
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(TheMealDbApi::class.java)
    }
}
