package com.example.pantry.core.domain.usecase

import com.example.pantry.core.domain.entity.Barcode
import com.example.pantry.core.domain.entity.Product
import com.example.pantry.core.domain.port.ProductLookupGateway

/** Use case: look up product information for a scanned barcode. */
class LookupProductUseCase(
    private val gateway: ProductLookupGateway,
) {
    sealed interface Result {
        data class Found(val product: Product) : Result
        data object NotFound : Result
        data class Error(val message: String) : Result
    }

    suspend operator fun invoke(barcode: Barcode): Result = runCatching {
        val product = gateway.lookupByBarcode(barcode)
        if (product != null) Result.Found(product) else Result.NotFound
    }.getOrElse { Result.Error(it.message ?: "Lookup failed") }
}
