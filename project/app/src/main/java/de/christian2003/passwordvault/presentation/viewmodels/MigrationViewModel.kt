package de.christian2003.passwordvault.presentation.viewmodels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.application.usecases.MigrateUseCase
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.domain.services.LoggerFactory
import de.christian2003.passwordvault.presentation.models.states.MigrationScreenState
import de.christian2003.passwordvault.presentation.ui.migration.MigrationScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject


/**
 * View model for [MigrationScreen].
 *
 * @param application       Application.
 * @param migrateUseCase    Use case to perform migration.
 * @param loggerFactory     Factory to create a logger.
 */
@HiltViewModel
@GenerateLogger
internal class MigrationViewModel @Inject constructor(
    application: Application,
    private val migrateUseCase: MigrateUseCase,
    loggerFactory: LoggerFactory
): AndroidViewModel(application) {

    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(MigrationViewModel_LogMetadata.TAG)


    /**
     * State of the screen.
     */
    var state: MigrationScreenState by mutableStateOf(MigrationScreenState.Running)
        private set


    /**
     * Initializes the view model.
     */
    init {
        viewModelScope.launch {
            state = MigrationScreenState.Running

            val result: Boolean = migrateUseCase.migrate()

            if (result) {
                state = MigrationScreenState.Finished
                logger.info("Migration finished successfully.")
            }
            else {
                state = MigrationScreenState.Failed
                logger.warning("Migration failed.")
            }
        }
    }

}
