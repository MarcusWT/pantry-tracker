package com.example.pantry.core.network.openfoodfacts

import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path

interface OpenFoodFactsApi {
    @GET("api/v2/product/{barcode}.json")
    @Headers("User-Agent: PantryTracker/1.0 (https://github.com/MarcusWT/pantry-tracker)")
    suspend fun getProduct(@Path("barcode") barcode: String): OpenFoodFactsResponse

    companion object {
        const val BASE_URL = "https://world.openfoodfacts.org/"
    }
}
