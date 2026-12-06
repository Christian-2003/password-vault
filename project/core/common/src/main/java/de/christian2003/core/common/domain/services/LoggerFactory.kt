package de.christian2003.core.common.domain.services


/**
 * Factory used to create a logger.
 */
interface LoggerFactory {

    /**
     * Creates a new logger.
     *
     * @param tag   Tag for log entries. Usually a combination of module and class name.
     */
    fun create(tag: String): Logger

}
