package de.christian2003.passwordvault.presentation.models.dto

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes


/**
 * UI DTO models a single item for the quick access plugin on the home page.
 *
 * @param labelId               ID of the label for the item.
 * @param iconId                ID of the icon for the item.
 * @param navigationDestination Object determining the destination for the navigation if the item
 *                              is clicked.
 */
data class QuickAccessItemUiDto(
    @param:StringRes val labelId: Int,
    @param:DrawableRes val iconId: Int,
    val navigationDestination: Any
)
