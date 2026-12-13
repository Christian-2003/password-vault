package de.christian2003.feature.export.infrastructure.html.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


/**
 * DTO for the HTML export containing resource information for the HTML template.
 * Members are documented in template documentation.
 */
@Serializable
internal data class HtmlExportResourcesDto(

    @SerialName("textCopiedSuccessfully")
    val textCopiedSuccessfully: String,

    @SerialName("createdWith")
    val createdWith: String,

    @SerialName("passwordVaultName")
    val passwordVaultName: String,

    @SerialName("documentInformation")
    val documentInformation: String,

    @SerialName("exportTitle")
    val exportTitle: String,

    @SerialName("informationDialogTitle")
    val informationDialogTitle: String,

    @SerialName("informationDialogEncryptionTitle")
    val informationDialogEncryptionTitle: String,

    @SerialName("informationDialogEncryptionText")
    val informationDialogEncryptionText: String,

    @SerialName("informationDialogMetadata")
    val informationDialogMetadata: String,

    @SerialName("informationDialogMetadataCreatedLabel")
    val informationDialogMetadataCreatedLabel: String,

    @SerialName("informationDialogMetadataCreatedContent")
    val informationDialogMetadataCreatedContent: String,

    @SerialName("informationDialogMetadataDeviceLabel")
    val informationDialogMetadataDeviceLabel: String,

    @SerialName("informationDialogMetadataDeviceContent")
    val informationDialogMetadataDeviceContent: String,

    @SerialName("informationDialogMetadataVersionLabel")
    val informationDialogMetadataVersionLabel: String,

    @SerialName("informationDialogMetadataVersionContent")
    val informationDialogMetadataVersionContent: String

)
