package com.example.finztracker.ui.formpos

import com.example.finztracker.data.local.entity.PosKeuangan
import com.example.finztracker.data.repository.FinZRepository
import com.example.finztracker.ui.common.FormResult
import com.example.finztracker.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FormPosViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<FinZRepository>(relaxed = true)
    private val viewModel = FormPosViewModel(repository)

    @Test
    fun simpanPos_emptyName_returnsError() = runTest {
        viewModel.simpanPos(idPos = -1, nama = "   ", budget = 1000.0)

        val result = viewModel.saveResult.value
        assertTrue(result is FormResult.Error)
        coVerify(exactly = 0) { repository.tambahPos(any(), any()) }
    }

    @Test
    fun simpanPos_negativeBudget_returnsError() = runTest {
        viewModel.simpanPos(idPos = -1, nama = "Tabungan", budget = -5.0)

        assertTrue(viewModel.saveResult.value is FormResult.Error)
        coVerify(exactly = 0) { repository.tambahPos(any(), any()) }
    }

    @Test
    fun simpanPos_validTambah_callsTambahPos() = runTest {
        coEvery { repository.tambahPos(any(), any()) } returns 1L

        viewModel.simpanPos(idPos = -1, nama = "Tabungan", budget = 1000.0)

        coVerify { repository.tambahPos("Tabungan", 1000.0) }
        assertEquals(FormResult.Success, viewModel.saveResult.value)
    }

    @Test
    fun simpanPos_validEdit_callsUpdatePos() = runTest {
        viewModel.simpanPos(idPos = 7L, nama = "Edit", budget = 2000.0)

        coVerify { repository.updatePos(7L, "Edit", 2000.0) }
        assertEquals(FormResult.Success, viewModel.saveResult.value)
    }

    @Test
    fun loadPos_editMode_prefillsFromRepository() = runTest {
        val pos = PosKeuangan(idPos = 3L, namaPos = "Lama", budgetAwal = 500.0)
        coEvery { repository.getPosById(3L) } returns pos

        viewModel.loadPos(3L)

        assertEquals(pos, viewModel.prefill.value)
    }

    @Test
    fun loadPos_tambahMode_doesNotQuery() = runTest {
        viewModel.loadPos(-1L)

        coVerify(exactly = 0) { repository.getPosById(any()) }
    }
}
