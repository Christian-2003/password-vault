package de.christian2003.core.common.application.usecases

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.domain.services.LoggerFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAccessor
import javax.inject.Inject


/**
 * Use case to retrieve a list of all log files.
 *
 * @param context       Application context.
 * @param loggerFactory Factory to create a logger.
 */
@GenerateLogger
class GetAllLogFilesUseCase @Inject constructor(
    @ApplicationContext context: Context,
    loggerFactory: LoggerFactory
) {

    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(GetAllLogFilesUseCase_LogMetadata.TAG)

    /**
     * Directory in which the log files are stored.
     */
    private val logsDir: File = File(context.filesDir, "logs")


    /**
     * Returns a list of all log files.
     *
     * @return  List of all log files and their date.
     */
    suspend fun getAllLogFiles(): Map<File, LocalDate> = withContext(Dispatchers.IO) {
        val files: MutableMap<File, LocalDate> = mutableMapOf()

        if (logsDir.exists() && logsDir.isDirectory) {
            val allFiles = logsDir.listFiles()
            allFiles?.forEach { file ->
                val date: LocalDate = getDateFromFile(file)
                files[file] = date
            }
        }

        return@withContext files
    }


    /**
     * Returns the date of the provided log file.
     * The data is retrieved from the file name. If the file name cannot be parsed, the returned
     * value falls back to file metadata "last modified".
     *
     * @param file  Log file whose date to return.
     * @return      Date of the log file.
     */
    private fun getDateFromFile(file: File): LocalDate {
        val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val name: String? = file.name

        if (!name.isNullOrBlank()) {
            //Log file name schemes that should be supported:
            val lastUnderscore: Int = name.lastIndexOf('_')
            if (lastUnderscore != -1) {
                //Check format "app_yyyy-MM-dd_xxx.log":
                val previousUnderscore: Int = name.substring(0, lastUnderscore).lastIndexOf('_')
                if (previousUnderscore != -1 && previousUnderscore > lastUnderscore) {
                    val dateAsString: String = name.substring(previousUnderscore + 1, lastUnderscore)
                    val date: LocalDate? = stringToDate(dateAsString, formatter)

                    if (date != null) {
                        logger.debug("Parsed filename '$name' with format (1) 'app_yyyy-MM-dd_xxx.log'.")
                        return date
                    }
                }

                //Check format "app_yyyy-MM-dd.log":
                val separatorIndex: Int = name.lastIndexOf('.')
                if (separatorIndex != -1 && separatorIndex > lastUnderscore) {
                    val dateAsString: String = name.substring(lastUnderscore + 1, separatorIndex)
                    val date: LocalDate? = stringToDate(dateAsString, formatter)

                    if (date != null) {
                        logger.debug("Parsed filename '$name' with format (2) 'app_yyyy-MM-dd.log'.")
                        return date
                    }
                }

                //Check format "app_yyyy-MM-dd-xxx.log:
                val dashIndex: Int = name.lastIndexOf('-')
                if (dashIndex != -1 && dashIndex > lastUnderscore) {
                    val dateAsString: String = name.substring(lastUnderscore + 1, dashIndex)
                    val date: LocalDate? = stringToDate(dateAsString, formatter)

                    if (date != null) {
                        logger.debug("Parsed filename '$name' with format (3) 'app_yyyy-MM-dd-xxx.log'.")
                        return date
                    }
                }
            }
        }

        //Fallback to file metadata:
        val lastModified: Long = file.lastModified()
        val instant: Instant = Instant.ofEpochMilli(lastModified)
        val dateTime: LocalDateTime = LocalDateTime.ofInstant(instant, ZoneOffset.UTC)
        val date: LocalDate = dateTime.toLocalDate()
        logger.debug("Parsed filename '$name' with fallback metadata.")
        return date
    }


    /**
     * Tries to parse the provided date string according to the specified formatter.
     * If parsing fails, null is returned.
     *
     * @param s         String to parse.
     * @param formatter Formatter to use for formatting.
     * @return          Parsed date or null.
     */
    private fun stringToDate(s: String, formatter: DateTimeFormatter): LocalDate? {
        try {
            val temporalAccessor: TemporalAccessor = formatter.parse(s)
            val date = LocalDate.from(temporalAccessor)
            return date
        }
        catch (e: Exception) {
            logger.warning("Cannot parse date '$s': ${e.message ?: "Unknown exception"}")
        }

        return null
    }

}
