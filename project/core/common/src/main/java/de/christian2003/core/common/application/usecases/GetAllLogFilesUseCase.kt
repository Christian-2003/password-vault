package de.christian2003.core.common.application.usecases

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject


/**
 * Use case to retrieve a list of all log files.
 *
 * @param context   Application context.
 */
class GetAllLogFilesUseCase @Inject constructor(
    @ApplicationContext context: Context
) {

    /**
     * Directory in which the log files are stored.
     */
    private val logsDir: File = File(context.filesDir, "logs")


    /**
     * Returns a list of all log files.
     *
     * @return  List of all log files.
     */
    suspend fun getAllLogFiles(): List<File> = withContext(Dispatchers.IO) {
        val files: MutableList<File> = mutableListOf()

        if (logsDir.exists() && logsDir.isDirectory) {
            val allFiles = logsDir.listFiles()
            allFiles?.forEach { file ->
                files.add(file)
            }
        }

        return@withContext files
    }

}
