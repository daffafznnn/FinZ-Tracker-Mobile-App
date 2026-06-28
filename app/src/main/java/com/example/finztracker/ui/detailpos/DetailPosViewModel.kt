package com.example.finztracker.ui.detailpos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finztracker.data.repository.FinZRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetailPosViewModel(
    private val repository: FinZRepository,
    private val idPos: Long
) : ViewModel() {

    val uiState = combine(
        repository.observePosWithBalanceById(idPos),
        repository.observeTransaksiByPos(idPos)
    ) { pos, transaksiList ->
        DetailPosUiState(pos = pos, transaksiList = transaksiList, isLoading = false)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DetailPosUiState()
    )

    fun hapusTransaksi(idTransaksi: Long) = viewModelScope.launch {
        repository.hapusTransaksi(idTransaksi)
    }
}
