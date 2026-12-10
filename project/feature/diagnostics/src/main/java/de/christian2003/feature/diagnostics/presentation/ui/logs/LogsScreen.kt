package de.christian2003.feature.diagnostics.presentation.ui.logs

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.christian2003.core.ui.composables.Headline
import de.christian2003.core.ui.composables.HelpCard
import de.christian2003.core.ui.composables.ListItemContainer
import de.christian2003.core.ui.composables.NavigationBarProtection
import de.christian2003.core.ui.composables.Shape
import de.christian2003.feature.diagnostics.R
import de.christian2003.feature.diagnostics.presentation.models.dto.LogUiDto
import de.christian2003.feature.diagnostics.presentation.viewmodels.LogsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate


/**
 * Screen through which users can view a list of all logs.
 *
 * @param viewModel         View model.
 * @param onNavigateUp      Callback to navigate up the nav stack.
 * @param onNavigateToLog   Callback to navigate to a specific log.
 */
@Composable
internal fun LogsScreen(
    viewModel: LogsViewModel,
    onNavigateUp: () -> Unit,
    onNavigateToLog: (filename: String) -> Unit
) {
    val scope: CoroutineScope = rememberCoroutineScope()
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }

    val context: Context = LocalContext.current

    val allLogFiles: List<LogUiDto>? = viewModel.allLogFiles

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val result: Boolean = viewModel.exportLogs(uri)

                val message: String = if (result) {
                    context.getString(R.string.logs_exportSuccess)
                } else {
                    context.getString(R.string.logs_exportError)
                }

                snackbarHostState.showSnackbar(message)
            }
        }
    }

    Scaffold(
        topBar = {
            TopBar(
                onNavigateUp = onNavigateUp
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { innerPadding ->
        if (allLogFiles == null) {
            //Files are loading:
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LoadingIndicator()
            }
        }
        else {
            //Files have been loaded:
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
                            text = stringResource(R.string.logs_help),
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
                        retentionDays = viewModel.retentionDays,
                        onExportClick = {
                            val now: LocalDate = LocalDate.now()
                            val nowFormatted: String = viewModel.formatDate(now)
                            val filename: String = context.getString(R.string.logs_exportFilename, nowFormatted)

                            exportLauncher.launch(filename)
                        }
                    )
                }

                item {
                    Headline(stringResource(R.string.logs_listHeadline))
                }

                itemsIndexed(allLogFiles) { index, file ->
                    LogListItem(
                        log = file,
                        isFirst = index == 0,
                        isLast = index == allLogFiles.size - 1,
                        onView = { log ->
                            onNavigateToLog(log.name)
                        },
                        onFormatSize = { bytes ->
                            viewModel.formatSize(bytes)
                        },
                        onFormatDate = { date ->
                            viewModel.formatDate(date)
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


@Composable
private fun TopSection(
    retentionDays: Int,
    onExportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal)
            )
    ) {
        Text(
            text = stringResource(R.string.logs_infoLabel, retentionDays),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedButton(
            onClick = onExportClick
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painterResource(de.christian2003.core.ui.R.drawable.ic_upload),
                    contentDescription = "",
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(stringResource(R.string.logs_exportButton))
            }
        }
    }
}


/**
 * Displays a single log in a list.
 *
 * @param log           Log to display.
 * @param isFirst       Whether this is the first item in the list.
 * @param isLast        Whether this is the last item in the list.
 * @param onView        Callback to view the log content.
 * @param onFormatSize  Callback to format a size in bytes.
 * @param onFormatDate  Callback to format a date.
 * @param modifier      Modifier.
 */
@Composable
private fun LogListItem(
    log: LogUiDto,
    isFirst: Boolean,
    isLast: Boolean,
    onView: (log: LogUiDto) -> Unit,
    onFormatSize: (bytes: Long) -> String,
    onFormatDate: (date: LocalDate) -> String,
    modifier: Modifier = Modifier
) {
    ListItemContainer(
        isFirst = isFirst,
        isLast = isLast,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onView(log)
                }
                .padding(
                    horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal),
                    vertical = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
                )
        ) {
            Shape(
                shape = MaterialShapes.SoftBurst,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .padding(end = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical))
                    .size(dimensionResource(de.christian2003.core.ui.R.dimen.image_m))
            ) {
                Icon(
                    painter = painterResource(de.christian2003.core.ui.R.drawable.ic_file),
                    contentDescription = "",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(dimensionResource(de.christian2003.core.ui.R.dimen.image_xs))
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = log.name,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.MiddleEllipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = onFormatDate(log.date),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal))
                    )

                    Text(
                        text = onFormatSize(log.size),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}


/**
 * Top bar for the screen.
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
                text = stringResource(R.string.logs_title),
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
