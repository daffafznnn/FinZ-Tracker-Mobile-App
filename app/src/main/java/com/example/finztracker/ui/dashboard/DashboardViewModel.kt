package com.example.finztracker.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finztracker.data.repository.FinZRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(private val repository: FinZRepository) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> =
        repository.observePosWithBalance()
            .map { list ->
                DashboardUiState(
                    posList = list,
                    totalSaldo = list.sumOf { it.sisaSaldo },
                    isLoading = false
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = DashboardUiState()
            )

    fun hapusPos(idPos: Long) {
        viewModelScope.launch { repository.hapusPos(idPos) }
    }
}
