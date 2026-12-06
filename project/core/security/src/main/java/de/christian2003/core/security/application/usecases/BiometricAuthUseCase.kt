package de.christian2003.core.security.application.usecases

import dagger.hilt.android.scopes.ActivityScoped
import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.infrastructure.log.PasswordVaultLoggerFactory
import de.christian2003.core.security.domain.services.BiometricsService
import javax.inject.Inject


/**
 * Use case to perform biometric authentication.
 *
 * @param biometricsService Service for biometric authentication.
 * @param loggerFactory     Factory to create a logger.
 */
@ActivityScoped
@GenerateLogger
class BiometricAuthUseCase @Inject internal constructor(
    private val biometricsService: BiometricsService,
    loggerFactory: PasswordVaultLoggerFactory
) {

    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(BiometricAuthUseCase_LogMetadata.TAG)

    /**
     * Authenticates using biometrics.
     *
     * @return  Whether biometric auth was successful.
     */
    suspend fun authenticate(): Boolean {
        val result: Boolean = try {
            biometricsService.authenticate()
        } catch (_: Exception) {
            false
        }

        if (result) {
            logger.info("Successfully authenticated with biometrics")
        }
        else {
            logger.info("Failed to authenticate with biometrics")
        }

        return result
    }

}
