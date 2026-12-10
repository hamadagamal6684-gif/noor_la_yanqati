package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserPrefsState
import com.example.data.staticdata.CitiesData
import com.example.model.CalculationMethod
import com.example.model.CityLocation
import com.example.model.DayPrayerSchedule
import com.example.model.PrayerName
import com.example.notifications.PrayerNotificationHelper
import com.example.prayer.LocationHelper
import com.example.prayer.PrayerTimeCalculator
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.TimeZone

class PrayerViewModel(
    private val appContext: Context,
    private val prefsRepo: UserPreferencesRepository
) : ViewModel() {

    val prefs: StateFlow<UserPrefsState> = prefsRepo.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPrefsState())

    private val _tickerMillis = MutableStateFlow(System.currentTimeMillis())
    private val _isFetchingLocation = MutableStateFlow(false)
    val isFetchingLocation: StateFlow<Boolean> = _isFetchingLocation.asStateFlow()

    private val _locationMessage = MutableStateFlow<String?>(null)
    val locationMessage: StateFlow<String?> = _locationMessage.asStateFlow()

    val schedule: StateFlow<DayPrayerSchedule> = combine(prefs, _tickerMillis) { p, now ->
        calculateScheduleForPrefs(p, now)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        calculateScheduleForPrefs(UserPrefsState(), System.currentTimeMillis())
    )

    init {
        viewModelScope.launch {
            val initialPrefs = prefsRepo.prefsFlow.first()
            val initialSchedule = calculateScheduleForPrefs(initialPrefs, System.currentTimeMillis())
            PrayerNotificationHelper.scheduleAllAlarms(appContext, initialSchedule.entries, initialPrefs)
        }
        viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                _tickerMillis.value = System.currentTimeMillis()
            }
        }
    }

    private fun calculateScheduleForPrefs(p: UserPrefsState, now: Long): DayPrayerSchedule {
        val city = CitiesData.cities.firstOrNull { it.id == p.selectedCityId } ?: CitiesData.defaultCity
        val lat = if (p.useGpsLocation) p.gpsLat else city.latitude
        val lon = if (p.useGpsLocation) p.gpsLon else city.longitude
        val tzId = if (p.useGpsLocation) TimeZone.getDefault().id else city.timeZoneId
        val cityName = if (p.useGpsLocation) p.gpsCityName else "${city.nameAr}، ${city.countryAr}"

        return PrayerTimeCalculator.calculateSchedule(
            cityNameAr = cityName,
            latitude = lat,
            longitude = lon,
            timeZoneId = tzId,
            method = p.calculationMethod,
            notificationFlags = p.prayerNotifications,
            nowMillis = now
        )
    }

    fun selectCity(city: CityLocation) {
        viewModelScope.launch {
            prefsRepo.selectCity(city.id, city.defaultMethod)
            _locationMessage.value = "تم تحديث المواقيت لمدينة ${city.nameAr}"
            rescheduleAlarms()
        }
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch {
            prefsRepo.setCalculationMethod(method)
            rescheduleAlarms()
        }
    }

    fun detectGpsLocation() {
        viewModelScope.launch {
            _isFetchingLocation.value = true
            _locationMessage.value = null
            val resolved = LocationHelper.fetchCurrentLocation(appContext)
            if (resolved != null) {
                prefsRepo.saveGpsLocation(resolved.latitude, resolved.longitude, resolved.cityNameAr)
                _locationMessage.value = "تم تحديد الموقع: ${resolved.cityNameAr}"
                rescheduleAlarms()
            } else {
                _locationMessage.value = "تعذر تحديد الموقع حاليًا. يمكنك اختيار المدينة يدويًا من القائمة."
            }
            _isFetchingLocation.value = false
        }
    }

    fun togglePrayerNotification(prayer: PrayerName, enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setPrayerNotification(prayer, enabled)
            rescheduleAlarms()
        }
    }

    fun setAdhanSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setAdhanSoundEnabled(enabled)
            rescheduleAlarms()
        }
    }

    fun setPrePrayerReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setPrePrayerReminder(enabled)
            rescheduleAlarms()
        }
    }

    fun setPrePrayerMinutes(minutes: Int) {
        viewModelScope.launch {
            prefsRepo.setPrePrayerMinutes(minutes)
            rescheduleAlarms()
        }
    }

    fun setMorningAdhkarReminder(enabled: Boolean, hour: Int? = null, minute: Int? = null) {
        viewModelScope.launch {
            prefsRepo.setMorningAdhkarReminder(enabled, hour, minute)
            rescheduleAlarms()
        }
    }

    fun setEveningAdhkarReminder(enabled: Boolean, hour: Int? = null, minute: Int? = null) {
        viewModelScope.launch {
            prefsRepo.setEveningAdhkarReminder(enabled, hour, minute)
            rescheduleAlarms()
        }
    }

    fun rescheduleAlarms() {
        viewModelScope.launch {
            val latestPrefs = prefsRepo.prefsFlow.first()
            val latestSchedule = calculateScheduleForPrefs(latestPrefs, System.currentTimeMillis())
            PrayerNotificationHelper.scheduleAllAlarms(appContext, latestSchedule.entries, latestPrefs)
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            prefsRepo.setThemeMode(mode)
        }
    }

    fun clearLocationMessage() {
        _locationMessage.value = null
    }

    class Factory(
        private val appContext: Context,
        private val prefsRepo: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PrayerViewModel(appContext, prefsRepo) as T
        }
    }
}
