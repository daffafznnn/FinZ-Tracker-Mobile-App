package com.example.finztracker.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pos_keuangan")
data class PosKeuangan(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_pos")
    val idPos: Long = 0,

    @ColumnInfo(name = "nama_pos")
    val namaPos: String,

    @ColumnInfo(name = "budget_awal")
    val budgetAwal: Double
)
