package com.example.finztracker.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.finztracker.data.local.FinZDatabase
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
class FinZRepositoryTest {

    private lateinit var db: FinZDatabase
    private lateinit var repository: FinZRepository

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            FinZDatabase::class.java
        ).build()
        repository = FinZRepository(db.posDao(), db.transaksiDao())
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun tambahPos_thenObserveWithBalance() = runTest {
        repository.tambahPos("Tabungan", 1_000_000.0)

        val list = repository.observePosWithBalance().first()

        assertEquals(1, list.size)
        assertEquals(1_000_000.0, list[0].sisaSaldo, 0.001)
    }

    @Test
    fun catatTransaksi_reducesBalanceAndTotal() = runTest {
        val idPos = repository.tambahPos("Jajan", 500_000.0)
        repository.catatTransaksi(idPos, 200_000.0, "Kopi")

        val list = repository.observePosWithBalance().first()
        assertEquals(300_000.0, list[0].sisaSaldo, 0.001)

        val total = repository.observeTotalSaldo().first()
        assertEquals(300_000.0, total, 0.001)
    }

    @Test
    fun observeTotalSaldo_sumsAcrossPos() = runTest {
        repository.tambahPos("A", 100_000.0)
        repository.tambahPos("B", 250_000.0)

        val total = repository.observeTotalSaldo().first()

        assertEquals(350_000.0, total, 0.001)
    }

    @Test
    fun updatePos_persistsChanges() = runTest {
        val idPos = repository.tambahPos("Lama", 100_000.0)

        repository.updatePos(idPos, "Baru", 400_000.0)

        val pos = repository.getPosById(idPos)
        assertEquals("Baru", pos?.namaPos)
        assertEquals(400_000.0, pos?.budgetAwal ?: 0.0, 0.001)
    }

    @Test
    fun hapusPos_removesPosAndCascadesTransaksi() = runTest {
        val idPos = repository.tambahPos("Hapus", 200_000.0)
        repository.catatTransaksi(idPos, 50_000.0, "x")

        repository.hapusPos(idPos)

        assertNull(repository.getPosById(idPos))
        val list = repository.observePosWithBalance().first()
        assertTrue(list.none { it.idPos == idPos })
    }

    @Test
    fun observeAllPos_returnsInsertedPos() = runTest {
        repository.tambahPos("Satu", 10_000.0)
        repository.tambahPos("Dua", 20_000.0)

        val all = repository.observeAllPos().first()

        assertEquals(2, all.size)
        assertEquals(listOf("Satu", "Dua"), all.map { it.namaPos })
    }
}
