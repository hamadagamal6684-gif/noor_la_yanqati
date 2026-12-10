package com.example.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.QuranAudioState
import com.example.data.local.UserPrefsState
import com.example.data.repository.QuranRepository
import com.example.data.staticdata.CitiesData
import com.example.model.CalculationMethod
import com.example.model.CityLocation
import com.example.model.DayPrayerSchedule
import com.example.model.PrayerName
import com.example.notifications.PrayerNotificationHelper
import com.example.prayer.LocationHelper
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMidnight
import com.example.ui.theme.GoldLuminous

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesScreen(
    schedule: DayPrayerSchedule,
    prefs: UserPrefsState,
    audioState: QuranAudioState,
    isFetchingLocation: Boolean,
    locationMessage: String?,
    onSelectCity: (CityLocation) -> Unit,
    onSelectMethod: (CalculationMethod) -> Unit,
    onDetectGpsLocation: () -> Unit,
    onTogglePrayerNotification: (PrayerName, Boolean) -> Unit,
    onToggleAdhanSound: (Boolean) -> Unit,
    onTestAdhanSound: () -> Unit,
    onTogglePrePrayerReminder: (Boolean) -> Unit,
    onSelectPrePrayerMinutes: (Int) -> Unit,
    onSetMorningAdhkarReminder: (Boolean, Int?, Int?) -> Unit,
    onSetEveningAdhkarReminder: (Boolean, Int?, Int?) -> Unit,
    onRescheduleNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCitySheet by remember { mutableStateOf(false) }
    var showMethodSheet by remember { mutableStateOf(false) }
    var hasNotifPermission by remember {
        mutableStateOf(PrayerNotificationHelper.hasNotificationPermission(context))
    }

    val isTestingAdhan = audioState.activeTrackId == "bundled_adhan" && audioState.isPlaying

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onDetectGpsLocation()
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            onRescheduleNotifications()
        }
    }

    fun requestNotifPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Countdown Card
            item {
                val next = schedule.nextPrayer
                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(EmeraldMidnight, EmeraldDeep)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = schedule.cityNameAr,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = GoldLuminous
                                )
                                Surface(
                                    color = Color.White.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = schedule.hijriDateAr,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = schedule.gregorianDateAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.78f)
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            if (next != null) {
                                Text(
                                    text = "الصلاة القادمة: ${next.prayer.titleAr} (${next.formatted12h})",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 21.sp),
                                    color = Color.White
                                )
                                Text(
                                    text = "المتبقي على الأذان: ${formatCountdown(schedule.remainingMillis)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GoldLuminous
                                )
                            }
                        }
                    }
                }
            }

            // Location & Calculation Controls
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    if (LocationHelper.hasCoarseLocationPermission(context)) {
                                        onDetectGpsLocation()
                                    } else {
                                        locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                    }
                                },
                                enabled = !isFetchingLocation,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("prayer_gps_button")
                            ) {
                                if (isFetchingLocation) {
                                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                } else {
                                    Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تحديد موقعي")
                            }

                            OutlinedButton(
                                onClick = { showCitySheet = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("prayer_city_button")
                            ) {
                                Icon(Icons.Rounded.LocationCity, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("اختيار مدينة")
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showMethodSheet = true }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("طريقة الحساب الفلكي", style = MaterialTheme.typography.labelLarge)
                                    Text(
                                        text = prefs.calculationMethod.titleAr,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "تغيير",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        locationMessage?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Notification Permission Prompt on Android 13+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "فعّل إشعارات التطبيق لاستلام الأذان وتنبيهات قبل الصلاة والأذكار.",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Button(
                                onClick = {
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                modifier = Modifier.testTag("prayer_enable_notif_perm")
                            ) {
                                Text("تفعيل")
                            }
                        }
                    }
                }
            }

            // Adhan & Pre-Prayer Reminder Settings Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "الأذان والتذكير قبل الصلاة",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Adhan toggle + test sound button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("رفع الأذان وقت الصلاة", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "صوت الأذان الكامل دون إنترنت",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = prefs.adhanSoundEnabled,
                                onCheckedChange = {
                                    requestNotifPermissionIfNeeded()
                                    onToggleAdhanSound(it)
                                },
                                modifier = Modifier.testTag("adhan_sound_switch")
                            )
                        }

                        OutlinedButton(
                            onClick = onTestAdhanSound,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("test_adhan_button")
                        ) {
                            Icon(
                                imageVector = if (isTestingAdhan) Icons.Rounded.PauseCircle else Icons.Rounded.PlayCircle,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isTestingAdhan) "إيقاف صوت الأذان" else "تجربة صوت الأذان")
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                        // Pre-prayer reminder toggle + offset chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.Alarm, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("تذكير قبل الصلاة", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "قبل الأذان بـ ${QuranRepository.toArabicDigits(prefs.prePrayerMinutes)} دقيقة",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = prefs.prePrayerReminderEnabled,
                                onCheckedChange = {
                                    requestNotifPermissionIfNeeded()
                                    onTogglePrePrayerReminder(it)
                                },
                                modifier = Modifier.testTag("pre_prayer_switch")
                            )
                        }

                        if (prefs.prePrayerReminderEnabled) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf(5, 10, 15, 20, 30)) { mins ->
                                    FilterChip(
                                        selected = prefs.prePrayerMinutes == mins,
                                        onClick = { onSelectPrePrayerMinutes(mins) },
                                        label = { Text("قبل ${QuranRepository.toArabicDigits(mins)} د") },
                                        modifier = Modifier.testTag("pre_prayer_chip_$mins")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Daily Morning & Evening Adhkar Reminders Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "التنبيهات اليومية للأذكار",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Morning Adhkar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("تذكير أذكار الصباح", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "يوميًا الساعة ${formatArabicHourMinute(prefs.morningAdhkarHour, prefs.morningAdhkarMinute)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.clickable {
                                            TimePickerDialog(
                                                context,
                                                { _, h, m -> onSetMorningAdhkarReminder(true, h, m) },
                                                prefs.morningAdhkarHour,
                                                prefs.morningAdhkarMinute,
                                                false
                                            ).show()
                                        }
                                    )
                                }
                            }
                            Switch(
                                checked = prefs.morningAdhkarReminderEnabled,
                                onCheckedChange = {
                                    requestNotifPermissionIfNeeded()
                                    onSetMorningAdhkarReminder(it, null, null)
                                },
                                modifier = Modifier.testTag("morning_adhkar_notif_switch")
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                        // Evening Adhkar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("تذكير أذكار المساء", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "يوميًا الساعة ${formatArabicHourMinute(prefs.eveningAdhkarHour, prefs.eveningAdhkarMinute)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.clickable {
                                            TimePickerDialog(
                                                context,
                                                { _, h, m -> onSetEveningAdhkarReminder(true, h, m) },
                                                prefs.eveningAdhkarHour,
                                                prefs.eveningAdhkarMinute,
                                                false
                                            ).show()
                                        }
                                    )
                                }
                            }
                            Switch(
                                checked = prefs.eveningAdhkarReminderEnabled,
                                onCheckedChange = {
                                    requestNotifPermissionIfNeeded()
                                    onSetEveningAdhkarReminder(it, null, null)
                                },
                                modifier = Modifier.testTag("evening_adhkar_notif_switch")
                            )
                        }
                    }
                }
            }

            // Prayer Times Rows
            items(schedule.entries, key = { it.prayer.name }) { entry ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (entry.isNext) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (entry.isNext) 3.dp else 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (entry.notificationEnabled) {
                                    Icons.Rounded.NotificationsActive
                                } else {
                                    Icons.Rounded.NotificationsOff
                                },
                                contentDescription = null,
                                tint = if (entry.isNext) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = entry.prayer.titleAr,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (entry.isNext) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                if (entry.isNext) {
                                    Text(
                                        text = "الصلاة القادمة",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = entry.formatted12h,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = entry.notificationEnabled,
                                onCheckedChange = { enabled ->
                                    if (enabled) requestNotifPermissionIfNeeded()
                                    onTogglePrayerNotification(entry.prayer, enabled)
                                },
                                modifier = Modifier.testTag("prayer_notif_switch_${entry.prayer.name}")
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCitySheet) {
        ModalBottomSheet(onDismissRequest = { showCitySheet = false }) {
            Text(
                text = "اختر المدينة (يعمل دون إنترنت)",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(CitiesData.cities, key = { it.id }) { city ->
                    Card(
                        onClick = {
                            onSelectCity(city)
                            showCitySheet = false
                        },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(city.nameAr, style = MaterialTheme.typography.titleMedium)
                            Text(city.countryAr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showMethodSheet) {
        ModalBottomSheet(onDismissRequest = { showMethodSheet = false }) {
            Text(
                text = "اختر طريقة الحساب الفلكي",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CalculationMethod.entries.forEach { method ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectMethod(method)
                                showMethodSheet = false
                            }
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = method == prefs.calculationMethod,
                            onClick = {
                                onSelectMethod(method)
                                showMethodSheet = false
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(method.titleAr, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

fun formatArabicHourMinute(hour: Int, minute: Int): String {
    val suffix = if (hour < 12) "ص" else "م"
    val h12 = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    val hStr = QuranRepository.toArabicDigits(h12)
    val mStr = QuranRepository.toArabicDigits(minute).padStart(2, '٠')
    return "$hStr:$mStr $suffix"
}
