package de.christian2003.data.accounts.migration.dto

import java.time.LocalDateTime
import kotlin.uuid.Uuid
import de.christian2003.data.accounts.domain.entities.Detail
import de.christian2003.data.accounts.domain.entities.DetailType


/**
 * DTO contains information about an account detail. This is equivalent to the `Detail` class from
 * Password Vault prior to v3.8.0. Its comparable to [Detail] in Password Vault v3.8.0 and onwards.
 *
 * @param id            ID of the detail.
 * @param name          Label of the detail.
 * @param content       Content of the detail.
 * @param type          Type of the detail.
 * @param createdAt     When the detail was created.
 * @param editedAt      When the detail was edited.
 * @param isObfuscated  Whether the detail content is obfuscated.
 * @param isVisible     Whether the detail is visible in list of details.
 */
internal data class AccountsMigrationStep1DetailDto(
    val id: Uuid,
    val name: String,
    val type: DetailType,
    val content: String,
    val createdAt: LocalDateTime,
    val editedAt: LocalDateTime,
    val isObfuscated: Boolean,
    val isVisible: Boolean
)
