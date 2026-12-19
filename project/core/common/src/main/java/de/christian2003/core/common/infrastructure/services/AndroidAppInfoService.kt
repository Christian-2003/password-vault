package de.christian2003.core.common.infrastructure.services

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import dagger.hilt.android.qualifiers.ApplicationContext
import de.christian2003.core.common.BuildConfig
import de.christian2003.core.common.domain.services.AppInfoService
import javax.inject.Inject


/**
 * Service provides information about the installation of Password Vault.
 */
internal class AndroidAppInfoService @Inject constructor(
    @ApplicationContext context: Context,
    packageManager: PackageManager
): AppInfoService {

    /**
     * Package name of the app (e.g. "de.christian2003.passwordvault").
     */
    override val packageName: String

    /**
     * Version label (e.g. "v3.8.0").
     */
    override val versionLabel: String

    /**
     * Version code (e.g. 308000005).
     */
    override val versionCode: Long

    /**
     * Whether the app was build with debug config.
     */
    override val isDebug: Boolean


    /**
     * Initializes the service.
     */
    init {
        val packageName: String = context.packageName
        val packageInfo: PackageInfo = packageManager.getPackageInfo(packageName, 0)

        this.packageName = packageName
        this.versionLabel = packageInfo.versionName ?: "n/a"
        this.versionCode = packageInfo.longVersionCode
        this.isDebug = BuildConfig.DEBUG
    }

}
