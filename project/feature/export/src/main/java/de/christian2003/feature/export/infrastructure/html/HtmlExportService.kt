package de.christian2003.feature.export.infrastructure.html

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.application.services.DateTimeFormatterService
import de.christian2003.core.common.domain.services.FilesystemService
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.domain.services.LoggerFactory
import de.christian2003.data.accounts.application.usecases.GetAccountsByIdsUseCase
import de.christian2003.data.accounts.domain.entities.Account
import de.christian2003.feature.export.R
import de.christian2003.feature.export.domain.entities.ExportConfig
import de.christian2003.feature.export.domain.entities.ExportDescriptor
import de.christian2003.feature.export.domain.services.ExportService
import de.christian2003.feature.export.infrastructure.html.dto.HtmlExportAccountDto
import de.christian2003.feature.export.infrastructure.html.dto.HtmlExportResourcesDto
import de.christian2003.feature.export.infrastructure.html.mapper.HtmlExportAccountMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToStream
import java.time.LocalDateTime
import javax.inject.Inject


/**
 * Export service used to export account data to an HTML file users can display in a browser.
 *
 * The HTML export services uses the HTML template stored in resource [R.raw.html_export_template]
 * and appends a `<script>` to the end of this template. The script contains the following:
 * ```
 * const resources = {
 *     textCopiedSuccessfully: "<Localized string>",
 *     createdWith: "<Localized string>",
 *     passwordVaultName: "<Localized string>",
 *     ...
 * }
 * const accounts = [
 *     {
 *         name: "<Account name>",
 *         description: "<Account description>",
 *         icon: "<Data URI for icon>",
 *         tags: [ "Tag 1", "Tag 2", ... ],
 *         details: [ ... ]
 *     },
 *     ...
 * ]
 * ```
 * The `resources` inside the script contain localized strings displayed to the user inside the export.
 * These localized strings are only provided for ONE translation in each export. The translation depends
 * on the app language currently selected.
 *
 * The `accounts` inside the script contain the account information displayed.
 *
 * The HTML template uses JS to dynamically edit the DOM to display the accounts and allow for user
 * interactions (like selecting an account or toggling password visibility).
 *
 * > IMPORTANT: The contents of the generated HTML file are plain text and not encrypted!
 *
 * @param context                   Application context.
 * @param packageManager            Android Package manager.
 * @param getAccountsByIdsUseCase   Use case to get accounts by their IDs.
 * @param dateTimeFormatterService  Service used to format dates and times.
 * @param filesystemService         Service used for filesystem operations.
 * @param accountMapper             Mapper to map domain accounts to their DTOs.
 * @param loggerFactory             Factory to create a logger.
 */
@GenerateLogger
internal class HtmlExportService @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val packageManager: PackageManager,
    private val getAccountsByIdsUseCase: GetAccountsByIdsUseCase,
    private val dateTimeFormatterService: DateTimeFormatterService,
    private val filesystemService: FilesystemService,
    private val accountMapper: HtmlExportAccountMapper,
    loggerFactory: LoggerFactory
): ExportService {

    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(HtmlExportService_LogMetadata.TAG)

    /**
     * JSON used to serialize the `resources` and `accounts` JS objects for the HTML template.
     */
    private val json = Json


    /**
     * Descriptor for the export service.
     */
    override val exportDescriptor: ExportDescriptor = ExportDescriptor(
        id = "HtmlExport",
        exportFileExtension = "html",
        exportFileMimeType = "text/html",
        canExportAccounts = true,
        canExportFiles = false,
        isExportEncrypted = false,
        titleId = R.string.export_html_title,
        subtitleId = R.string.export_html_subtitle,
        helpTextId = R.string.export_html_helpText
    )


    /**
     * Creates an export according to the provided configuration. The method starts a background
     * task and provides progress updates using the returned flow, which reports the progress as
     * a percentage between 0 % to 100 % (i.e. 0.0 to 1.0).
     *
     * @param config    Configuration for the export.
     * @return          Flow which reports the progress.
     */
    override fun createExport(config: ExportConfig): Flow<Float> = flow {
        emit(0.0f)

        val progressionStepCount: Int = config.accounts.size + 2 //+2 for include template + include resources
        var progressionCurrentStep = 0
        var exportedAccountsCount = 0

        filesystemService.openOutputStream(config.exportDestination).use { outputStream ->
            //First: Push the HTML template to the output:
            context.resources.openRawResource(R.raw.html_export_template).use { inputStream ->
                inputStream.copyTo(outputStream)
            }
            emit((progressionCurrentStep++).toFloat() / progressionStepCount)

            outputStream.write("<script>".toByteArray(Charsets.UTF_8))


            //Second: Export resources:
            outputStream.write("\nconst resources = ".toByteArray(Charsets.UTF_8))
            try {
                val resources: HtmlExportResourcesDto = getTemplateResources()
                json.encodeToStream<HtmlExportResourcesDto>(resources, outputStream)
            }
            catch (e: Exception) {
                logger.warning("Cannot export resources: ${e.message ?: "Unknown exception"}")
            }
            emit((progressionCurrentStep++).toFloat() / progressionStepCount)


            //Third: Export all accounts to the output:
            val accounts: List<Account> = getAccountsByIdsUseCase.getAccountsByIds(config.accounts.toList())
            outputStream.write("\nconst accounts = [".toByteArray(Charsets.UTF_8))
            accounts.forEachIndexed { index, account ->
                try {
                    val accountDto: HtmlExportAccountDto = accountMapper.toDto(account)

                    json.encodeToStream<HtmlExportAccountDto>(accountDto, outputStream)

                    if (index != accounts.size - 1) {
                        outputStream.write(",".toByteArray(Charsets.UTF_8))
                    }

                    exportedAccountsCount++
                }
                catch (_: Exception) {
                    logger.warning("Cannot export account '${account.descriptor.id}'")
                }
                emit((progressionCurrentStep++).toFloat() / progressionStepCount)
            }
            outputStream.write("]".toByteArray(Charsets.UTF_8))

            outputStream.write("\n</script>".toByteArray(Charsets.UTF_8))
        }

        if (exportedAccountsCount == config.accounts.size) {
            logger.info("Successfully exported all (${config.accounts.size}) accounts")
        }
        else {
            logger.warning("Could not export all accounts. Exported ${exportedAccountsCount}/${config.accounts.size} accounts")
        }

        emit(1.0f)
    }


    /**
     * Returns the resources for the HTML template. The resources are localized.
     *
     * @return  Resources for the HTML template.
     */
    private fun getTemplateResources(): HtmlExportResourcesDto {
        val packageName: String = context.packageName
        val packageInfo: PackageInfo = packageManager.getPackageInfo(packageName, 0)

        val versionName: String = packageInfo.versionName ?: "n/a"

        val deviceName: String = Settings.Global.getString(context.contentResolver, "device_name")

        val now: LocalDateTime = LocalDateTime.now()
        val nowFormatted: String = dateTimeFormatterService.format(now)

        val resources = HtmlExportResourcesDto(
            textCopiedSuccessfully = context.getString(R.string.export_html_res_textCopiedSuccessfully),
            createdWith = context.getString(R.string.export_html_res_createdWith),
            passwordVaultName = context.getString(R.string.export_html_res_passwordVaultName),
            documentInformation = context.getString(R.string.export_html_res_docInfo),
            exportTitle = context.getString(R.string.export_html_res_exportTitle),
            informationDialogTitle = context.getString(R.string.export_html_res_docInfo),
            informationDialogEncryptionTitle = context.getString(R.string.export_html_res_docInfoEncryptionTitle),
            informationDialogEncryptionText = context.getString(R.string.export_html_res_docInfoEncryptionText),
            informationDialogMetadata = context.getString(R.string.export_html_res_docInfoMeta),
            informationDialogMetadataCreatedLabel = context.getString(R.string.export_html_res_docInfoMetaCreated),
            informationDialogMetadataCreatedContent = nowFormatted,
            informationDialogMetadataDeviceLabel = context.getString(R.string.export_html_res_docInfoMetaDevice),
            informationDialogMetadataDeviceContent = deviceName,
            informationDialogMetadataVersionLabel = context.getString(R.string.export_html_res_docInfoMetaVersion),
            informationDialogMetadataVersionContent = versionName
        )

        return resources
    }

}
