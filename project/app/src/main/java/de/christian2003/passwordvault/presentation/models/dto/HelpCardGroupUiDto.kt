package de.christian2003.passwordvault.presentation.models.dto

import de.christian2003.core.ui.model.HelpCard
import de.christian2003.core.ui.model.HelpCardGroup


/**
 * UI DTO models a single group of help cards.
 *
 * @param cards Maps each [HelpCard] to a [Boolean] indicating whether it is visible.
 * @param group Group.
 */
data class HelpCardGroupUiDto(
    val cards: MutableMap<HelpCard, Boolean>,
    val group: HelpCardGroup
)
