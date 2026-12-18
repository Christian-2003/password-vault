package de.christian2003.data.accounts.application.usecases

import android.graphics.drawable.Drawable
import de.christian2003.core.common.application.usecases.GetFaviconUseCase
import de.christian2003.data.accounts.domain.entities.AccountDescriptor
import de.christian2003.data.accounts.domain.entities.Target
import de.christian2003.data.accounts.domain.repositories.PackagesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject


/**
 * Use case to get the icon for an account.
 *
 * @param repository        Repository through which to access the packages.
 * @param getFaviconUseCase Use case to get a favicon for a web domain.
 */
class GetAccountIconUseCase @Inject internal constructor(
    private val repository: PackagesRepository,
    private val getFaviconUseCase: GetFaviconUseCase
) {

    /**
     * Returns the icon for the specified account.
     *
     * @param account   Account for which to return the icon.
     * @return          Icon drawable.
     */
    suspend fun getAccountIcon(account: AccountDescriptor): Drawable? = withContext(Dispatchers.IO) {
        return@withContext getAccountIcon(account.targets)
    }


    /**
     * Returns the icon for the list of targets.
     *
     * @param targets   List of targets for which to return an icon.
     * @return          Icon drawable.
     */
    suspend fun getAccountIcon(targets: List<Target>): Drawable? = withContext(Dispatchers.IO) {
        targets.forEach { target ->
            if (target.isAndroidApp()) {
                //Android app:
                val drawable: Drawable? = repository.getIconForPackage(target.name)
                if (drawable != null) {
                    return@withContext drawable
                }
            }
            else {
                //Website:
                val domain: String = target.name
                val drawable: Drawable? = getFaviconUseCase.getFaviconDrawable(domain)
                if (drawable != null) {
                    return@withContext  drawable
                }
            }
        }
        return@withContext  null
    }

}
