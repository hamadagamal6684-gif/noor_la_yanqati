package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccessTimeFilled
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.audio.AudioTrackKind
import com.example.data.repository.QuranRepository
import com.example.data.staticdata.DeceasedDuasData
import com.example.data.staticdata.FaresAbbadAudioCatalog
import com.example.data.staticdata.RecitersData
import com.example.model.DhikrCategory
import com.example.notifications.PrayerNotificationHelper
import com.example.ui.components.AudioMiniPlayerBar
import com.example.ui.components.DedicationAndSettingsSheet
import com.example.ui.screens.AdhkarScreen
import com.example.ui.screens.DeceasedDuasScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QuranListScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.theme.NoorTheme
import com.example.viewmodel.PrayerViewModel
import com.example.viewmodel.QuranViewModel
import com.example.viewmodel.WorshipViewModel

object NoorRoutes {
    const val HOME = "home"
    const val QURAN = "quran"
    const val SURAH_READER = "surah_reader"
    const val ADHKAR = "adhkar"
    const val TASBIH = "tasbih"
    const val DUAS = "duas"
    const val PRAYER_TIMES = "prayer_times"

    fun surahReaderRoute(surahNumber: Int) = "$SURAH_READER/$surahNumber"
}

private data class TopDestination(
    val route: String,
    val labelAr: String,
    val icon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as NoorApplication

        setContent {
            val quranVm: QuranViewModel = viewModel(
                factory = QuranViewModel.Factory(app.quranRepo, app.prefsRepo, app.quranAudioManager)
            )
            val worshipVm: WorshipViewModel = viewModel(
                factory = WorshipViewModel.Factory(
                    app.database.tasbihDao(),
                    app.database.deceasedPersonDao(),
                    app.prefsRepo,
                    app.arabicTtsManager
                )
            )
            val prayerVm: PrayerViewModel = viewModel(
                factory = PrayerViewModel.Factory(app.applicationContext, app.prefsRepo)
            )

            val prefs by prayerVm.prefs.collectAsStateWithLifecycle()
            val launchRoute = intent?.getStringExtra(PrayerNotificationHelper.EXTRA_NAV_ROUTE)
            val launchAdhkarCategory = intent?.getStringExtra(PrayerNotificationHelper.EXTRA_ADHKAR_CATEGORY)

            androidx.compose.runtime.LaunchedEffect(launchRoute, launchAdhkarCategory) {
                if (launchAdhkarCategory != null) {
                    DhikrCategory.entries.firstOrNull { it.name == launchAdhkarCategory }?.let {
                        worshipVm.selectAdhkarCategory(it)
                    }
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                NoorTheme(themeMode = prefs.themeMode) {
                    NoorAppContent(
                        quranVm = quranVm,
                        worshipVm = worshipVm,
                        prayerVm = prayerVm,
                        initialRoute = when (launchRoute) {
                            "adhkar" -> NoorRoutes.ADHKAR
                            "prayer_times" -> NoorRoutes.PRAYER_TIMES
                            else -> NoorRoutes.HOME
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun NoorAppContent(
    quranVm: QuranViewModel,
    worshipVm: WorshipViewModel,
    prayerVm: PrayerViewModel,
    initialRoute: String = NoorRoutes.HOME
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val quranState by quranVm.uiState.collectAsStateWithLifecycle()
    val bookmarks by quranVm.bookmarks.collectAsStateWithLifecycle()
    val audioState by quranVm.audioState.collectAsStateWithLifecycle()
    val prefs by quranVm.prefs.collectAsStateWithLifecycle()

    val selectedCategory by worshipVm.selectedCategory.collectAsStateWithLifecycle()
    val adhkarRemaining by worshipVm.adhkarRemaining.collectAsStateWithLifecycle()
    val tasbihPresets by worshipVm.tasbihPresets.collectAsStateWithLifecycle()
    val selectedPresetId by worshipVm.selectedPresetId.collectAsStateWithLifecycle()
    val deceasedPeople by worshipVm.deceasedPeople.collectAsStateWithLifecycle()
    val ttsState by worshipVm.ttsState.collectAsStateWithLifecycle()

    val schedule by prayerVm.schedule.collectAsStateWithLifecycle()
    val isFetchingLocation by prayerVm.isFetchingLocation.collectAsStateWithLifecycle()
    val locationMessage by prayerVm.locationMessage.collectAsStateWithLifecycle()

    var showDedicationSheet by remember { mutableStateOf(false) }

    val selectedReciter = remember(prefs.selectedReciterId) {
        RecitersData.reciters.firstOrNull { it.id == prefs.selectedReciterId } ?: RecitersData.defaultReciter
    }

    val lastSurahName = remember(quranState.allSurahs, prefs.lastSurahNumber) {
        quranState.allSurahs.firstOrNull { it.number == prefs.lastSurahNumber }?.cleanDisplayName
            ?: "الفاتحة"
    }

    val topDestinations = remember {
        listOf(
            TopDestination(NoorRoutes.HOME, "الرئيسية", Icons.Rounded.Home, "nav_home"),
            TopDestination(NoorRoutes.QURAN, "القرآن", Icons.AutoMirrored.Rounded.MenuBook, "nav_quran"),
            TopDestination(NoorRoutes.ADHKAR, "الأذكار", Icons.Rounded.WbSunny, "nav_adhkar"),
            TopDestination(NoorRoutes.TASBIH, "المسبحة", Icons.Rounded.Grain, "nav_tasbih"),
            TopDestination(NoorRoutes.PRAYER_TIMES, "المواقيت", Icons.Rounded.AccessTimeFilled, "nav_prayers")
        )
    }

    val isReaderScreen = currentRoute?.startsWith(NoorRoutes.SURAH_READER) == true

    fun navigateTop(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useRail) {
                    Column {
                        AudioMiniPlayerBar(
                            audioState = audioState,
                            onTogglePlayPause = quranVm.audioManager::togglePlayPause,
                            onSeekTo = quranVm.audioManager::seekTo,
                            onSkipBy = quranVm.audioManager::skipBy,
                            onClose = quranVm.audioManager::stopPlayback,
                            onOpenActiveTrack = { kind, surahNum ->
                                when (kind) {
                                    AudioTrackKind.QURAN -> {
                                        if (surahNum != null) {
                                            quranVm.openSurah(surahNum)
                                            navController.navigate(NoorRoutes.surahReaderRoute(surahNum))
                                        }
                                    }
                                    AudioTrackKind.ADHKAR -> navigateTop(NoorRoutes.ADHKAR)
                                    AudioTrackKind.DUAS -> navController.navigate(NoorRoutes.DUAS)
                                    AudioTrackKind.PRAYER -> navigateTop(NoorRoutes.PRAYER_TIMES)
                                }
                            }
                        )
                        if (!isReaderScreen) {
                            NavigationBar {
                                topDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTop(dest.route) },
                                        icon = { Icon(dest.icon, contentDescription = dest.labelAr) },
                                        label = {
                                            Text(
                                                text = dest.labelAr,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !isReaderScreen) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(dest.route) },
                                icon = { Icon(dest.icon, contentDescription = dest.labelAr) },
                                label = { Text(dest.labelAr) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                        NavigationRailItem(
                            selected = currentRoute == NoorRoutes.DUAS,
                            onClick = { navigateTop(NoorRoutes.DUAS) },
                            icon = { Icon(Icons.Rounded.Favorite, contentDescription = "أدعية للمتوفين") },
                            label = { Text("الأدعية") },
                            modifier = Modifier.testTag("nav_duas_rail")
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = initialRoute,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(NoorRoutes.HOME) {
                            val memorialDua = DeceasedDuasData.duas.first()
                            val faresMemorialTrack = FaresAbbadAudioCatalog.deceasedDuaTracks.first()
                            HomeScreen(
                                schedule = schedule,
                                lastSurahNumber = prefs.lastSurahNumber,
                                lastSurahName = lastSurahName,
                                lastAyahNumber = prefs.lastAyahNumber,
                                tasbihLifetimeTotal = prefs.tasbihLifetimeTotal,
                                isSpeakingMemorialDua = audioState.activeTrackId == faresMemorialTrack.id && audioState.isPlaying,
                                onOpenQuran = { navigateTop(NoorRoutes.QURAN) },
                                onResumeSurah = { surahNum ->
                                    quranVm.openSurah(surahNum)
                                    navController.navigate(NoorRoutes.surahReaderRoute(surahNum))
                                },
                                onOpenAdhkar = { navigateTop(NoorRoutes.ADHKAR) },
                                onOpenTasbih = { navigateTop(NoorRoutes.TASBIH) },
                                onOpenDeceasedDuas = { navController.navigate(NoorRoutes.DUAS) },
                                onOpenPrayerTimes = { navigateTop(NoorRoutes.PRAYER_TIMES) },
                                onPlayMemorialDua = {
                                    quranVm.audioManager.playCustomTrack(faresMemorialTrack, AudioTrackKind.DUAS)
                                },
                                onShareDedication = {
                                    sharePlainText(
                                        context,
                                        "نور لا ينقطع — صدقة جارية عن روح عمر رمضان وعمرو الجوهري رحمهما الله\n\n${memorialDua.text}"
                                    )
                                },
                                onOpenSettingsSheet = { showDedicationSheet = true }
                            )
                        }

                        composable(NoorRoutes.QURAN) {
                            QuranListScreen(
                                uiState = quranState,
                                bookmarks = bookmarks,
                                audioState = audioState,
                                selectedReciter = selectedReciter,
                                onSearchQueryChange = quranVm::onSearchQueryChange,
                                onFilterChange = quranVm::onFilterChange,
                                onSelectReciter = quranVm::selectReciter,
                                onOpenSurah = { surahNum ->
                                    quranVm.openSurah(surahNum)
                                    navController.navigate(NoorRoutes.surahReaderRoute(surahNum))
                                },
                                onPlaySurah = quranVm::playSurah,
                                onDownloadSurah = quranVm::downloadSurah,
                                onRemoveBookmark = quranVm::removeBookmarkById
                            )
                        }

                        composable(
                            route = "${NoorRoutes.SURAH_READER}/{surahNumber}",
                            arguments = listOf(navArgument("surahNumber") { type = NavType.IntType })
                        ) { entry ->
                            val surahNumber = entry.arguments?.getInt("surahNumber") ?: 1
                            if (quranState.activeSurah?.number != surahNumber) {
                                quranVm.openSurah(surahNumber)
                            }
                            SurahReaderScreen(
                                surah = quranState.activeSurah,
                                fontSizeSp = prefs.quranFontSizeSp,
                                bookmarks = bookmarks,
                                audioState = audioState,
                                selectedReciter = selectedReciter,
                                onBack = { navController.popBackStack() },
                                onNavigateSurah = { nextNum ->
                                    quranVm.openSurah(nextNum)
                                    navController.navigate(NoorRoutes.surahReaderRoute(nextNum)) {
                                        popUpTo("${NoorRoutes.SURAH_READER}/{surahNumber}") {
                                            inclusive = true
                                        }
                                    }
                                },
                                onChangeFontSize = quranVm::changeFontSize,
                                onPlaySurah = quranVm::playSurah,
                                onDownloadSurah = quranVm::downloadSurah,
                                onDeleteDownloadedSurah = quranVm::removeDownloadedSurah,
                                onToggleBookmark = quranVm::toggleBookmark,
                                onSaveLastRead = quranVm::saveLastRead,
                                onShareAyah = { surah, ayah ->
                                    sharePlainText(
                                        context,
                                        "﴿${ayah.text}﴾\n[سورة ${surah.cleanDisplayName}: ${QuranRepository.toArabicDigits(ayah.numberInSurah)}]\n\nنور لا ينقطع — صدقة جارية عن روح عمر رمضان وعمرو الجوهري"
                                    )
                                }
                            )
                        }

                        composable(NoorRoutes.ADHKAR) {
                            AdhkarScreen(
                                selectedCategory = selectedCategory,
                                remainingMap = adhkarRemaining,
                                ttsState = ttsState,
                                audioState = audioState,
                                prefs = prefs,
                                onSelectCategory = worshipVm::selectAdhkarCategory,
                                onDecrementDhikr = worshipVm::decrementDhikr,
                                onResetDhikr = worshipVm::resetDhikr,
                                onResetCategory = worshipVm::resetCategoryAdhkar,
                                onSpeakSingle = { item ->
                                    worshipVm.ttsManager.speakSingle(item.id, "${item.title}. ${item.text}")
                                },
                                onPlayAllCategoryTts = worshipVm::playAllAdhkarInCategory,
                                onPlayFaresTrack = { track ->
                                    quranVm.audioManager.playCustomTrack(track, AudioTrackKind.ADHKAR)
                                },
                                onDownloadFaresTrack = quranVm.audioManager::downloadCustomTrack,
                                onDeleteFaresTrack = quranVm.audioManager::deleteDownloadedCustomTrack,
                                onSetMorningReminder = prayerVm::setMorningAdhkarReminder,
                                onSetEveningReminder = prayerVm::setEveningAdhkarReminder
                            )
                        }

                        composable(NoorRoutes.TASBIH) {
                            TasbihScreen(
                                presets = tasbihPresets,
                                selectedPresetId = selectedPresetId,
                                hapticEnabled = prefs.tasbihHapticEnabled,
                                lifetimeTotal = prefs.tasbihLifetimeTotal,
                                onSelectPreset = worshipVm::selectTasbihPreset,
                                onIncrement = worshipVm::incrementTasbih,
                                onResetCurrent = worshipVm::resetTasbihCurrent,
                                onAddCustomPreset = worshipVm::addCustomTasbih,
                                onDeleteCustomPreset = worshipVm::deleteCustomTasbih,
                                onToggleHaptic = worshipVm::toggleHaptic
                            )
                        }

                        composable(NoorRoutes.DUAS) {
                            DeceasedDuasScreen(
                                customPeople = deceasedPeople,
                                ttsState = ttsState,
                                audioState = audioState,
                                onAddPerson = worshipVm::addDeceasedPerson,
                                onRemovePerson = worshipVm::removeDeceasedPerson,
                                onSpeakDua = worshipVm.ttsManager::speakSingle,
                                onPlayAllDuasTts = worshipVm::playAllDeceasedDuas,
                                onPlayFaresTrack = { track ->
                                    quranVm.audioManager.playCustomTrack(track, AudioTrackKind.DUAS)
                                },
                                onDownloadFaresTrack = quranVm.audioManager::downloadCustomTrack,
                                onDeleteFaresTrack = quranVm.audioManager::deleteDownloadedCustomTrack,
                                onShareText = { duaText ->
                                    sharePlainText(
                                        context,
                                        "$duaText\n\nصدقة جارية عن روح عمر رمضان وعمرو الجوهري رحمهما الله — تطبيق نور لا ينقطع"
                                    )
                                }
                            )
                        }

                        composable(NoorRoutes.PRAYER_TIMES) {
                            PrayerTimesScreen(
                                schedule = schedule,
                                prefs = prefs,
                                audioState = audioState,
                                isFetchingLocation = isFetchingLocation,
                                locationMessage = locationMessage,
                                onSelectCity = prayerVm::selectCity,
                                onSelectMethod = prayerVm::setCalculationMethod,
                                onDetectGpsLocation = prayerVm::detectGpsLocation,
                                onTogglePrayerNotification = prayerVm::togglePrayerNotification,
                                onToggleAdhanSound = prayerVm::setAdhanSoundEnabled,
                                onTestAdhanSound = { quranVm.audioManager.playBundledAdhan(context) },
                                onTogglePrePrayerReminder = prayerVm::setPrePrayerReminderEnabled,
                                onSelectPrePrayerMinutes = prayerVm::setPrePrayerMinutes,
                                onSetMorningAdhkarReminder = prayerVm::setMorningAdhkarReminder,
                                onSetEveningAdhkarReminder = prayerVm::setEveningAdhkarReminder,
                                onRescheduleNotifications = prayerVm::rescheduleAlarms
                            )
                        }
                    }

                    if (useRail) {
                        Column(
                            modifier = Modifier
                                .align(androidx.compose.ui.Alignment.BottomCenter)
                                .padding(bottom = 12.dp)
                        ) {
                            AudioMiniPlayerBar(
                                audioState = audioState,
                                onTogglePlayPause = quranVm.audioManager::togglePlayPause,
                                onSeekTo = quranVm.audioManager::seekTo,
                                onSkipBy = quranVm.audioManager::skipBy,
                                onClose = quranVm.audioManager::stopPlayback,
                                onOpenActiveTrack = { kind, surahNum ->
                                    when (kind) {
                                        AudioTrackKind.QURAN -> {
                                            if (surahNum != null) {
                                                quranVm.openSurah(surahNum)
                                                navController.navigate(NoorRoutes.surahReaderRoute(surahNum))
                                            }
                                        }
                                        AudioTrackKind.ADHKAR -> navigateTop(NoorRoutes.ADHKAR)
                                        AudioTrackKind.DUAS -> navController.navigate(NoorRoutes.DUAS)
                                        AudioTrackKind.PRAYER -> navigateTop(NoorRoutes.PRAYER_TIMES)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDedicationSheet) {
        DedicationAndSettingsSheet(
            currentThemeMode = prefs.themeMode,
            onSelectTheme = prayerVm::setThemeMode,
            onShareApp = {
                sharePlainText(
                    context,
                    "تطبيق نور لا ينقطع — صدقة جارية عن روح عمر رمضان وعمرو الجوهري رحمهما الله. اقرأ القرآن والأذكار وادعُ لهما."
                )
            },
            onDismiss = { showDedicationSheet = false }
        )
    }
}

private fun sharePlainText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "مشاركة"))
}
