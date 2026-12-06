package de.christian2003.core.security.application.usecases

import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.infrastructure.log.PasswordVaultLoggerFactory
import de.christian2003.core.security.domain.entities.SecurityAliases
import de.christian2003.core.security.domain.repositories.AuthTransactionRepository
import de.christian2003.core.security.domain.repositories.HardwareBackedKeyRepository
import javax.inject.Inject


/**
 * Use case to disable the biometric authentication.
 *
 * @param authRepository                Repository to change auth data.
 * @param hardwareBackedKeyRepository   Repository to access hardware-backed keys.
 * @param loggerFactory                 Factory to create a logger.
 */
@GenerateLogger
class DisableBiometricsUseCase @Inject internal constructor(
    private val authRepository: AuthTransactionRepository,
    private val hardwareBackedKeyRepository: HardwareBackedKeyRepository,
    loggerFactory: PasswordVaultLoggerFactory
) {

    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(DisableBiometricsUseCase_LogMetadata.TAG)


    /**
     * Disables the biometric authentication.
     */
    fun disable() {
        try {
            authRepository.beginTransaction()
            authRepository.deleteBiometricsKek()
            authRepository.commitTransaction()
            hardwareBackedKeyRepository.deleteKey(SecurityAliases.BiometricsHardwareBackedKey.getAlias())
            logger.info("Disabled biometrics.")
        }
        catch (e: Exception) {
            logger.error("Biometrics cannot be disabled.", e)
        }
    }

}
