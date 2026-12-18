package de.christian2003.feature.accounts.ui.shared

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import de.christian2003.core.ui.composables.ListItemContainer
import de.christian2003.core.ui.composables.Shape
import de.christian2003.data.accounts.domain.entities.AccountDescriptor
import de.christian2003.feature.accounts.R


/**
 * Displays a list item for an account descriptor.
 *
 * @param accountDescriptor Descriptor for which to display the list item.
 * @param isFirst           Whether the descriptor is the first in the list.
 * @param isLast            Whether the descriptor is the last in the list.
 * @param onEdit            Callback invoked to edit the account.
 * @param onDelete          Callback invoked to delete the account.
 * @param onQueryIcon       Callback invoked to query the account icon.
 */
@Composable
internal fun AccountDescriptorListItem(
    accountDescriptor: AccountDescriptor,
    isFirst: Boolean,
    isLast: Boolean,
    onEdit: (AccountDescriptor) -> Unit,
    onDelete: (AccountDescriptor) -> Unit,
    onQueryIcon: suspend (AccountDescriptor) -> Drawable?
) {
    var isDropdownVisible: Boolean by remember { mutableStateOf(false) }
    val icon: Drawable? by produceState(null) {
        value = onQueryIcon(accountDescriptor)
    }

    ListItemContainer(
        isFirst = isFirst,
        isLast = isLast
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onEdit(accountDescriptor)
                }
                .padding(
                    start = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal),
                    top = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical),
                    end = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal) - 12.dp,
                    bottom = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
                )
        ) {
            //Icon:
            if (icon == null) {
                val firstChar: Char? = accountDescriptor.name.firstOrNull { !it.isWhitespace() }
                Shape(
                    shape = MaterialShapes.Clover8Leaf,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(dimensionResource(de.christian2003.core.ui.R.dimen.image_m))
                ) {
                    Text(
                        text = firstChar?.toString() ?: "",
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            else {
                Image(
                    painter = rememberDrawablePainter(icon),
                    contentDescription = "",
                    modifier = Modifier
                        .size(dimensionResource(de.christian2003.core.ui.R.dimen.image_m))
                        .clip(MaterialTheme.shapes.small)
                )
            }

            //Name and description:
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal))
            ) {
                Text(
                    text = accountDescriptor.name,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (accountDescriptor.description.isNotBlank()) {
                    Text(
                        text = accountDescriptor.description,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            //Dropdown menu:
            IconButton(
                onClick = {
                    isDropdownVisible = !isDropdownVisible
                }
            ) {
                Icon(
                    painter = painterResource(de.christian2003.core.ui.R.drawable.ic_more),
                    contentDescription = ""
                )
                DropdownMenu(
                    expanded = isDropdownVisible,
                    onDismissRequest = {
                        isDropdownVisible = false
                    }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(stringResource(R.string.main_accounts_edit))
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(de.christian2003.core.ui.R.drawable.ic_edit),
                                contentDescription = ""
                            )
                        },
                        onClick = {
                            isDropdownVisible = false
                            onEdit(accountDescriptor)
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(stringResource(R.string.main_accounts_delete))
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(de.christian2003.core.ui.R.drawable.ic_delete),
                                contentDescription = ""
                            )
                        },
                        onClick = {
                            isDropdownVisible = false
                            onDelete(accountDescriptor)
                        }
                    )
                }
            }
        }
    }
}
