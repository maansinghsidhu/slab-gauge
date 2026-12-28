package com.northfield.slabgauge.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SlabGaugeDao {
    @Query("SELECT * FROM card_entries ORDER BY queuedForSubmission DESC, updatedAtEpochMs DESC")
    fun observeCards(): Flow<List<CardEntryEntity>>

    @Query("SELECT * FROM card_entries ORDER BY queuedForSubmission DESC, updatedAtEpochMs DESC")
    suspend fun getAllCardsOnce(): List<CardEntryEntity>

    @Upsert
    suspend fun upsertCard(card: CardEntryEntity): Long

    @Upsert
    suspend fun upsertCards(cards: List<CardEntryEntity>)

    @Query("UPDATE card_entries SET queuedForSubmission = :queued, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun updateCardQueued(
        id: Long,
        queued: Boolean,
        updatedAt: Long,
    )

    @Query("DELETE FROM card_entries WHERE id = :id")
    suspend fun deleteCardById(id: Long)

    @Query("SELECT * FROM roi_logs ORDER BY updatedAtEpochMs DESC")
    fun observeRoiLogs(): Flow<List<RoiLogEntity>>

    @Query("SELECT * FROM roi_logs ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllRoiLogsOnce(): List<RoiLogEntity>

    @Upsert
    suspend fun upsertRoiLog(log: RoiLogEntity): Long

    @Query("DELETE FROM roi_logs WHERE id = :id")
    suspend fun deleteRoiLogById(id: Long)
}
