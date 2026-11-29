package com.abdul.tokentrack.feature.ocr

/**
 * Extracts a kWh candidate only when OCR text explicitly associates a number
 * with a kWh label. If no label is found, the UI leaves the value for manual entry.
 */
object MeterOcrParser {
    private val labeledKwhRegex = Regex(
        pattern = """(?i)(\d{1,6}(?:[.,]\d{1,3})?)\s*kwh\b"""
    )

    fun extractKwhCandidate(recognizedText: String): String? {
        val match = labeledKwhRegex.find(recognizedText) ?: return null
        return match.groupValues[1].replace(',', '.')
    }
}
