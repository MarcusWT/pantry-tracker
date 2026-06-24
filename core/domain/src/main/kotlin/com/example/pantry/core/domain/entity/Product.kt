package com.example.pantry.core.domain.entity

/**
 * Product information retrieved from an external source (e.g. Open Food Facts).
 * Used to pre-populate the Add Item form when a barcode is scanned.
 */
data class Product(
    val barcode: Barcode,
    val name: String,
    val brand: String?,
    val imageUrl: String?,
    val ingredients: List<String>,
    val category: String?,
)
