package de.christian2003.core.common.application.usecases

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.domain.services.FilesystemService
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.domain.services.LoggerFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.inject.Inject


/**
 * Use case to export all log files to a ZIP archive.
 *
 * @param context           Application context.
 * @param filesystemService Service for filesystem operations.
 * @param loggerFactory     Factory to create a new logger.
 */
@GenerateLogger
class ExportLogsUseCase @Inject constructor(
    @ApplicationContext context: Context,
    private val filesystemService: FilesystemService,
    loggerFactory: LoggerFactory
) {

    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(ExportLogsUseCase_LogMetadata.TAG)

    /**
     * Directory in which logs are stored.
     */
    private val logsDir: File = File(context.filesDir, "logs")


    /**
     * Exports the log files into a ZIP file at the specified destination and returns whether the log
     * files have been exported successfully.
     *
     * @param destination   URI of the destination file where to export the log files.
     * @return              Whether the log files have been exported successfully.
     */
    suspend fun export(destination: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            var exportedFileCount = 0
            val files = logsDir.listFiles()

            filesystemService.openOutputStream(destination).use { outputStream ->
                ZipOutputStream(outputStream).use { zipOutputStream ->
                    files?.forEach { file ->
                        try {
                            val zipEntry = ZipEntry(file.name)
                            zipOutputStream.putNextEntry(zipEntry)
                            zipOutputStream.write(file.readBytes()) //readBytes() should be fine because log files are small
                            zipOutputStream.closeEntry()
                            exportedFileCount++
                        }
                        catch (e: Exception) {
                            logger.warning("Cannot export log file '${file.name}': ${e.message ?: "Unknown exception"}")
                        }
                    }
                }
            }

            logger.info("Exported ${exportedFileCount}/${files?.size ?: "?"} files")
            return@withContext true
        }
        catch (e: Exception) {
            logger.error("Cannot export logs.", e)
            return@withContext false
        }
    }

}
