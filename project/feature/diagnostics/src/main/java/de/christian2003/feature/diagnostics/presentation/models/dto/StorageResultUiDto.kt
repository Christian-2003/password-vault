package de.christian2003.feature.diagnostics.presentation.models.dto


/**
 * DTO contains the result of the storage 'analysis'.
 *
 * @param items             List of items (e.g. App installation, account data, cache, other, ...).
 * @param totalAppSize      Total size of internal storage.
 * @param deviceFreeSize    Free storage size on the device.
 * @param deviceTotalSize   Total storage size on the device.
 */
internal data class StorageResultUiDto(
    val items: List<StorageItemUiDto>,
    val totalAppSize: Long,
    val deviceFreeSize: Long,
    val deviceTotalSize: Long,
)
