package com.example.finztracker.ui

import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.swipeLeft
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.finztracker.FinZApplication
import com.example.finztracker.R
import com.example.finztracker.ui.dashboard.DashboardActivity
import com.example.finztracker.ui.dashboard.PosAdapter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.hamcrest.Matchers.not
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DashboardE2ETest {

    private val repository
        get() = ApplicationProvider.getApplicationContext<FinZApplication>().repository

    @Before
    fun clearDatabase() = runBlocking {
        repository.observeAllPos().first().forEach { repository.hapusPos(it.idPos) }
    }

    @Test
    fun fab_opensFormPos() {
        ActivityScenario.launch(DashboardActivity::class.java).use {
            onView(withId(R.id.fabTambahPos)).perform(click())
            onView(withId(R.id.editNamaPos)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun emptyState_visibleWhenNoPos() {
        ActivityScenario.launch(DashboardActivity::class.java).use {
            onView(withId(R.id.emptyView)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun addPos_appearsOnDashboard() {
        ActivityScenario.launch(DashboardActivity::class.java).use {
            onView(withId(R.id.fabTambahPos)).perform(click())

            onView(withId(R.id.editNamaPos)).perform(typeText("Tabungan Jago"), closeSoftKeyboard())
            onView(withId(R.id.editBudget)).perform(typeText("1500000"), closeSoftKeyboard())
            onView(withId(R.id.btnSimpan)).perform(click())

            onView(withText("Tabungan Jago")).check(matches(isDisplayed()))
            onView(withId(R.id.textTotalSaldo)).check(matches(withText("Rp 1.500.000")))
        }
    }

    @Test
    fun tapPos_opensDetailPosActivity() {
        runBlocking { repository.tambahPos("Detail Test", 500_000.0) }

        ActivityScenario.launch(DashboardActivity::class.java).use {
            onView(withId(R.id.recyclerViewPos)).perform(
                RecyclerViewActions.actionOnItemAtPosition<PosAdapter.PosViewHolder>(0, click())
            )

            // DetailPosActivity tampil dengan nama pos dan FAB transaksi
            onView(withId(R.id.textPosName)).check(matches(withText("Detail Test")))
            onView(withId(R.id.fabTambahTransaksi)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun recordTransaksi_reducesSaldo() {
        runBlocking { repository.tambahPos("Transport", 1_000_000.0) }

        ActivityScenario.launch(DashboardActivity::class.java).use {
            // Tap kartu pos → buka DetailPosActivity
            onView(withId(R.id.recyclerViewPos)).perform(
                RecyclerViewActions.actionOnItemAtPosition<PosAdapter.PosViewHolder>(0, click())
            )

            // Di DetailPosActivity, tap FAB → buka form transaksi
            onView(withId(R.id.fabTambahTransaksi)).perform(click())

            // Isi form transaksi
            onView(withId(R.id.editNominal)).perform(typeText("250000"), closeSoftKeyboard())
            onView(withId(R.id.editKeterangan)).perform(typeText("Bensin"), closeSoftKeyboard())
            onView(withId(R.id.btnSimpan)).perform(click())

            // Kembali ke Dashboard via btnBack di DetailPosActivity
            onView(withId(R.id.btnBack)).perform(click())

            // Saldo berkurang real-time
            onView(withId(R.id.textTotalSaldo)).check(matches(withText("Rp 750.000")))
        }
    }

    @Test
    fun swipeLeft_revealsActionButtons() {
        runBlocking { repository.tambahPos("Geser Saya", 300_000.0) }

        ActivityScenario.launch(DashboardActivity::class.java).use {
            onView(withId(R.id.recyclerViewPos)).perform(
                RecyclerViewActions.actionOnItemAtPosition<PosAdapter.PosViewHolder>(0, swipeLeft())
            )

            // Kedua tombol aksi sekarang terlihat
            onView(withId(R.id.btnSwipeEdit)).check(matches(isDisplayed()))
            onView(withId(R.id.btnSwipeDelete)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun swipeToDelete_withConfirm_removesPos() {
        runBlocking { repository.tambahPos("Hapus Saya", 200_000.0) }

        ActivityScenario.launch(DashboardActivity::class.java).use {
            onView(withText("Hapus Saya")).check(matches(isDisplayed()))

            // Geser kartu ke kiri → tampilkan tombol aksi
            onView(withId(R.id.recyclerViewPos)).perform(
                RecyclerViewActions.actionOnItemAtPosition<PosAdapter.PosViewHolder>(0, swipeLeft())
            )

            // Tap tombol hapus yang terungkap
            onView(withId(R.id.btnSwipeDelete)).perform(click())

            // Konfirmasi dialog
            onView(withText(R.string.delete_confirm)).inRoot(isDialog()).perform(click())

            // Empty state kembali muncul
            onView(withId(R.id.emptyView)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun swipeEdit_opensFormPosWithPrefill() {
        runBlocking { repository.tambahPos("Edit Saya", 400_000.0) }

        ActivityScenario.launch(DashboardActivity::class.java).use {
            // Geser kartu ke kiri → tampilkan tombol aksi
            onView(withId(R.id.recyclerViewPos)).perform(
                RecyclerViewActions.actionOnItemAtPosition<PosAdapter.PosViewHolder>(0, swipeLeft())
            )

            // Tap tombol edit → buka FormPosActivity dengan data terisi
            onView(withId(R.id.btnSwipeEdit)).perform(click())

            // FormPosActivity terbuka dengan nama pos yang sudah terisi
            onView(withId(R.id.editNamaPos)).check(matches(withText("Edit Saya")))
        }
    }

    @Test
    fun happyPath_addPos_recordTransaksi_verifyBalance() {
        ActivityScenario.launch(DashboardActivity::class.java).use {
            // 1. Tambah pos
            onView(withId(R.id.fabTambahPos)).perform(click())
            onView(withId(R.id.editNamaPos)).perform(typeText("Jajan"), closeSoftKeyboard())
            onView(withId(R.id.editBudget)).perform(typeText("500000"), closeSoftKeyboard())
            onView(withId(R.id.btnSimpan)).perform(click())

            onView(withText("Jajan")).check(matches(isDisplayed()))

            // 2. Tap pos → buka DetailPosActivity
            onView(withId(R.id.recyclerViewPos)).perform(
                RecyclerViewActions.actionOnItemAtPosition<PosAdapter.PosViewHolder>(0, click())
            )

            // 3. Catat transaksi via FAB di DetailPosActivity
            onView(withId(R.id.fabTambahTransaksi)).perform(click())
            onView(withId(R.id.editNominal)).perform(typeText("125000"), closeSoftKeyboard())
            onView(withId(R.id.btnSimpan)).perform(click())

            // 4. Kembali ke Dashboard
            onView(withId(R.id.btnBack)).perform(click())

            // 5. Verifikasi saldo & total
            onView(withId(R.id.textTotalSaldo)).check(matches(withText("Rp 375.000")))
            onView(withId(R.id.emptyView)).check(matches(not(isDisplayed())))
        }
    }
}
