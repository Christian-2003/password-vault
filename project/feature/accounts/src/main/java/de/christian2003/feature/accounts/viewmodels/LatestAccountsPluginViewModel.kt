package de.christian2003.feature.accounts.viewmodels

import android.app.Application
import android.graphics.drawable.Drawable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.christian2003.data.accounts.application.usecases.DeleteAccountUseCase
import de.christian2003.data.accounts.application.usecases.GetAccountIconUseCase
import de.christian2003.data.accounts.application.usecases.GetLatestAccountsUseCase
import de.christian2003.data.accounts.domain.entities.AccountDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
internal class LatestAccountsPluginViewModel @Inject constructor(
    application: Application,
    getLatestAccountsUseCase: GetLatestAccountsUseCase,
    private val getAccountIconUseCase: GetAccountIconUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase
): AndroidViewModel(application) {

    val latestAccounts: Flow<List<AccountDescriptor>> = getLatestAccountsUseCase.getLatestAccounts()

    var accountToDelete: AccountDescriptor? by mutableStateOf(null)


    suspend fun queryAccountIcon(accountDescriptor: AccountDescriptor): Drawable? {
        return getAccountIconUseCase.getAccountIcon(accountDescriptor)
    }


    fun deleteAccount() = viewModelScope.launch(Dispatchers.IO) {
        val accountToDelete: AccountDescriptor? = this@LatestAccountsPluginViewModel.accountToDelete
        this@LatestAccountsPluginViewModel.accountToDelete = null
        if (accountToDelete != null) {
            deleteAccountUseCase.deleteAccount(accountToDelete.id)
        }
    }

}
