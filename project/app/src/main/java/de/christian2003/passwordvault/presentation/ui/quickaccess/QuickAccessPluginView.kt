package de.christian2003.passwordvault.presentation.ui.quickaccess

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import de.christian2003.core.common.domain.abstraction.LandingPluginContext
import de.christian2003.passwordvault.R
import de.christian2003.passwordvault.presentation.models.dto.QuickAccessItemUiDto
import de.christian2003.passwordvault.presentation.viewmodels.QuickAccessViewModel


/**
 * View for the landing page plugin that displays the quick access.
 *
 * @param context   Plugin context.
 * @param viewModel View model.
 */
@Composable
internal fun QuickAccessPluginView(
    context: LandingPluginContext,
    viewModel: QuickAccessViewModel = hiltViewModel()
) {
    LazyRow(
        modifier = Modifier.padding(
            vertical = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
        )
    ) {
        item {
            Box(Modifier.width(dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal)))
        }

        items(viewModel.items) { item ->
            QuickAccessItem(
                item = item,
                onClick = { destination ->
                    context.navigate(destination)
                },
                modifier = Modifier
                    .width(96.dp)
                    .padding(end = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal))
            )
        }

        item {
            Box(Modifier.width(dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal)))
        }
    }
}


/**
 * Displays a single item in the quick access plugin.
 *
 * @param item      Item to display.
 * @param onClick   Callback for when the item is clicked.
 * @param modifier  Modifier.
 */
@Composable
private fun QuickAccessItem(
    item: QuickAccessItemUiDto,
    onClick: (destination: Any) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        FilledIconButton(
            onClick = {
                onClick(item.navigationDestination)
            },
            colors = IconButtonDefaults.filledIconButtonColors().copy(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier.size(dimensionResource(de.christian2003.core.ui.R.dimen.image_l))
        ) {
            Icon(
                painter = painterResource(item.iconId),
                contentDescription = "",
                modifier = Modifier.size(dimensionResource(de.christian2003.core.ui.R.dimen.image_s))
            )
        }
        Text(
            text = stringResource(item.labelId),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium.copy(hyphens = Hyphens.Auto),
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical) / 2)
        )
    }
}
