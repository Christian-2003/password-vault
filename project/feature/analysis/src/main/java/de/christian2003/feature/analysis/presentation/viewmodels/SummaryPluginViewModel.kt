package de.christian2003.feature.analysis.presentation.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.christian2003.core.common.application.services.DateTimeFormatterService
import de.christian2003.feature.analysis.application.usecases.GetLatestSecurityResultOverviewUseCase
import de.christian2003.feature.analysis.domain.entities.SecurityResultOverview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject


@HiltViewModel
internal class SummaryPluginViewModel @Inject constructor(
    application: Application,
    getLatestSecurityResultOverviewUseCase: GetLatestSecurityResultOverviewUseCase,
    private val dateTimeFormatterService: DateTimeFormatterService
): AndroidViewModel(application) {

    val latestOverview: Flow<SecurityResultOverview?> = getLatestSecurityResultOverviewUseCase.getLatestSecurityResultOverview()


    fun formatDateTime(time: LocalDateTime): String {
        return dateTimeFormatterService.format(time)
    }

}
