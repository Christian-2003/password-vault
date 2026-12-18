package de.christian2003.passwordvault.presentation.viewmodels

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import dagger.hilt.android.lifecycle.HiltViewModel
import de.christian2003.core.ui.model.HelpCard
import de.christian2003.passwordvault.presentation.models.dto.HelpCardGroupUiDto
import javax.inject.Inject


/**
 * View model for the screen through which all help messages are displayed.
 *
 * @param application   Application.
 */
@HiltViewModel
class HelpMessagesViewModel @Inject constructor(
    application: Application
): AndroidViewModel(application) {

    /**
     * Whether the help card on this page is visible.
     */
    var isHelpCardVisible: Boolean by mutableStateOf(HelpCard.HelpMessages.getVisible(application))


    /**
     * List of help cards organized by group.
     */
    val groups: List<HelpCardGroupUiDto>


    /**
     * Initializes the view model.
     */
    init {
        val groups: MutableList<HelpCardGroupUiDto> = mutableListOf()

        HelpCard.entries
            .groupBy { card -> card.group }
            .forEach { (group, cards) ->
                val cardsMap: MutableMap<HelpCard, Boolean> = mutableStateMapOf()
                cards.forEach { card ->
                    cardsMap[card] = card.getVisible(application)
                }

                val groupDto = HelpCardGroupUiDto(
                    cards = cardsMap,
                    group = group
                )
                groups.add(groupDto)
            }

        this.groups = groups.sortedBy { groupDto -> groupDto.group.ordinal }
    }


    /**
     * Toggles the visibility of a help card.
     *
     * @param helpCard  Help card whose visibility to toggle.
     */
    fun toggleHelpCardVisibility(helpCard: HelpCard) {
        val isVisible: Boolean = !helpCard.getVisible(application)

        helpCard.setVisible(application, isVisible)


        if (helpCard == HelpCard.HelpMessages) {
            isHelpCardVisible = isVisible
        }

        groups
            .firstOrNull { dto -> dto.group == helpCard.group }
            ?.cards[helpCard] = isVisible
    }


    /**
     * Dismisses the help card on the page.
     */
    fun dismissHelpCard() {
        val context: Context = getApplication<Application>().baseContext
        HelpCard.HelpMessages.setVisible(context, false)

        isHelpCardVisible = false

        groups
            .firstOrNull { dto -> dto.cards.contains(HelpCard.HelpMessages) }
            ?.cards[HelpCard.HelpMessages] = false
    }

}
