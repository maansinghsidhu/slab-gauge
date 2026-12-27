package com.northfield.slabgauge.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CardEntryEntity::class, RoiLogEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class SlabGaugeDatabase : RoomDatabase() {
    abstract fun slabGaugeDao(): SlabGaugeDao

    companion object {
        @Volatile
        private var instance: SlabGaugeDatabase? = null

        fun getInstance(context: Context): SlabGaugeDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SlabGaugeDatabase::class.java,
                    "slabgauge.db",
                ).build().also { instance = it }
            }
        }
    }
}
