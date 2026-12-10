package com.example.prayer

import android.icu.util.IslamicCalendar
import android.os.Build
import com.example.model.CalculationMethod
import com.example.model.DayPrayerSchedule
import com.example.model.PrayerName
import com.example.model.PrayerTimeEntry
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

    private val arabicMonths = arrayOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val hijriMonths = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val arabicWeekdays = mapOf(
        Calendar.SATURDAY to "السبت",
        Calendar.SUNDAY to "الأحد",
        Calendar.MONDAY to "الإثنين",
        Calendar.TUESDAY to "الثلاثاء",
        Calendar.WEDNESDAY to "الأربعاء",
        Calendar.THURSDAY to "الخميس",
        Calendar.FRIDAY to "الجمعة"
    )

    fun calculateSchedule(
        cityNameAr: String,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        method: CalculationMethod,
        notificationFlags: Map<PrayerName, Boolean>,
        nowMillis: Long = System.currentTimeMillis()
    ): DayPrayerSchedule {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzHours = tz.getOffset(nowMillis) / 3600000.0

        val rawTimes = computeRawPrayerHours(year, month, day, latitude, longitude, tzHours, method)
        val nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

        val entriesWithoutNext = rawTimes.map { (prayer, decimalHour) ->
            val totalMin = Math.round(decimalHour * 60.0).toInt().coerceIn(0, 23 * 60 + 59)
            PrayerTimeEntry(
                prayer = prayer,
                hour = totalMin / 60,
                minute = totalMin % 60,
                isNext = false,
                notificationEnabled = notificationFlags[prayer] ?: true
            )
        }

        val nextEntryToday = entriesWithoutNext.firstOrNull { (it.hour * 60 + it.minute) > nowMinutes }
        val nextPrayerEntry = nextEntryToday ?: entriesWithoutNext.first()

        val remainingMillis = if (nextEntryToday != null) {
            val targetCal = (cal.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, nextEntryToday.hour)
                set(Calendar.MINUTE, nextEntryToday.minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            (targetCal.timeInMillis - nowMillis).coerceAtLeast(0L)
        } else {
            val tomorrow = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
            val tomorrowRaw = computeRawPrayerHours(
                tomorrow.get(Calendar.YEAR),
                tomorrow.get(Calendar.MONTH) + 1,
                tomorrow.get(Calendar.DAY_OF_MONTH),
                latitude,
                longitude,
                tzHours,
                method
            )
            val fajrTomorrowMin = Math.round(tomorrowRaw.first().second * 60.0).toInt()
            tomorrow.set(Calendar.HOUR_OF_DAY, fajrTomorrowMin / 60)
            tomorrow.set(Calendar.MINUTE, fajrTomorrowMin % 60)
            tomorrow.set(Calendar.SECOND, 0)
            tomorrow.set(Calendar.MILLISECOND, 0)
            (tomorrow.timeInMillis - nowMillis).coerceAtLeast(0L)
        }

        val entries = entriesWithoutNext.map { entry ->
            entry.copy(isNext = entry.prayer == nextPrayerEntry.prayer)
        }

        val weekday = arabicWeekdays[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
        val gregorianDateAr = "$weekday $day ${arabicMonths[month - 1]} $year"
        val hijriDateAr = formatHijriDate(cal)

        return DayPrayerSchedule(
            cityNameAr = cityNameAr,
            hijriDateAr = hijriDateAr,
            gregorianDateAr = gregorianDateAr,
            entries = entries,
            nextPrayer = nextPrayerEntry,
            remainingMillis = remainingMillis
        )
    }

    private fun computeRawPrayerHours(
        year: Int,
        month: Int,
        day: Int,
        lat: Double,
        lon: Double,
        timeZoneHours: Double,
        method: CalculationMethod
    ): List<Pair<PrayerName, Double>> {
        val jd = julianDay(year, month, day) - lon / (15.0 * 24.0)
        val (decl, eqt) = sunPosition(jd + 0.5)

        val dhuhr = fixHour(12.0 + timeZoneHours - lon / 15.0 - eqt)
        val sunrise = dhuhr - hourAngle(0.833, lat, decl) / 15.0
        val sunset = dhuhr + hourAngle(0.833, lat, decl) / 15.0
        val fajr = dhuhr - hourAngle(method.fajrAngle, lat, decl) / 15.0
        val asr = dhuhr + asrHourAngle(1.0, lat, decl) / 15.0
        val maghrib = sunset
        val isha = if (method.ishaIntervalMinutes != null) {
            maghrib + method.ishaIntervalMinutes / 60.0
        } else {
            dhuhr + hourAngle(method.ishaAngle ?: 17.5, lat, decl) / 15.0
        }

        return listOf(
            PrayerName.FAJR to fixHour(fajr),
            PrayerName.SUNRISE to fixHour(sunrise),
            PrayerName.DHUHR to fixHour(dhuhr),
            PrayerName.ASR to fixHour(asr),
            PrayerName.MAGHRIB to fixHour(maghrib),
            PrayerName.ISHA to fixHour(isha)
        )
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = datan2(dcos(e) * dsin(l), dcos(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = dasin(dsin(e) * dsin(l))
        return decl to eqt
    }

    private fun hourAngle(angle: Double, lat: Double, decl: Double): Double {
        val term = (-dsin(angle) - dsin(lat) * dsin(decl)) / (dcos(lat) * dcos(decl))
        return dacos(term.coerceIn(-1.0, 1.0))
    }

    private fun asrHourAngle(factor: Double, lat: Double, decl: Double): Double {
        val angle = -datan(1.0 / (factor + dtan(kotlin.math.abs(lat - decl))))
        return hourAngle(angle, lat, decl)
    }

    private fun formatHijriDate(gregorian: Calendar): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                val hijri = IslamicCalendar().apply {
                    calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
                    timeInMillis = gregorian.timeInMillis
                }
                val hDay = hijri.get(android.icu.util.Calendar.DAY_OF_MONTH)
                val hMonth = hijri.get(android.icu.util.Calendar.MONTH).coerceIn(0, 11)
                val hYear = hijri.get(android.icu.util.Calendar.YEAR)
                return "$hDay ${hijriMonths[hMonth]} $hYear هـ"
            } catch (_: Throwable) {
                // Fallback to tabular calculation below
            }
        }
        val jd = julianDay(
            gregorian.get(Calendar.YEAR),
            gregorian.get(Calendar.MONTH) + 1,
            gregorian.get(Calendar.DAY_OF_MONTH)
        ).toInt() + 1
        val l = jd - 1948440 + 10632
        val n = (l - 1) / 10631
        val l2 = l - 10631 * n + 354
        val j = ((10985 - l2) / 5316) * ((50 * l2) / 17719) + (l2 / 5670) * ((43 * l2) / 15238)
        val l3 = l2 - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val hMonth = ((24 * l3) / 709).coerceIn(1, 12)
        val hDay = l3 - (709 * hMonth) / 24
        val hYear = 30 * n + j - 30
        return "$hDay ${hijriMonths[hMonth - 1]} $hYear هـ"
    }

    private fun dsin(d: Double) = sin(d * PI / 180.0)
    private fun dcos(d: Double) = cos(d * PI / 180.0)
    private fun dtan(d: Double) = tan(d * PI / 180.0)
    private fun dasin(x: Double) = asin(x) * 180.0 / PI
    private fun dacos(x: Double) = acos(x) * 180.0 / PI
    private fun datan(x: Double) = atan(x) * 180.0 / PI
    private fun datan2(y: Double, x: Double) = atan2(y, x) * 180.0 / PI
    private fun fixAngle(a: Double): Double {
        var r = a % 360.0
        if (r < 0) r += 360.0
        return r
    }
    private fun fixHour(h: Double): Double {
        var r = h % 24.0
        if (r < 0) r += 24.0
        return r
    }
}
