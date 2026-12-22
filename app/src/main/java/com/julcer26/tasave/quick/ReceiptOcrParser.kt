package com.julcer26.tasave.quick

import com.julcer26.tasave.ui.VeNumberFormat

data class ParsedReceipt(
    val amountVes: Double? = null,
    val reference: String? = null,
    val dateText: String? = null
)

/**
 * Pure-Kotlin parser for Venezuelan Pago Móvil / bank transfer screenshots
 * (BDV, Banesco, Mercantil, Bancamiga, Provincial, BNC, etc.).
 * Extracts Bs. amount, reference number, and date without uploading any data.
 */
object ReceiptOcrParser {

    private val LABELED_AMOUNT_REGEX = Regex(
        """(?i)(?:bs\.?|ves|monto(?:\s+pagado|\s+total)?|importe|total)\s*[:\-]?\s*([0-9]{1,3}(?:[.,][0-9]{3})*(?:[.,][0-9]{1,2})?|[0-9]+(?:[.,][0-9]{1,2})?)"""
    )
    private val TRAILING_BS_REGEX = Regex(
        """(?i)([0-9]{1,3}(?:[.,][0-9]{3})*(?:[.,][0-9]{1,2})?|[0-9]+(?:[.,][0-9]{1,2})?)\s*(?:bs\.?|ves)\b"""
    )
    private val DECIMAL_AMOUNT_REGEX = Regex(
        """\b([0-9]{1,3}(?:\.[0-9]{3})*,[0-9]{2}|[0-9]{1,3}(?:,[0-9]{3})*\.[0-9]{2}|[0-9]+[.,][0-9]{2})\b"""
    )
    private val REFERENCE_REGEX = Regex(
        """(?i)(?:ref(?:erencia)?|operaci[oó]n|comprobante|nro\.?\s*op(?:eraci[oó]n)?)\s*[:#\-]?\s*([0-9]{4,14})"""
    )
    private val DATE_REGEX = Regex("""\b(\d{2}[/\-]\d{2}[/\-]\d{2,4})\b""")
    private val IGNORE_LINE_REGEX = Regex(
        """(?i)(ref(?:erencia)?|operaci[oó]n|tel[eé]fono|celular|c[eé]dula|cuenta|banco|0412|0414|0424|0416|0426|0422)"""
    )

    fun parseReceiptText(rawText: String): ParsedReceipt {
        if (rawText.isBlank()) return ParsedReceipt()

        val reference = REFERENCE_REGEX.find(rawText)?.groupValues?.getOrNull(1)?.trim()
        val dateText = DATE_REGEX.find(rawText)?.groupValues?.getOrNull(1)?.trim()

        // 1. Highest priority: explicitly labeled Bs. / VES / Monto
        val labeledCandidates = mutableListOf<Double>()
        LABELED_AMOUNT_REGEX.findAll(rawText).forEach { m ->
            parsePositiveAmount(m.groupValues[1])?.let { labeledCandidates.add(it) }
        }
        TRAILING_BS_REGEX.findAll(rawText).forEach { m ->
            parsePositiveAmount(m.groupValues[1])?.let { labeledCandidates.add(it) }
        }
        if (labeledCandidates.isNotEmpty()) {
            return ParsedReceipt(
                amountVes = labeledCandidates.maxOrNull(),
                reference = reference,
                dateText = dateText
            )
        }

        // 2. Fallback: decimal amounts on lines that aren't references/phones/accounts
        val fallbackCandidates = mutableListOf<Double>()
        rawText.lines().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty() || IGNORE_LINE_REGEX.containsMatchIn(trimmed)) return@forEach
            DECIMAL_AMOUNT_REGEX.findAll(trimmed).forEach { m ->
                parsePositiveAmount(m.groupValues[1])?.let { fallbackCandidates.add(it) }
            }
        }
        return ParsedReceipt(
            amountVes = fallbackCandidates.maxOrNull(),
            reference = reference,
            dateText = dateText
        )
    }

    private fun parsePositiveAmount(token: String): Double? {
        val cleaned = token.trim()
        if (cleaned.isEmpty()) return null
        val value = VeNumberFormat.parseFlexibleDouble(cleaned) ?: return null
        return value.takeIf { it.isFinite() && it >= 1.0 && it < 1_000_000_000.0 }
    }
}
