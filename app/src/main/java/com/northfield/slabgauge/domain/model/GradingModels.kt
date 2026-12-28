package com.northfield.slabgauge.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class GradingCompany(val displayName: String) {
    PSA("PSA"),
    BGS("BGS"),
    CGC("CGC"),
    SGC("SGC"),
}

enum class CaliperGuide(val isOuter: Boolean, val isHorizontalEdge: Boolean) {
    OUTER_LEFT(isOuter = true, isHorizontalEdge = true),
    OUTER_RIGHT(isOuter = true, isHorizontalEdge = true),
    OUTER_TOP(isOuter = true, isHorizontalEdge = false),
    OUTER_BOTTOM(isOuter = true, isHorizontalEdge = false),
    INNER_LEFT(isOuter = false, isHorizontalEdge = true),
    INNER_RIGHT(isOuter = false, isHorizontalEdge = true),
    INNER_TOP(isOuter = false, isHorizontalEdge = false),
    INNER_BOTTOM(isOuter = false, isHorizontalEdge = false),
}

@Serializable
enum class CornerSeverity(val subgrade: Double, val level: Int) {
    SHARP(10.0, 0),
    MICRO(9.5, 1),
    NICK(9.0, 2),
    DING(8.0, 3),
}

@Serializable
data class CaliperBounds(
    val outerLeft: Float = 0.14f,
    val outerRight: Float = 0.86f,
    val outerTop: Float = 0.10f,
    val outerBottom: Float = 0.90f,
    val innerLeft: Float = 0.215f,
    val innerRight: Float = 0.790f,
    val innerTop: Float = 0.175f,
    val innerBottom: Float = 0.830f,
    val tiltDegrees: Float = 0f,
) {
    companion object {
        val CENTERED_PRESET = CaliperBounds(
            outerLeft = 0.14f,
            outerRight = 0.86f,
            outerTop = 0.10f,
            outerBottom = 0.90f,
            innerLeft = 0.212f,
            innerRight = 0.788f,
            innerTop = 0.175f,
            innerBottom = 0.825f,
            tiltDegrees = 0f,
        )

        val BORDERLINE_PRESET = CaliperBounds(
            outerLeft = 0.14f,
            outerRight = 0.86f,
            outerTop = 0.10f,
            outerBottom = 0.90f,
            innerLeft = 0.221f,
            innerRight = 0.796f,
            innerTop = 0.181f,
            innerBottom = 0.832f,
            tiltDegrees = 0f,
        )

        val OFFCENTER_PRESET = CaliperBounds(
            outerLeft = 0.14f,
            outerRight = 0.86f,
            outerTop = 0.10f,
            outerBottom = 0.90f,
            innerLeft = 0.236f,
            innerRight = 0.806f,
            innerTop = 0.194f,
            innerBottom = 0.842f,
            tiltDegrees = 0f,
        )
    }
}

data class CompanyCenteringVerdict(
    val company: GradingCompany,
    val maxGradeAllowed: Double,
    val tierLabel: String,
    val passesGemTen: Boolean,
)

data class CenteringMetrics(
    val leftPct: Double,
    val rightPct: Double,
    val topPct: Double,
    val bottomPct: Double,
    val worstHorizontalPct: Double,
    val worstVerticalPct: Double,
    val worstAxisPct: Double,
    val verdicts: List<CompanyCenteringVerdict>,
)

@Serializable
data class DefectRubric(
    val topLeft: CornerSeverity = CornerSeverity.SHARP,
    val topRight: CornerSeverity = CornerSeverity.SHARP,
    val bottomLeft: CornerSeverity = CornerSeverity.SHARP,
    val bottomRight: CornerSeverity = CornerSeverity.SHARP,
    val surfaceWear: CornerSeverity = CornerSeverity.SHARP,
    val edgeWear: CornerSeverity = CornerSeverity.SHARP,
)

enum class RubricFlagType {
    CLEAN_GEM_CONTENDER,
    CENTERING_CAPPED,
    DEFECT_CAPPED,
}

data class ProjectedGradeResult(
    val centeringMetrics: CenteringMetrics,
    val cornersSubgrade: Double,
    val surfaceSubgrade: Double,
    val edgesSubgrade: Double,
    val projectedOverallGrade: Double,
    val gemTenProbabilityPct: Int,
    val flagType: RubricFlagType,
)

data class RoiInput(
    val rawCost: Double,
    val gradingFee: Double,
    val shippingAndInsurance: Double,
    val rawMarketValue: Double,
    val targetSlabValue: Double,
    val fallthroughValue: Double,
    val hitProbabilityPct: Int,
)

enum class RoiVerdict {
    SUBMIT,
    BORDERLINE,
    HOLD_RAW,
}

data class RoiResult(
    val totalBasis: Double,
    val expectedSlabValue: Double,
    val expectedNetProfit: Double,
    val roiPct: Double,
    val breakevenTargetValue: Double,
    val valueLiftOverRaw: Double,
    val verdict: RoiVerdict,
)
