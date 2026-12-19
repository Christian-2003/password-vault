package de.christian2003.data.accounts.migration.dto

import java.time.LocalDateTime
import kotlin.uuid.Uuid
import de.christian2003.data.accounts.domain.entities.AccountDescriptor


/**
 * DTO contains information about an account entry. This is equivalent to the `EntryAbbreviated`
 * class from Password Vault prior to v3.8.0. Its comparable to [AccountDescriptor] in Password Vault
 * v3.8.0 and onwards.
 *
 * @param id                    ID of the entry.
 * @param name                  Name of the entry.
 * @param description           Description of the entry.
 * @param isVisible             Whether the entry is visible.
 * @param createdAt             When the entry was created.
 * @param editedAt              When the entry was last edited.
 * @param tagIds                Set of the IDs of the entry tags.
 * @param packageNames          Set of the package names for the entry autofill targets (Only
 *                              Android apps. Websites were unsupported prior to v3.8.0).
 * @param isAddedAutomatically  Whether the account was added automatically through autofill service.
 */
internal data class AccountsMigrationStep1EntryDto(
    val id: Uuid,
    val name: String,
    val description: String,
    val isVisible: Boolean,
    val createdAt: LocalDateTime,
    val editedAt: LocalDateTime,
    val tagIds: Set<Uuid>,
    val packageNames: Set<String>,
    val isAddedAutomatically: Boolean
)
