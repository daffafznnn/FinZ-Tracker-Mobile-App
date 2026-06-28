package com.example.finztracker.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.finztracker.data.local.dao.PosDao
import com.example.finztracker.data.local.dao.TransaksiDao
import com.example.finztracker.data.local.entity.PosKeuangan
import com.example.finztracker.data.local.entity.Transaksi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PosDaoTest {

    private lateinit var db: FinZDatabase
    private lateinit var posDao: PosDao
    private lateinit var transaksiDao: TransaksiDao

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            FinZDatabase::class.java
        ).build()
        posDao = db.posDao()
        transaksiDao = db.transaksiDao()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun insertPos_appearsWithBalanceEqualToBudget() = runTest {
        posDao.insert(PosKeuangan(namaPos = "Tabungan", budgetAwal = 1_000_000.0))

        val result = posDao.getPosWithBalance().first()

        assertEquals(1, result.size)
        assertEquals("Tabungan", result[0].namaPos)
        assertEquals(1_000_000.0, result[0].sisaSaldo, 0.001)
    }

    @Test
    fun insertTransaksi_reducesBalance() = runTest {
        val idPos = posDao.insert(PosKeuangan(namaPos = "Jajan", budgetAwal = 500_000.0))
        transaksiDao.insert(
            Transaksi(idPos = idPos, nominalKeluar = 150_000.0, keterangan = "Makan")
        )

        val result = posDao.getPosWithBalance().first()

        assertEquals(350_000.0, result[0].sisaSaldo, 0.001)
    }

    @Test
    fun multipleTransaksi_sumIsCorrect() = runTest {
        val idPos = posDao.insert(PosKeuangan(namaPos = "Transport", budgetAwal = 1_000_000.0))
        transaksiDao.insert(Transaksi(idPos = idPos, nominalKeluar = 100_000.0, keterangan = "Bensin"))
        transaksiDao.insert(Transaksi(idPos = idPos, nominalKeluar = 50_000.0, keterangan = "Parkir"))
        transaksiDao.insert(Transaksi(idPos = idPos, nominalKeluar = 25_000.0, keterangan = "Tol"))

        val result = posDao.getPosWithBalance().first()

        assertEquals(825_000.0, result[0].sisaSaldo, 0.001)
    }

    @Test
    fun deletePos_cascadesTransaksi() = runTest {
        val idPos = posDao.insert(PosKeuangan(namaPos = "Hapus", budgetAwal = 200_000.0))
        transaksiDao.insert(Transaksi(idPos = idPos, nominalKeluar = 50_000.0, keterangan = "x"))

        posDao.deleteById(idPos)

        val pos = posDao.getPosById(idPos)
        assertNull(pos)
        // Pos hilang dari daftar saldo (transaksi anak ikut terhapus via CASCADE).
        val result = posDao.getPosWithBalance().first()
        assertTrue(result.none { it.idPos == idPos })
    }

    @Test
    fun updatePos_changesNameAndBudget() = runTest {
        val idPos = posDao.insert(PosKeuangan(namaPos = "Lama", budgetAwal = 100_000.0))

        posDao.update(PosKeuangan(idPos = idPos, namaPos = "Baru", budgetAwal = 300_000.0))

        val pos = posDao.getPosById(idPos)
        assertEquals("Baru", pos?.namaPos)
        assertEquals(300_000.0, pos?.budgetAwal ?: 0.0, 0.001)
    }
}
