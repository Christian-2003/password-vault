package de.christian2003.core.common.application.usecases

import android.graphics.drawable.Drawable
import de.christian2003.core.common.domain.repositories.FaviconRepository
import javax.inject.Inject


/**
 * Use case to get the favicon for a domain.
 *
 * @param faviconRepository Repository through which to access the favicons.
 */
class GetFaviconUseCase @Inject internal constructor(
    private val faviconRepository: FaviconRepository
) {

    /**
     * Returns the favicon as drawable for the specified domain.
     * If the favicon cannot be retrieved, null is returned.
     *
     * @param domain    Domain whose favicon to return.
     * @return          Favicon of the domain or null.
     */
    suspend fun getFaviconDrawable(domain: String): Drawable? {
        return faviconRepository.getFavicon(domain)
    }

}
