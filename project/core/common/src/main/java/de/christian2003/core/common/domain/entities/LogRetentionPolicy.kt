package de.christian2003.core.common.domain.entities


/**
 * Value object contains information about the retention policy for logs.
 *
 * @param maxFileSizeBytes              Max size of a log file (in bytes).
 * @param maxDirSizeBytes               Max size of the logs dir (in bytes).
 * @param retentionMillis               Max time to keep a log file (in millis).
 * @param durationBetweenCleanupsMillis Min time between cleanups (in millis).
 */
data class LogRetentionPolicy(
    val maxFileSizeBytes: Long,
    val maxDirSizeBytes: Long,
    val retentionMillis: Long,
    val durationBetweenCleanupsMillis: Long
) {

    /**
     * Initializes the value object.
     *
     * @throws IllegalArgumentException One of the provided arguments is invalid.
     */
    init {
        require(maxFileSizeBytes > 0) { "Max file size must be larger than 0" }
        require(maxDirSizeBytes > 0) { "Max dir size must be larger than 0" }
        require(retentionMillis > 0) { "Retention must be larger than 0" }
        require(durationBetweenCleanupsMillis > 0) { "Duration between cleanups must be larger than 0" }
    }

}
