package de.christian2003.core.common.infrastructure.log

import de.christian2003.core.common.domain.services.Logger
import javax.inject.Inject
import javax.inject.Singleton


/**
 * Factory used to create a logger.
 *
 * @param logDispatcher Dispatcher used to dispatch new log entries.
 */
@Singleton
class PasswordVaultLoggerFactory @Inject internal constructor(
    private val logDispatcher: LogDispatcher
) {

    /**
     * Creates a new logger.
     *
     * @param tag   Tag for log entries. Usually a combination of module and class name.
     */
    fun create(tag: String): Logger {
        val logger: Logger = PasswordVaultLogger(
            logDispatcher = logDispatcher,
            tag = tag
        )

        return logger
    }

}
