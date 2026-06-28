package com.example.finztracker.ui.formtransaksi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finztracker.data.local.entity.PosKeuangan
import com.example.finztracker.data.repository.FinZRepository
import com.example.finztracker.ui.common.FormResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FormTransaksiViewModel(private val repository: FinZRepository) : ViewModel() {

    val posList: StateFlow<List<PosKeuangan>> =
        repository.observeAllPos()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    private val _saveResult = MutableStateFlow<FormResult>(FormResult.Idle)
    val saveResult: StateFlow<FormResult> = _saveResult.asStateFlow()

    fun catatTransaksi(idPos: Long, nominal: Double, keterangan: String) {
        when {
            idPos <= 0L -> {
                _saveResult.value = FormResult.Error("Pilih pos sumber terlebih dahulu")
                return
            }
            nominal <= 0.0 -> {
                _saveResult.value = FormResult.Error("Nominal harus lebih dari 0")
                return
            }
        }
        viewModelScope.launch {
            repository.catatTransaksi(idPos, nominal, keterangan.trim())
            _saveResult.value = FormResult.Success
        }
    }
}
