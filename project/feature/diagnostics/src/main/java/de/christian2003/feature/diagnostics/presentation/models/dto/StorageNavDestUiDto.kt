package de.christian2003.feature.diagnostics.presentation.models.dto


/**
 * Models navigable destinations for a storage item.
 *
 * @property Logs   From the item, users can navigate to the logs.
 * @property None   From the item, user cannot navigate anywhere.
 */
internal enum class StorageNavDestUiDto {

    Logs,
    None

}
