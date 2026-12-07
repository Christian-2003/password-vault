package de.christian2003.core.common.domain.repositories

import de.christian2003.core.common.domain.entities.LogRetentionPolicy


/**
 * Repository through which to access the retention policy for log files.
 */
internal interface LogRetentionRepository {

    /**
     * Returns the current retention policy for log files.
     *
     * @return  Retention policy for log files.
     */
    fun getRetentionPolicy(): LogRetentionPolicy

    /**
     * Updates the retention policy for log files.
     *
     * @param policy    New retention policy for log files.
     */
    fun updateRetentionPolicy(policy: LogRetentionPolicy)

}
