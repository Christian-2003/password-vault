package de.christian2003.core.common.domain.entities

import java.time.LocalDateTime


/**
 * Value object models a single log entry that can be written to a log.
 *
 * @param timestamp Timestamp of the log entry.
 * @param level     Logging level.
 * @param tag       Tag for the log entry.
 * @param message   Message for the log entry.
 * @param throwable Optional throwable if the entry is associated with an exception.
 */
internal data class LogEntry(
    val timestamp: LocalDateTime,
    val level: LogLevel,
    val tag: String,
    val message: String,
    val throwable: Throwable? = null
)
