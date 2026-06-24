package com.example.pantry.core.designsystem.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pantry.core.designsystem.theme.ExpiryExpiredRed
import com.example.pantry.core.designsystem.theme.ExpiryExpiredRedContainer
import com.example.pantry.core.designsystem.theme.ExpiryOkGreen
import com.example.pantry.core.designsystem.theme.ExpiryOkGreenContainer
import com.example.pantry.core.designsystem.theme.ExpiryWarnAmber
import com.example.pantry.core.designsystem.theme.ExpiryWarnAmberContainer

enum class ExpiryStatus {
    EXPIRED,
    EXPIRING_SOON,
    OK,
}

/**
 * A colour-coded chip indicating an item's expiry status.
 * Red = expired, Amber = expiring soon, Green = ok.
 */
@Composable
fun ExpiryStatusChip(
    status: ExpiryStatus,
    label: String,
    modifier: Modifier = Modifier,
) {
    val (containerColor, labelColor) = when (status) {
        ExpiryStatus.EXPIRED -> ExpiryExpiredRedContainer to ExpiryExpiredRed
        ExpiryStatus.EXPIRING_SOON -> ExpiryWarnAmberContainer to ExpiryWarnAmber
        ExpiryStatus.OK -> ExpiryOkGreenContainer to ExpiryOkGreen
    }

    SuggestionChip(
        onClick = {},
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = labelColor,
            )
        },
        colors = SuggestionChipDefaults.suggestionChipColors(
            containerColor = containerColor,
        ),
        border = SuggestionChipDefaults.suggestionChipBorder(
            enabled = true,
            borderColor = labelColor,
        ),
        modifier = modifier,
    )
}
