package com.abdul.tokentrack.feature.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MeterOcrParserTest {
    @Test
    fun extractsIntegerWithKwhLabel() {
        assertEquals("440", MeterOcrParser.extractKwhCandidate("Saldo 440 kWh"))
    }

    @Test
    fun normalizesDecimalComma() {
        assertEquals("123.45", MeterOcrParser.extractKwhCandidate("Sisa: 123,45 kWh"))
    }

    @Test
    fun doesNotGuessWhenKwhLabelIsMissing() {
        assertNull(MeterOcrParser.extractKwhCandidate("Serial 123456 Date 27/11/2026"))
    }

    @Test
    fun ignoresNumbersNotAssociatedWithKwh() {
        assertEquals("68.5", MeterOcrParser.extractKwhCandidate("Token 100000; energy 68.5 kWh"))
    }
}
