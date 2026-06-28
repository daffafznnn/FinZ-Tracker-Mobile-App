package com.example.finztracker.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.finztracker.data.repository.FinZRepository
import com.example.finztracker.ui.dashboard.DashboardViewModel
import com.example.finztracker.ui.formpos.FormPosViewModel
import com.example.finztracker.ui.formtransaksi.FormTransaksiViewModel

/**
 * Factory DI manual: membangun ViewModel dengan dependency Repository.
 */
class ViewModelFactory(private val repository: FinZRepository) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
            DashboardViewModel(repository) as T

        modelClass.isAssignableFrom(FormPosViewModel::class.java) ->
            FormPosViewModel(repository) as T

        modelClass.isAssignableFrom(FormTransaksiViewModel::class.java) ->
            FormTransaksiViewModel(repository) as T

        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
