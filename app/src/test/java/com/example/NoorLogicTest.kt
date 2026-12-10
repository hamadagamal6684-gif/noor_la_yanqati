package com.example

import com.example.data.repository.QuranRepository
import com.example.data.staticdata.AdhkarData
import com.example.data.staticdata.DeceasedDuasData
import com.example.model.CalculationMethod
import com.example.model.DhikrCategory
import com.example.model.PrayerName
import com.example.prayer.PrayerTimeCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class NoorLogicTest {

    @Test
    fun cairoPrayerTimesAreChronological() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Africa/Cairo")).apply {
            set(2026, Calendar.MAY, 15, 10, 0, 0)
        }
        val schedule = PrayerTimeCalculator.calculateSchedule(
            cityNameAr = "القاهرة",
            latitude = 30.0444,
            longitude = 31.2357,
            timeZoneId = "Africa/Cairo",
            method = CalculationMethod.EGYPT,
            notificationFlags = PrayerName.entries.associateWith { true },
            nowMillis = cal.timeInMillis
        )
        assertEquals(6, schedule.entries.size)
        val minutes = schedule.entries.map { it.hour * 60 + it.minute }
        for (i in 0 until minutes.lastIndex) {
            assertTrue("Prayer $i should be before ${i + 1}", minutes[i] < minutes[i + 1])
        }
        assertEquals(PrayerName.DHUHR, schedule.nextPrayer?.prayer)
        assertTrue(schedule.hijriDateAr.contains("هـ"))
    }

    @Test
    fun arabicNormalizationAndDigitsWork() {
        assertEquals("الحمد لله", QuranRepository.normalizeArabic("الْحَمْدُ لِلَّهِ"))
        assertEquals("١١٤", QuranRepository.toArabicDigits(114))
    }

    @Test
    fun adhkarAndDedicationPresent() {
        DhikrCategory.entries.forEach { cat ->
            assertTrue(AdhkarData.byCategory(cat).isNotEmpty())
        }
        assertTrue(DeceasedDuasData.duas.any { it.text.contains("عُمَرَ رَمَضَانَ") })
        assertTrue(DeceasedDuasData.duas.any { it.text.contains("عَمْرٍو الْجَوْهَرِيِّ") })
    }
}
