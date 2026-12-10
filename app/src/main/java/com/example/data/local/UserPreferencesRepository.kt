package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CalculationMethod
import com.example.model.PrayerName
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_prefs")

data class UserPrefsState(
    val lastSurahNumber: Int = 1,
    val lastAyahNumber: Int = 1,
    val quranFontSizeSp: Float = 24f,
    val selectedReciterId: String = "fares_abbad",
    val tasbihHapticEnabled: Boolean = true,
    val tasbihLifetimeTotal: Long = 0L,
    val selectedCityId: String = "cairo",
    val useGpsLocation: Boolean = false,
    val gpsLat: Double = 30.0444,
    val gpsLon: Double = 31.2357,
    val gpsCityName: String = "القاهرة",
    val calculationMethod: CalculationMethod = CalculationMethod.EGYPT,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val adhanSoundEnabled: Boolean = true,
    val prePrayerReminderEnabled: Boolean = true,
    val prePrayerMinutes: Int = 10,
    val morningAdhkarReminderEnabled: Boolean = true,
    val morningAdhkarHour: Int = 6,
    val morningAdhkarMinute: Int = 0,
    val eveningAdhkarReminderEnabled: Boolean = true,
    val eveningAdhkarHour: Int = 16,
    val eveningAdhkarMinute: Int = 30,
    val prayerNotifications: Map<PrayerName, Boolean> = mapOf(
        PrayerName.FAJR to true,
        PrayerName.SUNRISE to false,
        PrayerName.DHUHR to true,
        PrayerName.ASR to true,
        PrayerName.MAGHRIB to true,
        PrayerName.ISHA to true
    )
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val QURAN_FONT_SIZE = floatPreferencesKey("quran_font_size")
        val RECITER_ID = stringPreferencesKey("reciter_id")
        val TASBIH_HAPTIC = booleanPreferencesKey("tasbih_haptic")
        val TASBIH_TOTAL = longPreferencesKey("tasbih_total")
        val CITY_ID = stringPreferencesKey("city_id")
        val USE_GPS = booleanPreferencesKey("use_gps")
        val GPS_LAT = doublePreferencesKey("gps_lat")
        val GPS_LON = doublePreferencesKey("gps_lon")
        val GPS_CITY_NAME = stringPreferencesKey("gps_city_name")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ADHAN_SOUND = booleanPreferencesKey("adhan_sound")
        val PRE_PRAYER_ENABLED = booleanPreferencesKey("pre_prayer_enabled")
        val PRE_PRAYER_MINUTES = intPreferencesKey("pre_prayer_minutes")
        val MORNING_ADHKAR_ENABLED = booleanPreferencesKey("morning_adhkar_enabled")
        val MORNING_ADHKAR_HOUR = intPreferencesKey("morning_adhkar_hour")
        val MORNING_ADHKAR_MINUTE = intPreferencesKey("morning_adhkar_minute")
        val EVENING_ADHKAR_ENABLED = booleanPreferencesKey("evening_adhkar_enabled")
        val EVENING_ADHKAR_HOUR = intPreferencesKey("evening_adhkar_hour")
        val EVENING_ADHKAR_MINUTE = intPreferencesKey("evening_adhkar_minute")
        val NOTIFY_FAJR = booleanPreferencesKey("notify_fajr")
        val NOTIFY_SUNRISE = booleanPreferencesKey("notify_sunrise")
        val NOTIFY_DHUHR = booleanPreferencesKey("notify_dhuhr")
        val NOTIFY_ASR = booleanPreferencesKey("notify_asr")
        val NOTIFY_MAGHRIB = booleanPreferencesKey("notify_maghrib")
        val NOTIFY_ISHA = booleanPreferencesKey("notify_isha")
    }

    val prefsFlow: Flow<UserPrefsState> = context.dataStore.data.map { prefs ->
        val method = prefs[Keys.CALC_METHOD]?.let { name ->
            CalculationMethod.entries.firstOrNull { it.name == name }
        } ?: CalculationMethod.EGYPT

        val theme = prefs[Keys.THEME_MODE]?.let { name ->
            AppThemeMode.entries.firstOrNull { it.name == name }
        } ?: AppThemeMode.SYSTEM

        UserPrefsState(
            lastSurahNumber = prefs[Keys.LAST_SURAH] ?: 1,
            lastAyahNumber = prefs[Keys.LAST_AYAH] ?: 1,
            quranFontSizeSp = prefs[Keys.QURAN_FONT_SIZE] ?: 24f,
            selectedReciterId = prefs[Keys.RECITER_ID] ?: "fares_abbad",
            tasbihHapticEnabled = prefs[Keys.TASBIH_HAPTIC] ?: true,
            tasbihLifetimeTotal = prefs[Keys.TASBIH_TOTAL] ?: 0L,
            selectedCityId = prefs[Keys.CITY_ID] ?: "cairo",
            useGpsLocation = prefs[Keys.USE_GPS] ?: false,
            gpsLat = prefs[Keys.GPS_LAT] ?: 30.0444,
            gpsLon = prefs[Keys.GPS_LON] ?: 31.2357,
            gpsCityName = prefs[Keys.GPS_CITY_NAME] ?: "موقعك الحالي",
            calculationMethod = method,
            themeMode = theme,
            adhanSoundEnabled = prefs[Keys.ADHAN_SOUND] ?: true,
            prePrayerReminderEnabled = prefs[Keys.PRE_PRAYER_ENABLED] ?: true,
            prePrayerMinutes = prefs[Keys.PRE_PRAYER_MINUTES] ?: 10,
            morningAdhkarReminderEnabled = prefs[Keys.MORNING_ADHKAR_ENABLED] ?: true,
            morningAdhkarHour = prefs[Keys.MORNING_ADHKAR_HOUR] ?: 6,
            morningAdhkarMinute = prefs[Keys.MORNING_ADHKAR_MINUTE] ?: 0,
            eveningAdhkarReminderEnabled = prefs[Keys.EVENING_ADHKAR_ENABLED] ?: true,
            eveningAdhkarHour = prefs[Keys.EVENING_ADHKAR_HOUR] ?: 16,
            eveningAdhkarMinute = prefs[Keys.EVENING_ADHKAR_MINUTE] ?: 30,
            prayerNotifications = mapOf(
                PrayerName.FAJR to (prefs[Keys.NOTIFY_FAJR] ?: true),
                PrayerName.SUNRISE to (prefs[Keys.NOTIFY_SUNRISE] ?: false),
                PrayerName.DHUHR to (prefs[Keys.NOTIFY_DHUHR] ?: true),
                PrayerName.ASR to (prefs[Keys.NOTIFY_ASR] ?: true),
                PrayerName.MAGHRIB to (prefs[Keys.NOTIFY_MAGHRIB] ?: true),
                PrayerName.ISHA to (prefs[Keys.NOTIFY_ISHA] ?: true)
            )
        )
    }

    suspend fun updateLastRead(surahNumber: Int, ayahNumber: Int) {
        context.dataStore.edit {
            it[Keys.LAST_SURAH] = surahNumber
            it[Keys.LAST_AYAH] = ayahNumber
        }
    }

    suspend fun updateQuranFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.QURAN_FONT_SIZE] = sizeSp.coerceIn(18f, 38f) }
    }

    suspend fun updateReciter(reciterId: String) {
        context.dataStore.edit { it[Keys.RECITER_ID] = reciterId }
    }

    suspend fun updateTasbihHaptic(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TASBIH_HAPTIC] = enabled }
    }

    suspend fun incrementTasbihLifetime(delta: Long = 1L) {
        context.dataStore.edit {
            val current = it[Keys.TASBIH_TOTAL] ?: 0L
            it[Keys.TASBIH_TOTAL] = current + delta
        }
    }

    suspend fun selectCity(cityId: String, method: CalculationMethod) {
        context.dataStore.edit {
            it[Keys.CITY_ID] = cityId
            it[Keys.USE_GPS] = false
            it[Keys.CALC_METHOD] = method.name
        }
    }

    suspend fun saveGpsLocation(lat: Double, lon: Double, cityName: String) {
        context.dataStore.edit {
            it[Keys.USE_GPS] = true
            it[Keys.GPS_LAT] = lat
            it[Keys.GPS_LON] = lon
            it[Keys.GPS_CITY_NAME] = cityName
        }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.dataStore.edit { it[Keys.CALC_METHOD] = method.name }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAdhanSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ADHAN_SOUND] = enabled }
    }

    suspend fun setPrePrayerReminder(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRE_PRAYER_ENABLED] = enabled }
    }

    suspend fun setPrePrayerMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.PRE_PRAYER_MINUTES] = minutes.coerceIn(5, 45) }
    }

    suspend fun setMorningAdhkarReminder(enabled: Boolean, hour: Int? = null, minute: Int? = null) {
        context.dataStore.edit {
            it[Keys.MORNING_ADHKAR_ENABLED] = enabled
            if (hour != null) it[Keys.MORNING_ADHKAR_HOUR] = hour.coerceIn(0, 23)
            if (minute != null) it[Keys.MORNING_ADHKAR_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setEveningAdhkarReminder(enabled: Boolean, hour: Int? = null, minute: Int? = null) {
        context.dataStore.edit {
            it[Keys.EVENING_ADHKAR_ENABLED] = enabled
            if (hour != null) it[Keys.EVENING_ADHKAR_HOUR] = hour.coerceIn(0, 23)
            if (minute != null) it[Keys.EVENING_ADHKAR_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setPrayerNotification(prayer: PrayerName, enabled: Boolean) {
        context.dataStore.edit {
            when (prayer) {
                PrayerName.FAJR -> it[Keys.NOTIFY_FAJR] = enabled
                PrayerName.SUNRISE -> it[Keys.NOTIFY_SUNRISE] = enabled
                PrayerName.DHUHR -> it[Keys.NOTIFY_DHUHR] = enabled
                PrayerName.ASR -> it[Keys.NOTIFY_ASR] = enabled
                PrayerName.MAGHRIB -> it[Keys.NOTIFY_MAGHRIB] = enabled
                PrayerName.ISHA -> it[Keys.NOTIFY_ISHA] = enabled
            }
        }
    }
}
