package com.example.pantry.core.domain.entity

import kotlinx.datetime.LocalDate

/**
 * An item identified as needing to be purchased, generated from pantry state.
 */
data class ShoppingItem(
    val name: String,
    val storageLocation: StorageLocation,
    val reason: ShoppingReason,
    val currentQuantity: Int?,
    val bestBeforeDate: LocalDate?,
    val imageUrl: String?,
)

enum class ShoppingReason(val priority: Int) {
    /** Item has passed its best-before date */
    EXPIRED(priority = 3),

    /** Item is expiring within the configured warning threshold */
    EXPIRING_SOON(priority = 2),

    /** Item quantity is at or below 1 unit */
    LOW_QUANTITY(priority = 1),
}
