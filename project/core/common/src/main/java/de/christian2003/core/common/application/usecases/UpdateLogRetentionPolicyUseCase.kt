package de.christian2003.core.common.application.usecases

import de.christian2003.core.common.domain.entities.LogRetentionPolicy
import de.christian2003.core.common.domain.repositories.LogRetentionRepository
import javax.inject.Inject


/**
 * Use case to update the log retention policy.
 *
 * @param logRetentionRepository    Repository through which to access the retention policy.
 */
class UpdateLogRetentionPolicyUseCase @Inject internal constructor(
    private val logRetentionRepository: LogRetentionRepository
) {

    /**
     * Updates the log retention policy.
     *
     * @param policy    New retention policy.
     */
    fun updateRetentionPolicy(policy: LogRetentionPolicy) {
        logRetentionRepository.updateRetentionPolicy(policy)
    }

}
