package com.example.pantry.core.data.gateway

import com.example.pantry.core.domain.entity.Barcode
import com.example.pantry.core.domain.entity.Product
import com.example.pantry.core.domain.port.ProductLookupGateway
import com.example.pantry.core.network.openfoodfacts.OpenFoodFactsApi
import com.example.pantry.core.network.openfoodfacts.NetworkProduct
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * Secondary adapter: implements [ProductLookupGateway] using the Open Food Facts REST API.
 * Returns null gracefully on any network or parsing error.
 */
class OpenFoodFactsGateway(
    private val api: OpenFoodFactsApi,
    private val dispatcher: CoroutineDispatcher,
) : ProductLookupGateway {

    override suspend fun lookupByBarcode(barcode: Barcode): Product? =
        withContext(dispatcher) {
            runCatching {
                val response = api.getProduct(barcode.value)
                if (response.status == 1) {
                    response.product?.toDomain(barcode)
                } else {
                    null
                }
            }.getOrNull()
        }

    private fun NetworkProduct.toDomain(barcode: Barcode): Product {
        val rawIngredients = ingredientsText.orEmpty()
        // Parse a basic comma/period separated ingredients list
        val parsedIngredients = rawIngredients
            .split(",", ";", ".")
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() && it.length < 50 }
            .take(20)

        return Product(
            barcode = barcode,
            name = name?.trim().orEmpty().ifBlank { "Unknown Product" },
            brand = brands?.trim()?.ifBlank { null },
            imageUrl = imageFrontUrl?.trim()?.ifBlank { null },
            ingredients = parsedIngredients,
            category = categories?.split(",")?.firstOrNull()?.trim()?.ifBlank { null },
        )
    }
}
