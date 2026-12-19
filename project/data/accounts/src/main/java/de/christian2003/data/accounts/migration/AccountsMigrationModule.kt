package de.christian2003.data.accounts.migration

import de.christian2003.core.common.domain.abstraction.MigrationModule
import de.christian2003.core.common.domain.abstraction.MigrationStep
import de.christian2003.data.accounts.migration.steps.AccountsMigrationStep1
import javax.inject.Inject


/**
 * Provides migrations for the :data:accounts module.
 */
internal class AccountsMigrationModule @Inject constructor(
    accountsMigrationStep1: AccountsMigrationStep1
): MigrationModule {

    /**
     * Name of the module. Used for logging.
     */
    override val moduleName: String = ":data:accounts"


    /**
     * Migrations for the module maps migration steps to the target version.
     *
     * KEY:     Target version to which the migration step migrates the data.
     * VALUE:   Migration step used to migrate data to the target version (i.e. key).
     */
    override val migrations: Map<Int, MigrationStep> = mapOf(
        1 to accountsMigrationStep1
    )

}
