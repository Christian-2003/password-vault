package de.christian2003.core.common.infrastructure.web

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import de.christian2003.core.common.domain.entities.WebResponse
import de.christian2003.core.common.domain.repositories.FaviconRepository
import de.christian2003.core.common.domain.services.WebRequestService
import de.christian2003.core.common.infrastructure.web.ico.IcoConverter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject


internal class WebFaviconRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val webRequestService: WebRequestService,
    private val icoConverter: IcoConverter
): FaviconRepository {

    val requestedFaviconSize: Int = 128

    /**
     * Directory in which the favicons are stored.
     */
    val faviconsDir: File = File(context.filesDir, "favicons")


    /**
     * Gets the favicon of the specified domain.
     *
     * @param domain    Domain (e.g. "example.com") of which to get the favicon.
     * @return          Favicon of the specified domain or null.
     */
    override suspend fun getFavicon(domain: String): Drawable? {
        val faviconFileName = domainToFilename(domain)
        val faviconFile = File(faviconsDir, faviconFileName)

        //Check whether the favicon is already downloaded:
        if (faviconsDir.isDirectory) {
            val files = faviconsDir.listFiles()
            files?.forEach { file ->
                if (file.isFile && file.name == faviconFileName) {
                    //Found file in cache:
                    val drawable: Drawable? = Drawable.createFromPath(file.absolutePath)
                    if (drawable != null) {
                        return drawable
                    }
                }
            }
        }

        //Try to fetch favicon from website:
        val fetchedDrawable: Drawable? = fetchFavicon(domain)
        return fetchedDrawable
    }


    /**
     * Tries to fetch a favicon. Afterwards, the favicon will be returned and stored in "favicons/"
     * directory. Returns null if the favicon cannot be fetched.
     *
     * @param domain    Domain whose favicon to fetch.
     * @return          Favicon of the specified domain or null.
     */
    private suspend fun fetchFavicon(domain: String): Drawable? = withContext(Dispatchers.IO) {
        //First approach: Try use "<domain>/favicon.ico" endpoint
        val faviconUrl = "https://${domain}/favicon.ico"
        val faviconResponse: WebResponse = webRequestService.requestBytes(faviconUrl)
        if (faviconResponse.isSuccessful) {
            val responseBytes: ByteArray? = faviconResponse.bytes

            if (responseBytes != null && responseBytes.isNotEmpty()) {
                val pngBytes: ByteArray? = icoConverter.toPng(responseBytes)
                if (pngBytes != null) {
                    val faviconFile: File = saveBytesToFile(pngBytes, domain)

                    val drawable: Drawable? = Drawable.createFromPath(faviconFile.absolutePath)
                    if (drawable != null) {
                        return@withContext drawable
                    }
                }
            }
        }


        /*
        //Next approach: Use Google API to resolve favicons
        val apiUrlGoogle = "https://www.google.com/s2/favicons?sz=${requestedFaviconSize}&domain=${domain}"
        val googleApiResponse: WebResponse = webRequestService.requestBytes(apiUrlGoogle)

        if (googleApiResponse.isSuccessful) {
            val responseBytes: ByteArray? = googleApiResponse.bytes

            if (responseBytes != null && responseBytes.isNotEmpty()) {
                //Content contains the entire favicon, so it can be saved directly:
                val faviconFile: File = saveBytesToFile(responseBytes, domain)

                //Return the downloaded drawable:
                val drawable: Drawable? = Drawable.createFromPath(faviconFile.absolutePath)
                if (drawable != null) {
                    return@withContext drawable
                }
            }
        }
        */

        return@withContext null
    }



    private fun saveBytesToFile(bytes: ByteArray, domain: String): File {
        val faviconFileName: String = domainToFilename(domain)
        val faviconFile = File(faviconsDir, faviconFileName)

        if (!faviconFile.exists()) {
            if (!faviconsDir.exists()) {
                faviconsDir.mkdirs()
            }
            try {
                faviconFile.createNewFile()
                faviconFile.writeBytes(bytes)
            }
            catch (e: Exception) {
                Log.d("FaviconRepository", "Cannot create favicon file '${faviconFileName}': ${e.message ?: "Unknown exception"}")
            }
        }

        return faviconFile
    }


    private fun domainToFilename(domain: String): String {
        return "$domain.png"
    }

}
