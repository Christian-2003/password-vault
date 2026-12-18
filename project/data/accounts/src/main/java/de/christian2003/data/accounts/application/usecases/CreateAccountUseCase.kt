package de.christian2003.data.accounts.application.usecases

import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.domain.services.LoggerFactory
import de.christian2003.data.accounts.domain.entities.Account
import de.christian2003.data.accounts.domain.entities.AccountDescriptor
import de.christian2003.data.accounts.domain.entities.Detail
import de.christian2003.data.accounts.domain.entities.Tag
import de.christian2003.data.accounts.domain.entities.Target
import de.christian2003.data.accounts.domain.repositories.AccountRepository
import de.christian2003.data.accounts.domain.repositories.TagRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject


/**
 * Use case to create a new account.
 *
 * @param accountRepository Repository to access the accounts.
 * @param tagRepository     Repository to access the tags.
 * @param loggerFactory     Factory to create a logger.
 */
@GenerateLogger
class CreateAccountUseCase @Inject internal constructor(
    private val accountRepository: AccountRepository,
    private val tagRepository: TagRepository,
    loggerFactory: LoggerFactory
) {

    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(CreateAccountUseCase_LogMetadata.TAG)


    /**
     * Creates a new account.
     *
     * @param name          Name for the account.
     * @param description   Description for the account.
     * @param details       List of details for the account.
     * @param tags          List of tags for the account.
     * @param targets       List of targets for the account.
     */
    suspend fun createAccount(
        name: String,
        description: String,
        details: List<Detail>,
        tags: List<Tag>,
        targets: List<Target>
    ) = withContext(Dispatchers.IO) {
        val account = Account(
            descriptor = AccountDescriptor(
                name = name,
                description = description,
                targets = targets
            ),
            details = details,
            tags = tags
        )

        val allTags: List<Tag> = tagRepository.getAllTags().first()
        tags.forEach { tag ->
            if (!allTags.contains(tag)) {
                logger.warning("Tag cannot be added to account because it does not exist.")
                throw IllegalStateException("Tag cannot be added to account because it does not exist.")
            }
        }

        accountRepository.createAccount(account)
    }

}
