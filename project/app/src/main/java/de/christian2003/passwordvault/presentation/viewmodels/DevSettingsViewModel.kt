package de.christian2003.passwordvault.presentation.viewmodels

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import de.christian2003.core.common.application.usecases.GetLogRetentionPolicyUseCase
import de.christian2003.core.common.application.usecases.UpdateLogRetentionPolicyUseCase
import de.christian2003.core.common.domain.entities.LogRetentionPolicy
import javax.inject.Inject


/**
 * View model for the developer settings.
 *
 * @param application                       Application.
 * @param getLogRetentionPolicyUseCase      Use case to get the log retention policy.
 * @param updateLogRetentionPolicyUseCase   Use case to update the log retention policy.
 */
@HiltViewModel
class DevSettingsViewModel @Inject constructor(
    application: Application,
    private val getLogRetentionPolicyUseCase: GetLogRetentionPolicyUseCase,
    private val updateLogRetentionPolicyUseCase: UpdateLogRetentionPolicyUseCase
): AndroidViewModel(application) {

    /**
     * Shared preferences for regular settings.
     */
    private val preferences: SharedPreferences = application.getSharedPreferences("settings", Context.MODE_PRIVATE)

    /**
     * Retention policy for log files.
     */
    private var logRetentionPolicy: LogRetentionPolicy by mutableStateOf(getLogRetentionPolicyUseCase.getRetentionPolicy())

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

    val diagnosticsMaxFileSizeOptions: List<Int> = listOf(5, 10, 20, 30, 50, 100) //In MB
    val diagnosticsMaxDirSizeOptions: List<Int> = listOf(30, 50, 100, 200, 500) //In MB
    val diagnosticsRetentionDaysOptions: List<Int> = listOf(30, 60, 180, 360) //In Days
    val diagnosticsCleanupDurationHoursOptions: List<Int> = listOf(6, 12, 24, 48) //In Hours

    var diagnosticsMaxFileSizeSelectedOption: Int by mutableIntStateOf(diagnosticsMaxFileSizeOptions.indexOf((logRetentionPolicy.maxFileSizeBytes / 1024 / 1024).toInt()))
        private set

    var diagnosticsMaxDirSizeSelectedOption: Int by mutableIntStateOf(diagnosticsMaxDirSizeOptions.indexOf((logRetentionPolicy.maxDirSizeBytes / 1024 / 1024).toInt()))
        private set

    var diagnosticsRetentionDaysSelectedOption: Int by mutableIntStateOf(diagnosticsRetentionDaysOptions.indexOf((logRetentionPolicy.retentionMillis / 1000 / 60 / 60 / 24).toInt()))
        private set

    var diagnosticsCleanupDurationHoursSelectedOption: Int by mutableIntStateOf(diagnosticsCleanupDurationHoursOptions.indexOf((logRetentionPolicy.durationBetweenCleanupsMillis / 1000 / 60 / 60).toInt()))
        private set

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
     * Forces migration to start with next app launch.
     */
    fun enforceMigration() {
        preferences.edit {
            remove("migration_version")
            remove("migration_last_successful")
            remove("migration_time")
            remove("migration_app_version")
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


    fun updateDiagnosticsMaxFileSizeSelectedOption(option: Int) {
        if (option != diagnosticsMaxFileSizeSelectedOption && option >= 0 && option < diagnosticsMaxFileSizeOptions.size) {
            val policy: LogRetentionPolicy = logRetentionPolicy.copy(
                maxFileSizeBytes = diagnosticsMaxFileSizeOptions[option].toLong() * 1024 * 1024
            )
            this@DevSettingsViewModel.logRetentionPolicy = policy
            updateLogRetentionPolicyUseCase.updateRetentionPolicy(policy)
            diagnosticsMaxFileSizeSelectedOption = option
        }
    }

    fun updateDiagnosticsMaxDirSizeSelectedOption(option: Int) {
        if (option != diagnosticsMaxDirSizeSelectedOption && option >= 0 && option < diagnosticsMaxDirSizeOptions.size) {
            val policy: LogRetentionPolicy = logRetentionPolicy.copy(
                maxDirSizeBytes = diagnosticsMaxDirSizeOptions[option].toLong() * 1024 * 1024
            )
            this@DevSettingsViewModel.logRetentionPolicy = policy
            updateLogRetentionPolicyUseCase.updateRetentionPolicy(policy)
            diagnosticsMaxDirSizeSelectedOption = option
        }
    }

    fun updateDiagnosticsRetentionDaysSelectedOption(option: Int) {
        if (option != diagnosticsRetentionDaysSelectedOption && option >= 0 && option < diagnosticsRetentionDaysOptions.size) {
            val policy: LogRetentionPolicy = logRetentionPolicy.copy(
                retentionMillis = diagnosticsRetentionDaysOptions[option].toLong() * 1000 * 60 * 60 * 24
            )
            this@DevSettingsViewModel.logRetentionPolicy = policy
            updateLogRetentionPolicyUseCase.updateRetentionPolicy(policy)
            diagnosticsRetentionDaysSelectedOption = option
        }
    }

    fun updateDiagnosticsCleanupDurationHoursSelectedOption(option: Int) {
        if (option != diagnosticsCleanupDurationHoursSelectedOption && option >= 0 && option < diagnosticsCleanupDurationHoursOptions.size) {
            val policy: LogRetentionPolicy = logRetentionPolicy.copy(
                durationBetweenCleanupsMillis = diagnosticsCleanupDurationHoursOptions[option].toLong() * 1000 * 60 * 60
            )
            this@DevSettingsViewModel.logRetentionPolicy = policy
            updateLogRetentionPolicyUseCase.updateRetentionPolicy(policy)
            diagnosticsCleanupDurationHoursSelectedOption = option
        }
    }

}
