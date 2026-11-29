package de.christian2003.passwordvault.presentation.viewmodels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.christian2003.core.common.domain.abstraction.LandingPlugin
import de.christian2003.passwordvault.application.DownloadUpdateUseCase
import de.christian2003.passwordvault.application.GetLandingPluginsUseCase
import de.christian2003.passwordvault.application.IsUpdateAvailableUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject


/**
 * View model for the home view (which is the landing view for the entire app.)
 *
 * @param application   Application.
 * @param getLandingPluginsUseCase  Use case to get all plugins for the home view.
 * @param isUpdateAvailableUseCase  Use case to check whether a new Password Vault version is available.
 * @param downloadUpdateUseCase     Use case to request a download of a new Password Vault version.
 */
@HiltViewModel
internal class HomeViewModel @Inject constructor(
    application: Application,
    getLandingPluginsUseCase: GetLandingPluginsUseCase,
    isUpdateAvailableUseCase: IsUpdateAvailableUseCase,
    private val downloadUpdateUseCase: DownloadUpdateUseCase
): AndroidViewModel(application) {

    /**
     * Whether an update is available for Password Vault.
     */
    var isUpdateAvailable: Boolean by mutableStateOf(false)
        private set

    /**
     * Whether the card that informs users about updates has been dismissed.
     */
    var isUpdateCardDismissed: Boolean by mutableStateOf(false)

    /**
     * List of plugins for the home view.
     */
    val plugins: List<LandingPlugin> = getLandingPluginsUseCase.getPlugins()


    /**
     * Initializes the view model.
     */
    init {
        viewModelScope.launch(Dispatchers.IO) {
            //Check for updates:
            isUpdateAvailable = isUpdateAvailableUseCase.isUpdateAvailable()
        }
    }


    /**
     * Requests the download of a new Password Vault version.
     */
    fun requestDownload() = viewModelScope.launch(Dispatchers.IO) {
        isUpdateCardDismissed = true //Always hide card when download started
        downloadUpdateUseCase.requestDownload()
    }

}
