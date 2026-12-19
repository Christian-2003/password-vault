package de.christian2003.core.common.application.usecases

import de.christian2003.core.common.domain.services.MigrationService
import javax.inject.Inject


/**
 * Use case to check whether a data migration is required.
 *
 * @param migrationService  Service used to perform migrations.
 */
class IsMigrationRequiredUseCase @Inject internal constructor(
    private val migrationService: MigrationService
) {

    /**
     * Checks whether a migration is required.
     *
     * @return  Whether a migration is required.
     */
    fun isMigrationRequired(): Boolean {
        return migrationService.isMigrationRequired()
    }

}
