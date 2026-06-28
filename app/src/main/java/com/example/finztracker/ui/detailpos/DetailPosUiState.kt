package com.example.finztracker.ui.detailpos

import com.example.finztracker.data.local.entity.Transaksi
import com.example.finztracker.data.local.model.PosWithBalance

data class DetailPosUiState(
    val pos: PosWithBalance? = null,
    val transaksiList: List<Transaksi> = emptyList(),
    val isLoading: Boolean = true
)
