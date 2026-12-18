package de.christian2003.passwordvault.presentation.ui.quickaccess

import androidx.compose.runtime.Composable
import de.christian2003.core.common.domain.abstraction.LandingPlugin
import de.christian2003.core.common.domain.abstraction.LandingPluginContext
import javax.inject.Inject


/**
 * Plugin for the landing page showing the quick access options.
 */
internal class QuickAccessPlugin @Inject constructor(): LandingPlugin {

    /**
     * ID for the plugin.
     */
    override val id: String = "QuickAccess"

    /**
     * Priority for the plugin determines its position on the landing page.
     */
    override val priority: Int = 0

    /**
     * Composable content of the plugin.
     *
     * @param context   Context for the plugin.
     */
    @Composable
    override fun Content(context: LandingPluginContext) = QuickAccessPluginView(context)

}
