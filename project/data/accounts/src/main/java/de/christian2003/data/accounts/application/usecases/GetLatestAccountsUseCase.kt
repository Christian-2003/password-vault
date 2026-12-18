package de.christian2003.data.accounts.application.usecases

import de.christian2003.data.accounts.domain.entities.AccountDescriptor
import de.christian2003.data.accounts.domain.repositories.AccountRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject


/**
 * Use case to retrieve a list of the latest accounts descriptors.
 *
 * @param accountRepository Repository to access the accounts.
 */
class GetLatestAccountsUseCase @Inject internal constructor(
    private val accountRepository: AccountRepository
) {

    /**
     * Returns a list of the account descriptors that were edited last.
     *
     * @return  Flow containing a list with the latest account descriptors.
     */
    fun getLatestAccounts(): Flow<List<AccountDescriptor>> {
        return accountRepository.getLatestAccountDescriptors()
    }

}
