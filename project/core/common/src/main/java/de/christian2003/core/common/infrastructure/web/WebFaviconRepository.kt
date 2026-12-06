package de.christian2003.core.common.infrastructure.web

import android.content.Context
import android.graphics.drawable.Drawable
import dagger.hilt.android.qualifiers.ApplicationContext
import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.domain.entities.WebResponse
import de.christian2003.core.common.domain.repositories.FaviconRepository
import de.christian2003.core.common.domain.services.ConnectivityCheckerService
import de.christian2003.core.common.domain.services.WebRequestService
import de.christian2003.core.common.infrastructure.web.ico.IcoConverter
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.infrastructure.log.PasswordVaultLoggerFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import javax.inject.Inject


/**
 * Repository which manages favicons of websites.
 *
 * This implementation can fetch favicons through two methods:
 *  (1) Use of the "https://<domain>/favicon.ico" endpoint provided by most (not all) websites.
 *  (2) Use of the "https://www.google.com/s2/favicons?domain=<domain>" endpoint, as fallback if (1)
 *      does not return any result.
 *
 * All favicons fetched are stored in the internal app storage in "\files\favicons\<domain>.png".
 * For subsequent requests, these cached files are used. This does also mean that favicons are
 * never fetched again after one successful request. If a website updates it's favicon, this
 * repository will not reflect such an update.
 *
 * If a favicon cannot be fetched (e.g. because the domain does not exist or the website is down),
 * the domain is remembered. No further requests are performed to fetch the domain favicon afterward
 * for at least 24 hours. After this time span, additional requests may be performed again. If the
 * favicon cannot be fetched because the device does not have any internet connection, the fetched
 * domain is NOT added to the list of "unfetchable" domains. Restoring the internet connection will
 * allow any subsequent fetching request to be performed immediately!
 * This is done to prevent any overloading of the API endpoints used to determine the favicons.
 *
 * @param context                       Application context.
 * @param webRequestService             Service for web requests.
 * @param connectivityCheckerService    Service to check whether an internet connection is available.
 * @param icoConverter                  Converter that can convert ICO data to PNG data.
 * @param loggerFactory                 Factory to create a logger.
 */
@GenerateLogger
internal class WebFaviconRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val webRequestService: WebRequestService,
    private val connectivityCheckerService: ConnectivityCheckerService,
    private val icoConverter: IcoConverter,
    loggerFactory: PasswordVaultLoggerFactory
): FaviconRepository {

    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(WebFaviconRepository_LogMetadata.TAG)

    /**
     * Requested size of the favicon queried. This is only a request, the actual size may be different.
     */
    val requestedFaviconSize: Int = 128

    /**
     * Directory in which the favicons are stored.
     */
    val faviconsDir: File = File(context.filesDir, "favicons")

    /**
     * File which stores a list of domains whose favicons cannot be fetched. This needs to be
     * remembered so that a new request is not sent too often.
     */
    val unfetchableDomainsFile: File = File(faviconsDir, "unfetchable.csv")


    /**
     * Gets the favicon of the specified domain.
     *
     * @param domain    Domain (e.g. "example.com") of which to get the favicon.
     * @return          Favicon of the specified domain or null.
     */
    override suspend fun getFavicon(domain: String): Drawable? {
        val faviconFileName = domainToFilename(domain)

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
        //Check whether internet is available:
        if (!connectivityCheckerService.hasInternet()) {
            //No internet available:
            return@withContext null
        }

        //Check whether the favicon domain is "unfetchable":
        if (unfetchableDomainsFile.exists()) {
            try {
                val unfetchableDomainsText: String = unfetchableDomainsFile.readText()
                val unfetchableDomains: List<String> = unfetchableDomainsText.split('\n')
                val unfetchableDomain: String? = unfetchableDomains.firstOrNull { it.startsWith(domain) }
                if (unfetchableDomain != null) {
                    val parts: List<String> = unfetchableDomain.split(',')
                    if (parts.size >= 2) {
                        val timestampEpochSeconds: Long? = parts[1].toLongOrNull()
                        if (timestampEpochSeconds != null) {
                            val timestamp: LocalDateTime = LocalDateTime.ofEpochSecond(timestampEpochSeconds, 0, ZoneOffset.UTC)
                            val hoursPassedSinceLastFetch: Long = timestamp.until(LocalDateTime.now(), ChronoUnit.HOURS)
                            if (hoursPassedSinceLastFetch < 24) {
                                //Less than a day has passed since the unfetchable icon was last tried to
                                //be fetched:
                                logger.info("Favicon will not be fetched, since fetching was tried $hoursPassedSinceLastFetch hours ago.")
                                return@withContext null
                            }
                        }
                    }
                }
            }
            catch (e: Exception) {
                logger.error("Cannot check unfetchable domains.", e)
            }
        }

        var faviconFile: File? = null

        //First approach: Try use "<domain>/favicon.ico" endpoint
        try {
            val faviconUrl = "https://${domain}/favicon.ico"
            val faviconResponse: WebResponse = webRequestService.requestBytes(faviconUrl)
            if (faviconResponse.isSuccessful) {
                val responseBytes: ByteArray? = faviconResponse.bytes

                if (responseBytes != null && responseBytes.isNotEmpty()) {
                    val pngBytes: ByteArray? = icoConverter.toPng(responseBytes)
                    if (pngBytes != null) {
                        faviconFile = saveBytesToFile(pngBytes, domain)
                        logger.info("Fetched favicon for with \"../favicon.ico\" endpoint.")
                    }
                }
            }
        }
        catch (e: Exception) {
            logger.error("Cannot fetch favicon with \"../favicon.ico\" endpoint.", e)
        }


        //Next approach: Use Google API to resolve favicons
        if (faviconFile == null) {
            try {
                val apiUrlGoogle = "https://www.google.com/s2/favicons?sz=${requestedFaviconSize}&domain=${domain}"
                val googleApiResponse: WebResponse = webRequestService.requestBytes(apiUrlGoogle)

                if (googleApiResponse.isSuccessful) {
                    val responseBytes: ByteArray? = googleApiResponse.bytes

                    if (responseBytes != null && responseBytes.isNotEmpty()) {
                        //Content contains the entire favicon, so it can be saved directly:
                        faviconFile = saveBytesToFile(responseBytes, domain)
                        logger.info("Fetched favicon for with \"www.google.com/s2/favicons\" endpoint.")
                    }
                }
            }
            catch (e: Exception) {
                logger.error("Cannot fetch favicon with \"www.google.com/s2/favicons\" endpoint.", e)
            }
        }

        //Get drawable from fetched file if available:
        if (faviconFile != null) {
            val drawable: Drawable? = Drawable.createFromPath(faviconFile.absolutePath)
            if (drawable != null) {
                return@withContext drawable
            }
        }

        //No favicon was fetched:
        saveUnfetchableDomain(domain)
        return@withContext null
    }


    /**
     * Saves the specified domain to the list of "unfetchable" domains.
     *
     * @param domain    Domain to save as "unfetchable" domain.
     */
    private fun saveUnfetchableDomain(domain: String) {
        try {
            //Create file if necessary:
            if (!unfetchableDomainsFile.exists()) {
                if (!faviconsDir.exists()) {
                    faviconsDir.mkdirs()
                }
                unfetchableDomainsFile.createNewFile()
            }

            //Read and parse file content:
            val unfetchableDomainsFileText: String = unfetchableDomainsFile.readText() //File should stay small (So 'readText()' is fine)
            val unfetchableDomains: MutableList<String> = unfetchableDomainsFileText.split(',').toMutableList()
            val indexOfCurrentDomain: Int = unfetchableDomains.indexOfFirst { it.startsWith(domain) }

            val now: Long = LocalDateTime.now().toEpochSecond(ZoneOffset.UTC)

            //Add domain to file content:
            if (indexOfCurrentDomain == -1) {
                //Domain not part of the file currently (Append):
                unfetchableDomainsFile.appendText("${domain},${now}\n")
            }
            else {
                //Domain is part of the file already (Update):
                unfetchableDomains[indexOfCurrentDomain] = "${domain},${now}" //NO line separator here since it's added later
                val resultBuilder = StringBuilder()
                unfetchableDomains.forEach { unfetchableDomain ->
                    resultBuilder.appendLine(unfetchableDomain)
                }
                unfetchableDomainsFile.writeText(resultBuilder.toString())
            }
        }
        catch (e: Exception) {
            logger.error("Cannot remember unfetchable domain.", e)
        }
    }


    /**
     * Saves the provided bytes for the specified domain to the files.
     *
     * @param bytes     Bytes to save to a file.
     * @param domain    Domain.
     * @return          File in which the bytes were saved.
     */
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
                logger.error("Cannot create favicon file.", e)
            }
        }

        return faviconFile
    }


    /**
     * Converts the provided domain name to the corresponding file name for the favicon.
     *
     * @param domain    Domain to convert to the favicon file name.
     * @return          File name of the favicon for the specified domain.
     */
    private fun domainToFilename(domain: String): String {
        return "$domain.png"
    }

}
