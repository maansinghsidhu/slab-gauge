package com.northfield.slabgauge.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "card_entries")
data class CardEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val cardName: String,
    val setAndParallel: String,
    val binderName: String,
    val targetCompany: String,
    val leftPct: Double,
    val rightPct: Double,
    val topPct: Double,
    val bottomPct: Double,
    val projectedGrade: Double,
    val cornersSubgrade: Double,
    val surfaceSubgrade: Double,
    val edgesSubgrade: Double,
    val declaredValueUsd: Double,
    val queuedForSubmission: Boolean,
    val notes: String,
    val aiTriageSummary: String,
    val photoUri: String?,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "roi_logs")
data class RoiLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val label: String,
    val rawCost: Double,
    val gradingFee: Double,
    val shippingFee: Double,
    val rawMarketValue: Double,
    val targetSlabValue: Double,
    val fallthroughValue: Double,
    val hitProbabilityPct: Int,
    val expectedNetProfit: Double,
    val roiPct: Double,
    val verdict: String,
    val updatedAtEpochMs: Long,
)
