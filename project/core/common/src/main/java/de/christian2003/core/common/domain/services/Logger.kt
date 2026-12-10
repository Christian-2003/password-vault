package de.christian2003.core.common.domain.services


/**
 * Logger interface is used within the app for technical logging (NOT audit trails!).
 */
interface Logger {

    /**
     * Logs a debug message.
     *
     * @param message   Message to log.
     */
    fun debug(message: String)

    /**
     * Logs an informational message.
     *
     * @param message   Message to log.
     */
    fun info(message: String)

    /**
     * Logs a warning message.
     *
     * @param message   Message to log.
     */
    fun warning(message: String)

    /**
     * Logs an error message.
     *
     * @param message   Message to log.
     * @param throwable Optional throwable.
     */
    fun error(message: String, throwable: Throwable? = null)

    /**
     * Logs a fatal error message.
     *
     * @param message   Message to log.
     * @param throwable Optional throwable.
     */
    fun fatal(message: String, throwable: Throwable? = null)

}
