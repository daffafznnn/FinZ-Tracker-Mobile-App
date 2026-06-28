package com.example.finztracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.finztracker.data.local.dao.PosDao
import com.example.finztracker.data.local.dao.TransaksiDao
import com.example.finztracker.data.local.entity.PosKeuangan
import com.example.finztracker.data.local.entity.Transaksi

@Database(
    entities = [PosKeuangan::class, Transaksi::class],
    version = 1,
    exportSchema = false
)
abstract class FinZDatabase : RoomDatabase() {

    abstract fun posDao(): PosDao
    abstract fun transaksiDao(): TransaksiDao

    companion object {
        @Volatile
        private var INSTANCE: FinZDatabase? = null

        fun getInstance(context: Context): FinZDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: build(context).also { INSTANCE = it }
            }

        private fun build(context: Context): FinZDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                FinZDatabase::class.java,
                "finz.db"
            ).build()
    }
}
