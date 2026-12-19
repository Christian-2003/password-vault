package de.christian2003.core.common.infrastructure.migration

import android.content.SharedPreferences
import android.health.connect.datatypes.AppInfo
import androidx.core.content.edit
import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.BuildConfig
import de.christian2003.core.common.domain.abstraction.MigrationModule
import de.christian2003.core.common.domain.exceptions.MigrationException
import de.christian2003.core.common.domain.services.AppInfoService
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.domain.services.LoggerFactory
import de.christian2003.core.common.domain.services.MigrationService
import java.time.LocalDateTime
import java.time.ZoneOffset
import javax.inject.Inject
import kotlin.math.min


/**
 * Service performs migration of app data.
 * This does NOT include Room database migration. Instead, all other kinds of data is being
 * migrated by this service.
 *
 * This migration service uses the following preferences keys:
 * - `migration_version`: Version of the data.
 * - `migration_last_successful`: Last version to which data was migrated successfully. Only if
 *    migration succeeds for all modules and steps, this is identical to `migration_version`.
 * - `migration_time`: Time of the last migration attempt (both successful or partly unsuccessful).
 * - `migration_app_version`: Password Vault version with which the last migration attempt was made.
 *
 * @param preferences       Shared preferences.
 * @param migrationModules  Modules to migrate.
 * @param appInfoService    Service through which to get info about Password Vault.
 * @param loggerFactory     Factory to create a logger.
 */
@GenerateLogger
internal class PasswordVaultMigrationService @Inject constructor(
    private val preferences: SharedPreferences,
    private val migrationModules: Set<@JvmSuppressWildcards MigrationModule>,
    private val appInfoService: AppInfoService,
    loggerFactory: LoggerFactory
): MigrationService {

    companion object {

        /**
         * Stores the current version of the data (and does NOT mirror the app version code).
         * This can be incremented if data needs to be migrated with a new app version.
         */
        private const val CURRENT_VERSION: Int = 1

    }


    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(PasswordVaultMigrationService_LogMetadata.TAG)


    /**
     * Returns whether a migration is required for the current app version.
     *
     * @return  Whether a migration is required.
     */
    override fun isMigrationRequired(): Boolean {
        val previousVersion: Int = preferences.getInt("migration_version", 0)
        val lastSuccessfulVersion: Int = preferences.getInt("migration_last_successful", 0)

        val lastMigrationAppVersion: Long = preferences.getLong("migration_app_version", 0)
        val currentAppVersion: Long = appInfoService.versionCode

        return if (lastMigrationAppVersion < currentAppVersion) {
            lastSuccessfulVersion < CURRENT_VERSION //Retry migration if last attempt was unsuccessful
        } else {
            previousVersion < CURRENT_VERSION
        }
    }


    /**
     * Performs the migration of app data. If no migration is required, nothing happens.
     * If all migrations are successful, `true` returns. If some migrations fail, `false` returns.
     * If some issue occurs during migration at some point that prevents migration from continuing,
     * [MigrationException] is thrown.
     *
     * @throws MigrationException   The migration failed at some point and cannot be continued.
     * @return                      Whether the migration was successful or not.
     */
    override suspend fun migrate(): Boolean {
        //Only migrate anything if a migration is actually required:
        if (isMigrationRequired()) {
            var isMigrationSuccessful = true

            val previousVersion: Int = preferences.getInt("migration_version", 0)
            val lastSuccessfulVersion: Int = preferences.getInt("migration_last_successful", 0)

            //If some data was not migrated successfully during a previous migration attempt, we make
            //sure to try and migrate this again with this approach:
            val migrationStartVersion: Int = min(previousVersion, lastSuccessfulVersion)


            //Migrate each module:
            migrationModules.forEach { module ->
                val moduleName: String = module.moduleName

                var successfulMigrationCount = 0
                var failedMigrationCount = 0

                module.migrations
                    .toList()
                    .filter { (targetVersion, _) ->
                        targetVersion > migrationStartVersion //Only include new migrations
                    }
                    .sortedBy { (targetVersion, _) ->
                        targetVersion //Make sure migrations are done in correct order
                    }
                    .forEach { (targetVersion, migrationStep) ->
                        try {
                            migrationStep.migrate()
                            successfulMigrationCount++
                        }
                        catch (e: Exception) {
                            logger.error("Migration to version $targetVersion in '$moduleName' failed.", e)
                            failedMigrationCount++
                        }
                    }

                val skippedMigrationCount: Int = module.migrations.size - successfulMigrationCount - failedMigrationCount

                if (failedMigrationCount == 0) {
                    //Migrated without issues:
                    logger.info("Module '$moduleName' migrated without failures: $successfulMigrationCount successful, $skippedMigrationCount skipped")
                }
                else {
                    //Migrated with issues:
                    logger.warning("Module '$moduleName' migrated with failures: $failedMigrationCount failed, $successfulMigrationCount successful, $skippedMigrationCount skipped")
                    isMigrationSuccessful = false
                }
            }

            val newLastSuccessfulVersion: Int = if (isMigrationSuccessful) {
                CURRENT_VERSION
            } else {
                lastSuccessfulVersion
            }

            preferences.edit {
                putInt("migration_version", CURRENT_VERSION)
                putInt("migration_last_successful", newLastSuccessfulVersion)
                putLong("migration_time", LocalDateTime.now().toEpochSecond(ZoneOffset.UTC))
                putLong("migration_app_version", appInfoService.versionCode)
            }


            if (isMigrationSuccessful) {
                logger.info("Successfully migrated ${migrationModules.size} modules from $migrationStartVersion to $CURRENT_VERSION")
            }
            else {
                logger.info("Migrated ${migrationModules.size} modules from $migrationStartVersion to $CURRENT_VERSION with failures")
            }

            return isMigrationSuccessful
        }

        return true
    }

}
