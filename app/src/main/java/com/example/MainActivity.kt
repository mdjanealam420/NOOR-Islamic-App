package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.ThemeMode
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.i18n.stringsFor
import com.example.ui.NoorViewModel
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.NoorSplashOverlay
import com.example.ui.screens.AsmaUlHusnaScreen
import com.example.ui.screens.CalendarRamadanScreen
import com.example.ui.screens.DuaLibraryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SalahTrackerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.screens.ZakatCalculatorScreen
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.NoorTheme
import com.example.ui.theme.SoftGold

object NoorRoutes {
    const val HOME = "home"
    const val PRAYER = "prayer"
    const val QURAN = "quran"
    const val TASBIH = "tasbih"
    const val MORE = "more"
    const val SURAH_READER = "surah_reader/{surahNumber}/{ayahNumber}"
    const val DUA = "dua"
    const val QIBLA = "qibla"
    const val CALENDAR = "calendar"
    const val NAMES_99 = "names99"
    const val ZAKAT = "zakat"
    const val TRACKER = "tracker"
    const val SETTINGS = "settings"

    fun surahReader(surahNumber: Int, ayahNumber: Int = 1): String =
        "surah_reader/$surahNumber/$ayahNumber"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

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
    val dashboard by viewModel.dashboardState.collectAsStateWithLifecycle()
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val duas by viewModel.duas.collectAsStateWithLifecycle()
    val asmaNames by viewModel.asmaNames.collectAsStateWithLifecycle()
    val cities by viewModel.cities.collectAsStateWithLifecycle()
    val todaySalah by viewModel.todaySalah.collectAsStateWithLifecycle()
    val allSalah by viewModel.allSalahRecords.collectAsStateWithLifecycle()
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

            val bottomTabs = listOf(
                BottomTab(NoorRoutes.HOME, localizedStrings.navHome, Icons.Filled.Home, Icons.Outlined.Home),
                BottomTab(NoorRoutes.PRAYER, localizedStrings.navPrayer, Icons.Filled.AccessTime, Icons.Outlined.AccessTime),
                BottomTab(NoorRoutes.QURAN, localizedStrings.navQuran, Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
                BottomTab(NoorRoutes.TASBIH, localizedStrings.navTasbih, Icons.Filled.TouchApp, Icons.Outlined.TouchApp),
                BottomTab(NoorRoutes.MORE, localizedStrings.navMore, Icons.Filled.Apps, Icons.Outlined.Apps)
            )
            val showBottomBar = currentRoute in bottomTabs.map { it.route }

            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        Column {
                            MiniAudioPlayerBar(
                                state = audioState,
                                onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                                onCycleRepeat = { viewModel.audioManager.cycleRepeatMode() },
                                onStop = { viewModel.audioManager.stop() },
                                onOpenPlayer = {
                                    audioState.currentSurahNumber?.let { surahNum ->
                                        navController.navigate(NoorRoutes.surahReader(surahNum, audioState.currentAyahNumber ?: 1))
                                    }
                                }
                            )
                            if (showBottomBar) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ) {
                                    bottomTabs.forEach { tab ->
                                        val selected = currentRoute == tab.route
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = {
                                                navController.navigate(tab.route) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = tab.label,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = DeepEmerald,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = SoftGold.copy(alpha = 0.28f)
                                            ),
                                            modifier = Modifier.testTag("bottom_tab_${tab.route}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = NoorRoutes.HOME,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(NoorRoutes.HOME) {
                            HomeScreen(
                                dashboard = dashboard,
                                prefs = prefs,
                                todaySalah = todaySalah,
                                onToggleSalah = viewModel::toggleTodaySalah,
                                onOpenPrayerTab = { navController.navigate(NoorRoutes.PRAYER) },
                                onOpenQuran = { navController.navigate(NoorRoutes.QURAN) },
                                onOpenTasbih = { navController.navigate(NoorRoutes.TASBIH) },
                                onOpenDua = { navController.navigate(NoorRoutes.DUA) },
                                onOpenQibla = { navController.navigate(NoorRoutes.QIBLA) },
                                onOpenCalendar = { navController.navigate(NoorRoutes.CALENDAR) },
                                onOpenNames99 = { navController.navigate(NoorRoutes.NAMES_99) }
                            )
                        }
                        composable(NoorRoutes.PRAYER) {
                            PrayerScreen(
                                dashboard = dashboard,
                                prefs = prefs,
                                cities = cities,
                                locationStatus = locationStatus,
                                onDetectGps = viewModel::detectGpsLocation,
                                onSelectCity = viewModel::selectCity,
                                onSetMethod = viewModel::setCalculationMethod,
                                onSetMadhab = viewModel::setAsrMadhab,
                                onTogglePrayerNotify = viewModel::setPrayerNotify,
                                onAdjustOffset = viewModel::setPrayerOffset,
                                getMonthlyTimetable = viewModel::getMonthlyTimetable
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
                                    navController.navigate(NoorRoutes.surahReader(surahNum, ayahNum))
                                },
                                onToggleFavoriteSurah = { s, isFav ->
                                    viewModel.toggleFavorite("SURAH", s.number.toString(), s.englishName, isFav)
                                },
                                onDownloadSurah = { s ->
                                    viewModel.audioManager.downloadSurah(s.number, s.surahAudioUrl)
                                }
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
                                onAddCustomDhikr = viewModel::addCustomDhikr
                            )
                        }
                        composable(NoorRoutes.MORE) {
                            MoreScreen(
                                language = prefs.language,
                                onOpenDua = { navController.navigate(NoorRoutes.DUA) },
                                onOpenQibla = { navController.navigate(NoorRoutes.QIBLA) },
                                onOpenCalendar = { navController.navigate(NoorRoutes.CALENDAR) },
                                onOpenNames99 = { navController.navigate(NoorRoutes.NAMES_99) },
                                onOpenZakat = { navController.navigate(NoorRoutes.ZAKAT) },
                                onOpenSalahTracker = { navController.navigate(NoorRoutes.TRACKER) },
                                onOpenSettings = { navController.navigate(NoorRoutes.SETTINGS) }
                            )
                        }
                        composable(
                            route = NoorRoutes.SURAH_READER,
                            arguments = listOf(
                                navArgument("surahNumber") { type = NavType.IntType },
                                navArgument("ayahNumber") { type = NavType.IntType }
                            )
                        ) { entry ->
                            val surahNum = entry.arguments?.getInt("surahNumber") ?: 112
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
                                        viewModel.audioManager.playSurah(surah.number, title, surah.surahAudioUrl)
                                    },
                                    onPlayAyah = { ayah ->
                                        viewModel.audioManager.playAyah(surah.number, ayah.numberInSurah, title, ayah.audioUrl)
                                    },
                                    onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                                    onCycleRepeat = { viewModel.audioManager.cycleRepeatMode() },
                                    onDownloadSurah = { viewModel.audioManager.downloadSurah(surah.number, surah.surahAudioUrl) },
                                    onDeleteDownload = { viewModel.audioManager.deleteDownloadedSurah(surah.number) }
                                )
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
                        composable(NoorRoutes.QIBLA) {
                            val compassReading by viewModel.compassReading.collectAsStateWithLifecycle()
                            QiblaScreen(
                                prefs = prefs,
                                compassReading = compassReading,
                                qiblaBearing = dashboard.qiblaBearing,
                                distanceKm = dashboard.distanceToKaabaKm,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(NoorRoutes.CALENDAR) {
                            CalendarRamadanScreen(
                                dashboard = dashboard,
                                prefs = prefs,
                                todaySalah = todaySalah,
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
                                onBack = { navController.popBackStack() },
                                onToggleToday = viewModel::toggleTodaySalah
                            )
                        }
                        composable(NoorRoutes.SETTINGS) {
                            SettingsScreen(
                                prefs = prefs,
                                offlineBytes = viewModel.audioManager.totalOfflineStorageBytes(),
                                onBack = { navController.popBackStack() },
                                onSetLanguage = viewModel::setLanguage,
                                onSetThemeMode = viewModel::setThemeMode,
                                onSetUse24Hour = viewModel::setUse24Hour,
                                onSetNotificationsEnabled = viewModel::setNotificationsEnabled,
                                onSetReminderBefore = viewModel::setReminderBeforeMinutes,
                                onSetSoundMode = viewModel::setSoundMode,
                                onClearDownloads = { viewModel.audioManager.clearAllDownloads() },
                                onExportBackup = viewModel::exportBackupJson,
                                onImportBackup = viewModel::importBackupJson
                            )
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
