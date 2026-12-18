package de.christian2003.feature.export.presentation.ui.shared

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import de.christian2003.feature.export.domain.entities.ServiceProgress
import de.christian2003.feature.export.R


/**
 * View displays the progress updates to the user while their import / export runs.
 *
 * @param progress          Current progress.
 * @param canNavigateAway   Indicates whether users can navigate away from this screen while the
 *                          import / export runs.
 * @param onNavigateUp      Callback to navigate up the nav stack.
 * @param modifier          Modifier.
 */
@Composable
internal fun ProgressView(
    progress: ServiceProgress,
    canNavigateAway: Boolean,
    onNavigateUp: () -> Unit,
    onShowSnackbarMessage: (message: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context: Context = LocalContext.current
    var buttonsVisible: Boolean by rememberSaveable { mutableStateOf(true) }

    BackHandler {
        if (canNavigateAway) {
            onNavigateUp()
        }
        else {
            onShowSnackbarMessage(context.getString(R.string.progress_snackbarStay))
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .padding(
                horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal)
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (progress.progress == 0f) {
                CircularWavyProgressIndicator()
            }
            else {
                CircularProgressIndicator(
                    progress = { progress.progress }
                )
            }
            Text(
                text = stringResource(R.string.progress_labelProcessing),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical))
            )
            Text(
                text = if (canNavigateAway) {
                    stringResource(R.string.progress_labelLeave)
                } else {
                    stringResource(R.string.progress_labelStay)
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical))
            )
            if (canNavigateAway) {
                AnimatedVisibility(buttonsVisible) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = onNavigateUp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical))
                        ) {
                            Text(stringResource(R.string.progress_buttonContinue))
                        }
                        OutlinedButton(
                            onClick = {
                                buttonsVisible = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical))
                        ) {
                            Text(stringResource(R.string.progress_buttonStay))
                        }
                    }
                }
            }
        }
    }
}
