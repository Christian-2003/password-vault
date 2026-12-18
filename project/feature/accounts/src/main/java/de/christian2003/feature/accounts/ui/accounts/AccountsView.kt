package de.christian2003.feature.accounts.ui.accounts

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import de.christian2003.core.ui.composables.EmptyPlaceholder
import de.christian2003.core.ui.composables.ListItemContainer
import de.christian2003.core.ui.composables.Shape
import de.christian2003.core.ui.composables.dialog.ConfirmDeleteDialog
import de.christian2003.data.accounts.domain.entities.AccountDescriptor
import de.christian2003.feature.accounts.viewmodels.AccountsViewModel
import kotlin.uuid.Uuid
import de.christian2003.feature.accounts.R
import de.christian2003.feature.accounts.ui.shared.AccountDescriptorListItem


/**
 * Displays the main screen.
 *
 * @param viewModel             View model.
 * @param innerPadding          Inner padding for the view.
 * @param onEditAccount         Callback invoked to edit an account. The account ID is passed as argument.
 * @param onCreateNewAccount    Callback invoked to create a new account.
 */
@Composable
internal fun AccountsView(
    viewModel: AccountsViewModel,
    innerPadding: PaddingValues,
    onEditAccount: (Uuid) -> Unit,
    onCreateNewAccount: () -> Unit
) {
    val accountDescriptors: List<AccountDescriptor> by viewModel.accountDescriptors.collectAsState(emptyList())

    Column(
        modifier = Modifier
            .padding(
                start = innerPadding.calculateStartPadding(LocalLayoutDirection.current),
                top = innerPadding.calculateTopPadding(),
                end = innerPadding.calculateEndPadding(LocalLayoutDirection.current)
            )
            .fillMaxSize()
    ) {
        AccountDescriptorsList(
            accountDescriptors = accountDescriptors,
            onEditAccount = { accountDescriptor ->
                onEditAccount(accountDescriptor.id)
            },
            onDeleteAccount = { accountDescriptor ->
                viewModel.accountToDelete = accountDescriptor
            },
            onQueryIcon = { account ->
                viewModel.queryIconForAccount(account)
            },
            windowInsets = WindowInsets(bottom = innerPadding.calculateBottomPadding())
        )
    }

    val accountToDelete: AccountDescriptor? = viewModel.accountToDelete
    if (accountToDelete != null) {
        ConfirmDeleteDialog(
            text = stringResource(R.string.main_deleteAccountText, accountToDelete.name),
            onConfirm = {
                viewModel.deleteAccount()
            },
            onDismiss = {
                viewModel.accountToDelete = null
            }
        )
    }
}


/**
 * Displays a list of account descriptors.
 *
 * @param accountDescriptors    List of descriptors to display.
 * @param onEditAccount         Callback invoked to edit an account.
 * @param onDeleteAccount       Callback invoked to delete an account.
 * @param onQueryIcon       Callback invoked to query the account icon.
 * @param windowInsets          Window insets with the bottom padding.
 */
@Composable
private fun AccountDescriptorsList(
    accountDescriptors: List<AccountDescriptor>,
    onEditAccount: (AccountDescriptor) -> Unit,
    onDeleteAccount: (AccountDescriptor) -> Unit,
    onQueryIcon: suspend (AccountDescriptor) -> Drawable?,
    windowInsets: WindowInsets
) {
    if (accountDescriptors.isEmpty()) {
        EmptyPlaceholder(
            painter = painterResource(R.drawable.el_accounts),
            title = stringResource(R.string.main_emptyPlaceholder_title),
            subtitle = stringResource(R.string.main_emptyPlaceholder_subtitle),
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(windowInsets)
        )
    }
    else {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(accountDescriptors) { index, accountDescriptor ->
                AccountDescriptorListItem(
                    accountDescriptor = accountDescriptor,
                    isFirst = index == 0,
                    isLast = index == accountDescriptors.size - 1,
                    onEdit = onEditAccount,
                    onDelete = onDeleteAccount,
                    onQueryIcon = onQueryIcon
                )
            }
            //Last item has the same height as the bottom navigation bar. This makes it possible to
            //scroll the last account descriptor past the navigation bar. Therefore, the last descriptor
            //is not displayed below the navigation bar which is touch protected.
            item {
                Box(
                    modifier = Modifier.windowInsetsBottomHeight(windowInsets)
                )
            }
        }
    }
}
