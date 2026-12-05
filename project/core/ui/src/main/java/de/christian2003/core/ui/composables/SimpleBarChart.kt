package de.christian2003.core.ui.composables

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import de.christian2003.core.ui.model.BarChartItemUiDto


/**
 * Displays a simple bar chart which consists of a single horizontal row.
 *
 * @param items             Items for the bar chart.
 * @param modifier          Modifier.
 * @param backgroundColor   Background color for the bar.
 */
@Composable
fun SimpleBarChart(
    items: List<BarChartItemUiDto>,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.outlineVariant
) {
    Canvas(
        modifier = modifier
            .clip(MaterialTheme.shapes.extraLargeIncreased)
            .background(backgroundColor)
    ) {
        val cumulatedValues: MutableList<Float> = mutableListOf()
        var currentSum = 0f
        items.forEach { item ->
            currentSum += item.value
            cumulatedValues.add(currentSum)
        }

        //Reverse order is required so that the first item is drawn on top of later items
        items.reversed().forEachIndexed { index, item ->
            val cumulatedValue: Float = cumulatedValues[items.size - index - 1]
            val width: Float = size.width * cumulatedValue

            drawRoundRect(
                color = item.color,
                size = Size(width, size.height),
                cornerRadius = CornerRadius(100f, 100f)
            )
        }
    }
}
