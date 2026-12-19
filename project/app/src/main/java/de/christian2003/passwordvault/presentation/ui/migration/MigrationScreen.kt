package de.christian2003.passwordvault.presentation.ui.migration

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import de.christian2003.core.ui.theme.customColors
import de.christian2003.passwordvault.R
import de.christian2003.passwordvault.presentation.models.states.MigrationScreenState
import de.christian2003.passwordvault.presentation.viewmodels.MigrationViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch


/**
 * Screen on which users must wait while data migration is performed in the background.
 *
 * @param viewModel     View model.
 * @param onContinue    Callback to continue to the app after migration.
 */
@Composable
internal fun MigrationScreen(
    viewModel: MigrationViewModel,
    onContinue: () -> Unit
) {
    val context: Context = LocalContext.current
    val scope: CoroutineScope = rememberCoroutineScope()
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }

    val invokeOnContinue: () -> Unit = {
        if (viewModel.state == MigrationScreenState.Finished || viewModel.state == MigrationScreenState.Failed) {
            onContinue()
        }
        else {
            //Suppress navigation while migration runs:
            scope.launch {
                snackbarHostState.showSnackbar(context.getString(R.string.migration_snackbarStay))
            }
        }
    }

    BackHandler {
        invokeOnContinue()
    }

    Scaffold(
        topBar = {
            TopBar()
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    painter = painterResource(R.drawable.migration),
                    contentDescription = "",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .padding(
                            horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal),
                            vertical = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
                        )
                        .width(dimensionResource(de.christian2003.core.ui.R.dimen.image_xxxl))
                )
            }


            when (viewModel.state) {
                MigrationScreenState.Running -> {
                    //Loading indicator:
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
                            )
                    ) {
                        LoadingIndicator()
                    }

                    Text(
                        text = stringResource(R.string.migration_text),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal),
                                top = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical),
                                end = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal)
                            )
                    )
                    Text(
                        text = stringResource(R.string.migration_subtext),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal),
                                end = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal),
                                bottom = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
                            )
                    )
                }

                MigrationScreenState.Failed, MigrationScreenState.Finished -> {
                    val isFailed: Boolean = viewModel.state == MigrationScreenState.Failed

                    Icon(
                        painter = painterResource(de.christian2003.core.ui.R.drawable.ic_check_filled),
                        contentDescription = "",
                        tint = if (isFailed) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.customColors.successColors.success
                        },
                        modifier = Modifier
                            .padding(
                                bottom = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
                            )
                            .size(dimensionResource(de.christian2003.core.ui.R.dimen.image_l))
                    )

                    Text(
                        text = if (isFailed) {
                            stringResource(R.string.migration_messageFailed)
                        } else {
                            stringResource(R.string.migration_messageFinished)
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal)
                            )
                    )
                    Text(
                        text = stringResource(R.string.migration_caption),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal)
                            )
                    )
                    Button(
                        onClick = invokeOnContinue
                    ) {
                        Text(stringResource(R.string.migration_buttonContinue))
                    }
                }
            }
        }
    }
}


/**
 * Displays the top app bar.
 */
@Composable
private fun TopBar() {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.migration_title),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    )
}
