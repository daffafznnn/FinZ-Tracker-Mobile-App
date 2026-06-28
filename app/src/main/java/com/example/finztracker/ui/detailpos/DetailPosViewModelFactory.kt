package com.example.finztracker.ui.detailpos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.finztracker.data.repository.FinZRepository

class DetailPosViewModelFactory(
    private val repository: FinZRepository,
    private val idPos: Long
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DetailPosViewModel::class.java)) {
            return DetailPosViewModel(repository, idPos) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}
