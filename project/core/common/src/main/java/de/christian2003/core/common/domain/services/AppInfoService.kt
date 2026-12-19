package de.christian2003.core.common.domain.services


/**
 * Service provides information about the installation of Password Vault.
 */
interface AppInfoService {

    /**
     * Package name of the app (e.g. "de.christian2003.passwordvault").
     */
    val packageName: String

    /**
     * Version label (e.g. "v3.8.0").
     */
    val versionLabel: String

    /**
     * Version code (e.g. 308000005).
     */
    val versionCode: Long

    /**
     * Whether the app was build with debug config.
     */
    val isDebug: Boolean

}
