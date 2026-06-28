package com.example.finztracker.ui.dashboard

import com.example.finztracker.data.local.model.PosWithBalance

data class DashboardUiState(
    val posList: List<PosWithBalance> = emptyList(),
    val totalSaldo: Double = 0.0,
    val isLoading: Boolean = true
) {
    val isEmpty: Boolean get() = !isLoading && posList.isEmpty()
}
