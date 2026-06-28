package com.example.finztracker.ui.formtransaksi

import com.example.finztracker.data.repository.FinZRepository
import com.example.finztracker.ui.common.FormResult
import com.example.finztracker.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FormTransaksiViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<FinZRepository>(relaxed = true)

    private fun viewModel(): FormTransaksiViewModel {
        every { repository.observeAllPos() } returns flowOf(emptyList())
        return FormTransaksiViewModel(repository)
    }

    @Test
    fun catatTransaksi_noPosSelected_returnsError() = runTest {
        val vm = viewModel()

        vm.catatTransaksi(idPos = -1, nominal = 1000.0, keterangan = "x")

        assertTrue(vm.saveResult.value is FormResult.Error)
        coVerify(exactly = 0) { repository.catatTransaksi(any(), any(), any()) }
    }

    @Test
    fun catatTransaksi_zeroNominal_returnsError() = runTest {
        val vm = viewModel()

        vm.catatTransaksi(idPos = 1L, nominal = 0.0, keterangan = "x")

        assertTrue(vm.saveResult.value is FormResult.Error)
        coVerify(exactly = 0) { repository.catatTransaksi(any(), any(), any()) }
    }

    @Test
    fun catatTransaksi_valid_callsRepository() = runTest {
        coEvery { repository.catatTransaksi(any(), any(), any()) } returns 1L
        val vm = viewModel()

        vm.catatTransaksi(idPos = 2L, nominal = 150_000.0, keterangan = "Bensin")

        coVerify { repository.catatTransaksi(2L, 150_000.0, "Bensin") }
        assertEquals(FormResult.Success, vm.saveResult.value)
    }
}
