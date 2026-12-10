package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserPrefsState
import com.example.data.repository.QuranRepository
import com.example.data.staticdata.CitiesData
import com.example.model.DhikrCategory
import com.example.model.PrayerName
import com.example.model.PrayerTimeEntry
import com.example.prayer.PrayerTimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

object PrayerNotificationHelper {

    const val CHANNEL_ID_ADHAN = "noor_adhan_alerts_v1"
    const val CHANNEL_ID_REMINDER = "noor_prayer_reminders_v1"
    const val CHANNEL_ID_ADHKAR = "noor_adhkar_daily_v1"

    const val EXTRA_ALARM_TYPE = "extra_alarm_type"
    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_PRAYER_TIME = "extra_prayer_time"
    const val EXTRA_PRE_MINUTES = "extra_pre_minutes"
    const val EXTRA_ADHKAR_CATEGORY = "extra_adhkar_category"
    const val EXTRA_NAV_ROUTE = "extra_nav_route"

    const val TYPE_ADHAN = "adhan"
    const val TYPE_PRE_PRAYER = "pre_prayer"
    const val TYPE_ADHKAR = "adhkar"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val adhanSoundUri = Uri.parse("android.resource://${context.packageName}/${R.raw.adhan}")
            val adhanAudioAttr = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()

            val adhanChannel = NotificationChannel(
                CHANNEL_ID_ADHAN,
                "الأذان وقت الصلاة",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "رفع الأذان عند دخول وقت كل صلاة"
                setSound(adhanSoundUri, adhanAudioAttr)
                enableVibration(true)
            }

            val reminderChannel = NotificationChannel(
                CHANNEL_ID_REMINDER,
                "التذكير قبل الصلاة",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تذكير قبل دخول وقت الصلاة بعدة دقائق"
                enableVibration(true)
            }

            val adhkarChannel = NotificationChannel(
                CHANNEL_ID_ADHKAR,
                "أذكار الصباح والمساء",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "تذكير يومي بأذكار الصباح والمساء"
            }

            nm.createNotificationChannel(adhanChannel)
            nm.createNotificationChannel(reminderChannel)
            nm.createNotificationChannel(adhkarChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun scheduleAllAlarms(
        context: Context,
        entries: List<PrayerTimeEntry>,
        prefs: UserPrefsState
    ) {
        ensureChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = Calendar.getInstance()

        // 1. Prayer-time Adhan + Pre-prayer alarms
        entries.forEachIndexed { idx, entry ->
            val adhanIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra(EXTRA_ALARM_TYPE, TYPE_ADHAN)
                putExtra(EXTRA_PRAYER_NAME, entry.prayer.titleAr)
                putExtra(EXTRA_PRAYER_TIME, entry.formatted12h)
            }
            val adhanPending = PendingIntent.getBroadcast(
                context,
                200 + idx,
                adhanIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val preIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra(EXTRA_ALARM_TYPE, TYPE_PRE_PRAYER)
                putExtra(EXTRA_PRAYER_NAME, entry.prayer.titleAr)
                putExtra(EXTRA_PRAYER_TIME, entry.formatted12h)
                putExtra(EXTRA_PRE_MINUTES, prefs.prePrayerMinutes)
            }
            val prePending = PendingIntent.getBroadcast(
                context,
                300 + idx,
                preIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (!entry.notificationEnabled) {
                alarmManager.cancel(adhanPending)
                alarmManager.cancel(prePending)
                return@forEachIndexed
            }

            val prayerTarget = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, entry.hour)
                set(Calendar.MINUTE, entry.minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= now.timeInMillis) {
                    add(Calendar.DAY_OF_MONTH, 1)
                }
            }

            scheduleIdleAlarm(alarmManager, prayerTarget.timeInMillis, adhanPending)

            // Pre-prayer reminder (for the 5 obligatory prayers)
            if (prefs.prePrayerReminderEnabled && entry.prayer != PrayerName.SUNRISE) {
                val preTarget = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, entry.hour)
                    set(Calendar.MINUTE, entry.minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    add(Calendar.MINUTE, -prefs.prePrayerMinutes)
                    if (timeInMillis <= now.timeInMillis) {
                        add(Calendar.DAY_OF_MONTH, 1)
                    }
                }
                scheduleIdleAlarm(alarmManager, preTarget.timeInMillis, prePending)
            } else {
                alarmManager.cancel(prePending)
            }
        }

        // 2. Morning Adhkar Daily Reminder
        scheduleDailyAdhkarAlarm(
            context = context,
            alarmManager = alarmManager,
            requestCode = 401,
            enabled = prefs.morningAdhkarReminderEnabled,
            hour = prefs.morningAdhkarHour,
            minute = prefs.morningAdhkarMinute,
            category = DhikrCategory.MORNING,
            now = now
        )

        // 3. Evening Adhkar Daily Reminder
        scheduleDailyAdhkarAlarm(
            context = context,
            alarmManager = alarmManager,
            requestCode = 402,
            enabled = prefs.eveningAdhkarReminderEnabled,
            hour = prefs.eveningAdhkarHour,
            minute = prefs.eveningAdhkarMinute,
            category = DhikrCategory.EVENING,
            now = now
        )
    }

    private fun scheduleDailyAdhkarAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        enabled: Boolean,
        hour: Int,
        minute: Int,
        category: DhikrCategory,
        now: Calendar
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_TYPE, TYPE_ADHKAR)
            putExtra(EXTRA_ADHKAR_CATEGORY, category.name)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (!enabled) {
            alarmManager.cancel(pending)
            return
        }
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }
        scheduleIdleAlarm(alarmManager, target.timeInMillis, pending)
    }

    private fun scheduleIdleAlarm(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } catch (_: SecurityException) {
            // Gracefully ignore if OS denies background alarm scheduling
        }
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        PrayerNotificationHelper.ensureChannels(context)
        if (!PrayerNotificationHelper.hasNotificationPermission(context)) return

        val prefsRepo = UserPreferencesRepository(context)
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = prefsRepo.prefsFlow.first()
                val alarmType = intent.getStringExtra(PrayerNotificationHelper.EXTRA_ALARM_TYPE)
                    ?: PrayerNotificationHelper.TYPE_ADHAN

                when (alarmType) {
                    PrayerNotificationHelper.TYPE_ADHKAR -> {
                        val catName = intent.getStringExtra(PrayerNotificationHelper.EXTRA_ADHKAR_CATEGORY)
                            ?: DhikrCategory.MORNING.name
                        val isMorning = catName == DhikrCategory.MORNING.name
                        val title = if (isMorning) "تذكير أذكار الصباح" else "تذكير أذكار المساء"
                        val body = if (isMorning) {
                            "ابدأ يومك بحصن المسلم وأذكار الصباح — صدقة جارية عن عمر رمضان وعمرو الجوهري"
                        } else {
                            "حافظ على أذكار المساء بقلب مطمئن — ولا تنسَ عمر رمضان وعمرو الجوهري من دعائك"
                        }

                        val openIntent = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            putExtra(PrayerNotificationHelper.EXTRA_NAV_ROUTE, "adhkar")
                            putExtra(PrayerNotificationHelper.EXTRA_ADHKAR_CATEGORY, catName)
                        }
                        val contentPending = PendingIntent.getActivity(
                            context,
                            if (isMorning) 501 else 502,
                            openIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )

                        val notif = NotificationCompat.Builder(context, PrayerNotificationHelper.CHANNEL_ID_ADHKAR)
                            .setSmallIcon(R.mipmap.ic_launcher_round)
                            .setContentTitle(title)
                            .setContentText(body)
                            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                            .setAutoCancel(true)
                            .setContentIntent(contentPending)
                            .build()
                        NotificationManagerCompat.from(context).notify(if (isMorning) 601 else 602, notif)
                    }

                    PrayerNotificationHelper.TYPE_PRE_PRAYER -> {
                        val prayerName = intent.getStringExtra(PrayerNotificationHelper.EXTRA_PRAYER_NAME) ?: "الصلاة"
                        val prayerTime = intent.getStringExtra(PrayerNotificationHelper.EXTRA_PRAYER_TIME) ?: ""
                        val mins = intent.getIntExtra(PrayerNotificationHelper.EXTRA_PRE_MINUTES, prefs.prePrayerMinutes)
                        val title = "اقترب موعد صلاة $prayerName"
                        val body = "متبقي ${QuranRepository.toArabicDigits(mins)} دقيقة على أذان $prayerName ($prayerTime) — استعد للصلاة"

                        val openIntent = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            putExtra(PrayerNotificationHelper.EXTRA_NAV_ROUTE, "prayer_times")
                        }
                        val contentPending = PendingIntent.getActivity(
                            context,
                            503,
                            openIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )

                        val notif = NotificationCompat.Builder(context, PrayerNotificationHelper.CHANNEL_ID_REMINDER)
                            .setSmallIcon(R.mipmap.ic_launcher_round)
                            .setContentTitle(title)
                            .setContentText(body)
                            .setPriority(NotificationCompat.PRIORITY_HIGH)
                            .setAutoCancel(true)
                            .setContentIntent(contentPending)
                            .build()
                        NotificationManagerCompat.from(context).notify(("pre_$prayerName").hashCode(), notif)
                    }

                    else -> {
                        val prayerName = intent.getStringExtra(PrayerNotificationHelper.EXTRA_PRAYER_NAME) ?: "الصلاة"
                        val prayerTime = intent.getStringExtra(PrayerNotificationHelper.EXTRA_PRAYER_TIME) ?: ""
                        val channelId = if (prefs.adhanSoundEnabled) {
                            PrayerNotificationHelper.CHANNEL_ID_ADHAN
                        } else {
                            PrayerNotificationHelper.CHANNEL_ID_REMINDER
                        }
                        val title = "حيّ على الصلاة — حان موعد $prayerName"
                        val body = "التوقيت: $prayerTime — لا تنسَ عمر رمضان وعمرو الجوهري من دعائك"

                        val openIntent = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            putExtra(PrayerNotificationHelper.EXTRA_NAV_ROUTE, "prayer_times")
                        }
                        val contentPending = PendingIntent.getActivity(
                            context,
                            504,
                            openIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )

                        val notifBuilder = NotificationCompat.Builder(context, channelId)
                            .setSmallIcon(R.mipmap.ic_launcher_round)
                            .setContentTitle(title)
                            .setContentText(body)
                            .setPriority(NotificationCompat.PRIORITY_HIGH)
                            .setAutoCancel(true)
                            .setContentIntent(contentPending)

                        if (prefs.adhanSoundEnabled && Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                            notifBuilder.setSound(
                                Uri.parse("android.resource://${context.packageName}/${R.raw.adhan}")
                            )
                        }

                        NotificationManagerCompat.from(context).notify(("adhan_$prayerName").hashCode(), notifBuilder.build())
                    }
                }

                // Reschedule next day's alarms automatically
                val city = CitiesData.cities.firstOrNull { it.id == prefs.selectedCityId } ?: CitiesData.defaultCity
                val lat = if (prefs.useGpsLocation) prefs.gpsLat else city.latitude
                val lon = if (prefs.useGpsLocation) prefs.gpsLon else city.longitude
                val tzId = if (prefs.useGpsLocation) TimeZone.getDefault().id else city.timeZoneId
                val schedule = PrayerTimeCalculator.calculateSchedule(
                    cityNameAr = city.nameAr,
                    latitude = lat,
                    longitude = lon,
                    timeZoneId = tzId,
                    method = prefs.calculationMethod,
                    notificationFlags = prefs.prayerNotifications
                )
                PrayerNotificationHelper.scheduleAllAlarms(context, schedule.entries, prefs)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class BootRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val prefsRepo = UserPreferencesRepository(context)
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = prefsRepo.prefsFlow.first()
                val city = CitiesData.cities.firstOrNull { it.id == prefs.selectedCityId } ?: CitiesData.defaultCity
                val lat = if (prefs.useGpsLocation) prefs.gpsLat else city.latitude
                val lon = if (prefs.useGpsLocation) prefs.gpsLon else city.longitude
                val tzId = if (prefs.useGpsLocation) TimeZone.getDefault().id else city.timeZoneId
                val schedule = PrayerTimeCalculator.calculateSchedule(
                    cityNameAr = city.nameAr,
                    latitude = lat,
                    longitude = lon,
                    timeZoneId = tzId,
                    method = prefs.calculationMethod,
                    notificationFlags = prefs.prayerNotifications
                )
                PrayerNotificationHelper.scheduleAllAlarms(context, schedule.entries, prefs)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
