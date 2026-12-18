package de.christian2003.passwordvault.presentation.viewmodels

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.christian2003.feature.accounts.navigation.AccountDestination
import de.christian2003.feature.accounts.navigation.AccountsDestination
import de.christian2003.feature.analysis.navigation.AnalysisDestination
import de.christian2003.feature.autofill.navigation.AutofillSettingsFlow
import de.christian2003.feature.export.navigation.ExportsFlow
import de.christian2003.passwordvault.R
import de.christian2003.passwordvault.navigation.HelpPagesDestination
import de.christian2003.passwordvault.presentation.models.dto.QuickAccessItemUiDto
import de.christian2003.passwordvault.presentation.ui.quickaccess.QuickAccessPluginView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject


/**
 * View model for the [QuickAccessPluginView].
 *
 * @param application   Application.
 */
@HiltViewModel
internal class QuickAccessViewModel @Inject constructor(
    application: Application
): AndroidViewModel(application) {

    /**
     * List of items to display in quick actions.
     */
    val items: MutableList<QuickAccessItemUiDto> = mutableStateListOf()


    /**
     * Initializes the view model.
     */
    init {
        viewModelScope.launch(Dispatchers.Default) {
            val accountItem = QuickAccessItemUiDto(
                labelId = R.string.home_quickAccess_accountsLabel,
                iconId = de.christian2003.core.ui.R.drawable.ic_accounts,
                navigationDestination = AccountsDestination
            )
            val addItem = QuickAccessItemUiDto(
                labelId = R.string.home_quickAccess_addLabel,
                iconId = de.christian2003.core.ui.R.drawable.ic_add,
                navigationDestination = AccountDestination(null)
            )
            val autofillItem = QuickAccessItemUiDto(
                labelId = R.string.home_quickAccess_autofillLabel,
                iconId = de.christian2003.core.ui.R.drawable.ic_autofill,
                navigationDestination = AutofillSettingsFlow
            )
            val analysisItem = QuickAccessItemUiDto(
                labelId = R.string.home_quickAccess_analysisLabel,
                iconId = de.christian2003.core.ui.R.drawable.ic_recommendation,
                navigationDestination = AnalysisDestination
            )
            val tutorialsItem = QuickAccessItemUiDto(
                labelId = R.string.home_quickAccess_tutorialsLabel,
                iconId = R.drawable.ic_article,
                navigationDestination = HelpPagesDestination
            )
            val exportItem = QuickAccessItemUiDto(
                labelId = R.string.home_quickAccess_exportLabel,
                iconId = de.christian2003.core.ui.R.drawable.ic_upload,
                navigationDestination = ExportsFlow
            )

            items.add(accountItem)
            items.add(addItem)
            items.add(autofillItem)
            items.add(analysisItem)
            items.add(tutorialsItem)
            items.add(exportItem)
        }
    }

}
