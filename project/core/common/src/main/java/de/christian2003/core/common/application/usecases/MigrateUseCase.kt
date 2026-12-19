package de.christian2003.core.common.application.usecases

import de.christian2003.core.common.domain.services.MigrationService
import javax.inject.Inject


/**
 * Use case to perform a migration.
 *
 * @param migrationService  Service used to perform a migration.
 */
class MigrateUseCase @Inject internal constructor(
    private val migrationService: MigrationService
) {

    /**
     * Migrates the app data.
     *
     * @return  Whether migration was successful.
     */
    suspend fun migrate(): Boolean {
        return migrationService.migrate()
    }

}
