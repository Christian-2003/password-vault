package de.christian2003.core.common.infrastructure.log

import de.christian2003.core.common.BuildConfig
import de.christian2003.core.common.domain.entities.LogEntry
import de.christian2003.core.common.domain.entities.LogLevel
import de.christian2003.core.common.domain.services.Logger
import java.time.LocalDateTime
import javax.inject.Inject


/**
 * Logger interface is used within the app for technical logging (NOT audit trails!).
 *
 * Log entries are not written into a log directly. Instead, a [LogDispatcher] is used so that logging
 * can happen asynchronously and is not performed on the calling thread.
 *
 * @param logDispatcher Dispatcher used to log entries.
 * @param tag           Tag for the log entries (Usually a combination of module and class name).
 */
internal class PasswordVaultLogger @Inject constructor(
    private val logDispatcher: LogDispatcher,
    private val tag: String
): Logger {

    /**
     * Logs a debug message.
     *
     * @param message   Message to log.
     */
    override fun debug(message: String) {
        //Only log debugging entries if app was built using DEBUG config:
        if (BuildConfig.DEBUG) {
            val entry = LogEntry(
                timestamp = LocalDateTime.now(),
                level = LogLevel.Debug,
                tag = tag,
                message = message
            )

            log(entry)
        }
    }


    /**
     * Logs an informational message.
     *
     * @param message   Message to log.
     */
    override fun info(message: String) {
        val entry = LogEntry(
            timestamp = LocalDateTime.now(),
            level = LogLevel.Info,
            tag = tag,
            message = message
        )

        log(entry)
    }


    /**
     * Logs a warning message.
     *
     * @param message   Message to log.
     */
    override fun warning(message: String) {
        val entry = LogEntry(
            timestamp = LocalDateTime.now(),
            level = LogLevel.Warn,
            tag = tag,
            message = message
        )

        log(entry)
    }


    /**
     * Logs an error message.
     *
     * @param message   Message to log.
     * @param throwable Optional throwable.
     */
    override fun error(message: String, throwable: Throwable?) {
        val entry = LogEntry(
            timestamp = LocalDateTime.now(),
            level = LogLevel.Error,
            tag = tag,
            message = message,
            throwable = throwable
        )

        log(entry)
    }


    /**
     * Logs a fatal error message.
     *
     * @param message   Message to log.
     * @param throwable Optional throwable.
     */
    override fun fatal(message: String, throwable: Throwable?) {
        val entry = LogEntry(
            timestamp = LocalDateTime.now(),
            level = LogLevel.Fatal,
            tag = tag,
            message = message,
            throwable = throwable
        )

        log(entry)
    }


    /**
     * Logs the provided entry through the a [LogDispatcher].
     *
     * @param entry Entry to dispatch for a log.
     */
    private fun log(entry: LogEntry) {
        logDispatcher.dispatch(entry)
    }

}
