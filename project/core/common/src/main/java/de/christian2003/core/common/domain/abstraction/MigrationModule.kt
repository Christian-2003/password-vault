package de.christian2003.core.common.domain.abstraction


/**
 * Provides migrations for a single module (e.g. ":data:accounts").
 */
interface MigrationModule {

    /**
     * Name of the module. Used for logging.
     */
    val moduleName: String


    /**
     * Migrations for the module maps migration steps to the target version.
     *
     * KEY:     Target version to which the migration step migrates the data.
     * VALUE:   Migration step used to migrate data to the target version (i.e. key).
     */
    val migrations: Map<Int, MigrationStep>

}
