package com.example.finztracker.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transaksi",
    foreignKeys = [
        ForeignKey(
            entity = PosKeuangan::class,
            parentColumns = ["id_pos"],
            childColumns = ["id_pos"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("id_pos")]
)
data class Transaksi(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_transaksi")
    val idTransaksi: Long = 0,

    @ColumnInfo(name = "id_pos")
    val idPos: Long,

    @ColumnInfo(name = "nominal_keluar")
    val nominalKeluar: Double,

    @ColumnInfo(name = "keterangan")
    val keterangan: String
)
