package de.christian2003.feature.diagnostics.presentation.models.dto


/**
 * DTO contains structured information about a single log entry from a log file.
 *
 * If a log entry cannot be parsed into its parts, timestamp, level and tag are null and the plain
 * entry is stored in message.
 *
 * @param timestamp Timestamp.
 * @param level     Log level.
 * @param tag       Tag.
 * @param message   Message.
 */
internal data class LogEntryUiDto(
    val timestamp: String?,
    val level: LogLevelUiDto?,
    val tag: String?,
    val message: String
)
