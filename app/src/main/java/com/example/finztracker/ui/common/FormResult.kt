package com.example.finztracker.ui.common

/**
 * Hasil operasi simpan pada form (tambah/edit pos, catat transaksi).
 */
sealed interface FormResult {
    data object Idle : FormResult
    data object Success : FormResult
    data class Error(val message: String) : FormResult
}
