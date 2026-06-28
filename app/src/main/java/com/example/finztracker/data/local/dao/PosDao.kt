package com.example.finztracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.finztracker.data.local.entity.PosKeuangan
import com.example.finztracker.data.local.model.PosWithBalance
import kotlinx.coroutines.flow.Flow

@Dao
interface PosDao {

    @Insert
    suspend fun insert(pos: PosKeuangan): Long

    @Update
    suspend fun update(pos: PosKeuangan)

    @Query("DELETE FROM pos_keuangan WHERE id_pos = :idPos")
    suspend fun deleteById(idPos: Long)

    @Query(
        """
        SELECT p.id_pos AS id_pos,
               p.nama_pos AS nama_pos,
               p.budget_awal AS budget_awal,
               (p.budget_awal - IFNULL(SUM(t.nominal_keluar), 0)) AS sisa_saldo
        FROM pos_keuangan p
        LEFT JOIN transaksi t ON p.id_pos = t.id_pos
        GROUP BY p.id_pos
        ORDER BY p.id_pos ASC
        """
    )
    fun getPosWithBalance(): Flow<List<PosWithBalance>>

    @Query("SELECT * FROM pos_keuangan WHERE id_pos = :idPos")
    suspend fun getPosById(idPos: Long): PosKeuangan?

    @Query("SELECT * FROM pos_keuangan ORDER BY id_pos ASC")
    fun getAllPos(): Flow<List<PosKeuangan>>

    @Query(
        """
        SELECT p.id_pos AS id_pos,
               p.nama_pos AS nama_pos,
               p.budget_awal AS budget_awal,
               (p.budget_awal - IFNULL(SUM(t.nominal_keluar), 0)) AS sisa_saldo
        FROM pos_keuangan p
        LEFT JOIN transaksi t ON p.id_pos = t.id_pos
        WHERE p.id_pos = :idPos
        GROUP BY p.id_pos
        """
    )
    fun getPosWithBalanceById(idPos: Long): Flow<PosWithBalance?>
}
