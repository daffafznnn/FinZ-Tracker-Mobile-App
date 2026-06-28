package com.example.finztracker.ui.dashboard

import app.cash.turbine.test
import com.example.finztracker.data.local.model.PosWithBalance
import com.example.finztracker.data.repository.FinZRepository
import com.example.finztracker.util.MainDispatcherRule
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<FinZRepository>(relaxed = true)

    @Test
    fun uiState_mapsRepositoryData_andComputesTotal() = runTest {
        every { repository.observePosWithBalance() } returns flowOf(
            listOf(
                PosWithBalance(1, "A", 1_000_000.0, 800_000.0),
                PosWithBalance(2, "B", 500_000.0, 450_000.0)
            )
        )
        val viewModel = DashboardViewModel(repository)

        viewModel.uiState.test {
            val state = expectMostRecentItem()
            assertEquals(2, state.posList.size)
            assertEquals(1_250_000.0, state.totalSaldo, 0.001)
            assertFalse(state.isLoading)
            assertFalse(state.isEmpty)
        }
    }

    @Test
    fun uiState_emptyList_setsEmptyFlag() = runTest {
        every { repository.observePosWithBalance() } returns flowOf(emptyList())
        val viewModel = DashboardViewModel(repository)

        viewModel.uiState.test {
            val state = expectMostRecentItem()
            assertTrue(state.posList.isEmpty())
            assertEquals(0.0, state.totalSaldo, 0.001)
            assertTrue(state.isEmpty)
        }
    }

    @Test
    fun hapusPos_callsRepository() = runTest {
        every { repository.observePosWithBalance() } returns flowOf(emptyList())
        val viewModel = DashboardViewModel(repository)

        viewModel.hapusPos(42L)

        coVerify { repository.hapusPos(42L) }
    }
}
