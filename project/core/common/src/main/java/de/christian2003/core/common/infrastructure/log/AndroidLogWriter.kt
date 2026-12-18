package de.christian2003.core.common.infrastructure.log

import android.util.Log
import de.christian2003.core.common.domain.entities.LogEntry
import de.christian2003.core.common.domain.entities.LogLevel
import de.christian2003.core.common.domain.services.LogWriter
import javax.inject.Inject


/**
 * Log writer can be used to write to a log.
 *
 * This implementation uses [Log] to write to the default Android logs. These logs can be inspected
 * through Logcat.
 */
internal class AndroidLogWriter @Inject constructor(): LogWriter {

    companion object {

        /**
         * Tag for Logcat entries.
         */
        private const val TAG = "PasswordVaultLogWriter"

    }

    /**
     * Writes the provided log entry to the log.
     *
     * @param entry Entry to write to the log.
     */
    override suspend fun write(entry: LogEntry) {
        when (entry.level) {
            LogLevel.Debug -> Log.d(TAG, "[${entry.tag}] ${entry.message}", entry.throwable)
            LogLevel.Info -> Log.i(TAG, "[${entry.tag}] ${entry.message}", entry.throwable)
            LogLevel.Warn -> Log.w(TAG, "[${entry.tag}] ${entry.message}", entry.throwable)
            LogLevel.Error -> Log.e(TAG, "[${entry.tag}] ${entry.message}", entry.throwable)
            LogLevel.Fatal -> Log.e(TAG, "[${entry.tag}] ${entry.message}", entry.throwable)
        }
    }

}
