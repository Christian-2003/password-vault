package de.christian2003.core.common.infrastructure.log

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import de.christian2003.core.common.domain.entities.LogEntry
import de.christian2003.core.common.domain.services.LogWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton


/**
 * Log writer can be used to write to a log.
 * This implementation writes logs into log files. For each day, a separate log file is created
 * inside 'files/logs/'.
 *
 * @param context   Application context.
 */
@Singleton
internal class FileLogWriter @Inject constructor(
    @param:ApplicationContext private val context: Context
): LogWriter {

    /**
     * Mutex for asynchronous operations.
     */
    private val mutex: Mutex = Mutex()

    /**
     * Directory in which logs are stored.
     */
    private val logDir: File = File(context.filesDir, "logs")


    /**
     * Writes the provided log entry to the log.
     *
     * @param entry Entry to write to the log.
     */
    override suspend fun write(entry: LogEntry) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                try {
                    if (!logDir.exists()) {
                        logDir.mkdirs()
                    }

                    val date: LocalDate = entry.timestamp.toLocalDate()
                    val filename: String = getLogFilename(date)
                    val file = File(logDir, filename)

                    val formattedEntry: String = formatEntry(entry)

                    file.appendText(formattedEntry + "\n", Charsets.UTF_8)
                }
                catch (_: Exception) {
                    //There is not much we can do here...
                }
            }
        }
    }


    /**
     * Formats the provided entry into a string. The formatted entry will be similar to:
     * "[<Timestamp>] [<Level>] [<Tag>]: <Message>"
     *
     * Example:
     * "[2026-12-06 14:37:41.552] [Info] [core:security.UnlockWithBiometricsUseCase]: Successful login with biometrics."
     *
     * @param entry Entry to format.
     * @return      Formatted entry.
     */
    private fun formatEntry(entry: LogEntry): String {
        val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")
        val builder = StringBuilder()

        builder.append("[${formatter.format(entry.timestamp)}] ")
        builder.append("[${entry.level}] ")
        builder.append("[${entry.tag}]: ")
        builder.append(entry.message)
        if (entry.throwable != null) {
            builder.append('\n') //Move exception information to next line.
            builder.appendLine(entry.throwable.toString())
        }

        return builder.toString()
    }


    /**
     * Gets the file name for the log with the specified date.
     *
     * @param date  Date at which to write the log.
     * @return      File name of the log.
     */
    private fun getLogFilename(date: LocalDate): String {
        val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val formattedDate: String = date.format(formatter)

        return "app_${formattedDate}.log"
    }

}
