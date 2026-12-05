package de.christian2003.core.ui.model

import androidx.compose.ui.graphics.Color


/**
 * DTO for a single item of a bar chart.
 *
 * @param value Value of the item.
 * @param label Label of the item.
 * @param color Color of the item.
 */
data class BarChartItemUiDto(
    val value: Float,
    val label: String,
    val color: Color
)
