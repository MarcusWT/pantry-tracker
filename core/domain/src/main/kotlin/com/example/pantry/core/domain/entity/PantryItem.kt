package com.example.pantry.core.domain.entity

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

/**
 * Core domain entity representing a single item tracked in the pantry.
 * This is a pure Kotlin data class with no Android or framework dependencies.
 */
data class PantryItem(
    val id: PantryItemId,
    val barcode: Barcode?,
    val name: String,
    val quantity: Quantity,
    val storageLocation: StorageLocation,
    val bestBeforeDate: LocalDate?,
    val addedAt: Instant,
    val imageUrl: String? = null,
    val notes: String? = null,
)

@JvmInline
value class PantryItemId(val value: Long)

@JvmInline
value class Barcode(val value: String)

data class Quantity(
    val amount: Int,
    val unit: QuantityUnit,
)

enum class QuantityUnit(val displayName: String) {
    UNITS("units"),
    GRAMS("g"),
    KILOGRAMS("kg"),
    MILLILITRES("ml"),
    LITRES("L"),
    SLICES("slices"),
    PORTIONS("portions"),
}

enum class StorageLocation(val displayName: String) {
    FRIDGE("Fridge"),
    FREEZER("Freezer"),
    PANTRY("Pantry"),
}
