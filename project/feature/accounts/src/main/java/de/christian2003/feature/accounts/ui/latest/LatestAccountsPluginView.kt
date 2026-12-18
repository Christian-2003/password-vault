package de.christian2003.feature.accounts.ui.latest

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import de.christian2003.core.common.domain.abstraction.LandingPluginContext
import de.christian2003.core.ui.composables.EmptyPlaceholder
import de.christian2003.core.ui.composables.Headline
import de.christian2003.core.ui.composables.dialog.ConfirmDeleteDialog
import de.christian2003.data.accounts.domain.entities.AccountDescriptor
import de.christian2003.feature.accounts.R
import de.christian2003.feature.accounts.navigation.AccountDestination
import de.christian2003.feature.accounts.navigation.AccountsDestination
import de.christian2003.feature.accounts.ui.shared.AccountDescriptorListItem
import de.christian2003.feature.accounts.viewmodels.LatestAccountsPluginViewModel


/**
 * View for the [LatestAccountsPlugin] that is used to display the latest accounts on the home screen.
 *
 * @param pluginContext Plugin context.
 * @param viewModel     View model.
 */
@Composable
internal fun LatestAccountsPluginView(
    pluginContext: LandingPluginContext,
    viewModel: LatestAccountsPluginViewModel = hiltViewModel()
) {
    val latestAccounts: List<AccountDescriptor> by viewModel.latestAccounts.collectAsState(emptyList())

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical) * 2)
            .clip(RoundedCornerShape(
                topStart = 24.dp,
                topEnd = 24.dp
            ))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
    ) {
        Headline(
            title = stringResource(R.string.accounts_latest_title)
        )

        if (latestAccounts.isEmpty()) {
            //No accounts to display:
            EmptyPlaceholder(
                painter = painterResource(R.drawable.el_accounts),
                title = stringResource(R.string.main_emptyPlaceholder_title),
                subtitle = stringResource(R.string.main_emptyPlaceholder_subtitle),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal),
                        vertical = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
                    )
            )
        }
        else {
            //Display accounts:
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                //LazyColumn cannot be used here!
                //The LatestAccountsPluginView is a plugin displayed on the home screen of Password Vault.
                //The home screen already uses a LazyColumn. Inside that LazyColumn, this plugin is
                //displayed. If a LazyColumn were used here, two LazyColumns would be nested, which
                //is not allowed by Jetpack Compose. Therefore, use a simple forEach:
                latestAccounts.forEachIndexed { index, descriptor ->
                    AccountDescriptorListItem(
                        accountDescriptor = descriptor,
                        isFirst = index == 0,
                        isLast = index == latestAccounts.size - 1,
                        onEdit = { accountDescriptor ->
                            pluginContext.navigate(AccountDestination(accountDescriptor.id.toString()))
                        },
                        onDelete = { accountDescriptor ->
                            viewModel.accountToDelete = accountDescriptor
                        },
                        onQueryIcon = { accountDescriptor ->
                            viewModel.queryAccountIcon(accountDescriptor)
                        }
                    )
                }

                TextButton(
                    onClick = {
                        pluginContext.navigate(AccountsDestination)
                    },
                    modifier = Modifier.padding(
                        horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal),
                        vertical = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
                    )
                ) {
                    Text(stringResource(R.string.accounts_latest_button_showAll))
                }
            }
        }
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
