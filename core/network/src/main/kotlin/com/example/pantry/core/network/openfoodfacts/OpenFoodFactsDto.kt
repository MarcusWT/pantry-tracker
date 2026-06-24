package com.example.pantry.core.network.openfoodfacts

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenFoodFactsResponse(
    @SerialName("status") val status: Int,  // 1 = found, 0 = not found
    @SerialName("product") val product: NetworkProduct? = null,
)

@Serializable
data class NetworkProduct(
    @SerialName("product_name") val name: String? = null,
    @SerialName("brands") val brands: String? = null,
    @SerialName("image_front_url") val imageFrontUrl: String? = null,
    @SerialName("ingredients_text") val ingredientsText: String? = null,
    @SerialName("categories") val categories: String? = null,
    @SerialName("quantity") val quantity: String? = null,
)
