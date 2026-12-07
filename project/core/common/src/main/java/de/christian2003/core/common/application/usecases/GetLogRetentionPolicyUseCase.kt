package de.christian2003.core.common.application.usecases

import de.christian2003.core.common.domain.entities.LogRetentionPolicy
import de.christian2003.core.common.domain.repositories.LogRetentionRepository
import javax.inject.Inject


/**
 * Use case to get the log retention policy.
 *
 * @param logRetentionRepository    Repository to access the log retention policy.
 */
class GetLogRetentionPolicyUseCase @Inject internal constructor(
    private val logRetentionRepository: LogRetentionRepository
) {

    /**
     * Returns the log retention policy.
     *
     * @return  Log retention policy.
     */
    fun getRetentionPolicy(): LogRetentionPolicy {
        return logRetentionRepository.getRetentionPolicy()
    }

}
