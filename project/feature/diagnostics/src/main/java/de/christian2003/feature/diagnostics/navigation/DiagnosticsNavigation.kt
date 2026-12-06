package de.christian2003.feature.diagnostics.navigation

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import de.christian2003.feature.diagnostics.presentation.ui.storage.StorageScreen
import de.christian2003.feature.diagnostics.presentation.viewmodels.StorageViewModel
import kotlinx.serialization.Serializable


// =============== Public destinations ===============

@Serializable
object StorageDestination


fun NavGraphBuilder.storageDestination(
    onNavigateUp: () -> Unit
) {
    composable<StorageDestination> {
        val viewModel: StorageViewModel = hiltViewModel()

        StorageScreen(
            viewModel = viewModel,
            onNavigateUp = onNavigateUp
        )
    }
}
