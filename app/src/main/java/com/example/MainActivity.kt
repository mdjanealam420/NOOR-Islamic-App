package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.assets.QuranReciter
import com.example.data.local.ThemeMode
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.i18n.stringsFor
import com.example.ui.NoorViewModel
import com.example.ui.components.LuxuryBottomNavigationBar
import com.example.ui.components.LuxuryNavItem
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.NoorSplashOverlay
import com.example.ui.screens.AsmaUlHusnaScreen
import com.example.ui.screens.CalendarRamadanScreen
import com.example.ui.screens.DuaLibraryScreen
import com.example.ui.screens.EssentialTextsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.NotificationCenterScreen
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SalahGuideScreen
import com.example.ui.screens.SalahTrackerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpecialNightsScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.screens.ZakatCalculatorScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkForestGreen
import com.example.ui.theme.NoorTheme

object NoorRoutes {
    const val HOME = "home"
    const val PRAYER = "prayer"
    const val QURAN = "quran"
    const val QIBLA = "qibla"
    const val MORE = "more"
    const val TASBIH = "tasbih"
    const val SURAH_READER = "surah_reader/{surahNumber}/{ayahNumber}"
    const val DUA = "dua"
    const val ESSENTIAL_TEXTS = "essential_texts"
    const val SALAH_GUIDE = "salah_guide"
    const val NOTIFICATIONS = "notifications"
    const val CALENDAR = "calendar"
    const val NAMES_99 = "names99"
    const val ZAKAT = "zakat"
    const val TRACKER = "tracker"
    const val SETTINGS = "settings"
    const val SPECIAL_NIGHTS = "special_nights"

    fun surahReader(surahNumber: Int, ayahNumber: Int = 1): String =
        "surah_reader/$surahNumber/$ayahNumber"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoorAppRoot()
        }
    }
}

@Composable
fun NoorAppRoot(viewModel: NoorViewModel = viewModel()) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
    val dashboard by viewModel.dashboardState.collectAsStateWithLifecycle()
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val duas by viewModel.duas.collectAsStateWithLifecycle()
    val holidays by viewModel.holidays.collectAsStateWithLifecycle()
    val asmaNames by viewModel.asmaNames.collectAsStateWithLifecycle()
    val cities by viewModel.cities.collectAsStateWithLifecycle()
    val todaySalah by viewModel.todaySalah.collectAsStateWithLifecycle()
    val allSalah by viewModel.allSalahRecords.collectAsStateWithLifecycle()
    val missedSalah by viewModel.missedSalah.collectAsStateWithLifecycle()
    val notificationLogs by viewModel.notificationLogs.collectAsStateWithLifecycle()
    val tasbihStates by viewModel.tasbihStates.collectAsStateWithLifecycle()
    val tasbihHistory by viewModel.tasbihHistory.collectAsStateWithLifecycle()
    val todayTasbihTotal by viewModel.todayTasbihTotal.collectAsStateWithLifecycle()
    val quranBookmarks by viewModel.quranBookmarks.collectAsStateWithLifecycle()
    val favoriteSurahs by viewModel.favoriteSurahs.collectAsStateWithLifecycle()
    val favoriteDuas by viewModel.favoriteDuas.collectAsStateWithLifecycle()
    val favoriteNames99 by viewModel.favoriteNames99.collectAsStateWithLifecycle()
    val duaReadCounts by viewModel.duaReadCounts.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val downloadedSurahs by viewModel.downloadedSurahs.collectAsStateWithLifecycle()
    val downloadProgress by viewModel.downloadProgress.collectAsStateWithLifecycle()
    val locationStatus by viewModel.locationStatusMessage.collectAsStateWithLifecycle()
    val locationUiState by viewModel.locationUiState.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onAppForeground()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val isDark = when (prefs.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val localizedStrings = remember(prefs.language) { stringsFor(prefs.language) }
    var showSplash by rememberSaveable { mutableStateOf(true) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(audioState.errorMessage) {
        val err = audioState.errorMessage
        if (!err.isNullOrBlank()) {
            snackbarHostState.showSnackbar(err)
            viewModel.audioManager.clearError()
        }
    }

    CompositionLocalProvider(LocalNoorStrings provides localizedStrings) {
        NoorTheme(darkTheme = isDark) {
            val navController = rememberNavController()
            val navBackStack by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStack?.destination?.route

            fun navigateTab(route: String) {
                if (route == NoorRoutes.HOME) {
                    val popped = navController.popBackStack(NoorRoutes.HOME, inclusive = false)
                    if (!popped) {
                        navController.navigate(NoorRoutes.HOME) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                inclusive = false
                                saveState = false
                            }
                            launchSingleTop = true
                        }
                    }
                    return
                }
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            fun navigateSingle(route: String) {
                navController.navigate(route) {
                    launchSingleTop = true
                }
            }

            // NEW Luxury Bottom Navigation: Home | Prayer | Quran | Qibla | More
            val bottomTabs = listOf(
                LuxuryNavItem(NoorRoutes.HOME, localizedStrings.navHome),
                LuxuryNavItem(NoorRoutes.PRAYER, localizedStrings.navPrayer),
                LuxuryNavItem(NoorRoutes.QURAN, localizedStrings.navQuran),
                LuxuryNavItem(NoorRoutes.QIBLA, localizedStrings.qibla),
                LuxuryNavItem(NoorRoutes.MORE, localizedStrings.navMore)
            )
            val showBottomBar = currentRoute in bottomTabs.map { it.route }

            val lastReadSurah = remember(surahs, prefs.lastReadSurah) {
                surahs.firstOrNull { it.number == prefs.lastReadSurah }
            }
            val dailyHadith = remember(dashboard.nowMillis / 86_400_000L, prefs.timezoneId) {
                viewModel.dailyHadith(dashboard.nowMillis)
            }
            val dailyDua = remember(dashboard.nowMillis / 86_400_000L, prefs.timezoneId, duas.size) {
                viewModel.dailyDua(dashboard.nowMillis)
            }

            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(DarkForestGreen)
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = NoorRoutes.HOME,
                            enterTransition = { fadeIn(tween(240)) + slideInHorizontally(tween(260)) { it / 18 } },
                            exitTransition = { fadeOut(tween(180)) },
                            popEnterTransition = { fadeIn(tween(220)) },
                            popExitTransition = { fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { it / 18 } }
                        ) {
                            composable(NoorRoutes.HOME) {
                                HomeScreen(
                                    dashboard = dashboard,
                                    prefs = prefs,
                                    syncStatus = syncStatus,
                                    todaySalah = todaySalah,
                                    lastReadSurah = lastReadSurah,
                                    dailyHadith = dailyHadith,
                                    dailyDua = dailyDua,
                                    asmaNames = asmaNames,
                                    todayTasbihTotal = todayTasbihTotal,
                                    locationUiState = locationUiState,
                                    onToggleSalah = viewModel::toggleTodaySalah,
                                    onOpenPrayerTab = { navigateTab(NoorRoutes.PRAYER) },
                                    onOpenQuran = { navigateTab(NoorRoutes.QURAN) },
                                    onContinueQuran = { s, a -> navigateSingle(NoorRoutes.surahReader(s, a)) },
                                    onOpenTasbih = { navigateSingle(NoorRoutes.TASBIH) },
                                    onOpenDua = { navigateSingle(NoorRoutes.DUA) },
                                    onOpenQibla = { navigateTab(NoorRoutes.QIBLA) },
                                    onOpenCalendar = { navigateSingle(NoorRoutes.CALENDAR) },
                                    onOpenSalahGuide = { navigateSingle(NoorRoutes.SALAH_GUIDE) },
                                    onOpenEssentialTexts = { navigateSingle(NoorRoutes.ESSENTIAL_TEXTS) },
                                    onOpenNotifications = { navigateSingle(NoorRoutes.NOTIFICATIONS) },
                                    onOpenNames99 = { navigateSingle(NoorRoutes.NAMES_99) },
                                    onOpenSalahTracker = { navigateSingle(NoorRoutes.TRACKER) },
                                    onOpenSpecialNights = { navigateSingle(NoorRoutes.SPECIAL_NIGHTS) },
                                    onRefreshNow = viewModel::refreshNow
                                )
                            }
                            composable(NoorRoutes.PRAYER) {
                                PrayerScreen(
                                    dashboard = dashboard,
                                    prefs = prefs,
                                    syncStatus = syncStatus,
                                    cities = cities,
                                    locationStatus = locationStatus,
                                    onDetectGps = viewModel::detectGpsLocation,
                                    onSelectCity = viewModel::selectCity,
                                    onSetMethod = viewModel::setCalculationMethod,
                                    onSetMadhab = viewModel::setAsrMadhab,
                                    onTogglePrayerNotify = viewModel::setPrayerNotify,
                                    onAdjustOffset = viewModel::setPrayerOffset,
                                    onRefreshNow = viewModel::refreshNow,
                                    onTestAzan = viewModel::testAzan,
                                    onStopAzan = viewModel::stopAzan,
                                    getMonthlyTimetableWithCache = viewModel::getMonthlyTimetableWithCache
                                )
                            }
                            composable(NoorRoutes.QURAN) {
                                QuranScreen(
                                    surahs = surahs,
                                    prefs = prefs,
                                    favoriteSurahIds = favoriteSurahs,
                                    bookmarks = quranBookmarks,
                                    downloadedSurahs = downloadedSurahs,
                                    downloadProgress = downloadProgress,
                                    onOpenSurah = { surahNum, ayahNum ->
                                        navigateSingle(NoorRoutes.surahReader(surahNum, ayahNum))
                                    },
                                    onToggleFavoriteSurah = { s, isFav ->
                                        viewModel.toggleFavorite("SURAH", s.number.toString(), s.englishName, isFav)
                                    },
                                    onDownloadSurah = { s ->
                                        val reciter = QuranReciter.fromId(prefs.selectedReciterId)
                                        viewModel.audioManager.downloadSurah(s.number, reciter.surahAudioUrl(s.number))
                                    }
                                )
                            }
                            composable(NoorRoutes.QIBLA) {
                                val compassReading by viewModel.compassReading.collectAsStateWithLifecycle()
                                QiblaScreen(
                                    prefs = prefs,
                                    compassReading = compassReading,
                                    qiblaBearing = dashboard.qiblaBearing,
                                    distanceKm = dashboard.distanceToKaabaKm,
                                    onBack = { navigateTab(NoorRoutes.HOME) },
                                    showBackButton = false
                                )
                            }
                            composable(NoorRoutes.MORE) {
                                MoreScreen(
                                    language = prefs.language,
                                    onOpenDua = { navigateSingle(NoorRoutes.DUA) },
                                    onOpenEssentialTexts = { navigateSingle(NoorRoutes.ESSENTIAL_TEXTS) },
                                    onOpenSalahGuide = { navigateSingle(NoorRoutes.SALAH_GUIDE) },
                                    onOpenQibla = { navigateTab(NoorRoutes.QIBLA) },
                                    onOpenCalendar = { navigateSingle(NoorRoutes.CALENDAR) },
                                    onOpenNames99 = { navigateSingle(NoorRoutes.NAMES_99) },
                                    onOpenZakat = { navigateSingle(NoorRoutes.ZAKAT) },
                                    onOpenSalahTracker = { navigateSingle(NoorRoutes.TRACKER) },
                                    onOpenNotifications = { navigateSingle(NoorRoutes.NOTIFICATIONS) },
                                    onOpenSettings = { navigateSingle(NoorRoutes.SETTINGS) },
                                    onOpenTasbih = { navigateSingle(NoorRoutes.TASBIH) },
                                    onOpenSpecialNights = { navigateSingle(NoorRoutes.SPECIAL_NIGHTS) }
                                )
                            }
                            composable(NoorRoutes.TASBIH) {
                                TasbihScreen(
                                    prefs = prefs,
                                    states = tasbihStates,
                                    history = tasbihHistory,
                                    todayTotal = todayTasbihTotal,
                                    onIncrement = viewModel::incrementTasbih,
                                    onUndo = viewModel::undoTasbih,
                                    onReset = viewModel::resetTasbih,
                                    onSetTarget = viewModel::setTasbihTarget,
                                    onAddCustomDhikr = viewModel::addCustomDhikr,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(
                                route = NoorRoutes.SURAH_READER,
                                arguments = listOf(
                                    navArgument("surahNumber") { type = NavType.IntType },
                                    navArgument("ayahNumber") { type = NavType.IntType }
                                )
                            ) { entry ->
                                val surahNum = entry.arguments?.getInt("surahNumber") ?: 1
                                val ayahNum = entry.arguments?.getInt("ayahNumber") ?: 1
                                val surah = surahs.firstOrNull { it.number == surahNum }
                                if (surah != null) {
                                    val title = if (prefs.language == AppLanguage.BENGALI) surah.bengaliName else surah.englishName
                                    SurahReaderScreen(
                                        surah = surah,
                                        initialAyah = ayahNum,
                                        prefs = prefs,
                                        isFavorite = favoriteSurahs.contains(surah.number.toString()),
                                        bookmarks = quranBookmarks,
                                        isDownloaded = downloadedSurahs.contains(surah.number),
                                        downloadProgress = downloadProgress[surah.number],
                                        audioState = audioState,
                                        onBack = { navController.popBackStack() },
                                        onToggleFavorite = {
                                            viewModel.toggleFavorite(
                                                "SURAH",
                                                surah.number.toString(),
                                                surah.englishName,
                                                favoriteSurahs.contains(surah.number.toString())
                                            )
                                        },
                                        onToggleNightMode = viewModel::setQuranNightMode,
                                        onUpdateTypography = viewModel::updateQuranTypography,
                                        onToggleBookmark = { ayah, currentlyBm ->
                                            viewModel.toggleQuranBookmark(surah, ayah.numberInSurah, ayah.arabic, currentlyBm)
                                        },
                                        onSaveLastRead = { ayah -> viewModel.saveLastRead(surah.number, ayah) },
                                        onPlaySurah = {
                                            val reciter = QuranReciter.fromId(prefs.selectedReciterId)
                                            viewModel.audioManager.playSurah(surah.number, title, reciter.surahAudioUrl(surah.number))
                                        },
                                        onPlayAyah = { ayah ->
                                            val reciter = QuranReciter.fromId(prefs.selectedReciterId)
                                            viewModel.audioManager.playAyah(surah.number, ayah.numberInSurah, title, reciter.ayahAudioUrl(ayah.globalNumber))
                                        },
                                        onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                                        onCycleRepeat = { viewModel.audioManager.cycleRepeatMode() },
                                        onDownloadSurah = {
                                            val reciter = QuranReciter.fromId(prefs.selectedReciterId)
                                            viewModel.audioManager.downloadSurah(surah.number, reciter.surahAudioUrl(surah.number))
                                        },
                                        onDeleteDownload = { viewModel.audioManager.deleteDownloadedSurah(surah.number) },
                                        onSelectReciter = viewModel::setSelectedReciterId
                                    )
                                } else {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        CircularProgressIndicator(color = ChampagneGold)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = if (prefs.language == AppLanguage.BENGALI) "সূরা লোড হচ্ছে..." else "Loading Surah...",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                            composable(NoorRoutes.DUA) {
                                DuaLibraryScreen(
                                    duas = duas,
                                    language = prefs.language,
                                    favoriteDuaIds = favoriteDuas,
                                    readCounts = duaReadCounts,
                                    onBack = { navController.popBackStack() },
                                    onToggleFavorite = { dua, isFav ->
                                        viewModel.toggleFavorite("DUA", dua.id, dua.titleEn, isFav)
                                    },
                                    onIncrementRead = viewModel::incrementDuaRead
                                )
                            }
                            composable(NoorRoutes.ESSENTIAL_TEXTS) {
                                EssentialTextsScreen(
                                    surahs = surahs,
                                    language = prefs.language,
                                    onBack = { navController.popBackStack() },
                                    onPlayAudio = { sNum, aNum, title, url ->
                                        if (aNum == null) viewModel.audioManager.playSurah(sNum, title, url)
                                        else viewModel.audioManager.playAyah(sNum, aNum, title, url)
                                    },
                                    onOpenSurah = { s, a -> navigateSingle(NoorRoutes.surahReader(s, a)) }
                                )
                            }
                            composable(NoorRoutes.SALAH_GUIDE) {
                                SalahGuideScreen(
                                    language = prefs.language,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(NoorRoutes.SPECIAL_NIGHTS) {
                                SpecialNightsScreen(
                                    language = prefs.language,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(NoorRoutes.NOTIFICATIONS) {
                                NotificationCenterScreen(
                                    language = prefs.language,
                                    logs = notificationLogs,
                                    onBack = { navController.popBackStack() },
                                    onTestAzan = viewModel::testAzan,
                                    onStopAzan = viewModel::stopAzan,
                                    onClearLogs = viewModel::clearNotificationLogs
                                )
                            }
                            composable(NoorRoutes.CALENDAR) {
                                CalendarRamadanScreen(
                                    dashboard = dashboard,
                                    prefs = prefs,
                                    todaySalah = todaySalah,
                                    holidays = holidays,
                                    onBack = { navController.popBackStack() },
                                    onToggleRamadanMode = viewModel::setRamadanMode,
                                    onToggleFasting = viewModel::toggleTodayFasting,
                                    onAdjustHijriOffset = viewModel::setHijriOffset
                                )
                            }
                            composable(NoorRoutes.NAMES_99) {
                                AsmaUlHusnaScreen(
                                    names = asmaNames,
                                    language = prefs.language,
                                    favoriteIds = favoriteNames99,
                                    onBack = { navController.popBackStack() },
                                    onToggleFavorite = { item, isFav ->
                                        viewModel.toggleFavorite("NAME99", item.number.toString(), item.transliteration, isFav)
                                    }
                                )
                            }
                            composable(NoorRoutes.ZAKAT) {
                                ZakatCalculatorScreen(
                                    language = prefs.language,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(NoorRoutes.TRACKER) {
                                SalahTrackerScreen(
                                    language = prefs.language,
                                    todayRecord = todaySalah,
                                    allRecords = allSalah,
                                    missedCounts = missedSalah,
                                    onBack = { navController.popBackStack() },
                                    onToggleToday = viewModel::toggleTodaySalah,
                                    onAdjustMissed = viewModel::adjustMissedSalah
                                )
                            }
                            composable(NoorRoutes.SETTINGS) {
                                SettingsScreen(
                                    prefs = prefs,
                                    syncStatus = syncStatus,
                                    offlineBytes = viewModel.audioManager.totalOfflineStorageBytes(),
                                    onBack = { navController.popBackStack() },
                                    onSetLanguage = viewModel::setLanguage,
                                    onSetThemeMode = viewModel::setThemeMode,
                                    onSetUse24Hour = viewModel::setUse24Hour,
                                    onSetNotificationsEnabled = viewModel::setNotificationsEnabled,
                                    onSetReminderBefore = viewModel::setReminderBeforeMinutes,
                                    onSetSoundMode = viewModel::setSoundMode,
                                    onTestAzan = viewModel::testAzan,
                                    onStopAzan = viewModel::stopAzan,
                                    onRefreshSync = viewModel::refreshNow,
                                    onClearDownloads = { viewModel.audioManager.clearAllDownloads() },
                                    onExportBackup = viewModel::exportBackupJson,
                                    onImportBackup = viewModel::importBackupJson,
                                    onSetShowLocalJamaat = viewModel::setShowLocalJamaat,
                                    onSetLocalJamaatTime = viewModel::setLocalJamaatTime,
                                    onSetDailyReminderEnabled = viewModel::setDailyReminderEnabled,
                                    onSetSelectedReciterId = viewModel::setSelectedReciterId,
                                    onTestShortAzan = viewModel::testShortAzan
                                )
                            }
                        }

                        // Floating Luxury Bottom Navigation + Mini Audio Player overlaid cleanly at bottom
                        Column(
                            modifier = Modifier.align(Alignment.BottomCenter)
                        ) {
                            MiniAudioPlayerBar(
                                state = audioState,
                                onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                                onCycleRepeat = { viewModel.audioManager.cycleRepeatMode() },
                                onStop = { viewModel.audioManager.stop() },
                                onOpenPlayer = {
                                    audioState.currentSurahNumber?.let { surahNum ->
                                        navigateSingle(NoorRoutes.surahReader(surahNum, audioState.currentAyahNumber ?: 1))
                                    }
                                }
                            )
                            if (showBottomBar) {
                                LuxuryBottomNavigationBar(
                                    items = bottomTabs,
                                    currentRoute = currentRoute,
                                    onSelect = ::navigateTab
                                )
                            }
                        }
                    }
                }

                NoorSplashOverlay(
                    visible = showSplash,
                    onDismiss = { showSplash = false }
                )
            }
        }
    }
}
