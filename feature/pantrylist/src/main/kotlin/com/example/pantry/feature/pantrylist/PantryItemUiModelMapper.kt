package com.example.pantry.feature.pantrylist

import com.example.pantry.core.domain.entity.PantryItem
import kotlinx.datetime.LocalDate

fun PantryItem.toUiModel(today: LocalDate): PantryItemUiModel {
    val quantityText = "${quantity.amount} ${quantity.unit.displayName}"

    val daysUntilExpiry: Long? = bestBeforeDate?.toEpochDays()?.toLong()
        ?.minus(today.toEpochDays().toLong())

    val expiryLabel: String? = when {
        daysUntilExpiry == null -> null
        daysUntilExpiry < 0 -> {
            val days = -daysUntilExpiry
            if (days == 1L) "Expired 1 day ago" else "Expired $days days ago"
        }
        daysUntilExpiry == 0L -> "Expires today"
        daysUntilExpiry == 1L -> "Expires tomorrow"
        else -> "Expires in $daysUntilExpiry days"
    }

    val expiryStatus: ExpiryUiStatus = when {
        daysUntilExpiry == null -> ExpiryUiStatus.UNKNOWN
        daysUntilExpiry < 0 -> ExpiryUiStatus.EXPIRED
        daysUntilExpiry <= 3 -> ExpiryUiStatus.EXPIRING_SOON
        else -> ExpiryUiStatus.OK
    }

    return PantryItemUiModel(
        id = id.value,
        name = name,
        quantityText = quantityText,
        locationName = storageLocation.displayName,
        expiryLabel = expiryLabel,
        expiryStatus = expiryStatus,
        imageUrl = imageUrl,
    )
}
