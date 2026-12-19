package de.christian2003.passwordvault.presentation.ui.devsettings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import de.christian2003.core.ui.composables.Headline
import de.christian2003.core.ui.composables.HeadlineIndentation
import de.christian2003.core.ui.composables.NavigationBarProtection
import de.christian2003.core.ui.composables.settings.LargeSettingsSwitch
import de.christian2003.core.ui.composables.settings.SettingsItemButton
import de.christian2003.core.ui.composables.settings.SettingsItemSelector
import de.christian2003.core.ui.composables.settings.SettingsItemSwitch
import de.christian2003.passwordvault.R
import de.christian2003.passwordvault.presentation.viewmodels.DevSettingsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch


/**
 * Settings for developers.
 *
 * @param viewModel                     View model.
 * @param onNavigateUp                  Callback invoked to navigate up the navigation stack.
 * @param onEnableScreenshotsChanged    Callback invoked to inform the host activity that the flag
 *                                      indicating whether screenshots on sensitive screens are
 *                                      enabled has changed.
 */
@Composable
fun DevSettingsScreen(
    viewModel: DevSettingsViewModel,
    onNavigateUp: () -> Unit,
    onEnableScreenshotsChanged: () -> Unit
) {
    val scope: CoroutineScope = rememberCoroutineScope()
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }

    val declineLegalSnackbarText: String = stringResource(R.string.settings_dev_simulation_declineLegalSnackbarText)
    val forceMigrationSnackbarText: String = stringResource(R.string.settings_dev_simulation_migrationSnackbarText)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.settings_dev_title))
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateUp
                    ) {
                        Icon(
                            painter = painterResource(de.christian2003.core.ui.R.drawable.ic_back),
                            contentDescription = ""
                        )
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { innerPadding ->
        val bottomPadding: Dp = innerPadding.calculateBottomPadding()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = innerPadding.calculateStartPadding(LocalLayoutDirection.current),
                    top = innerPadding.calculateTopPadding(),
                    end = innerPadding.calculateEndPadding(LocalLayoutDirection.current)
                )
        ) {
            //Enable / disable developer settings:
            item {
                LargeSettingsSwitch(
                    label = stringResource(R.string.settings_dev_enabled),
                    checked = viewModel.devSettingsEnabled,
                    onCheckedChange = { checked ->
                        viewModel.toggleDevSettings(checked)
                    },
                    modifier = Modifier.padding(
                        horizontal = dimensionResource(de.christian2003.core.ui.R.dimen.margin_horizontal),
                        vertical = dimensionResource(de.christian2003.core.ui.R.dimen.padding_vertical)
                    )
                )
            }

            //General settings:
            item {
                Headline(
                    title = stringResource(R.string.settings_dev_general),
                    indentation = HeadlineIndentation.PrefixIconLevel
                )
            }
            item {
                SettingsItemSwitch(
                    title = stringResource(R.string.settings_dev_general_skipBiometricsTitle),
                    info = stringResource(R.string.settings_dev_general_skipBiometricsInfo),
                    prefixIcon = painterResource(de.christian2003.core.ui.R.drawable.ic_biometrics),
                    checked = viewModel.isSkipBiometrics,
                    isFirst = true,
                    onCheckedChange = {
                        viewModel.setIsSkipBiometrics(it)
                    }
                )
                SettingsItemSwitch(
                    title = stringResource(R.string.settings_dev_general_enableScreenshotsTitle),
                    info = stringResource(R.string.settings_dev_general_enableScreenshotsInfo),
                    prefixIcon = painterResource(de.christian2003.core.ui.R.drawable.ic_dev),
                    checked = viewModel.isEnableScreenshots,
                    isLast = true,
                    onCheckedChange = {
                        viewModel.setIsEnableScreenshots(it)
                        onEnableScreenshotsChanged()
                    }
                )
            }

            //Diagnostics settings:
            item {
                Headline(
                    title = stringResource(R.string.settings_dev_diagnostics),
                    indentation = HeadlineIndentation.PrefixIconLevel
                )
            }
            item {
                SettingsItemSelector(
                    title = stringResource(R.string.settings_dev_diagnostics_maxFileSizeTitle),
                    options = viewModel.diagnosticsMaxFileSizeOptions.map { sizeInMb ->
                        stringResource(R.string.settings_dev_diagnostics_maxFileSizeInfo, sizeInMb)
                    },
                    selectedOption = viewModel.diagnosticsMaxFileSizeSelectedOption,
                    onOptionSelected = { option ->
                        viewModel.updateDiagnosticsMaxFileSizeSelectedOption(option)
                    },
                    prefixIcon = painterResource(de.christian2003.core.ui.R.drawable.ic_dev),
                    isFirst = true
                )
            }
            item {
                SettingsItemSelector(
                    title = stringResource(R.string.settings_dev_diagnostics_maxDirSizeTitle),
                    options = viewModel.diagnosticsMaxDirSizeOptions.map { sizeInMb ->
                        stringResource(R.string.settings_dev_diagnostics_maxDirSizeInfo, sizeInMb)
                    },
                    selectedOption = viewModel.diagnosticsMaxDirSizeSelectedOption,
                    onOptionSelected = { option ->
                        viewModel.updateDiagnosticsMaxDirSizeSelectedOption(option)
                    },
                    prefixIcon = painterResource(de.christian2003.core.ui.R.drawable.ic_dev)
                )
            }
            item {
                SettingsItemSelector(
                    title = stringResource(R.string.settings_dev_diagnostics_retentionTimeTitle),
                    options = viewModel.diagnosticsRetentionDaysOptions.map { retentionInDays ->
                        pluralStringResource(R.plurals.settings_dev_diagnostics_retentionTimeInfo, retentionInDays, retentionInDays)
                    },
                    selectedOption = viewModel.diagnosticsRetentionDaysSelectedOption,
                    onOptionSelected = { option ->
                        viewModel.updateDiagnosticsRetentionDaysSelectedOption(option)
                    },
                    prefixIcon = painterResource(de.christian2003.core.ui.R.drawable.ic_dev)
                )
            }
            item {
                SettingsItemSelector(
                    title = stringResource(R.string.settings_dev_diagnostics_cleanupDurationTitle),
                    options = viewModel.diagnosticsCleanupDurationHoursOptions.map { cleanupInHours ->
                        pluralStringResource(R.plurals.settings_dev_diagnostics_cleanupDurationInfo, cleanupInHours, cleanupInHours)
                    },
                    selectedOption = viewModel.diagnosticsCleanupDurationHoursSelectedOption,
                    onOptionSelected = { option ->
                        viewModel.updateDiagnosticsCleanupDurationHoursSelectedOption(option)
                    },
                    prefixIcon = painterResource(de.christian2003.core.ui.R.drawable.ic_dev),
                    isLast = true
                )
            }

            //Simulation:
            item {
                Headline(
                    title = stringResource(R.string.settings_dev_simulation),
                    indentation = HeadlineIndentation.PrefixIconLevel
                )
            }
            item {
                SettingsItemButton(
                    title = stringResource(R.string.settings_dev_simulation_declineLegalTitle),
                    info = stringResource(R.string.settings_dev_simulation_declineLegalInfo),
                    prefixIcon = painterResource(R.drawable.ic_tos),
                    isFirst = true,
                    onClick = {
                        viewModel.declineLegalPages()
                        scope.launch {
                            snackbarHostState.showSnackbar(declineLegalSnackbarText)
                        }
                    }
                )
            }
            item {
                SettingsItemButton(
                    title = stringResource(R.string.settings_dev_simulation_migrationTitle),
                    info = stringResource(R.string.settings_dev_simulation_migrationInfo),
                    prefixIcon = painterResource(de.christian2003.core.ui.R.drawable.ic_reload),
                    isLast = true,
                    onClick = {
                        viewModel.enforceMigration()
                        scope.launch {
                            snackbarHostState.showSnackbar(forceMigrationSnackbarText)
                        }
                    }
                )
            }

            item {
                Box(modifier = Modifier.height(bottomPadding))
            }
        }

        NavigationBarProtection(bottomPadding)
    }
}
