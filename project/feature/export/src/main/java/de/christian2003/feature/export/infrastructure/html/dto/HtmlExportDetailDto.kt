package de.christian2003.feature.export.infrastructure.html.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


/**
 * DTO for the HTML export containing information about account details.
 *
 * @param name          Display name / label for the detail.
 * @param content       Content for the detail.
 * @param isObfuscated  Whether to obfuscate the detail content.
 */
@Serializable
internal data class HtmlExportDetailDto(

    @SerialName("name")
    val name: String,

    @SerialName("content")
    val content: String,

    @SerialName("isObfuscated")
    val isObfuscated: Boolean

)
