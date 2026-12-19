package de.christian2003.core.common.domain.abstraction

import de.christian2003.core.common.domain.exceptions.MigrationException


/**
 * Migrates data from a version to a newer version.
 */
interface MigrationStep {

    /**
     * Migrates data from a version to a newer version.
     * Whatever this function does must be IDEMPOTENT! If migration fails, this function may be
     * called multiple times.
     *
     * @throws MigrationException   The migration failed.
     */
    suspend fun migrate()

}
