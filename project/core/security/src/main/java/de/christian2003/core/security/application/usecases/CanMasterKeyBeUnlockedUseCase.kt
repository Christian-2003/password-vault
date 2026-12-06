package de.christian2003.core.security.application.usecases

import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.infrastructure.log.PasswordVaultLoggerFactory
import de.christian2003.core.security.domain.repositories.ReadonlyAuthRepository
import javax.inject.Inject


/**
 * Use case to test whether the master key can be unlocked.
 *
 * @param readonlyAuthRepository    Repository to access auth data.
 * @param loggerFactory             Factory to create a logger.
 */
@GenerateLogger
class CanMasterKeyBeUnlockedUseCase @Inject internal constructor(
    private val readonlyAuthRepository: ReadonlyAuthRepository,
    loggerFactory: PasswordVaultLoggerFactory
) {

    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(CanMasterKeyBeUnlockedUseCase_LogMetadata.TAG)


    /**
     * Tests whether the master key can be unlocked. If this method returns false, there are multiple causes:
     *  - Setup has not been performed.
     *  - Setup has been performed or is running currently, but changes were not yet committed.
     *
     * @return  Whether the master key can be unlocked.
     */
    fun canBeUnlocked(): Boolean {
        val masterPasswordKek: ByteArray? = readonlyAuthRepository.getMasterPasswordKek()
        val masterPasswordSalt: ByteArray? = readonlyAuthRepository.getMasterPasswordSalt()
        val masterKey: ByteArray? = readonlyAuthRepository.getEncryptedMasterKey()

        val canBeUnlocked: Boolean = masterPasswordKek != null && masterPasswordSalt != null && masterKey != null

        masterPasswordKek?.fill(0)
        masterPasswordSalt?.fill(0)
        masterKey?.fill(0)

        if (canBeUnlocked) {
            logger.info("MK found that can be unlocked.")
        }
        else {
            logger.info("No MKI found to unlock.")
        }

        return canBeUnlocked
    }

}
