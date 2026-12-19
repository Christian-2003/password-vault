package de.christian2003.core.common.domain.services

import de.christian2003.core.common.domain.exceptions.MigrationException


/**
 * Service performs migration of app data.
 * This does NOT include Room database migration. Instead, all other kinds of data is being
 * migrated by this service.
 */
internal interface MigrationService {

    /**
     * Returns whether a migration is required for the current app version.
     *
     * @return  Whether a migration is required.
     */
    fun isMigrationRequired(): Boolean


    /**
     * Performs the migration of app data. If no migration is required, nothing happens.
     * If all migrations are successful, `true` returns. If some migrations fail, `false` returns.
     * If some issue occurs during migration at some point that prevents migration from continuing,
     * [MigrationException] is thrown.
     *
     * @throws MigrationException   The migration failed at some point and cannot be continued.
     * @return                      Whether the migration was successful or not.
     */
    suspend fun migrate(): Boolean

}
