package de.christian2003.core.common.application.usecases

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject


/**
 * Use case to get a [File] instance for a log file by its name.
 *
 * @param context   Application context.
 */
class GetLogFileFromFilenameUseCase @Inject constructor(
    @ApplicationContext context: Context
) {

    /**
     * Directory in which the log files are stored.
     */
    private val logsDir: File = File(context.filesDir, "logs")


    /**
     * Returns the [File] for the log file whose name is passed. If no log file with the specified
     * name exists, null is returned.
     *
     * @param filename  Filename of the log whose [File] to return.
     * @return          File of the specified log or null.
     */
    fun getLogFile(filename: String): File? {
        val file = File(logsDir, filename)

        if (file.exists()) {
            return file
        }
        else {
            return null
        }
    }

}
