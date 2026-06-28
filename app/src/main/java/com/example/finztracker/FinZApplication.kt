package com.example.finztracker

import android.app.Application
import com.example.finztracker.data.local.FinZDatabase
import com.example.finztracker.data.repository.FinZRepository

/**
 * Container DI manual: menyimpan instance Database & Repository selama app hidup.
 */
class FinZApplication : Application() {

    val database: FinZDatabase by lazy { FinZDatabase.getInstance(this) }

    val repository: FinZRepository by lazy {
        FinZRepository(database.posDao(), database.transaksiDao())
    }
}
