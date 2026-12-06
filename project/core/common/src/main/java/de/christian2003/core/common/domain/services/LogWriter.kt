package de.christian2003.core.common.domain.services

import de.christian2003.core.common.domain.entities.LogEntry


/**
 * Log writer can be used to write to a log.
 */
internal interface LogWriter {

    /**
     * Writes the provided log entry to the log.
     *
     * @param entry Entry to write to the log.
     */
    suspend fun write(entry: LogEntry)

}
