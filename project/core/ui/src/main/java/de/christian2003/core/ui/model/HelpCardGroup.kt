package de.christian2003.core.ui.model

import androidx.annotation.StringRes
import de.christian2003.core.ui.R


/**
 * Logical groups for help cards. Used to organize list of help messages in settings.
 *
 * @param displayLabelId    String ID of the display label for the group.
 */
enum class HelpCardGroup(
    @param:StringRes val displayLabelId: Int
) {

    Accounts(R.string.help_group_accounts),
    Security(R.string.help_group_security),
    Other(R.string.help_group_other)

}
