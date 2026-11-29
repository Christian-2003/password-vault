package de.christian2003.passwordvault.presentation.viewmodels

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject


/**
 * View model for the developer settings.
 *
 * @param application   Application.
 */
@HiltViewModel
class DevSettingsViewModel @Inject constructor(
    application: Application
): AndroidViewModel(application) {

    /**
     * Shared preferences for regular settings.
     */
    private val preferences: SharedPreferences = application.getSharedPreferences("settings", Context.MODE_PRIVATE)


    /**
     * Whether developer settings (i.e. this page) is enabled.
     */
    var devSettingsEnabled: Boolean by mutableStateOf(preferences.getBoolean("dev_settings", false))
        private set

    /**
     * Whether to skip the biometrics dialog when the app opens.
     */
    var isSkipBiometrics: Boolean by mutableStateOf(preferences.getBoolean("skip_biometrics", false))
        private set

    /**
     * Whether to enable screenshots for sensitive screens.
     */
    var isEnableScreenshots: Boolean by mutableStateOf(preferences.getBoolean("enable_screenshots", false))
        private set


    /**
     * Deletes the master password.
     */
    fun deleteMasterPassword() {
        val securityPreferences: SharedPreferences = application.getSharedPreferences("security", Context.MODE_PRIVATE)
        securityPreferences.edit {
            remove("password_hash")
            remove("password_salt")
            remove("use_biometrics")
        }
    }


    /**
     * Sets whether to skip the biometrics dialog when the app opens.
     *
     * @param isSkipBiometrics  Whether to skip biometrics.
     */
    fun setIsSkipBiometrics(isSkipBiometrics: Boolean) {
        preferences.edit {
            putBoolean("skip_biometrics", isSkipBiometrics)
        }
        this.isSkipBiometrics = isSkipBiometrics
    }


    /**
     * Sets whether to enable screenshots on sensitive screens.
     *
     * @param isEnableScreenshots   Whether to enable screenshots.
     */
    fun setIsEnableScreenshots(isEnableScreenshots: Boolean) {
        preferences.edit {
            putBoolean("enable_screenshots", isEnableScreenshots)
        }
        this.isEnableScreenshots = isEnableScreenshots
    }


    /**
     * Declines the legal information (PP and TOS) that the user previously accepted during app launch.
     */
    fun declineLegalPages() {
        preferences.edit {
            remove("tos_version")
            remove("privacy_version")
        }
    }


    /**
     * Toggles whether the developer settings are enabled.
     *
     * @param enabled   Whether dev settings are enabled.
     */
    fun toggleDevSettings(enabled: Boolean) {
        if (enabled != devSettingsEnabled) {
            preferences.edit {
                putBoolean("dev_settings", enabled)
            }
            devSettingsEnabled = enabled
        }
    }

}
