package de.christian2003.feature.diagnostics.presentation.ui.log

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.christian2003.core.ui.composables.NavigationBarProtection
import de.christian2003.core.ui.theme.RobotoMono
import de.christian2003.core.ui.theme.customColors
import de.christian2003.feature.diagnostics.R
import de.christian2003.feature.diagnostics.presentation.models.dto.LogEntryUiDto
import de.christian2003.feature.diagnostics.presentation.models.dto.LogLevelUiDto
import de.christian2003.feature.diagnostics.presentation.viewmodels.LogViewModel


/**
 * Screen displays the contents of a log file.
 *
 * @param viewModel     View model.
 * @param onNavigateUp  Callback to navigate up the nav stack.
 */
@Composable
internal fun LogScreen(
    viewModel: LogViewModel,
    onNavigateUp: () -> Unit
) {
    val fileContent: List<LogEntryUiDto>? = viewModel.fileContent

    Scaffold(
        topBar = {
            TopBar(
                filename = viewModel.filename,
                onNavigateUp = onNavigateUp
            )
        }
    ) { innerPadding ->
        if (fileContent == null) {
            //Content is still loading:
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
            //Content has loaded:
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
                itemsIndexed(fileContent) { index, entry ->
                    LogEntry(
                        entry = entry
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
 * Displays a single log entry.
 *
 * @param entry     Log entry to display.
 * @param modifier  Modifier.
 */
@Composable
private fun LogEntry(
    entry: LogEntryUiDto,
    modifier: Modifier = Modifier
) {
    val text: AnnotatedString = buildAnnotatedString {
        //Timestamp:
        if (entry.timestamp != null) {
            withStyle(
                SpanStyle(
                    color = MaterialTheme.colorScheme.outline,
                    fontWeight = FontWeight.Light
                )
            ) {
                append("[${entry.timestamp}] ")
            }
        }

        //Level:
        if (entry.level != null) {
            withStyle(
                SpanStyle(
                    color = when (entry.level) {
                        LogLevelUiDto.Debug -> MaterialTheme.customColors.successColors.success
                        LogLevelUiDto.Info -> MaterialTheme.customColors.successColors.success
                        LogLevelUiDto.Error -> MaterialTheme.colorScheme.error
                        LogLevelUiDto.Fatal -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.primary
                    },
                    fontWeight = FontWeight.ExtraBold
                )
            ) {
                append("[${entry.level}] ")
            }
        }

        //Tag:
        if (entry.tag != null) {
            withStyle(
                SpanStyle(
                    color = MaterialTheme.colorScheme.outline,
                    fontWeight = FontWeight.Light
                )
            ) {
                append("[${entry.tag}]: ")
            }
        }

        //Message:
        withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface)) {
            append(entry.message)
        }
    }

    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(
            fontFamily = RobotoMono
        ),
        //This screen is fairly unimportant for users, and we should make the most of the available
        //screen space. Therefore, use paddings that are not standard and do not match with the
        //rest of the app. These paddings represent the best tradeoffs between readability and
        //use of the available screen real estate:
        modifier = modifier.padding(
            horizontal = 8.dp,
            vertical = 3.dp
        )
    )
}


/**
 * Top bar for the screen.
 *
 * @param filename      File name of the log.
 * @param onNavigateUp  Callback to navigate up the nav stack.
 */
@Composable
private fun TopBar(
    filename: String?,
    onNavigateUp: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = filename ?: stringResource(R.string.log_titlePlaceholder),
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
