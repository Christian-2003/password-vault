package de.christian2003.feature.diagnostics.presentation.viewmodels

import android.app.Application
import android.app.usage.StorageStats
import android.app.usage.StorageStatsManager
import android.content.Context
import android.os.Process
import android.os.UserHandle
import android.os.storage.StorageManager
import android.os.storage.StorageVolume
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.application.services.StorageUnitFormatterService
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.domain.services.LoggerFactory
import de.christian2003.core.ui.model.HelpCard
import de.christian2003.feature.diagnostics.R
import de.christian2003.feature.diagnostics.presentation.models.dto.StorageItemUiDto
import de.christian2003.feature.diagnostics.presentation.models.dto.StorageNavDestUiDto
import de.christian2003.feature.diagnostics.presentation.models.dto.StorageResultUiDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import kotlin.collections.forEach
import kotlin.math.absoluteValue


/**
 * View model for the screen through which storage information can be viewed.
 *
 * @param application                   Application.
 * @param storageUnitFormatterService   Service for formatting storage units.
 * @param loggerFactory                 Factory to create a logger.
 */
@HiltViewModel
@GenerateLogger
internal class StorageViewModel @Inject constructor(
    application: Application,
    private val storageUnitFormatterService: StorageUnitFormatterService,
    loggerFactory: LoggerFactory
): AndroidViewModel(application) {

    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(StorageViewModel_LogMetadata.TAG)

    /**
     * Whether the help card is visible.
     */
    var isHelpCardVisible: Boolean by mutableStateOf(HelpCard.Storage.getVisible(application))
        private set

    /**
     * Storage information. While the information is being loaded, this is null.
     */
    var storageResult: StorageResultUiDto? by mutableStateOf(null)
        private set


    /**
     * Initializes the view model.
     */
    init {
        viewModelScope.launch(Dispatchers.IO) {
            val result: StorageResultUiDto = calculateStats()
            storageResult = result
        }
    }


    /**
     * Formats the specified size.
     *
     * @param bytes Size to format.
     * @return      Formatted size.
     */
    fun formatSize(bytes: Long): String {
        return storageUnitFormatterService.formatSize(bytes)
    }


    /**
     * Dismisses the help card.
     */
    fun dismissHelpCard() {
        HelpCard.Storage.setVisible(application, false)
        isHelpCardVisible = false
    }


    /**
     * Calculates the stats displayed on the screen.
     * May be time-consuming, so do not call on main thread.
     *
     * @return  Calculated stats.
     */
    private suspend fun calculateStats(): StorageResultUiDto = withContext(Dispatchers.IO) {
        val storageManager: StorageManager = application.getSystemService(Context.STORAGE_SERVICE) as StorageManager
        val statsManager: StorageStatsManager = application.getSystemService(Context.STORAGE_STATS_SERVICE) as StorageStatsManager

        val volumes: List<StorageVolume> = storageManager.storageVolumes
        val handle: UserHandle = Process.myUserHandle()
        val packageName: String = application.packageName


        //Calculate total size:
        var totalAppSize: Long = 0
        var totalDataSize: Long = 0
        var totalCacheSize: Long = 0
        var totalFreeBytes: Long = 0
        var totalStorageBytes: Long = 0

        volumes.forEach { volume ->
            val volumeId: UUID? = volume.storageUuid
            if (volumeId != null) {
                try {
                    totalFreeBytes += statsManager.getFreeBytes(volumeId).absoluteValue
                    totalStorageBytes += statsManager.getTotalBytes(volumeId).absoluteValue

                    val stats: StorageStats = statsManager.queryStatsForPackage(volumeId, packageName, handle)
                    totalAppSize += stats.appBytes
                    totalDataSize += (stats.dataBytes - stats.cacheBytes) //Data bytes contain data + cache (https://developer.android.com/reference/android/app/usage/StorageStats)
                    totalCacheSize += stats.cacheBytes
                }
                catch (e: Exception) {
                    logger.error("Cannot query stats for volume '${volumeId}'.", e)
                }
            }
        }


        //Calculate size for specific data:
        val accountsDir = File(application.filesDir.parent, "databases") //Dir in which Room DB is stored...
        val accountsSize: Long = getDirSize(accountsDir)

        val faviconsDir = File(application.filesDir, "favicons")
        val faviconsSize: Long = getDirSize(faviconsDir)

        val additionalContentDir = File(application.filesDir, "additionalContent")
        val additionalContentSize: Long = getDirSize(additionalContentDir)

        val diagnosticsDir = File(application.filesDir, "logs")
        val diagnosticsSize: Long = getDirSize(diagnosticsDir)


        //Generate result:
        val items: List<StorageItemUiDto> = listOf(
            StorageItemUiDto(totalCacheSize, R.string.storage_item_cacheLabel, de.christian2003.core.ui.R.drawable.ic_reuse),
            StorageItemUiDto(accountsSize + faviconsSize, R.string.storage_item_accountsLabel, de.christian2003.core.ui.R.drawable.ic_accounts),
            StorageItemUiDto(additionalContentSize, R.string.storage_item_additionalContentLabel, de.christian2003.core.ui.R.drawable.ic_content),
            StorageItemUiDto(diagnosticsSize, R.string.storage_item_diagnosticsLabel, de.christian2003.core.ui.R.drawable.ic_recommendation, StorageNavDestUiDto.Logs),
            StorageItemUiDto(totalAppSize, R.string.storage_item_appLabel, de.christian2003.core.ui.R.drawable.launcher_foreground_flat)
        )

        val result = StorageResultUiDto(
            items = items,
            totalAppSize = totalAppSize + totalDataSize + totalCacheSize,
            deviceFreeSize = totalFreeBytes,
            deviceTotalSize = totalStorageBytes
        )

        return@withContext result
    }


    /**
     * Calculates the size (in bytes) of the directory specified. All subfolders are included.
     *
     * @param dir   Directory whose size to calculate.
     * @return      Size of the specified directory and its subdirectories.
     */
    private fun getDirSize(dir: File): Long {
        var dirSize: Long = 0
        try {
            if (dir.isDirectory) {
                val files = dir.listFiles()
                files?.forEach { file ->
                    if (file.isDirectory) {
                        dirSize += getDirSize(file)
                    }
                    else {
                        try {
                            dirSize += file.length()
                        }
                        catch (e: Exception) {
                            logger.error("Cannot calculate size of file '${file.path}'.", e)
                        }
                    }
                }
            }
        }
        catch (e: Exception) {
            logger.error("Cannot calculate size of directory '${dir.path}'.", e)
        }

        return dirSize
    }

}
