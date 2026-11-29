package de.christian2003.core.common.domain.repositories

import android.graphics.drawable.Drawable


/**
 * Repository which manages favicons of websites.
 */
internal interface FaviconRepository {

    /**
     * Gets the favicon of the specified domain.
     *
     * @param domain    Domain (e.g. "example.com") of which to get the favicon.
     * @return          Favicon of the specified domain or null.
     */
    suspend fun getFavicon(domain: String): Drawable?

}
