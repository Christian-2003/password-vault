package de.christian2003.feature.export.presentation.viewmodels

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.UriPermission
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.christian2003.build.processor.log.GenerateLogger
import de.christian2003.core.common.application.services.DateTimeFormatterService
import de.christian2003.core.common.application.services.FileNameValidatorService
import de.christian2003.core.common.domain.services.Logger
import de.christian2003.core.common.domain.services.LoggerFactory
import de.christian2003.core.ui.model.HelpCard
import de.christian2003.core.ui.model.InputError
import de.christian2003.data.accounts.application.usecases.GetAccountIconUseCase
import de.christian2003.data.accounts.application.usecases.GetAllAccountDescriptorsUseCase
import de.christian2003.data.accounts.domain.entities.AccountDescriptor
import de.christian2003.feature.export.application.usecases.DiscoverExportServicesUseCase
import de.christian2003.feature.export.application.usecases.LaunchExportUseCase
import de.christian2003.feature.export.domain.entities.ExportConfig
import de.christian2003.feature.export.domain.entities.ExportDescriptor
import de.christian2003.feature.export.domain.entities.ServiceProgress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject
import kotlin.uuid.Uuid
import de.christian2003.feature.export.R
import de.christian2003.feature.export.application.usecases.ObserveServiceProgressUseCase
import de.christian2003.feature.export.domain.entities.ProgressState
import de.christian2003.feature.export.presentation.model.dialogs.ExportScreenDialog


@HiltViewModel
@GenerateLogger
internal class ExportViewModel @Inject constructor(
    application: Application,
    savedStateHandle: SavedStateHandle,
    discoverExportServicesUseCase: DiscoverExportServicesUseCase,
    getAllAccountDescriptorsUseCase: GetAllAccountDescriptorsUseCase,
    observeExportProgressUseCase: ObserveServiceProgressUseCase,
    private val launchExportUseCase: LaunchExportUseCase,
    private val getAccountIconUseCase: GetAccountIconUseCase,
    dateTimeFormatterService: DateTimeFormatterService,
    private val fileNameValidatorService: FileNameValidatorService,
    loggerFactory: LoggerFactory
): AndroidViewModel(application) {

    /**
     * Logger.
     */
    private val logger: Logger = loggerFactory.create(ExportViewModel_LogMetadata.TAG)

    /**
     * Shared preferences.
     */
    private val preferences: SharedPreferences = application.getSharedPreferences("settings", Context.MODE_PRIVATE)


    /**
     * Whether the help card is visible.
     */
    var isHelpCardVisible: Boolean by mutableStateOf(HelpCard.ExportData.getVisible(application))
        private set

    var accounts: List<AccountDescriptor> by mutableStateOf(emptyList())
        private set

    val exportServiceDescriptor: ExportDescriptor

    var directoryUri: Uri? by mutableStateOf(null)
        private set

    var fileName: String by mutableStateOf("")

    var password: String by mutableStateOf("")

    var repeatPassword: String by mutableStateOf("")

    var directoryUriError: InputError? by mutableStateOf(null)
        private set

    var fileNameError: InputError? by mutableStateOf(null)
        private set

    var passwordError: InputError? by mutableStateOf(null)
        private set

    var repeatPasswordError: InputError? by mutableStateOf(null)
        private set

    var exportProgress: ServiceProgress? by mutableStateOf(null)

    var canStartExport: State<Boolean> = derivedStateOf {
        exportProgress == null
            || exportProgress?.state == ProgressState.Finished
            || exportProgress?.state == ProgressState.Failed
            || exportProgress?.state == ProgressState.None
    }

    val selectedAccountIds: MutableSet<Uuid> = mutableStateSetOf()

    var dialog: ExportScreenDialog by mutableStateOf(ExportScreenDialog.None)
        private set


    init {
        //Last exported URI:
        val uriAsString: String? = preferences.getString("export_uri", null)
        if (uriAsString != null) {
            try {
                val uri: Uri = uriAsString.toUri()

                val uriPermissions: List<UriPermission> = application.contentResolver.persistedUriPermissions
                val permission: UriPermission? = uriPermissions.firstOrNull { it.uri == uri }

                if (permission != null && permission.isWritePermission) {
                    directoryUri = uri
                }
            }
            catch (e: Exception) {
                logger.warning("Cannot parse URI '$uriAsString' from last export: ${e.message ?: "Unknown exception"}")
            }
        }

        //Export descriptor:
        val exportServiceId: String? = savedStateHandle["exportServiceId"]
        val exportServices: Set<ExportDescriptor> = discoverExportServicesUseCase.discoverExportServices()
        exportServiceDescriptor = exportServices.first { it.id == exportServiceId }

        //Export file name:
        val formattedDate: String = dateTimeFormatterService.format(LocalDate.now())
        val fileExtension: String = exportServiceDescriptor.exportFileExtension
        fileName = application.getString(R.string.export_templateFilename, formattedDate, fileExtension)

        //Observe current worker (if any are running):
        if (exportServiceId != null) {
            val currentProgress: Flow<ServiceProgress>? = observeExportProgressUseCase.observeProgress(exportServiceId)
            viewModelScope.launch {
                currentProgress?.collect { exportProgress = it }
            }
        }

        //Get all relevant accounts and files:
        viewModelScope.launch(Dispatchers.IO) {
            if (exportServiceDescriptor.canExportAccounts) {
                val accounts: List<AccountDescriptor> = getAllAccountDescriptorsUseCase.getAllAccountDescriptors().first()
                selectedAccountIds.addAll(accounts.map { it.id })
                this@ExportViewModel.accounts = accounts
            }
        }
    }


    suspend fun queryAccountIcon(accountId: Uuid): Drawable? {
        val account: AccountDescriptor? = accounts.firstOrNull { it.id == accountId }
        return if (account != null) {
            getAccountIconUseCase.getAccountIcon(account)
        } else {
            null
        }
    }


    fun showSelectAccountsDialog() {
        dialog = ExportScreenDialog.SelectAccounts
    }

    fun dismissSelectAccountsDialog(selectedAccounts: Set<Uuid>? = null) {
        dialog = ExportScreenDialog.None
        if (selectedAccounts != null) {
            selectedAccountIds.clear()
            selectedAccountIds.addAll(selectedAccounts)
        }
    }


    fun showSelectFilesDialog() {
        dialog = ExportScreenDialog.SelectFiles
    }

    fun dismissSelectFilesDialog(selectedFiles: Set<String>? = null) {
        dialog = ExportScreenDialog.None
    }


    /**
     * Dismisses the help card.
     */
    fun dismissHelpCard() {
        HelpCard.ExportData.setVisible(application, false)
        isHelpCardVisible = false
    }


    fun updateDirectoryUri(directoryUri: Uri?, flags: Int) {
        if (directoryUri != null) {
            this@ExportViewModel.directoryUri = directoryUri

            //Remember URI for later exports:
            val takeFlags: Int = flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            application.contentResolver.takePersistableUriPermission(directoryUri, takeFlags)

            preferences.edit {
                putString("export_uri", directoryUri.toString())
            }
        }
    }


    fun export() = viewModelScope.launch(Dispatchers.IO) {
        val directoryUri: Uri? = this@ExportViewModel.directoryUri
        val fileName: String = this@ExportViewModel.fileName
        val password: String = this@ExportViewModel.password
        val repeatPassword: String = this@ExportViewModel.repeatPassword

        //Check data validity:
        directoryUriError = when {
            directoryUri == null -> InputError.Blank
            else -> null
        }
        fileNameError = when {
            fileName.isBlank() -> InputError.Blank
            !fileNameValidatorService.isValid(fileName) -> InputError.IllegalFilename
            else -> null
        }
        passwordError = when {
            password.isBlank() -> InputError.Blank
            else -> null
        }
        repeatPasswordError = when {
            repeatPassword.isBlank() -> InputError.Blank
            password != repeatPassword -> InputError.PasswordsNotMatching
            else -> null
        }

        //Abort export if data is invalid:
        if (directoryUriError != null || fileNameError != null || (exportServiceDescriptor.isExportEncrypted && (passwordError != null || repeatPasswordError != null))) {
            return@launch
        }

        //Begin export
        val uri: Uri? = getFileUri(directoryUri!!, fileName)
        if (uri != null) {
            val accountIds: Set<Uuid> = selectedAccountIds

            val progress: Flow<ServiceProgress> = launchExportUseCase.launchExport(
                id = exportServiceDescriptor.id,
                config = ExportConfig(
                    accounts = accountIds,
                    files = emptySet(),
                    exportDestination = uri,
                    encryptionKeySeed = password.toCharArray()
                )
            )
            progress.collect { exportProgress = it }
        }
    }


    private fun getFileUri(directoryUri: Uri?, fileName: String): Uri? {
        val context: Context = application
        val fileMimeType: String = exportServiceDescriptor.exportFileMimeType

        if (directoryUri != null && fileName.isNotBlank()) {
            val dir: DocumentFile? = DocumentFile.fromTreeUri(context, directoryUri)
            val file: DocumentFile? = dir?.createFile(fileMimeType, fileName)

            return file?.uri
        }
        return null
    }

}
