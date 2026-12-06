package de.christian2003.feature.diagnostics.presentation.ui.storage

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.christian2003.core.ui.composables.Headline
import de.christian2003.core.ui.composables.HelpCard
import de.christian2003.core.ui.composables.ListItemContainer
import de.christian2003.core.ui.composables.NavigationBarProtection
import de.christian2003.core.ui.composables.Shape
import de.christian2003.core.ui.composables.SimpleBarChart
import de.christian2003.core.ui.model.BarChartItemUiDto
import de.christian2003.core.ui.theme.customColors
import de.christian2003.feature.diagnostics.R
import de.christian2003.feature.diagnostics.presentation.models.dto.StorageItemUiDto
import de.christian2003.feature.diagnostics.presentation.models.dto.StorageNavDestUiDto
import de.christian2003.feature.diagnostics.presentation.models.dto.StorageResultUiDto
import de.christian2003.feature.diagnostics.presentation.viewmodels.StorageViewModel


/**
 * Screen through which users can see the storage 'analysis' of Password Vault.
 *
 * @param viewModel         View model.
 * @param onNavigateUp      Callback to navigate up the nav stack.
 * @param onNavigateToLogs  Callback to navigate to the list of logs.
 */
@Composable
internal fun StorageScreen(
    viewModel: StorageViewModel,
    onNavigateUp: () -> Unit,
    onNavigateToLogs: () -> Unit
) {
    val storageResult: StorageResultUiDto? = viewModel.storageResult
    val chartColors: List<Color> = MaterialTheme.customColors.chartColors

    Scaffold(
        topBar = {
            TopBar(
                onNavigateUp = onNavigateUp
            )
        }
    ) { innerPadding ->
        if (storageResult == null) {
            //Data is loading:
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LoadingIndicator()
            }
        } else {
            //Data is available:
            val bottomPadding: Dp = innerPadding.calculateBottomPadding()

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = innerPadding.calculateStartPadding(LocalLayoutDirection.current),
                        top = innerPadding.calculateTopPadding(),
                        end = innerPadding.calculateEndPadding(LocalLayoutDirection.current)
                    )
            ) {
                item {
                    AnimatedVisibility(viewModel.isHelpCardVisible) {
                        HelpCard(
                            text = stringResource(R.string.storage_help),
                            onDismiss = {
                                viewModel.dismissHelpCard()
                            },
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal),
                                vertical = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
                            )
                        )
                    }
                }
                item {
                    TopSection(
                        storageResult = storageResult,
                        chartColors = chartColors,
                        onFormatSize = { size ->
                            viewModel.formatSize(size)
                        },
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal),
                            vertical = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
                        )
                    )
                }
                item {
                    Headline(
                        title = stringResource(R.string.storage_itemsHeadline)
                    )
                }
                itemsIndexed(storageResult.items) { index, item ->
                    val isLast: Boolean = index == storageResult.items.size - 1

                    StorageItem(
                        item = item,
                        isFirst = index == 0,
                        isLast = isLast,
                        totalSize = storageResult.totalAppSize,
                        color = if (!isLast) {
                            chartColors[index % chartColors.size]
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        onFormatSize = { size ->
                            viewModel.formatSize(size)
                        },
                        onNavigateToDest = { navDestination ->
                            when (navDestination) {
                                StorageNavDestUiDto.Logs -> onNavigateToLogs()
                                else -> { /* No navigation */ }
                            }
                        }
                    )
                }

                item {
                    Box(modifier = Modifier.height(bottomPadding))
                }
            }

            NavigationBarProtection(bottomPadding)
        }
    }
}


/**
 * Top section of the screen.
 *
 * @param storageResult Storage result.
 * @param chartColors   Colors for the bar chart.
 * @param onFormatSize  Callback to format a size (in bytes).
 * @param modifier      Modifier.
 */
@Composable
private fun TopSection(
    storageResult: StorageResultUiDto,
    chartColors: List<Color>,
    onFormatSize: (size: Long) -> String,
    modifier: Modifier = Modifier
) {
    val context: Context = LocalContext.current

    val items: List<BarChartItemUiDto> = storageResult.items
        .mapIndexed { index, item ->
            val value: Float = (item.size.toDouble() / storageResult.totalAppSize.toDouble()).toFloat()
            val label: String = context.getString(item.labelId)
            val color: Color = chartColors[index % chartColors.size]

            BarChartItemUiDto(value, label, color)
        }
        .dropLast(1) //Last item is app installation

    Column(
        modifier = modifier
    ) {
        Text(
            text = stringResource(R.string.storage_totalUsedLabel, onFormatSize(storageResult.totalAppSize)),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.headlineMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        SimpleBarChart(
            items = items,
            backgroundColor = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical))
                .height(48.dp)
        )

        val deviceTotalFormatted: String = onFormatSize(storageResult.deviceTotalSize)
        val deviceFreeFormatted: String = onFormatSize(storageResult.deviceFreeSize)
        Text(
            text = stringResource(R.string.storage_totalDeviceLabel, deviceTotalFormatted, deviceFreeFormatted),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}


/**
 * Displays a single storage item from the list of storage items.
 *
 * @param item              Item to display.
 * @param isFirst           Whether it is the first item in the list.
 * @param isLast            Whether it is the last item in the list.
 * @param totalSize         Total size of the app installation.
 * @param color             Color for the item.
 * @param onFormatSize      Callback to format a size (in bytes).
 * @param onNavigateToDest  Callback to navigate to any navigation destination.
 * @param modifier          Modifier.
 */
@Composable
private fun StorageItem(
    item: StorageItemUiDto,
    isFirst: Boolean,
    isLast: Boolean,
    totalSize: Long,
    color: Color,
    onFormatSize: (size: Long) -> String,
    onNavigateToDest: (navDestination: StorageNavDestUiDto) -> Unit,
    modifier: Modifier = Modifier
) {
    val label: String = stringResource(item.labelId)
    val barChartItem: List<BarChartItemUiDto> = listOf(
        BarChartItemUiDto(
            value = (item.size.toDouble() / totalSize.toDouble()).toFloat(),
            label = label,
            color = color
        )
    )

    ListItemContainer(
        isFirst = isFirst,
        isLast = isLast,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(item.navDestination != StorageNavDestUiDto.None) {
                    onNavigateToDest(item.navDestination)
                }
                .padding(
                    horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal),
                    vertical = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
                )
        ) {
            if (item.iconId != null) {
                Shape(
                    shape = MaterialShapes.SoftBurst,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .padding(end = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal))
                        .size(dimensionResource(de.christian2003.core.ui.R.dimen.image_m))
                ) {
                    Icon(
                        painter = painterResource(item.iconId),
                        contentDescription = "",
                        tint = color,
                        modifier = Modifier.size(dimensionResource(de.christian2003.core.ui.R.dimen.image_xs))
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = label,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(end = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal))
                            .weight(1f)
                    )
                    Text(
                        text = onFormatSize(item.size),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1
                    )
                }

                SimpleBarChart(
                    items = barChartItem,
                    backgroundColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical))
                        .height(8.dp)
                )
            }

            if (item.navDestination != StorageNavDestUiDto.None) {
                Icon(
                    painter = painterResource(de.christian2003.core.ui.R.drawable.ic_next),
                    contentDescription = "",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .padding(start = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal))
                        .size(dimensionResource(de.christian2003.core.ui.R.dimen.image_xxs))
                )
            }
            else {
                Box(
                    modifier = Modifier
                        .padding(start = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal))
                        .size(dimensionResource(de.christian2003.core.ui.R.dimen.image_xxs))
                )
            }
        }
    }
}


/**
 * Top app bar for the screen.
 *
 * @param onNavigateUp  Callback to navigate up the nav stack.
 */
@Composable
private fun TopBar(
    onNavigateUp: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.storage_title),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            IconButton(
                onClick = onNavigateUp
            ) {
                Icon(
                    painter = painterResource(de.christian2003.core.ui.R.drawable.ic_back),
                    contentDescription = ""
                )
            }
        }
    )
}
