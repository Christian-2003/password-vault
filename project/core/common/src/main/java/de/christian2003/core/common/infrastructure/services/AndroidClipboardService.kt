package de.christian2003.core.common.infrastructure.services

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.os.Handler
import android.os.Looper
import android.os.PersistableBundle
import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.domain.services.ClipboardService
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.infrastructure.log.PasswordVaultLoggerFactory
import javax.inject.Inject


/**
 * Service used to interact with the Android clipboard.
 *
 * @param clipboardManager  Android clipboard manager.
 * @param loggerFactory     Factory to create a logger.
 */
@GenerateLogger
internal class AndroidClipboardService @Inject constructor(
    private val clipboardManager: ClipboardManager,
    loggerFactory: PasswordVaultLoggerFactory
): ClipboardService {

    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(AndroidClipboardService_LogMetadata.TAG)


    /**
     * Copies the provided data to the clipboard.
     *
     * @param label         Display label.
     * @param data          Data to copy.
     * @param isSensitive   Whether the data is sensitive.
     */
    override fun copyToClipboard(label: String, data: String, isSensitive: Boolean) {
        val item = ClipData.Item(data)

        val mimeTypes: Array<String> = arrayOf("text/plain")

        val description = ClipDescription(label, mimeTypes)
        description.extras = PersistableBundle()
        description.extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, isSensitive)

        val data = ClipData(description, item)

        clipboardManager.setPrimaryClip(data)

        if (isSensitive) {
            Handler(Looper.getMainLooper()).postDelayed(this::clearClipboard, 10000)
        }
    }


    /**
     * Clears the clipboard.
     * WARNING: This does not work on all Android devices.
     */
    private fun clearClipboard() {
        clipboardManager.clearPrimaryClip()

        logger.debug("Cleared primary clip")
    }

}
