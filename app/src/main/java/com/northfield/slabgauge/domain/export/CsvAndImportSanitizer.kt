package com.northfield.slabgauge.domain.export

import com.northfield.slabgauge.domain.model.GradingCompany

data class BinderExportRow(
    val id: Long,
    val cardName: String,
    val setAndParallel: String,
    val binderName: String,
    val targetCompany: GradingCompany,
    val leftPct: Double,
    val rightPct: Double,
    val topPct: Double,
    val bottomPct: Double,
    val projectedGrade: Double,
    val declaredValue: Double,
    val queuedForSubmission: Boolean,
    val notes: String,
)

object CsvAndImportSanitizer {
    const val MAX_IMPORT_BYTES = 262_144 // 256 KB
    const val MAX_IMPORT_ROWS = 500
    private val DANGEROUS_PREFIXES = charArrayOf('=', '+', '-', '@', '\t', '\r')

    fun sanitizeCell(raw: String): String {
        val trimmed = raw.replace("\r\n", " ").replace('\n', ' ')
        val firstChar = trimmed.firstOrNull()
        val safe = if (firstChar != null && DANGEROUS_PREFIXES.contains(firstChar)) {
            "'$trimmed"
        } else {
            trimmed
        }
        val escapedQuotes = safe.replace("\"", "\"\"")
        return "\"$escapedQuotes\""
    }

    fun exportRowsToCsv(rows: List<BinderExportRow>): String {
        val header = listOf(
            "id",
            "card_name",
            "set_parallel",
            "binder",
            "grader",
            "left_pct",
            "right_pct",
            "top_pct",
            "bottom_pct",
            "projected_grade",
            "declared_value_usd",
            "queued",
            "notes",
        ).joinToString(",")
        val body = rows.joinToString("\n") { row ->
            listOf(
                row.id.toString(),
                sanitizeCell(row.cardName),
                sanitizeCell(row.setAndParallel),
                sanitizeCell(row.binderName),
                sanitizeCell(row.targetCompany.displayName),
                "%.1f".format(row.leftPct),
                "%.1f".format(row.rightPct),
                "%.1f".format(row.topPct),
                "%.1f".format(row.bottomPct),
                "%.1f".format(row.projectedGrade),
                "%.2f".format(row.declaredValue),
                row.queuedForSubmission.toString(),
                sanitizeCell(row.notes),
            ).joinToString(",")
        }
        return if (body.isEmpty()) header else "$header\n$body"
    }

    fun parseImportedCsv(bytes: ByteArray): List<BinderExportRow> {
        require(bytes.size <= MAX_IMPORT_BYTES) { "CSV exceeds 256 KB limit." }
        val text = bytes.decodeToString()
        val lines = text.lineSequence().filter { it.isNotBlank() }.toList()
        if (lines.size <= 1) return emptyList()
        val dataLines = lines.drop(1).take(MAX_IMPORT_ROWS)
        return dataLines.mapNotNull { line -> parseCsvLine(line) }
    }

    private fun parseCsvLine(line: String): BinderExportRow? {
        val cells = splitCsvCells(line)
        if (cells.size < 12) return null
        val cardName = stripLeadingQuoteGuard(cells[1]).trim()
        if (cardName.isBlank()) return null
        val company = runCatching {
            GradingCompany.valueOf(stripLeadingQuoteGuard(cells[4]).trim().uppercase())
        }.getOrDefault(GradingCompany.PSA)
        return BinderExportRow(
            id = 0L,
            cardName = cardName.take(120),
            setAndParallel = stripLeadingQuoteGuard(cells[2]).trim().take(120),
            binderName = stripLeadingQuoteGuard(cells[3]).trim().ifBlank { "Main Binder" }.take(60),
            targetCompany = company,
            leftPct = cells[5].toDoubleOrNull()?.coerceIn(1.0, 99.0) ?: 50.0,
            rightPct = cells[6].toDoubleOrNull()?.coerceIn(1.0, 99.0) ?: 50.0,
            topPct = cells[7].toDoubleOrNull()?.coerceIn(1.0, 99.0) ?: 50.0,
            bottomPct = cells[8].toDoubleOrNull()?.coerceIn(1.0, 99.0) ?: 50.0,
            projectedGrade = cells[9].toDoubleOrNull()?.coerceIn(1.0, 10.0) ?: 9.0,
            declaredValue = cells[10].toDoubleOrNull()?.coerceIn(0.0, 1_000_000.0) ?: 0.0,
            queuedForSubmission = cells[11].trim().equals("true", ignoreCase = true),
            notes = stripLeadingQuoteGuard(cells.getOrElse(12) { "" }).trim().take(300),
        )
    }

    private fun stripLeadingQuoteGuard(cell: String): String {
        val hasDangerousGuard =
            cell.length >= 2 &&
                cell.startsWith("'") &&
                DANGEROUS_PREFIXES.contains(cell[1])
        return if (hasDangerousGuard) cell.drop(1) else cell
    }

    private fun splitCsvCells(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"')
                    i++
                }
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(ch)
            }
            i++
        }
        result.add(current.toString())
        return result
    }
}
