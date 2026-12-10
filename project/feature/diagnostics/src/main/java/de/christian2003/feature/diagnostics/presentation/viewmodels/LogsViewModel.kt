package de.christian2003.feature.diagnostics.presentation.viewmodels

import android.app.Application
import android.net.Uri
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
import de.christian2003.core.common.application.usecases.ExportLogsUseCase
import de.christian2003.core.common.application.usecases.GetAllLogFilesUseCase
import de.christian2003.core.common.application.usecases.GetLogRetentionPolicyUseCase
import de.christian2003.core.common.domain.entities.LogRetentionPolicy
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.domain.services.LoggerFactory
import de.christian2003.core.ui.model.HelpCard
import de.christian2003.feature.diagnostics.presentation.models.dto.LogUiDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject


/**
 * View model for [de.christian2003.feature.diagnostics.presentation.ui.logs.LogsScreen].
 *
 * @param application                   Application.
 * @param getAllLogFilesUseCase         Use case to get a list of all log files.
 * @param getLogRetentionPolicyUseCase  Use case to get the log file retention policy.
 * @param exportLogsUseCase             Use case to export all logs into a ZIP archive.
 * @param storageUnitFormatterService   Service to format sizes in bytes.
 * @param dateTimeFormatterService      Service to format dates.
 * @param loggerFactory                 Factory to create a logger.
 */
@HiltViewModel
@GenerateLogger
internal class LogsViewModel @Inject constructor(
    application: Application,
    private val getAllLogFilesUseCase: GetAllLogFilesUseCase,
    getLogRetentionPolicyUseCase: GetLogRetentionPolicyUseCase,
    private val exportLogsUseCase: ExportLogsUseCase,
    private val storageUnitFormatterService: StorageUnitFormatterService,
    private val dateTimeFormatterService: DateTimeFormatterService,
    loggerFactory: LoggerFactory
): AndroidViewModel(application) {

    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(LogsViewModel_LogMetadata.TAG)

    /**
     * Log retention policy.
     */
    private val retentionPolicy: LogRetentionPolicy = getLogRetentionPolicyUseCase.getRetentionPolicy()

    /**
     * Number of days which logs are retained.
     */
    val retentionDays: Int = (retentionPolicy.retentionMillis / 24 / 60 / 60 / 1000).toInt()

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
     * Exports all logs to a ZIP archive.
     *
     * @param destination   URI of the ZIP archive to export to.
     * @return              Whether logs were exported successfully.
     */
    suspend fun exportLogs(destination: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val result = exportLogsUseCase.export(destination)
            return@withContext result
        }
        catch (e: Exception) {
            logger.error("Cannot export logs.", e)
            return@withContext false
        }
    }


    /**
     * Returns a list of all log files.
     *
     * @return  List of all log files.
     */
    private suspend fun getAllLogFiles(): List<LogUiDto> {
        val logFiles: MutableList<LogUiDto> = mutableListOf()

        val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

        val files: Map<File, LocalDate> = getAllLogFilesUseCase.getAllLogFiles()
        files.forEach { (file, date) ->
            val name: String = file.name
            val size: Long = file.length()

            //Log file name is always "app_<date>.log
            val underscoreIndex: Int = name.lastIndexOf('_')
            val separatorIndex: Int = name.lastIndexOf('-')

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
