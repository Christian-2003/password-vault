package de.christian2003.data.accounts.migration.mapper

import de.christian2003.data.accounts.domain.entities.Account
import de.christian2003.data.accounts.domain.entities.AccountDescriptor
import de.christian2003.data.accounts.domain.entities.AccountMetadata
import de.christian2003.data.accounts.domain.entities.Detail
import de.christian2003.data.accounts.domain.entities.Tag
import de.christian2003.data.accounts.domain.entities.Target
import de.christian2003.data.accounts.domain.services.PackageFingerprintService
import de.christian2003.data.accounts.migration.dto.AccountsMigrationStep1EntryDto
import javax.inject.Inject


/**
 * Mapper to map a DTO entry to its domain representation ([Account]).
 */
internal class AccountsMigrationStep1EntryMapper @Inject constructor(
    private val packageFingerprintService: PackageFingerprintService
) {

    /**
     * Converts the specified DTO to its domain instance.
     *
     * @param dto   DTO to convert.
     * @return      Converted domain instance.
     */
    fun toDomain(
        dto: AccountsMigrationStep1EntryDto,
        details: List<Detail>,
        allTags: List<Tag>
    ): Account {
        val accountTags: List<Tag> = allTags
            .filter { tag -> tag.id in dto.tagIds }

        val accountTargets: List<Target> = dto.packageNames.mapNotNull { packageName ->
            Target.createAndroidTarget(packageName, packageFingerprintService)
        }

        val account = Account(
            descriptor = AccountDescriptor(
                name = dto.name,
                description = dto.description,
                id = dto.id,
                targets = accountTargets
            ),
            details = details,
            tags = accountTags,
            metadata = AccountMetadata(
                createdAt = dto.createdAt,
                editedAt = dto.editedAt
            )
        )

        return account
    }

}
