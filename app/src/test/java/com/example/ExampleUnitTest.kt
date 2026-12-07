package com.example

import com.example.data.local.RecordEntity
import com.example.data.repository.HeuristicCategorizer
import com.example.ui.components.formatBirthDateParts
import com.example.ui.components.parseBirthDateParts
import com.example.util.JalaliCalendar
import com.example.util.isValidIranianNationalCode
import com.example.util.toPersianDigits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun jalaliConversion_isAccurate() {
        // 2025-03-21 is 1404/01/01
        val nowruz = JalaliCalendar.gregorianToJalali(2025, 3, 21)
        assertEquals(1404, nowruz.year)
        assertEquals(1, nowruz.month)
        assertEquals(1, nowruz.day)
        assertEquals("1404/01/01", nowruz.format())
    }

    @Test
    fun nationalCodeValidator_behavesCorrectly() {
        assertTrue(isValidIranianNationalCode("0499370899"))
        assertFalse(isValidIranianNationalCode("1111111111"))
        assertFalse(isValidIranianNationalCode("12345"))
    }

    @Test
    fun heuristicCategorizer_classifiesPlatesAndNotes() {
        val carRec = RecordEntity(carPlatePart1 = "12", carPlateLetter = "ب", carPlatePart2 = "345", carPlateCityCode = "11")
        assertEquals("خودرویی و ترافیکی", HeuristicCategorizer.categorize(carRec))

        val motoRec = RecordEntity(motoPlateTop = "123", motoPlateBottom = "45678")
        assertEquals("موتورسیکلت", HeuristicCategorizer.categorize(motoRec))

        val emptyRec = RecordEntity()
        assertEquals("عمومی", HeuristicCategorizer.categorize(emptyRec))
    }

    @Test
    fun persianDigits_convertsCleanly() {
        assertEquals("۱۲۳۴", toPersianDigits("1234"))
    }

    @Test
    fun birthDateBoxes_roundtripsCleanly() {
        val (y, m, d) = parseBirthDateParts("۱۳۷۵/۰۴/۱۸")
        assertEquals("1375", y)
        assertEquals("04", m)
        assertEquals("18", d)
        assertEquals("1375/04/18", formatBirthDateParts(y, m, d))
        assertEquals("", formatBirthDateParts("", "", ""))
    }
}
