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

        @Volatile
        private var instanceContextHash: Int = 0

        fun getInstance(context: Context): SlabGaugeDatabase {
            val appCtx = context.applicationContext
            val ctxHash = System.identityHashCode(appCtx)
            val existing = instance
            if (existing != null && instanceContextHash == ctxHash) {
                return existing
            }
            return synchronized(this) {
                val doubleChecked = instance
                if (doubleChecked != null && instanceContextHash == ctxHash) {
                    doubleChecked
                } else {
                    Room.databaseBuilder(
                        appCtx,
                        SlabGaugeDatabase::class.java,
                        "slabgauge.db",
                    ).build().also {
                        instance = it
                        instanceContextHash = ctxHash
                    }
                }
            }
        }
    }
}
