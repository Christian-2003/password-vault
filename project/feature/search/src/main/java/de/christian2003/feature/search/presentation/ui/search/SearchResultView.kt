package de.christian2003.feature.search.presentation.ui.search

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import de.christian2003.core.ui.composables.EmptyPlaceholder
import de.christian2003.core.ui.composables.ListItemContainer
import de.christian2003.core.ui.composables.Shape
import de.christian2003.data.accounts.domain.entities.AccountDescriptor
import de.christian2003.data.accounts.domain.entities.Detail
import de.christian2003.feature.search.domain.entities.SearchResult
import de.christian2003.feature.search.R
import de.christian2003.feature.search.domain.entities.AccountSearchResult
import kotlin.uuid.Uuid


/**
 * View displays the search results within the SearchScreen.
 *
 * @param bottomPadding     Bottom padding.
 * @param searchResult      Search result to display.
 * @param onAccountSelected Callback invoked once an account is selected.
 * @param onQueryIcon       Callback invoked to query an icon for an account.
 * @param modifier          Modifier.
 */
@Composable
internal fun SearchResultView(
    bottomPadding: Dp,
    searchResult: SearchResult,
    onAccountSelected: (Uuid) -> Unit,
    onQueryIcon: suspend (AccountDescriptor) -> Drawable?,
    modifier: Modifier = Modifier
) {
    if (searchResult.accountResults.isEmpty()) {
        //Empty placeholder:
        EmptyPlaceholder(
            title = stringResource(R.string.search_emptyPlaceholder_title),
            subtitle = stringResource(R.string.search_emptyPlaceholder_subtitle),
            painter = painterResource(de.christian2003.core.ui.R.drawable.el_search),
            modifier = modifier.padding(bottom = bottomPadding)
        )
    }
    else {
        //Search results:
        LazyColumn(
            modifier = modifier
        ) {
            itemsIndexed(searchResult.accountResults) { index, accountResult ->
                AccountSearchResultItem(
                    accountSearchResult = accountResult,
                    isFirst = index == 0,
                    isLast = index == searchResult.accountResults.size - 1,
                    onQueryIcon = onQueryIcon,
                    onAccountSelected = onAccountSelected
                )
            }

            item {
                Box(modifier = Modifier.height(bottomPadding))
            }
        }
    }
}


/**
 * Displays an account that matches the search query within the search results.
 *
 * @param accountSearchResult   Search result for the account to display.
 * @param isFirst               Whether the item is the first in the list of search results.
 * @param isLast                Whether the item is the last in the list of search results.
 * @param onQueryIcon           Callback invoked to query an account icon.
 * @param onAccountSelected     Callback invoked once the account is selected.
 */
@Composable
private fun AccountSearchResultItem(
    accountSearchResult: AccountSearchResult,
    isFirst: Boolean,
    isLast: Boolean,
    onQueryIcon: suspend (AccountDescriptor) -> Drawable?,
    onAccountSelected: (Uuid) -> Unit
) {
    val icon: Drawable? by produceState(null) {
        value = onQueryIcon(accountSearchResult.accountDescriptor)
    }

    ListItemContainer(
        isFirst = isFirst,
        isLast = isLast
    ) {
        Column(
            modifier = Modifier.padding(
                bottom = if (accountSearchResult.details.isNotEmpty()) {
                    dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
                } else {
                    0.dp
                }
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onAccountSelected(accountSearchResult.accountDescriptor.id)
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
                    val firstChar: Char? = accountSearchResult.accountDescriptor.name.firstOrNull { !it.isWhitespace() }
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
                } else {
                    Image(
                        painter = rememberDrawablePainter(icon),
                        contentDescription = "",
                        modifier = Modifier.size(dimensionResource(de.christian2003.core.ui.R.dimen.image_m))
                    )
                }

                //Name and description:
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal))
                ) {
                    Text(
                        text = accountSearchResult.accountDescriptor.name,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (accountSearchResult.accountDescriptor.description.isNotBlank()) {
                        Text(
                            text = accountSearchResult.accountDescriptor.description,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            //Details:
            accountSearchResult.details.forEachIndexed { index, detail ->
                DetailSearchResultItem(
                    detail = detail,
                    isFirst = index == 0,
                    isLast = index == accountSearchResult.details.size - 1,
                    onDetailSelected = {
                        onAccountSelected(accountSearchResult.accountDescriptor.id)
                    }
                )
            }
        }
    }
}


/**
 * Displays a detail that matches the search query within the search results.
 *
 * @param detail            Detail to display.
 * @param isFirst           Whether the item is the first in a list of details.
 * @param isLast            Whether the item is the last in a list of details.
 * @param onDetailSelected  Callback invoked once the detail is selected.
 * @param modifier          Modifier.
 */
@Composable
private fun DetailSearchResultItem(
    detail: Detail,
    isFirst: Boolean,
    isLast: Boolean,
    onDetailSelected: (Uuid) -> Unit,
    modifier: Modifier = Modifier
) {
    ListItemContainer(
        isFirst = isFirst,
        isLast = isLast,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onDetailSelected(detail.id)
                }
                .padding(
                    horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.padding_horizontal),
                    vertical = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
                )
        ) {
            Text(
                text = detail.name,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = if (detail.metadata.isObfuscated) {
                    stringResource(de.christian2003.core.ui.R.string.obfuscated_placeholder)
                } else {
                    detail.content
                },
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
