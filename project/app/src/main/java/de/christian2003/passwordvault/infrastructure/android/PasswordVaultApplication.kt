package de.christian2003.passwordvault.infrastructure.android

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.domain.services.LoggerFactory
import okhttp3.internal.ignoreIoExceptions
import javax.inject.Inject


/**
 * Application implementation for the entire program.
 */
@HiltAndroidApp
@GenerateLogger
class PasswordVaultApplication: Application(), Configuration.Provider {

    /**
     * Worker factory for the hilt extension.
     */
    @Inject lateinit var workerFactory: HiltWorkerFactory

    /**
     * Factory used to create a logger.
     */
    @Inject lateinit var loggerFactory: LoggerFactory


    /**
     * Instantiates a new application.
     */
    override fun onCreate() {
        super.onCreate()

        //WorkManager.initialize(this, workManagerConfiguration)

        //Uncaught exception handler:
        //Any exception caught here will make the app crash. Do NOT try to recover from any exception
        //here. This handler will only be used to log the exception so that it can be used to
        //determine the cause for the crash.
        val defaultHandler: Thread.UncaughtExceptionHandler? = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val logger: Logger = loggerFactory.create(PasswordVaultApplication_LogMetadata.TAG)
                logger.fatal("An uncaught exception was caught through 'Thread.UncaughtExceptionHandler': ${throwable.message ?: "Unknown exception"}", throwable)
            }
            catch (_: Exception) {
                //Make sure that handler never crashes itself!
            }

            //Delegate exception to Android default handler
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }


    /**
     * Configuration for the work manager that uses the worker factory for the hilt extension.
     */
    override val workManagerConfiguration: Configuration
        get() {
            return Configuration.Builder()
                .setWorkerFactory(workerFactory)
                .build()
        }

}
