package de.christian2003.feature.export.infrastructure.html.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


/**
 * DTO for the HTML export containing information for a single account.
 *
 * @param name          Display name for the account.
 * @param description   Description for the account.
 * @param iconUri       Data URI for the account icon. Can be null.
 * @param tagNames      List of tag names.
 * @param details       List of details.
 */
@Serializable
internal data class HtmlExportAccountDto(

    @SerialName("name")
    val name: String,

    @SerialName("description")
    val description: String,

    @SerialName("icon")
    val iconUri: String?,

    @SerialName("tags")
    val tagNames: List<String>,

    @SerialName("details")
    val details: List<HtmlExportDetailDto>

)
