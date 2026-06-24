package com.example.pantry.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate

/**
 * Room entity mapping to the "pantry_items" table.
 * Enum fields are stored as their string names for readability and migration safety.
 */
@Entity(tableName = "pantry_items")
data class PantryItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val barcode: String?,
    val name: String,
    val quantityAmount: Int,
    @ColumnInfo(name = "quantity_unit")
    val quantityUnit: String,       // QuantityUnit.name
    @ColumnInfo(name = "storage_location")
    val storageLocation: String,    // StorageLocation.name
    @ColumnInfo(name = "best_before_date")
    val bestBeforeDate: LocalDate?,
    @ColumnInfo(name = "added_at")
    val addedAt: Instant,
    @ColumnInfo(name = "image_url")
    val imageUrl: String?,
    val notes: String?,
)
