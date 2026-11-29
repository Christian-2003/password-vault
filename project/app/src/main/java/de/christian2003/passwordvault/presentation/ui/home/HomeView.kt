package de.christian2003.passwordvault.presentation.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import de.christian2003.core.common.domain.abstraction.LandingPluginContext
import de.christian2003.passwordvault.R
import de.christian2003.passwordvault.presentation.viewmodels.HomeViewModel


/**
 * Home view for the main screen. This is the "landing page" for the entire app.
 *
 * @param viewModel     View model.
 * @param innerPadding  Inner padding of the screen.
 * @param pluginContext Plugin context for the plugins.
 */
@Composable
internal fun HomeView(
    viewModel: HomeViewModel,
    innerPadding: PaddingValues,
    pluginContext: LandingPluginContext
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .animateContentSize()
    ) {
        item {
            AnimatedVisibility(
                visible = viewModel.isUpdateAvailable && !viewModel.isUpdateCardDismissed,
                enter = expandVertically { -it },
                exit = shrinkVertically { -it }
            ) {
                UpdateCard(
                    onDownload = {
                        viewModel.requestDownload()
                    },
                    onDismiss = {
                        viewModel.isUpdateCardDismissed = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal),
                            vertical = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
                        )
                )
            }
        }

        items(viewModel.plugins) { item ->
            item.Content(pluginContext)
        }
    }
}


/**
 * Card displays information that a new version (update) is available for Password Vault.
 *
 * @param onDownload    Callback for downloading the update.
 * @param onDismiss     Callback to dismiss the card without downloading.
 * @param modifier      Modifier.
 */
@Composable
private fun UpdateCard(
    onDownload: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(
                horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal),
                vertical = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(de.christian2003.core.ui.R.drawable.ic_info),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                contentDescription = "",
                modifier = Modifier.padding(end = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal))
            )
            Text(
                text = stringResource(R.string.home_update_text),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.End,
            modifier = modifier.fillMaxWidth()
        ) {
            TextButton(
                onClick = onDismiss
            ) {
                Text(stringResource(R.string.home_update_buttonDismiss))
            }
            TextButton(
                onClick = onDownload
            ) {
                Text(stringResource(R.string.home_update_buttonDownload))
            }
        }
    }
}
