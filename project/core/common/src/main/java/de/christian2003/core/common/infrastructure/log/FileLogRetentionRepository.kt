package de.christian2003.core.common.infrastructure.log

import android.content.SharedPreferences
import androidx.core.content.edit
import de.christian2003.core.common.domain.entities.LogRetentionPolicy
import de.christian2003.core.common.domain.repositories.LogRetentionRepository
import javax.inject.Inject
import javax.inject.Provider


/**
 * Repository through which to access the retention policy for log files.
 *
 * This implementation uses [SharedPreferences] to store and access the retention policy.
 *
 * @param preferences           Shared preferences used to store and access the retention policy.
 * @param fileManagerProvider   Provider for the [LogFileManager]. Required to update the manager
 *                              with new retention policy if updated.
 */
internal class FileLogRetentionRepository @Inject constructor(
    private val preferences: SharedPreferences,
    private val fileManagerProvider: Provider<LogFileManager>
): LogRetentionRepository {

    /**
     * Returns the current retention policy for log files.
     *
     * @return  Retention policy for log files.
     */
    override fun getRetentionPolicy(): LogRetentionPolicy {
        val maxFileSize: Long = preferences.getLong("log_max_file_size", 5L * 1024 * 1024) //5 MB
        val maxDirSize: Long = preferences.getLong("log_max_dir_size", 30L * 1024 * 1024) //30 MB
        val retention: Long = preferences.getLong("log_retention", 30L * 24 * 60 * 60 * 1000) // 30 days
        val durationBetweenCleanups: Long = preferences.getLong("log_cleanup_duration", 12L * 60 * 60 * 1000) // 12 hours

        val policy = LogRetentionPolicy(
            maxFileSizeBytes = maxFileSize,
            maxDirSizeBytes = maxDirSize,
            retentionMillis = retention,
            durationBetweenCleanupsMillis = durationBetweenCleanups
        )

        return policy
    }


    /**
     * Updates the retention policy for log files.
     *
     * @param policy    New retention policy for log files.
     */
    override fun updateRetentionPolicy(policy: LogRetentionPolicy) {
        preferences.edit {
            putLong("log_max_file_size", policy.maxFileSizeBytes)
            putLong("log_max_dir_size", policy.maxDirSizeBytes)
            putLong("log_retention", policy.retentionMillis)
            putLong("log_cleanup_duration", policy.durationBetweenCleanupsMillis)
        }

        //Notify file manager that the retention policy is updated:
        val fileManager: LogFileManager = fileManagerProvider.get()
        fileManager.notifyRetentionPolicyUpdate()
    }

}
