package com.example.finztracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.finztracker.data.local.entity.Transaksi
import kotlinx.coroutines.flow.Flow

@Dao
interface TransaksiDao {

    @Insert
    suspend fun insert(transaksi: Transaksi): Long

    @Query("SELECT * FROM transaksi WHERE id_pos = :idPos ORDER BY id_transaksi DESC")
    fun getByPos(idPos: Long): Flow<List<Transaksi>>

    @Query("DELETE FROM transaksi WHERE id_transaksi = :idTransaksi")
    suspend fun deleteById(idTransaksi: Long)
}
