package de.christian2003.core.common.domain.exceptions

import de.christian2003.core.common.domain.services.MigrationService


/**
 * Exception for the [MigrationService] that indicates that the migration failed.
 *
 * @param message   Message for the exception.
 */
class MigrationException(
    message: String
): Exception(message) {

}
