package com.example.finztracker.data.local.model

import androidx.room.ColumnInfo

/**
 * POJO hasil query agregat: sisa saldo dihitung real-time
 * (budget_awal - SUM(nominal_keluar)), bukan kolom tersimpan.
 */
data class PosWithBalance(
    @ColumnInfo(name = "id_pos")
    val idPos: Long,

    @ColumnInfo(name = "nama_pos")
    val namaPos: String,

    @ColumnInfo(name = "budget_awal")
    val budgetAwal: Double,

    @ColumnInfo(name = "sisa_saldo")
    val sisaSaldo: Double
)
