package com.example.model

enum class DhikrCategory(val titleAr: String, val subtitleAr: String) {
    MORNING("أذكار الصباح", "تُقال من طلوع الفجر حتى الزوال"),
    EVENING("أذكار المساء", "تُقال من بعد العصر حتى منتصف الليل"),
    AFTER_PRAYER("أذكار بعد الصلاة", "ما يُقال عقب السلام من الفريضة"),
    SLEEP("أذكار النوم", "تحصين المسلم قبل المنام")
}

data class DhikrItem(
    val id: String,
    val category: DhikrCategory,
    val title: String,
    val text: String,
    val virtue: String,
    val targetCount: Int
)

data class DeceasedDua(
    val id: String,
    val title: String,
    val text: String,
    val source: String,
    val isQuranic: Boolean = false
)

enum class PrayerName(val titleAr: String) {
    FAJR("الفجر"),
    SUNRISE("الشروق"),
    DHUHR("الظهر"),
    ASR("العصر"),
    MAGHRIB("المغرب"),
    ISHA("العشاء")
}

data class PrayerTimeEntry(
    val prayer: PrayerName,
    val hour: Int,
    val minute: Int,
    val isNext: Boolean = false,
    val notificationEnabled: Boolean = true
) {
    val formatted12h: String
        get() {
            val suffix = if (hour < 12) "ص" else "م"
            val h12 = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }
            val mm = minute.toString().padStart(2, '0')
            return "$h12:$mm $suffix"
        }
}

enum class CalculationMethod(
    val titleAr: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaIntervalMinutes: Int? = null
) {
    EGYPT("الهيئة المصرية العامة للمساحة", 19.5, 17.5),
    UMM_AL_QURA("أم القرى — مكة المكرمة", 18.5, null, 90),
    MWL("رابطة العالم الإسلامي", 18.0, 17.0),
    ISNA("الجمعية الإسلامية بأمريكا الشمالية", 15.0, 15.0),
    KARACHI("جامعة العلوم الإسلامية بكراتشي", 18.0, 18.0)
}

data class CityLocation(
    val id: String,
    val nameAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val defaultMethod: CalculationMethod
)

data class DayPrayerSchedule(
    val cityNameAr: String,
    val hijriDateAr: String,
    val gregorianDateAr: String,
    val entries: List<PrayerTimeEntry>,
    val nextPrayer: PrayerTimeEntry?,
    val remainingMillis: Long
)
