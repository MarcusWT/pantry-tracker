package com.example.pantry.core.domain.port

import com.example.pantry.core.domain.entity.Barcode
import com.example.pantry.core.domain.entity.Product

/**
 * Driven port (outbound): resolves a barcode string to product information.
 * Implemented by OpenFoodFactsGateway in :core:data.
 */
interface ProductLookupGateway {
    /**
     * Look up product information for the given barcode.
     * Returns null if no product is found or if the lookup fails gracefully.
     */
    suspend fun lookupByBarcode(barcode: Barcode): Product?
}
