package com.example.finztracker.data.repository

import com.example.finztracker.data.local.dao.PosDao
import com.example.finztracker.data.local.dao.TransaksiDao
import com.example.finztracker.data.local.entity.PosKeuangan
import com.example.finztracker.data.local.entity.Transaksi
import com.example.finztracker.data.local.model.PosWithBalance
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FinZRepository(
    private val posDao: PosDao,
    private val transaksiDao: TransaksiDao
) {

    fun observePosWithBalance(): Flow<List<PosWithBalance>> =
        posDao.getPosWithBalance()

    fun observeTotalSaldo(): Flow<Double> =
        posDao.getPosWithBalance().map { list -> list.sumOf { it.sisaSaldo } }

    fun observeAllPos(): Flow<List<PosKeuangan>> =
        posDao.getAllPos()

    fun observePosWithBalanceById(idPos: Long): Flow<PosWithBalance?> =
        posDao.getPosWithBalanceById(idPos)

    fun observeTransaksiByPos(idPos: Long): Flow<List<Transaksi>> =
        transaksiDao.getByPos(idPos)

    suspend fun getPosById(idPos: Long): PosKeuangan? =
        posDao.getPosById(idPos)

    suspend fun tambahPos(nama: String, budget: Double): Long =
        posDao.insert(PosKeuangan(namaPos = nama, budgetAwal = budget))

    suspend fun updatePos(idPos: Long, nama: String, budget: Double) =
        posDao.update(PosKeuangan(idPos = idPos, namaPos = nama, budgetAwal = budget))

    suspend fun hapusPos(idPos: Long) =
        posDao.deleteById(idPos)

    suspend fun catatTransaksi(idPos: Long, nominal: Double, keterangan: String): Long =
        transaksiDao.insert(
            Transaksi(idPos = idPos, nominalKeluar = nominal, keterangan = keterangan)
        )

    suspend fun hapusTransaksi(idTransaksi: Long) =
        transaksiDao.deleteById(idTransaksi)
}
