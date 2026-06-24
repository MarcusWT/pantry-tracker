package com.example.pantry.core.database

import com.example.pantry.core.domain.entity.Barcode
import com.example.pantry.core.domain.entity.PantryItem
import com.example.pantry.core.domain.entity.PantryItemId
import com.example.pantry.core.domain.entity.Quantity
import com.example.pantry.core.domain.entity.QuantityUnit
import com.example.pantry.core.domain.entity.StorageLocation

/** Mapper functions between Room entities and domain models. */
object EntityMappers {

    /** Maps a Room entity to the domain model. */
    fun toDomain(entity: PantryItemEntity): PantryItem = PantryItem(
        id = PantryItemId(entity.id),
        barcode = entity.barcode?.let { Barcode(it) },
        name = entity.name,
        quantity = Quantity(
            amount = entity.quantityAmount,
            unit = QuantityUnit.valueOf(entity.quantityUnit),
        ),
        storageLocation = StorageLocation.valueOf(entity.storageLocation),
        bestBeforeDate = entity.bestBeforeDate,
        addedAt = entity.addedAt,
        imageUrl = entity.imageUrl,
        notes = entity.notes,
    )

    /** Maps a domain model to the Room entity (id = 0 signals auto-generate). */
    fun toEntity(item: PantryItem): PantryItemEntity = PantryItemEntity(
        id = item.id.value,
        barcode = item.barcode?.value,
        name = item.name,
        quantityAmount = item.quantity.amount,
        quantityUnit = item.quantity.unit.name,
        storageLocation = item.storageLocation.name,
        bestBeforeDate = item.bestBeforeDate,
        addedAt = item.addedAt,
        imageUrl = item.imageUrl,
        notes = item.notes,
    )
}
