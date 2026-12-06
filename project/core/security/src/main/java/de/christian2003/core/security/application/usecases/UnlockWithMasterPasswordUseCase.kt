package de.christian2003.core.security.application.usecases

import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.infrastructure.log.PasswordVaultLoggerFactory
import de.christian2003.core.security.application.services.SourceKeyService
import de.christian2003.core.security.domain.exceptions.UnlockFailedException
import de.christian2003.core.security.domain.repositories.ReadonlyAuthRepository
import de.christian2003.core.security.domain.repositories.UnlockedMasterKeyRepository
import de.christian2003.core.security.domain.services.CipherService
import javax.inject.Inject


/**
 * Use case to unlock the master key using the master password.
 *
 * @param readonlyAuthRepository        Repository to access auth data.
 * @param unlockedMasterKeyRepository   Repository to access the unlocked master key.
 * @param cipherService                 Service to perform cryptographic operations.
 * @param sourceKeyService              Service for source key handling.
 * @param loggerFactory                 Factory to create a logger.
 */
@GenerateLogger
class UnlockWithMasterPasswordUseCase @Inject internal constructor(
    private val readonlyAuthRepository: ReadonlyAuthRepository,
    private val unlockedMasterKeyRepository: UnlockedMasterKeyRepository,
    private val cipherService: CipherService,
    private val sourceKeyService: SourceKeyService,
    loggerFactory: PasswordVaultLoggerFactory
) {

    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(UnlockWithMasterPasswordUseCase_LogMetadata.TAG)

    /**
     * Unlocks the master key with the provided master password.
     *
     * @param masterPassword            Master password to use for unlocking.
     * @return                          Whether the master key was unlocked successfully.
     * @throws UnlockFailedException    The master key cannot be unlocked (e.g. because the setup
     *                                  has not been completed)
     */
    suspend fun unlock(masterPassword: CharArray): Boolean {
        if (masterPassword.isEmpty()) {
            logger.info("Cannot unlock because master password is empty.")
            return false
        }

        val encryptedKekBytes: ByteArray? = readonlyAuthRepository.getMasterPasswordKek()
        val saltBytes: ByteArray? = readonlyAuthRepository.getMasterPasswordSalt()
        val encryptedMasterKeyBytes: ByteArray? = readonlyAuthRepository.getEncryptedMasterKey()
        var decryptedKekBytes: ByteArray? = null
        var decryptedMasterKeyBytes: ByteArray?

        try {
            if (encryptedKekBytes == null || saltBytes == null || encryptedMasterKeyBytes == null) {
                logger.warning("Master password has not yet been set up.")
                throw UnlockFailedException("Master password has not yet been set up")
            }

            decryptedKekBytes = try {
                sourceKeyService.decryptKekWithSource(encryptedKekBytes, masterPassword, saltBytes)
            } catch (_: Exception) {
                //Master password is invalid:
                logger.info("Cannot unlock MK because master password is invalid.")
                return false
            }

            decryptedMasterKeyBytes = try {
                cipherService.decrypt(encryptedMasterKeyBytes, decryptedKekBytes)
            } catch (e: Exception) {
                logger.error("Cannot decrypt MK.", e)
                return false
            }

            unlockedMasterKeyRepository.setUnlockedMasterKeyBytes(decryptedMasterKeyBytes)

            logger.info("Successfully unlocked master key with master password.")
            return true
        }
        catch (e: Exception) {
            logger.error("Failed to unlock master key with master password.", e)
            throw e
        }
        finally {
            encryptedKekBytes?.fill(0)
            saltBytes?.fill(0)
            encryptedMasterKeyBytes?.fill(0)
            decryptedKekBytes?.fill(0)
        }
    }

}
