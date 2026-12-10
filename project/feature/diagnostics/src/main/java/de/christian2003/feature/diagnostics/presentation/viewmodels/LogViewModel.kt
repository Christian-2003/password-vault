package de.christian2003.feature.diagnostics.presentation.viewmodels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.application.usecases.GetLogFileFromFilenameUseCase
import de.christian2003.core.common.application.usecases.GetLogRetentionPolicyUseCase
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.domain.services.LoggerFactory
import de.christian2003.feature.diagnostics.presentation.models.dto.LogEntryUiDto
import de.christian2003.feature.diagnostics.presentation.models.dto.LogLevelUiDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject


/**
 * View model for the [de.christian2003.feature.diagnostics.presentation.ui.log.LogScreen].
 *
 * @param application                   Application.
 * @param savedStateHandle              Saved state handle.
 * @param getLogFileFromFilenameUseCase Use case to get the log file from its name.
 * @param loggerFactory                 Factory to create a logger.
 */
@HiltViewModel
@GenerateLogger
internal class LogViewModel @Inject constructor(
    application: Application,
    savedStateHandle: SavedStateHandle,
    getLogFileFromFilenameUseCase: GetLogFileFromFilenameUseCase,
    loggerFactory: LoggerFactory
): AndroidViewModel(application) {

    /**
     * Logger used for logging.
     */
    private val logger: Logger = loggerFactory.create(LogViewModel_LogMetadata.TAG)

    /**
     * Regex to match entries of the following format:
     * [<timestamp>] [<level>] [<tag>]: <message>
     */
    private val logEntryRegex = Regex(
        """^\[(.+?)] \[(Debug|Info|Warn|Error|Fatal)] \[(.+?)]: (.*)$"""
    )

    /**
     * Name of the log file (e.g. "app_2026-12-06.log").
     * If, for some reason, the file name cannot be retrieved, this is null.
     */
    var filename: String? = null

    /**
     * Content of the log file.
     * This is null while the file is being loaded.
     */
    var fileContent: List<LogEntryUiDto>? by mutableStateOf(null)
        private set


    /**
     * Initializes the view model.
     */
    init {
        val name: String? = savedStateHandle["filename"]
        filename = name

        if (name != null) {
            viewModelScope.launch(Dispatchers.IO) {
                val logFile: File? = getLogFileFromFilenameUseCase.getLogFile(name)
                if (logFile != null) {
                    //In case there is some issue loading the file, we try multiple times:
                    for (i: Int in 0 until 3) {
                        val lines: List<LogEntryUiDto>? = loadLogContent(logFile)
                        if (!lines.isNullOrEmpty()) {
                            fileContent = lines
                            break
                        }
                    }

                    if (fileContent.isNullOrEmpty()) {
                        logger.warning("Cannot load contents of log files after multiple tries.")
                    }
                }
            }
        }
    }


    /**
     * Loads the content of a log file.
     *
     * @param logFile   Log file whose content to load.
     * @return          List of the log entries.
     */
    private fun loadLogContent(logFile: File): List<LogEntryUiDto>? {
        try {
            return logFile
                .readLines()
                .map { entry -> parseLogEntry(entry) }
        }
        catch (e: Exception) {
            logger.error("Cannot load log content", e)
        }

        return null
    }


    /**
     * Parses the provided log entry. If the provided entry adheres to the standardized log file
     * format (see RegEx description), the returned DTO will be generated.
     * If the provided entry does not match the format, the returned DTO will have the plain entry
     * as message. In this case, all other properties of the DTO are null.
     *
     * @param entry Entry to parse.
     * @return      Parsed entry.
     */
    private fun parseLogEntry(entry: String): LogEntryUiDto {
        var parsedEntry: LogEntryUiDto?

        val match: MatchResult? = logEntryRegex.matchEntire(entry)

        if (match == null) {
            //Entry does not match
            parsedEntry = LogEntryUiDto(
                timestamp = null,
                level = null,
                tag = null,
                message = entry
            )
        }
        else {
            //Entry matches supported format:
            val (timestamp, level, tag, message) = match.destructured

            parsedEntry = LogEntryUiDto(
                timestamp = timestamp,
                level = when (level.lowercase()) {
                    "debug", "d" -> LogLevelUiDto.Debug
                    "info", "i" -> LogLevelUiDto.Info
                    "warn", "w", "warning" -> LogLevelUiDto.Warn
                    "error", "e", "err" -> LogLevelUiDto.Error
                    "fatal", "f" -> LogLevelUiDto.Fatal
                    else -> LogLevelUiDto.Unspecified
                },
                tag = tag,
                message = message
            )
        }

        return parsedEntry
    }

}
