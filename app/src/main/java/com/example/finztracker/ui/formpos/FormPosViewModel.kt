package com.example.finztracker.ui.formpos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finztracker.data.local.entity.PosKeuangan
import com.example.finztracker.data.repository.FinZRepository
import com.example.finztracker.ui.common.FormResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FormPosViewModel(private val repository: FinZRepository) : ViewModel() {

    private val _prefill = MutableStateFlow<PosKeuangan?>(null)
    val prefill: StateFlow<PosKeuangan?> = _prefill.asStateFlow()

    private val _saveResult = MutableStateFlow<FormResult>(FormResult.Idle)
    val saveResult: StateFlow<FormResult> = _saveResult.asStateFlow()

    /** Muat pos untuk mode edit. idPos <= 0 dianggap mode tambah (tanpa prefill). */
    fun loadPos(idPos: Long) {
        if (idPos <= 0L) return
        viewModelScope.launch { _prefill.value = repository.getPosById(idPos) }
    }

    fun simpanPos(idPos: Long, nama: String, budget: Double) {
        val namaBersih = nama.trim()
        when {
            namaBersih.isEmpty() -> {
                _saveResult.value = FormResult.Error("Nama pos tidak boleh kosong")
                return
            }
            budget < 0.0 -> {
                _saveResult.value = FormResult.Error("Budget tidak boleh negatif")
                return
            }
        }
        viewModelScope.launch {
            if (idPos <= 0L) {
                repository.tambahPos(namaBersih, budget)
            } else {
                repository.updatePos(idPos, namaBersih, budget)
            }
            _saveResult.value = FormResult.Success
        }
    }
}
