package de.christian2003.feature.auth.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import de.christian2003.feature.auth.models.states.FinishScreenState
import de.christian2003.feature.auth.navigation.FinishDestination
import javax.inject.Inject


/**
 * View model for the screen through which authentication workflows are being finished.
 *
 * @param savedStateHandle  Saved state handle.
 */
@HiltViewModel
internal class FinishViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
): ViewModel() {

    /**
     * State in which the screen is displayed.
     */
    val state: FinishScreenState = savedStateHandle.toRoute<FinishDestination>().state

}
