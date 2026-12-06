package de.christian2003.feature.diagnostics.presentation.models.dto

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes


/**
 * Single item from the storage result.
 * Examples for items: App installation, account data, additional content, cache, other, ...
 *
 * @param size              Size in bytes.
 * @param labelId           ID of the label used to display the item.
 * @param iconId            Option ID of the icon used to display the item.
 * @param navDestination    Destination to which users can navigate from the item.
 */
internal data class StorageItemUiDto(
    val size: Long,
    @param:StringRes val labelId: Int,
    @param:DrawableRes val iconId: Int?,
    val navDestination: StorageNavDestUiDto = StorageNavDestUiDto.None
)
