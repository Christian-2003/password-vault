package de.christian2003.feature.diagnostics.presentation.viewmodels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.application.services.DateTimeFormatterService
import de.christian2003.core.common.application.services.StorageUnitFormatterService
import de.christian2003.core.common.application.usecases.GetAllLogFilesUseCase
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.domain.services.LoggerFactory
import de.christian2003.core.ui.model.HelpCard
import de.christian2003.feature.diagnostics.presentation.models.dto.LogUiDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject


/**
 * View model for [de.christian2003.feature.diagnostics.presentation.ui.logs.LogsScreen].
 *
 * @param application                   Application.
 * @param getAllLogFilesUseCase         Use case to get a list of all log files.
 * @param storageUnitFormatterService   Service to format sizes in bytes.
 * @param dateTimeFormatterService      Service to format dates.
 * @param loggerFactory                 Factory to create a logger.
 */
@HiltViewModel
@GenerateLogger
internal class LogsViewModel @Inject constructor(
    application: Application,
    private val getAllLogFilesUseCase: GetAllLogFilesUseCase,
    private val storageUnitFormatterService: StorageUnitFormatterService,
    private val dateTimeFormatterService: DateTimeFormatterService,
    loggerFactory: LoggerFactory
): AndroidViewModel(application) {

    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(LogsViewModel_LogMetadata.TAG)

    /**
     * Whether the help card is visible.
     */
    var isHelpCardVisible: Boolean by mutableStateOf(HelpCard.Logs.getVisible(application))
        private set

    /**
     * List of all log files.
     * This is null while the list is being loaded.
     */
    var allLogFiles: List<LogUiDto>? by mutableStateOf(null)
        private set


    /**
     * Initializes the view model.
     */
    init {
        viewModelScope.launch(Dispatchers.IO) {
            val files: List<LogUiDto> = getAllLogFiles()
            allLogFiles = files
        }
    }


    /**
     * Formats the provided size in bytes.
     *
     * @param bytes Size to format.
     * @return      Formatted size.
     */
    fun formatSize(bytes: Long): String {
        return storageUnitFormatterService.formatSize(bytes)
    }


    /**
     * Formats the provided date.
     *
     * @param date  Date to format.
     * @return      Formatted date.
     */
    fun formatDate(date: LocalDate): String {
        return dateTimeFormatterService.format(date)
    }


    /**
     * Dismisses the help card.
     */
    fun dismissHelpCard() {
        HelpCard.Logs.setVisible(application, false)
        isHelpCardVisible = false
    }


    /**
     * Returns a list of all log files.
     *
     * @return  List of all log files.
     */
    private suspend fun getAllLogFiles(): List<LogUiDto> {
        val logFiles: MutableList<LogUiDto> = mutableListOf()

        val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

        val files: List<File> = getAllLogFilesUseCase.getAllLogFiles()
        files.forEach { file ->
            val name: String = file.name
            val size: Long = file.length()

            //Log file name is always "app_<date>.log
            val underscoreIndex: Int = name.lastIndexOf('_')
            val separatorIndex: Int = name.lastIndexOf('.')

            var date: LocalDate? = null
            if (underscoreIndex != -1 && separatorIndex != -1 && (underscoreIndex + 1) < separatorIndex) {
                try {
                    val formattedDate: String = name.substring(underscoreIndex + 1, separatorIndex)
                    date = LocalDate.from(formatter.parse(formattedDate))
                }
                catch (e: Exception) {
                    logger.error("Cannot get date from log file '$name'.", e)
                }
            }

            val dto = LogUiDto(
                file = file,
                name = name,
                size = size,
                date = date ?: LocalDate.now()
            )

            logFiles.add(dto)
        }


        return logFiles
    }

}
