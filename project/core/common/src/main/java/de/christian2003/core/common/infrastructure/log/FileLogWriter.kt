package de.christian2003.core.common.infrastructure.log

import de.christian2003.core.common.domain.entities.LogEntry
import de.christian2003.core.common.domain.services.LogWriter
import javax.inject.Inject
import javax.inject.Singleton


/**
 * Log writer can be used to write to a log.
 * This implementation writes logs into log files using the [LogFileManager].
 *
 * @param fileManager   Manager for log files.
 */
@Singleton
internal class FileLogWriter @Inject constructor(
    private val fileManager: LogFileManager
): LogWriter {

    /**
     * Writes the provided log entry to the log.
     *
     * @param entry Entry to write to the log.
     */
    override suspend fun write(entry: LogEntry) {
        fileManager.append(entry)
    }

}
