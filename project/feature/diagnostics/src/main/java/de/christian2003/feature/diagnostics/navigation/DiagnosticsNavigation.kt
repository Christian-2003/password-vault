package de.christian2003.feature.diagnostics.navigation

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import de.christian2003.feature.diagnostics.presentation.ui.log.LogScreen
import de.christian2003.feature.diagnostics.presentation.ui.logs.LogsScreen
import de.christian2003.feature.diagnostics.presentation.ui.storage.StorageScreen
import de.christian2003.feature.diagnostics.presentation.viewmodels.LogViewModel
import de.christian2003.feature.diagnostics.presentation.viewmodels.LogsViewModel
import de.christian2003.feature.diagnostics.presentation.viewmodels.StorageViewModel
import kotlinx.serialization.Serializable


// =============== Public destinations ===============

@Serializable
object StorageFlow


fun NavGraphBuilder.storageFlow(
    navController: NavController
) {
    navigation<StorageFlow>(
        startDestination = StorageDestination
    ) {

        //Screen from which to see storage information about Password Vault:
        storageDestination(
            onNavigateUp = {
                navController.navigateUp()
            },
            onNavigateToLogs = {
                navController.navigate(LogsDestination)
            }
        )

        //Screen from which to see a list of all logs:
        logsDestination(
            onNavigateUp = {
                navController.navigateUp()
            },
            onNavigateToLog = { filename ->
                navController.navigate(LogDestination(filename))
            }
        )

        //Screen through which to view the contents of a single log:
        logDestination(
            onNavigateUp = {
                navController.navigateUp()
            }
        )

    }
}


// =============== Private destinations ===============

@Serializable
private object StorageDestination

@Serializable
private object LogsDestination

@Serializable
internal data class LogDestination(
    val filename: String
)


private fun NavGraphBuilder.storageDestination(
    onNavigateUp: () -> Unit,
    onNavigateToLogs: () -> Unit
) {
    composable<StorageDestination> {
        val viewModel: StorageViewModel = hiltViewModel()

        StorageScreen(
            viewModel = viewModel,
            onNavigateUp = onNavigateUp,
            onNavigateToLogs = onNavigateToLogs
        )
    }
}


private fun NavGraphBuilder.logsDestination(
    onNavigateUp: () -> Unit,
    onNavigateToLog: (filename: String) -> Unit
) {
    composable<LogsDestination> {
        val viewModel: LogsViewModel = hiltViewModel()

        LogsScreen(
            viewModel = viewModel,
            onNavigateUp = onNavigateUp,
            onNavigateToLog = onNavigateToLog
        )
    }
}


private fun NavGraphBuilder.logDestination(
    onNavigateUp: () -> Unit
) {
    composable<LogDestination> {
        val viewModel: LogViewModel = hiltViewModel()

        LogScreen(
            viewModel = viewModel,
            onNavigateUp = onNavigateUp
        )
    }
}
