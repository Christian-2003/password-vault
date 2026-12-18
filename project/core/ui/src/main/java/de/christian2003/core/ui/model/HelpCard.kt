package de.christian2003.core.ui.model

import android.content.Context
import androidx.core.content.edit


/**
 * Enum contains an entry for each help card that is displayed in the app somewhere.
 * Enum entries provide methods to determine whether the help card is visible as well as to toggle
 * visibility.
 *
 * @param key   Key of the help card. Must be unique.
 * @param group Group for logical grouping. Used to organize list of help messages in settings.
 */
enum class HelpCard(
    private val key: String,
    val group: HelpCardGroup
) {

    HelpSetupMasterPassword("help_setupMasterPassword", HelpCardGroup.Security),

    HelpRecoveryCodes("help_recoveryCodes", HelpCardGroup.Security),

    HelpBiometrics("help_biometrics", HelpCardGroup.Security),

    HelpRecovery("help_recovery", HelpCardGroup.Security),

    Tags("help_tags", HelpCardGroup.Accounts),

    Targets("help_targets", HelpCardGroup.Accounts),

    Detail("help_detail", HelpCardGroup.Accounts),

    Account("help_account", HelpCardGroup.Accounts),

    HelpMessages("help_help_messages", HelpCardGroup.Other),

    Autofill("help_autofill", HelpCardGroup.Security),

    AnalysisWeakPasswords("help_analysis_weakPasswords", HelpCardGroup.Other),

    AnalysisReusedPasswords("help_analysis_reusedPasswords", HelpCardGroup.Other),

    HelpPages("help_help_pages", HelpCardGroup.Other),

    Licenses("help_licenses", HelpCardGroup.Other),

    Storage("help_storage", HelpCardGroup.Other),

    Logs("help_logs", HelpCardGroup.Other),

    ExportData("help_export", HelpCardGroup.Other);


    /**
     * Returns whether the help card is visible.
     *
     * @param context   Context.
     * @return          Whether the help card is visible.
     */
    fun getVisible(context: Context): Boolean {
        return context.getSharedPreferences("settings", Context.MODE_PRIVATE).getBoolean(key, true)
    }


    /**
     * Changes whether the help card is visible.
     *
     * @param context   Context.
     * @param isVisible Whether the help card should be visible.
     */
    fun setVisible(context: Context, isVisible: Boolean) {
        context.getSharedPreferences("settings", Context.MODE_PRIVATE).edit {
            putBoolean(key, isVisible)
        }
    }

}
