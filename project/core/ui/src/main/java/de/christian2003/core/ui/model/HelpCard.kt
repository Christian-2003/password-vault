package de.christian2003.core.ui.model

import android.content.Context
import androidx.core.content.edit


enum class HelpCard(
    private val key: String
) {

    HelpSetupMasterPassword("help_setupMasterPassword"),

    HelpRecoveryCodes("help_recoveryCodes"),

    HelpBiometrics("help_biometrics"),

    HelpRecovery("help_recovery"),

    Tags("help_tags"),

    Targets("help_targets"),

    Detail("help_detail"),

    Account("help_account"),

    HelpMessages("help_help_messages"),

    Autofill("help_autofill"),

    AnalysisWeakPasswords("help_analysis_weakPasswords"),

    AnalysisReusedPasswords("help_analysis_reusedPasswords"),

    HelpPages("help_help_pages"),

    Licenses("help_licenses"),

    Storage("help_storage"),

    Logs("help_logs"),

    ExportData("help_export");


    fun getVisible(context: Context): Boolean {
        return context.getSharedPreferences("settings", Context.MODE_PRIVATE).getBoolean(key, true)
    }

    fun setVisible(context: Context, isVisible: Boolean) {
        context.getSharedPreferences("settings", Context.MODE_PRIVATE).edit {
            putBoolean(key, isVisible)
        }
    }

}
