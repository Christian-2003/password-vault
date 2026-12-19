package de.christian2003.data.accounts.migration.mapper

import de.christian2003.data.accounts.domain.entities.Detail
import de.christian2003.data.accounts.domain.entities.DetailMetadata
import de.christian2003.data.accounts.migration.dto.AccountsMigrationStep1DetailDto
import javax.inject.Inject


/**
 * Mapper to map a DTO detail to its domain representation.
 */
internal class AccountsMigrationStep1DetailMapper @Inject constructor() {

    /**
     * Converts the specified DTO to its domain instance.
     *
     * @param dto   DTO to convert.
     * @return      Converted domain instance.
     */
    fun toDomain(dto: AccountsMigrationStep1DetailDto): Detail {
        val result = Detail(
            name = dto.name,
            content = dto.content,
            id = dto.id,
            type = dto.type,
            metadata = DetailMetadata(
                createdAt = dto.createdAt,
                editedAt = dto.editedAt,
                isObfuscated = dto.isObfuscated,
                isVisible = dto.isVisible
            )
        )

        return result
    }

}
