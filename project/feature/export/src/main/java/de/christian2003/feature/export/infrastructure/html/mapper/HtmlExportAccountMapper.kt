package de.christian2003.feature.export.infrastructure.html.mapper

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.Base64
import de.christian2003.data.accounts.application.usecases.GetAccountIconUseCase
import de.christian2003.data.accounts.domain.entities.Account
import de.christian2003.feature.export.infrastructure.html.dto.HtmlExportAccountDto
import de.christian2003.feature.export.infrastructure.html.dto.HtmlExportDetailDto
import javax.inject.Inject
import androidx.core.graphics.createBitmap
import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.domain.services.LoggerFactory
import java.io.ByteArrayOutputStream


/**
 * Mapper to map a domain account to its HTML export DTO.
 *
 * @param getAccountIconUseCase Use case to get the preview icon for an account.
 * @param loggerFactory         Factory to create a logger.
 */
@GenerateLogger
internal class HtmlExportAccountMapper @Inject constructor(
    private val getAccountIconUseCase: GetAccountIconUseCase,
    loggerFactory: LoggerFactory
) {

    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(HtmlExportAccountMapper_LogMetadata.TAG)


    /**
     * Converts the specified domain instance to its DTO.
     *
     * @param domain    Domain instance to convert.
     * @return          Converted DTO.
     */
    suspend fun toDto(domain: Account): HtmlExportAccountDto {
        //Tags:
        val tagNames: List<String> = domain.tags.map { it.name }

        //Details:
        val details: List<HtmlExportDetailDto> = domain.details.map { detail ->
            HtmlExportDetailDto(
                name = detail.name,
                content = detail.content,
                isObfuscated = detail.metadata.isObfuscated
            )
        }

        //Preview icon:
        var iconUri: String? = null
        val icon: Drawable? = getAccountIconUseCase.getAccountIcon(domain.descriptor)
        if (icon != null) {
            iconUri = getDataUriFromDrawable(icon)
        }

        //Result:
        val dto = HtmlExportAccountDto(
            name = domain.descriptor.name,
            description = domain.descriptor.description,
            iconUri = iconUri,
            tagNames = tagNames,
            details = details
        )

        return dto
    }


    /**
     * Converts the provided [Drawable] to a data URI. If the conversion fail, `null` is returned.
     * If the conversion succeeds, the returned data URI will always be a Base 64 encoded PNG.
     *
     * @param drawable  [Drawable] to convert to a data URI.
     * @return          Converted data URI or null.
     */
    private fun getDataUriFromDrawable(drawable: Drawable): String? {
        try {
            val width: Int = drawable.intrinsicWidth.coerceAtLeast(1)
            val height: Int = drawable.intrinsicHeight.coerceAtLeast(1)
            val bitmap: Bitmap = createBitmap(width, height)

            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)

            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)

            val base64: String = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)

            return "data:image/png;base64,$base64"
        }
        catch (e: Exception) {
            logger.warning("Cannot generate data URI from drawable: ${e.message ?: "Unknown exception"}")
            return null
        }
    }

}
