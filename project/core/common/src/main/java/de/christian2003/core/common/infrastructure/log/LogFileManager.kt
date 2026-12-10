package de.christian2003.core.common.infrastructure.log

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import de.christian2003.core.common.domain.entities.LogEntry
import de.christian2003.core.common.domain.entities.LogRetentionPolicy
import de.christian2003.core.common.domain.repositories.LogRetentionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton


/**
 * Manager for log files.
 *
 * @param context                   Application context.
 * @param preferences               Shared preferences.
 * @param logRetentionRepository    Repository through which to access the retention policy.
 */
@Singleton
internal class LogFileManager @Inject constructor(
    @ApplicationContext context: Context,
    private val preferences: SharedPreferences,
    private val logRetentionRepository: LogRetentionRepository
) {

    /**
     * Directory in which logs are stored.
     */
    private val logsDir: File = File(context.filesDir, "logs")

    /**
     * Mutex for asynchronous operations.
     */
    private val mutex: Mutex = Mutex()


    /**
     * Log retention policy.
     */
    private var retentionPolicy: LogRetentionPolicy = logRetentionRepository.getRetentionPolicy()

    /**
     * Millis of the last time a cleanup was performed.
     */
    private var lastCleanup: Long = preferences.getLong("log_last_cleanup", 0L)


    /**
     * Appends the specified log entry to the log files.
     *
     * @param entry Entry to append.
     */
    suspend fun append(entry: LogEntry) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                try {
                    if (!logsDir.exists() && !logsDir.mkdirs()) {
                        return@withLock
                    }

                    val line: String = formatEntry(entry) + "\n"
                    val bytes: ByteArray = line.toByteArray(Charsets.UTF_8)

                    val file: File = getCurrentFile(entry.timestamp, bytes.size.toLong())

                    FileOutputStream(file, true).use { output ->
                        output.write(bytes)
                    }

                    val now: Long = System.currentTimeMillis()

                    if (now - lastCleanup >= retentionPolicy.durationBetweenCleanupsMillis) {
                        cleanup(now)
                        lastCleanup = now
                        preferences.edit {
                            putLong("log_last_cleanup", now)
                        }
                    }
                }
                catch (_: Exception) {
                    //Since logging crashed, there is not much that can be done here... :(
                }
            }
        }
    }


    /**
     * Notifies this file manager about updates to the retention policy.
     */
    fun notifyRetentionPolicyUpdate() {
        retentionPolicy = logRetentionRepository.getRetentionPolicy()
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
     * Gets the current log file.
     *
     * @param timestamp     Timestamp of the log entry.
     * @param incomingSize  Size of the incoming log entry.
     * @return              Log file to which to write the log entry.
     */
    private fun getCurrentFile(timestamp: LocalDateTime, incomingSize: Long): File {
        val date: LocalDate = timestamp.toLocalDate()
        val logNamePrefix = getLogFilenamePrefix(date)

        val existingFiles: List<File> = logsDir.listFiles()
            .orEmpty()
            .filter { it.name.matches(Regex("""${Regex.escape(logNamePrefix)}_\d{3}\.log""")) }
            .sortedBy { it.name }

        val latestFile: File? = existingFiles.lastOrNull()
        if (latestFile != null && latestFile.length() + incomingSize <= retentionPolicy.maxFileSizeBytes) {
            return latestFile
        }

        val nextIndex = (existingFiles.size).toString().padStart(3, '0')

        val nextLogFile = File(logsDir, "${logNamePrefix}_${nextIndex}.log")
        return nextLogFile
    }


    /**
     * Performs cleanup of the log files according to retention policy.
     *
     * @param now   Millis of the current timestamp.
     */
    private fun cleanup(now: Long) {
        //Delete all files that are older than retention policy allows:
        logsDir.listFiles()
            .orEmpty()
            .filter { it.isFile && it.name.endsWith(".log") }
            .filter { now - it.lastModified() > retentionPolicy.retentionMillis }
            .forEach { it.delete() }

        //Get all files that are remaining after deletion:
        val remainingFiles: List<File> = logsDir.listFiles()
            .orEmpty()
            .filter { it.isFile && it.name.endsWith(".log") }
            .sortedWith(compareBy<File> { it.lastModified() }.thenBy { it.name })

        //Delete oldest files if total dir size is larger than retention policy allows:
        var totalSize: Long = remainingFiles.sumOf { it.length() }

        for (file: File in remainingFiles) {
            if (totalSize <= retentionPolicy.maxDirSizeBytes) {
                break
            }

            val size: Long = file.length()
            if (file.delete()) {
                totalSize -= size
            }
        }
    }


    /**
     * Gets the file name for the log with the specified date.
     *
     * @param date  Date at which to write the log.
     * @return      File name of the log.
     */
    private fun getLogFilenamePrefix(date: LocalDate): String {
        val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val formattedDate: String = date.format(formatter)

        return "app_${formattedDate}"
    }

}
