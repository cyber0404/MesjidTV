package com.cyber004.masjidkutv.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cyber004.masjidkutv.audio.BuzzerSoundPlayer
import com.cyber004.masjidkutv.audio.ImsakTtsPlayer
import com.cyber004.masjidkutv.audio.MurottalAudioPlayer
import com.cyber004.masjidkutv.data.local.MasjidDatabase
import com.cyber004.masjidkutv.data.model.*
import com.cyber004.masjidkutv.data.prayer.IndonesiaCityData
import com.cyber004.masjidkutv.data.prayer.PhbiHelper
import com.cyber004.masjidkutv.data.prayer.PrayerCalculator
import com.cyber004.masjidkutv.data.repository.MasjidRepository
import com.cyber004.masjidkutv.notification.TelegramBotManager
import com.cyber004.masjidkutv.server.LocalHttpServer
import com.cyber004.masjidkutv.server.NetworkUtils
import com.cyber004.masjidkutv.server.QrCodeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import com.cyber004.masjidkutv.audio.AttendanceTtsPlayer
import com.cyber004.masjidkutv.data.local.AttendanceConfigEntity
import com.cyber004.masjidkutv.data.local.AttendanceRecordEntity
import com.cyber004.masjidkutv.data.local.StudentEntity
import com.cyber004.masjidkutv.data.local.SchoolClassEntity
import com.cyber004.masjidkutv.notification.WhatsAppGatewayManager
import java.util.TimeZone

data class MasjidTVUiState(
    val currentCalendar: Calendar = Calendar.getInstance(),
    val currentTimeString: String = "12:00",
    val currentSecondsString: String = "00",
    val isBlinkColon: Boolean = true,
    val prayerSchedule: PrayerSchedule? = null,
    val nextPrayerInfo: NextPrayerInfo? = null,
    val activePhbiEvent: PhbiEvent? = null,
    val config: MosqueConfig = MosqueConfig(),
    val finances: List<FinanceTransaction> = emptyList(),
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val balance: Long = 0L,
    val allFridaySchedules: List<FridaySchedule> = emptyList(),
    val upcomingFridayWeekIndex: Int = 1,
    val fridaySchedule: FridaySchedule = FridaySchedule(
        id = 1,
        date = "Jum'at Ini",
        hijriDate = "Jum'at Barakah",
        khotib = "Khotib Sholat Jum'at",
        imam = "Imam Sholat Jum'at",
        muadzin = "Muadzin",
        bilal = "Bilal",
        khutbahTopic = "Tema Khutbah"
    ),
    val activities: List<MosqueActivity> = emptyList(),
    val activeRunningTexts: List<RunningTextItem> = emptyList(),
    val activeMediaSlides: List<MediaSlide> = emptyList(),
    val allMediaSlides: List<MediaSlide> = emptyList(),
    val currentSlideIndex: Int = 0,
    val displayMode: TVDisplayMode = TVDisplayMode.NORMAL,
    val adhanPrayerName: PrayerName = PrayerName.DZUHUR,
    val preAdhanRemainingSeconds: Int = 30,
    val activeImamName: String = "",
    val activeMuadzinName: String = "",
    val activeKhotibName: String = "",
    val activeBilalName: String = "",
    val isFridayPrayer: Boolean = false,
    val isHariRaya: Boolean = false,
    val hariRayaEventTitle: String = "",
    val iqomahRemainingSeconds: Int = 600,
    val sholatSilentRemainingSeconds: Int = 600,
    val dailyImamSchedules: List<DailyImamSchedule> = emptyList(),
    val isMurottalPlaying: Boolean = false,
    val murottalTrackTitle: String = "",
    val murottalQariName: String = "",
    val murottalSurahName: String = "",
    val allMurottalAudios: List<MurottalAudioItem> = emptyList(),
    val tarawihSchedules: List<TarawihSchedule> = emptyList(),
    val activeTarawihSchedule: TarawihSchedule? = null,
    val activeTarawihNight: Int = 1,
    val localIpAddress: String = "127.0.0.1",
    val serverUrl: String = "http://127.0.0.1:8080",
    val qrCodeBitmap: ImageBitmap? = null,
    val showSettingsDialog: Boolean = false,
    val settingsSelectedTab: Int = 0,
    val isNightSleepActive: Boolean = false,
    val todayDailyHadith: DailyHadithItem? = null,
    val clientSyncStatus: String = "idle",
    val attendancePopupEvent: AttendancePopupData? = null,
    val lastScannedRfid: String = "",
    val attendanceConfig: AttendanceConfigEntity = AttendanceConfigEntity(),
    val showAttendanceDialog: Boolean = false,
    val todayAttendanceRecords: List<AttendanceRecordEntity> = emptyList(),
    val totalStudentsCount: Int = 0,
    val allStudents: List<StudentEntity> = emptyList(),
    val allClasses: List<SchoolClassEntity> = emptyList(),
    val attendanceSelectedTab: Int = 0
)

class MasjidTVViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MasjidDatabase.getDatabase(application, viewModelScope)
    val repository = MasjidRepository(database, application)

    private val _uiState = MutableStateFlow(MasjidTVUiState())
    val uiState: StateFlow<MasjidTVUiState> = _uiState.asStateFlow()

    private var httpServer: LocalHttpServer? = null
    private var clockJob: Job? = null
    private var carouselJob: Job? = null
    private var countdownModeJob: Job? = null
    private var clientSyncJob: Job? = null

    // Track triggered prayers to avoid duplicate alerts within the same minute
    private var lastTriggeredMinute = -1
    private var lastTriggeredPrayer: PrayerName? = null
    private var lastTriggeredMurottalMinute = -1
    private var lastTriggeredMurottalPrayer: PrayerName? = null
    private var lastTriggeredMarkerMinute = -1
    private var lastTriggeredMarkerPrayer: PrayerName? = null
    private var lastImsakTtsDate = ""
    private val spokenImsakCheckpointsToday = mutableSetOf<Int>()

    init {
        val ip = NetworkUtils.getLocalIpAddress(application)
        val url = "http://$ip:8080"
        val qr = try {
            QrCodeUtils.generateQrBitmap(url, 220)
        } catch (t: Throwable) {
            null
        }
        _uiState.update { it.copy(localIpAddress = ip, serverUrl = url, qrCodeBitmap = qr) }

        try {
            ImsakTtsPlayer.init(application)
            AttendanceTtsPlayer.init(application)
        } catch (t: Throwable) {
            android.util.Log.e("MasjidTVViewModel", "TTS Init failed", t)
        }

        try {
            startHttpServer()
        } catch (t: Throwable) {
            android.util.Log.e("MasjidTVViewModel", "HTTP Server start failed", t)
        }

        observeData()
        startClockAndPrayerEngine()
        startCarouselLoop()

        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.seedInitialDataIfEmpty()
            } catch (t: Throwable) {
                android.util.Log.e("MasjidTVViewModel", "Seed initial data failed", t)
            }
        }
    }

    private fun startHttpServer() {
        httpServer = LocalHttpServer(
            port = 8080,
            repository = repository,
            scope = viewModelScope,
            context = getApplication<Application>(),
            uiStateProvider = { _uiState.value },
            onTriggerAction = { action ->
                viewModelScope.launch {
                    if (action.startsWith("rfid_tap:")) {
                        val uid = action.removePrefix("rfid_tap:")
                        processRfidScan(uid)
                    } else {
                        when (action) {
                            "preadhan" -> triggerPreAdhanManual(PrayerName.DZUHUR, 30, forceFriday = false)
                            "preadhan_friday" -> triggerPreAdhanManual(PrayerName.DZUHUR, 30, forceFriday = true)
                            "adhan" -> triggerAdhanManual(PrayerName.DZUHUR, forceFriday = false)
                            "adhan_friday" -> triggerAdhanManual(PrayerName.DZUHUR, forceFriday = true)
                            "iqomah" -> triggerIqomahManual(PrayerName.DZUHUR, 1, forceFriday = false)
                            "iqomah_friday" -> triggerSholatSilentManual(1, forceFriday = true)
                            "sholat" -> triggerSholatSilentManual(1, forceFriday = false)
                            "sholat_friday" -> triggerSholatSilentManual(1, forceFriday = true)
                            "play_murottal" -> playMurottalManual()
                            "stop_murottal" -> stopMurottalManual()
                            "test_tts" -> testImsakTts()
                            "stop_tts" -> ImsakTtsPlayer.stop()
                            "idul_fitri_sim" -> triggerIdulFitriManual()
                            "idul_adha_sim" -> triggerIdulAdhaManual()
                            "tarawih_sim" -> triggerTarawihManual()
                            "stop_fullscreen_video" -> stopFullscreenVideo()
                            "stop_fullscreen_cctv" -> stopFullscreenCctv()
                            "screensaver" -> startScreensaver()
                            "dismiss_screensaver" -> dismissScreensaver()
                            "reset" -> resetToNormalMode()
                            "clear_alert" -> clearEmergencyAlert()
                            "nightsleep" -> triggerNightSleepManual()
                            "wake_nightsleep" -> dismissNightSleep()
                            "clear_welcome_banner" -> clearWelcomeBanner()
                            "restart_telegram" -> syncTelegramBotWorker(_uiState.value.config, forceRestart = true)
                            "refresh_attendance" -> refreshAttendanceSummary()
                            "sound", "test_beep" -> BuzzerSoundPlayer.playPrayerArrivalAlert(getApplication(), _uiState.value.config, viewModelScope)
                        }
                    }
                }
            }
        )
        httpServer?.start()
    }

    private fun observeData() {
        viewModelScope.launch {
            repository.configFlow.collect { cfg ->
                val currentMode = _uiState.value.displayMode
                val updatedMode = when {
                    cfg.fullscreenVideoPlaying && cfg.fullscreenVideoPath.isNotBlank() && currentMode == TVDisplayMode.NORMAL -> TVDisplayMode.FULLSCREEN_VIDEO
                    !cfg.fullscreenVideoPlaying && currentMode == TVDisplayMode.FULLSCREEN_VIDEO -> TVDisplayMode.NORMAL
                    else -> currentMode
                }
                _uiState.update { it.copy(config = cfg, displayMode = updatedMode) }
                updatePrayerCalculation()
                syncTelegramBotWorker(cfg)
                checkAndStartClientSync(cfg)
            }
        }

        viewModelScope.launch {
            repository.dailyImamSchedulesFlow.collect { list ->
                _uiState.update { it.copy(dailyImamSchedules = list) }
            }
        }

        viewModelScope.launch {
            repository.getAttendanceConfigFlow().collect { cfg ->
                if (cfg != null) {
                    _uiState.update { it.copy(attendanceConfig = cfg) }
                }
            }
        }

        refreshAttendanceSummary()

        viewModelScope.launch(Dispatchers.IO) {
            val classes = repository.getClassesSync()
            if (classes.isEmpty()) {
                repository.saveClass(SchoolClassEntity(name = "Tahfidz Al-Qur'an 1", academicYear = "2026/2027", homeroomTeacher = "Ust. Abdullah Mansur", homeroomPhone = "081234567890"))
                repository.saveClass(SchoolClassEntity(name = "Tahfidz Al-Qur'an 2", academicYear = "2026/2027", homeroomTeacher = "Ust. Ahmad Dahlan", homeroomPhone = "081234567891"))
                repository.saveClass(SchoolClassEntity(name = "Kelas 7A - Ula", academicYear = "2026/2027", homeroomTeacher = "Usth. Maryam S.Pd", homeroomPhone = "081234567892"))
                repository.saveClass(SchoolClassEntity(name = "Kelas 8A - Wustha", academicYear = "2026/2027", homeroomTeacher = "Ust. H. Fauzi M.Ag", homeroomPhone = "081234567893"))
                repository.saveClass(SchoolClassEntity(name = "Kelas 9A - Ulya", academicYear = "2026/2027", homeroomTeacher = "Ust. M. Ridwan Lc", homeroomPhone = "081234567894"))
            }
            val students = repository.getStudentsSync()
            if (students.isEmpty()) {
                repository.saveStudent(StudentEntity(nis = "2026001", name = "Ahmad Fauzan", role = "SANTRI", gender = "L", className = "Tahfidz Al-Qur'an 1", rfidUid = "0012345678", parentPhone = "081234567801", parentName = "Bpk. Fauzi"))
                repository.saveStudent(StudentEntity(nis = "2026002", name = "Muhammad Rayhan", role = "SANTRI", gender = "L", className = "Kelas 7A - Ula", rfidUid = "0012345679", parentPhone = "081234567802", parentName = "Bpk. Syarif"))
                repository.saveStudent(StudentEntity(nis = "2026003", name = "Aisyah Nur Ramadhani", role = "SANTRI", gender = "P", className = "Tahfidz Al-Qur'an 1", rfidUid = "0012345680", parentPhone = "081234567803", parentName = "Ibu Siti Rahma"))
                repository.saveStudent(StudentEntity(nis = "2026004", name = "Fathimah Az-Zahra", role = "SANTRI", gender = "P", className = "Kelas 8A - Wustha", rfidUid = "0012345681", parentPhone = "081234567804", parentName = "Bpk. Hamdan"))
                repository.saveStudent(StudentEntity(nis = "2026101", name = "Ust. Abdullah Mansur", role = "GURU", gender = "L", className = "Tahfidz Al-Qur'an 1", rfidUid = "0012345682", parentPhone = "081234567890", parentName = "-"))
            }
            refreshAttendanceSummary()
        }

        viewModelScope.launch {
            repository.getStudentsFlow().collect { list ->
                _uiState.update { it.copy(allStudents = list, totalStudentsCount = list.size) }
            }
        }

        viewModelScope.launch {
            repository.getClassesFlow().collect { list ->
                _uiState.update { it.copy(allClasses = list) }
            }
        }

        viewModelScope.launch {
            repository.financesFlow.collect { list ->
                var inc = 0L
                var exp = 0L
                for (f in list) {
                    if (f.type == TransactionType.INCOME) inc += f.amount else exp += f.amount
                }
                _uiState.update {
                    it.copy(
                        finances = list,
                        totalIncome = inc,
                        totalExpense = exp,
                        balance = inc - exp
                    )
                }
            }
        }

        viewModelScope.launch {
            repository.allFridaySchedulesFlow.collect { list ->
                val tz = IndonesiaCityData.getTimeZone(_uiState.value.config.timezone)
                val cal = Calendar.getInstance(tz)
                val upcoming = resolveUpcomingFridaySchedule(list, cal)
                val weekIndex = getUpcomingFridayWeekIndex(cal)
                _uiState.update {
                    it.copy(
                        allFridaySchedules = list,
                        upcomingFridayWeekIndex = weekIndex,
                        fridaySchedule = upcoming
                    )
                }
            }
        }

        viewModelScope.launch {
            repository.activitiesFlow.collect { acts ->
                _uiState.update { it.copy(activities = acts) }
            }
        }

        viewModelScope.launch {
            repository.activeRunningTextsFlow.collect { texts ->
                _uiState.update { it.copy(activeRunningTexts = texts) }
            }
        }

        viewModelScope.launch {
            repository.activeMediaSlidesFlow.collect { slides ->
                _uiState.update { it.copy(activeMediaSlides = slides) }
            }
        }

        viewModelScope.launch {
            repository.allMediaSlidesFlow.collect { slides ->
                _uiState.update { it.copy(allMediaSlides = slides) }
            }
        }

        viewModelScope.launch {
            repository.allMurottalAudiosFlow.collect { audios ->
                _uiState.update { it.copy(allMurottalAudios = audios) }
            }
        }

        viewModelScope.launch {
            MurottalAudioPlayer.playbackInfo.collect { info ->
                _uiState.update {
                    it.copy(
                        isMurottalPlaying = info.isPlaying,
                        murottalTrackTitle = info.title,
                        murottalQariName = info.qari,
                        murottalSurahName = info.surah
                    )
                }
            }
        }

        viewModelScope.launch {
            repository.tarawihSchedulesFlow.collect { list ->
                val night = resolveActiveTarawihNight(_uiState.value.config, _uiState.value.prayerSchedule?.hijriDateStr)
                val activeSchedule = list.find { it.night == night } ?: list.firstOrNull()
                _uiState.update {
                    it.copy(
                        tarawihSchedules = list,
                        activeTarawihNight = night,
                        activeTarawihSchedule = activeSchedule
                    )
                }
            }
        }
    }

    private var lastStandbyActivityTime = System.currentTimeMillis()
    private var screensaverStartTime = 0L
    private var nightSleepTemporarilyDismissed = false

    private fun startClockAndPrayerEngine() {
        clockJob?.cancel()
        clockJob = viewModelScope.launch {
            while (isActive) {
                val targetTz = IndonesiaCityData.getTimeZone(_uiState.value.config.timezone)
                val cal = Calendar.getInstance(targetTz)
                val hour = cal.get(Calendar.HOUR_OF_DAY)
                val min = cal.get(Calendar.MINUTE)
                val sec = cal.get(Calendar.SECOND)
                val timeStr = String.format(java.util.Locale.getDefault(), "%02d:%02d", hour, min)
                val secStr = String.format(java.util.Locale.getDefault(), "%02d", sec)

                _uiState.update { current ->
                    current.copy(
                        currentCalendar = cal,
                        currentTimeString = timeStr,
                        currentSecondsString = secStr,
                        isBlinkColon = sec % 2 == 0
                    )
                }

                updatePrayerCalculation()

                // Check automatic Pre-Adhan Countdown & Adhan arrival
                val schedule = _uiState.value.prayerSchedule
                val config = _uiState.value.config
                val currentMinuteTotal = hour * 60 + min
                val currentSecsTotal = hour * 3600 + min * 60 + sec
                val todayDateStr = String.format(
                    java.util.Locale.US,
                    "%04d-%02d-%02d",
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.DAY_OF_MONTH)
                )

                val isClientConnected = _uiState.value.config.isClientMode && _uiState.value.clientSyncStatus == "connected"
                if (!isClientConnected && schedule != null) {
                    fun parseSeconds(timeStr: String): Int {
                        val parts = timeStr.split(":")
                        if (parts.size == 2) {
                            val h = parts[0].trim().toIntOrNull() ?: 0
                            val m = parts[1].trim().toIntOrNull() ?: 0
                            return h * 3600 + m * 60
                        }
                        return -1
                    }

                    val prayerCheckList = mutableListOf(
                        PrayerName.SUBUH to parseSeconds(schedule.subuh),
                        PrayerName.DZUHUR to parseSeconds(schedule.dzuhur),
                        PrayerName.ASHAR to parseSeconds(schedule.ashar),
                        PrayerName.MAGHRIB to parseSeconds(schedule.maghrib),
                        PrayerName.ISYA to parseSeconds(schedule.isya)
                    )
                    if (config.idulFitriEnabled && config.idulFitriDate.isNotBlank() && config.idulFitriDate == todayDateStr && config.idulFitriTime.isNotBlank()) {
                        prayerCheckList.add(0, PrayerName.IDUL_FITRI to parseSeconds(config.idulFitriTime))
                    }
                    if (config.idulAdhaEnabled && config.idulAdhaDate.isNotBlank() && config.idulAdhaDate == todayDateStr && config.idulAdhaTime.isNotBlank()) {
                        prayerCheckList.add(0, PrayerName.IDUL_ADHA to parseSeconds(config.idulAdhaTime))
                    }
                    val isFriday = cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

                    for ((pName, pSec) in prayerCheckList) {
                        if (pSec < 0) continue
                        val diffSecs = pSec - currentSecsTotal

                        // 0. Automatic Murottal / Tarhim Check (e.g. 10 minutes before prayer)
                        if (config.murottalEnabled) {
                            val isMurottalActiveForPrayer = when {
                                isFriday && pName == PrayerName.DZUHUR -> config.murottalJumat
                                pName == PrayerName.SUBUH -> config.murottalSubuh
                                pName == PrayerName.DZUHUR -> config.murottalDzuhur
                                pName == PrayerName.ASHAR -> config.murottalAshar
                                pName == PrayerName.MAGHRIB -> config.murottalMaghrib
                                pName == PrayerName.ISYA -> config.murottalIsya
                                else -> false
                            }
                            val murottalThreshold = (config.murottalDurationMinutes.coerceIn(3, 60)) * 60
                            if (isMurottalActiveForPrayer && diffSecs in 1..murottalThreshold) {
                                if (_uiState.value.displayMode == TVDisplayMode.NORMAL &&
                                    !MurottalAudioPlayer.playbackInfo.value.isPlaying &&
                                    lastTriggeredMurottalPrayer != pName
                                ) {
                                    lastTriggeredMurottalPrayer = pName
                                    lastTriggeredMurottalMinute = currentMinuteTotal
                                    playMurottalForPrayer(pName, config)
                                }
                            }
                        }

                        // 1. Pre-Adhan Countdown Check (e.g. 30 seconds before prayer)
                        val preAdhanThreshold = config.preAdhanCountdownSeconds.coerceIn(10, 600)
                        if (config.enablePreAdhanCountdown && diffSecs in 1..preAdhanThreshold) {
                            if (_uiState.value.displayMode == TVDisplayMode.NORMAL || _uiState.value.displayMode == TVDisplayMode.FULLSCREEN_CCTV) {
                                val officers = repository.getActivePrayerOfficers(todayDateStr, pName, isFriday, config, _uiState.value.fridaySchedule)
                                startPreAdhanCountdownFlow(pName, diffSecs, officers, config)
                            }
                            break
                        }

                        // 2. Exact Adhan Arrival Check
                        val pMinute = pSec / 60
                        if (pMinute == currentMinuteTotal && currentMinuteTotal != lastTriggeredMinute) {
                            lastTriggeredMinute = currentMinuteTotal
                            lastTriggeredPrayer = pName
                            if (_uiState.value.displayMode == TVDisplayMode.NORMAL || _uiState.value.displayMode == TVDisplayMode.PRE_ADHAN_COUNTDOWN || _uiState.value.displayMode == TVDisplayMode.FULLSCREEN_CCTV) {
                                val officers = repository.getActivePrayerOfficers(todayDateStr, pName, isFriday, config, _uiState.value.fridaySchedule)
                                startAutomaticAdhanFlow(pName, officers, config)
                            }
                        }
                    }

                    // 2b. Exact Non-Adhan Time Marker Arrival Check (Imsak, Syuruq/Terbit, Dhuha)
                    val markerCheckList = mutableListOf<Pair<PrayerName, Int>>()
                    if (config.showImsak) markerCheckList.add(PrayerName.IMSAK to parseSeconds(schedule.imsak))
                    if (config.showTerbit) markerCheckList.add(PrayerName.TERBIT to parseSeconds(schedule.terbit))
                    if (config.showDhuha) markerCheckList.add(PrayerName.DHUHA to parseSeconds(schedule.dhuha))

                    for ((mName, mSec) in markerCheckList) {
                        if (mSec < 0) continue
                        val mMinute = mSec / 60
                        if (mMinute == currentMinuteTotal && currentMinuteTotal != lastTriggeredMarkerMinute) {
                            lastTriggeredMarkerMinute = currentMinuteTotal
                            lastTriggeredMarkerPrayer = mName
                            if (config.soundAlertEnabled) {
                                BuzzerSoundPlayer.playTimeMarkerChime(viewModelScope)
                            }
                            break
                        }
                    }

                    // 2c. Imsak TTS Countdown Announcement Check (e.g. H-30, H-20, H-15, H-10, H-5, H-0)
                    if (config.imsakTtsEnabled && schedule.imsak.isNotBlank()) {
                        val hijriStr = schedule.hijriDateStr
                        val isRamadhan = hijriStr.contains("Ramadhan", ignoreCase = true) ||
                                hijriStr.contains("Ramadan", ignoreCase = true) ||
                                config.tarawihEnabled
                        if (isRamadhan) {
                            val imsakSec = parseSeconds(schedule.imsak)
                            if (imsakSec > 0) {
                                val diffSecsToImsak = imsakSec - currentSecsTotal
                                checkAndTriggerImsakTts(diffSecsToImsak, config, todayDateStr)
                            }
                        }
                    }
                }

                // 3. Auto-Rotate Multi-Camera CCTV (Auto-Tour)
                if (_uiState.value.displayMode == TVDisplayMode.FULLSCREEN_CCTV && config.cctvAutoRotateEnabled) {
                    val activeCameras = config.getCctvCameras().filter { it.isEnabled }
                    if (activeCameras.size > 1) {
                        val interval = config.cctvAutoRotateIntervalSeconds.coerceIn(5, 300)
                        if (sec % interval == 0) {
                            val currentIndex = activeCameras.indexOfFirst { it.id == config.cctvActiveCameraId }
                            val nextIndex = if (currentIndex >= 0) (currentIndex + 1) % activeCameras.size else 0
                            val nextCam = activeCameras[nextIndex]
                            repository.switchActiveCctvCamera(nextCam.id)
                        }
                    }
                }

                // 3b. Auto-dismiss emergency alert if duration expired
                if (config.emergencyAlertText.isNotBlank() && config.emergencyAlertTimestamp > 0) {
                    val durationMillis = config.emergencyAlertDurationMinutes.coerceAtLeast(1) * 60 * 1000L
                    if (System.currentTimeMillis() - config.emergencyAlertTimestamp >= durationMillis) {
                        clearEmergencyAlert()
                    }
                }

                // 4. Manual Schedule by Time (HH:mm)
                if (config.cctvScheduleEnabled && config.cctvScheduleStartTime.isNotBlank() && config.cctvScheduleEndTime.isNotBlank()) {
                    val dayName = when (cal.get(Calendar.DAY_OF_WEEK)) {
                        Calendar.SUNDAY -> "AHAD"
                        Calendar.MONDAY -> "SENIN"
                        Calendar.TUESDAY -> "SELASA"
                        Calendar.WEDNESDAY -> "RABU"
                        Calendar.THURSDAY -> "KAMIS"
                        Calendar.FRIDAY -> "JUMAT"
                        Calendar.SATURDAY -> "SABTU"
                        else -> "ALL"
                    }
                    val daysList = config.cctvScheduleDays.uppercase().split(",").map { it.trim() }
                    val isDayMatched = daysList.contains("ALL") || daysList.contains(dayName) || (dayName == "AHAD" && daysList.contains("MINGGU"))

                    if (isDayMatched) {
                        val isInsideWindow = timeStr >= config.cctvScheduleStartTime && timeStr < config.cctvScheduleEndTime
                        if (isInsideWindow && _uiState.value.displayMode == TVDisplayMode.NORMAL) {
                            val targetCam = if (config.cctvScheduleCameraId.isNotBlank()) {
                                config.getCctvCameras().firstOrNull { it.id == config.cctvScheduleCameraId } ?: config.getActiveCctvCamera()
                            } else {
                                config.getActiveCctvCamera()
                            }
                            if (targetCam != null && targetCam.streamUrl.isNotBlank()) {
                                repository.playFullscreenCctv(targetCam.streamUrl, targetCam.name, targetCam.isMuted)
                            }
                        } else if (!isInsideWindow && _uiState.value.displayMode == TVDisplayMode.FULLSCREEN_CCTV && config.cctvStreamEnabled) {
                            if (timeStr >= config.cctvScheduleEndTime && sec == 0) {
                                repository.stopFullscreenCctv()
                            }
                        }
                    }
                }

                // 5. Automatic WhatsApp Gateway Reminders (Kamis & Jum'at pk 09:00 WIB)
                if (sec == 0 && config.waGatewayEnabled && config.waGatewayToken.isNotBlank()) {
                    checkAndTriggerWhatsAppReminders(cal, config, todayDateStr)
                }

                // 6. Automatic Screensaver / Fullscreen Slideshow Check
                if (config.screensaverEnabled) {
                    val currentMode = _uiState.value.displayMode
                    val nextInfo = _uiState.value.nextPrayerInfo
                    val isCloseToPrayer = nextInfo != null && nextInfo.remainingSeconds in 1..180

                    if (currentMode == TVDisplayMode.NORMAL) {
                        val idleMinutes = (System.currentTimeMillis() - lastStandbyActivityTime) / 60_000L
                        val targetIdle = config.screensaverIdleMinutes.coerceAtLeast(1)
                        if (idleMinutes >= targetIdle && !isCloseToPrayer) {
                            screensaverStartTime = System.currentTimeMillis()
                            _uiState.update { it.copy(displayMode = TVDisplayMode.SCREENSAVER) }
                        }
                    } else if (currentMode == TVDisplayMode.SCREENSAVER) {
                        if (isCloseToPrayer) {
                            dismissScreensaver()
                        } else if (config.screensaverDurationMinutes > 0) {
                            val elapsedMinutes = (System.currentTimeMillis() - screensaverStartTime) / 60_000L
                            if (elapsedMinutes >= config.screensaverDurationMinutes) {
                                dismissScreensaver()
                            }
                        }
                    }
                }

                // 7. Automatic Night Sleep / Dimmer Check (Otomatis Redup Malam Hari jam 23:00 - Menjelang Subuh)
                if (config.nightSleepEnabled) {
                    val currentTimeStr = String.format(Locale.getDefault(), "%02d:%02d", hour, min)
                    val start = config.nightSleepStartTime.ifBlank { "23:00" }
                    val end = config.nightSleepEndTime.ifBlank { "03:30" }
                    val isNightTime = if (start <= end) (currentTimeStr in start..end) else (currentTimeStr >= start || currentTimeStr < end)

                    if (isNightTime && !_uiState.value.isNightSleepActive && !nightSleepTemporarilyDismissed) {
                        _uiState.update { it.copy(isNightSleepActive = true) }
                        if (config.nightSleepMuteAudio && _uiState.value.isMurottalPlaying) {
                            stopMurottalManual()
                        }
                    } else if (!isNightTime && (_uiState.value.isNightSleepActive || nightSleepTemporarilyDismissed)) {
                        nightSleepTemporarilyDismissed = false
                        _uiState.update { it.copy(isNightSleepActive = false) }
                    }
                } else if (_uiState.value.isNightSleepActive) {
                    _uiState.update { it.copy(isNightSleepActive = false) }
                }

                // 8. Welcome Banner Expiry Check
                if (config.welcomeBannerEnabled && config.welcomeBannerTimestamp > 0L) {
                    val elapsedMinutes = (System.currentTimeMillis() - config.welcomeBannerTimestamp) / 60_000L
                    if (elapsedMinutes >= config.welcomeBannerDurationMinutes) {
                        clearWelcomeBanner()
                    }
                }

                // 9. Daily Hadith Automatic Update
                if (config.autoDailyHadith && (sec == 0 || _uiState.value.todayDailyHadith == null)) {
                    val hadith = com.cyber004.masjidkutv.data.prayer.DailyHadithProvider.getHadithForToday()
                    if (_uiState.value.todayDailyHadith?.id != hadith.id) {
                        _uiState.update { it.copy(todayDailyHadith = hadith) }
                    }
                }

                delay(1000)
            }
        }
    }

    private var isSendingWaReminder = false

    private fun checkAndTriggerWhatsAppReminders(cal: Calendar, config: MosqueConfig, todayDateStr: String) {
        if (isSendingWaReminder) return
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val hour = cal.get(Calendar.HOUR_OF_DAY)

        // 1. Thursday reminder at waGatewaySendThursdayHour (default 9:00 AM)
        if (dayOfWeek == Calendar.THURSDAY && hour >= config.waGatewaySendThursdayHour && config.waGatewayLastSentThursdayDate != todayDateStr) {
            isSendingWaReminder = true
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    val schedule = _uiState.value.fridaySchedule
                    val tzName = IndonesiaCityData.getTimezoneName(config.timezone)
                    val prayerTimeStr = (_uiState.value.prayerSchedule?.dzuhur ?: "11:50") + " $tzName"
                    val logList = mutableListOf<String>()

                    val officers = listOf(
                        Triple(schedule.khotib, schedule.khotibPhone, "Khotib Sholat Jum'at"),
                        Triple(schedule.imam, schedule.imamPhone, "Imam Sholat Jum'at"),
                        Triple(schedule.muadzin, schedule.muadzinPhone, "Muadzin Sholat Jum'at"),
                        Triple(schedule.bilal, schedule.bilalPhone, "Bilal Sholat Jum'at")
                    )

                    for ((name, phone, role) in officers) {
                        if (phone.isNotBlank()) {
                            val msg = com.cyber004.masjidkutv.notification.WhatsAppGatewayManager.formatFridayMessage(
                                template = config.waGatewayTemplateThursday,
                                config = config,
                                schedule = schedule,
                                officerName = name,
                                roleName = role,
                                prayerTimeStr = prayerTimeStr
                            )
                            val res = com.cyber004.masjidkutv.notification.WhatsAppGatewayManager.sendMessage(
                                config = config,
                                targetPhone = phone,
                                messageText = msg
                            )
                            logList.add("$role ($name): ${if (res.success) "Sukses" else "Gagal (${res.message})"}")
                        } else if (name.isNotBlank()) {
                            // Nama ada tapi nomor kosong — catat agar admin tahu
                            logList.add("$role ($name): Dilewati (nomor HP belum diisi)")
                        }
                    }

                    val logSummary = "[Auto Kamis $todayDateStr] " +
                        if (logList.isEmpty()) "Tidak ada petugas dengan nomor HP terdaftar"
                        else logList.joinToString(" | ")
                    repository.updateWaGatewayLastSent(thursdayDate = todayDateStr, logJson = logSummary)
                } catch (e: Throwable) {
                    // Tandai tanggal sudah dicoba agar tidak looping terus
                    try {
                        repository.updateWaGatewayLastSent(
                            thursdayDate = todayDateStr,
                            logJson = "[Auto Kamis $todayDateStr] ERROR: ${e.message}"
                        )
                    } catch (_: Throwable) {}
                } finally {
                    isSendingWaReminder = false
                }
            }
        }

        // 2. Friday reminder at waGatewaySendFridayHour (default 9:00 AM)
        else if (dayOfWeek == Calendar.FRIDAY && hour >= config.waGatewaySendFridayHour && config.waGatewayLastSentFridayDate != todayDateStr) {
            isSendingWaReminder = true
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    val schedule = _uiState.value.fridaySchedule
                    val tzName = IndonesiaCityData.getTimezoneName(config.timezone)
                    val prayerTimeStr = (_uiState.value.prayerSchedule?.dzuhur ?: "11:50") + " $tzName"
                    val logList = mutableListOf<String>()

                    val officers = listOf(
                        Triple(schedule.khotib, schedule.khotibPhone, "Khotib Sholat Jum'at"),
                        Triple(schedule.imam, schedule.imamPhone, "Imam Sholat Jum'at"),
                        Triple(schedule.muadzin, schedule.muadzinPhone, "Muadzin Sholat Jum'at"),
                        Triple(schedule.bilal, schedule.bilalPhone, "Bilal Sholat Jum'at")
                    )

                    for ((name, phone, role) in officers) {
                        if (phone.isNotBlank()) {
                            val msg = com.cyber004.masjidkutv.notification.WhatsAppGatewayManager.formatFridayMessage(
                                template = config.waGatewayTemplateFriday,
                                config = config,
                                schedule = schedule,
                                officerName = name,
                                roleName = role,
                                prayerTimeStr = prayerTimeStr
                            )
                            val res = com.cyber004.masjidkutv.notification.WhatsAppGatewayManager.sendMessage(
                                config = config,
                                targetPhone = phone,
                                messageText = msg
                            )
                            logList.add("$role ($name): ${if (res.success) "Sukses" else "Gagal (${res.message})"}")
                        } else if (name.isNotBlank()) {
                            logList.add("$role ($name): Dilewati (nomor HP belum diisi)")
                        }
                    }

                    val logSummary = "[Auto Jum'at $todayDateStr] " +
                        if (logList.isEmpty()) "Tidak ada petugas dengan nomor HP terdaftar"
                        else logList.joinToString(" | ")
                    repository.updateWaGatewayLastSent(fridayDate = todayDateStr, logJson = logSummary)
                } catch (e: Throwable) {
                    // Tandai tanggal sudah dicoba agar tidak looping terus
                    try {
                        repository.updateWaGatewayLastSent(
                            fridayDate = todayDateStr,
                            logJson = "[Auto Jum'at $todayDateStr] ERROR: ${e.message}"
                        )
                    } catch (_: Throwable) {}
                } finally {
                    isSendingWaReminder = false
                }
            }
        }
    }

    private fun updatePrayerCalculation() {
        val config = _uiState.value.config
        val targetTz = IndonesiaCityData.getTimeZone(config.timezone)
        val cal = Calendar.getInstance(targetTz)
        val schedule = PrayerCalculator.calculatePrayerTimes(cal, config)
        val nextInfo = PrayerCalculator.getNextPrayerInfo(cal, schedule, config)
        val activePhbi = if (config.phbiReminderEnabled) {
            PhbiHelper.calculateActivePhbi(
                calendar = cal,
                adjustmentDays = config.hijriAdjustmentDays,
                daysBefore = config.phbiDaysBefore,
                simulationEventId = config.phbiSimulationEventId,
                customEventsJson = config.phbiCustomEventsJson
            )
        } else null

        _uiState.update {
            it.copy(
                prayerSchedule = schedule,
                nextPrayerInfo = nextInfo,
                activePhbiEvent = activePhbi
            )
        }
    }

    private fun getActiveSlideCount(): Int {
        val state = _uiState.value
        val config = state.config

        var count = 0
        if (config.showFinancialReport) count++
        if (config.showFridayOfficers) count++
        if (config.tarawihEnabled && config.tarawihShowSlide && state.activeTarawihSchedule != null) count++
        if (config.showActivities) count++
        if (config.showDailyMaklumat) count++
        if (config.showQrisCard) count++
        if (config.showDailyHadith) count++
        if (config.phbiReminderEnabled && config.phbiShowInCarousel && state.activePhbiEvent != null) count++
        if (config.showYoutubeLiveSlide && config.youtubeLiveUrl.isNotBlank()) count++
        if (config.showCctvSlide && config.cctvStreamUrl.isNotBlank()) count++
        count += state.activeMediaSlides.size

        return count
    }

    private fun startCarouselLoop() {
        carouselJob?.cancel()
        carouselJob = viewModelScope.launch {
            while (isActive) {
                val interval = (_uiState.value.config.carouselIntervalSeconds.coerceAtLeast(8)) * 1000L
                delay(interval)
                if (!_uiState.value.config.isClientMode && _uiState.value.displayMode == TVDisplayMode.NORMAL && !_uiState.value.showSettingsDialog) {
                    val totalSlides = getActiveSlideCount()
                    if (totalSlides > 0) {
                        _uiState.update {
                            it.copy(currentSlideIndex = (it.currentSlideIndex + 1) % totalSlides)
                        }
                    }
                }
            }
        }
    }

    fun setCarouselSlide(index: Int) {
        val totalSlides = getActiveSlideCount()
        _uiState.update { it.copy(currentSlideIndex = index.coerceIn(0, totalSlides - 1)) }
    }

    private fun startPreAdhanCountdownFlow(
        prayer: PrayerName,
        initialSeconds: Int,
        officers: ActivePrayerOfficers,
        config: MosqueConfig
    ) {
        countdownModeJob?.cancel()
        MurottalAudioPlayer.stopWithFadeOut(1200L)
        countdownModeJob = viewModelScope.launch {
            var secs = initialSeconds
            _uiState.update {
                it.copy(
                    displayMode = TVDisplayMode.PRE_ADHAN_COUNTDOWN,
                    adhanPrayerName = prayer,
                    preAdhanRemainingSeconds = secs,
                    activeImamName = officers.imam,
                    activeMuadzinName = officers.muadzin,
                    activeKhotibName = officers.khotib,
                    activeBilalName = officers.bilal,
                    isFridayPrayer = officers.isFriday,
                    isHariRaya = officers.isHariRaya,
                    hariRayaEventTitle = officers.eventTitle
                )
            }

            while (secs > 0) {
                delay(1000)
                secs--
                _uiState.update { it.copy(preAdhanRemainingSeconds = secs) }
                if (secs in 1..5 && config.soundAlertEnabled) {
                    BuzzerSoundPlayer.playCountdownBeep(false, config, getApplication())
                }
            }

            // Move to Adhan
            startAutomaticAdhanFlow(prayer, officers, config)
        }
    }

    private fun startAutomaticAdhanFlow(
        prayer: PrayerName,
        officers: ActivePrayerOfficers,
        config: MosqueConfig
    ) {
        countdownModeJob?.cancel()
        MurottalAudioPlayer.stop()
        countdownModeJob = viewModelScope.launch {
            // 1. Play Adhan Arrival Chime & Show Adhan Screen for 30 seconds
            if (config.soundAlertEnabled) {
                BuzzerSoundPlayer.playPrayerArrivalAlert(getApplication(), config, viewModelScope)
            }
            _uiState.update {
                it.copy(
                    displayMode = TVDisplayMode.ADHAN,
                    adhanPrayerName = prayer,
                    activeImamName = officers.imam,
                    activeMuadzinName = officers.muadzin,
                    activeKhotibName = officers.khotib,
                    activeBilalName = officers.bilal,
                    isFridayPrayer = officers.isFriday,
                    isHariRaya = officers.isHariRaya,
                    hariRayaEventTitle = officers.eventTitle
                )
            }
            delay(30_000) // 30 seconds adhan splash

            // Check if this is Friday Dzuhur
            val isFridayNow = officers.isFriday || (_uiState.value.currentCalendar.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY && prayer == PrayerName.DZUHUR)

            if (isFridayNow && prayer == PrayerName.DZUHUR && !officers.isHariRaya) {
                // KHUSUS HARI JUM'AT:
                // Setelah adzan berkumandang, TV LANGSUNG masuk ke Mode Layar Hemat Daya Khutbah & Sholat Jum'at
                // Tanpa hitung mundur iqomah dan tanpa suara beep buzzer yang dapat mengganggu jalannya khutbah!
                val fridayMinutes = if (config.iqomahJumat > 0) config.iqomahJumat else (config.sholatDurationMinutes + 20)
                var fridaySeconds = (fridayMinutes.coerceAtLeast(5)) * 60
                _uiState.update {
                    it.copy(
                        displayMode = TVDisplayMode.SHOLAT_SILENT,
                        adhanPrayerName = prayer,
                        sholatSilentRemainingSeconds = fridaySeconds,
                        activeImamName = officers.imam,
                        activeMuadzinName = officers.muadzin,
                        activeKhotibName = officers.khotib,
                        activeBilalName = officers.bilal,
                        isFridayPrayer = true,
                        isHariRaya = false
                    )
                }

                while (fridaySeconds > 0) {
                    delay(1000)
                    fridaySeconds--
                    _uiState.update { it.copy(sholatSilentRemainingSeconds = fridaySeconds) }
                }
            } else {
                // HARI BIASA & HARI RAYA:
                // 2. Iqomah Countdown
                val iqomahMinutes = when (prayer) {
                    PrayerName.SUBUH -> config.iqomahSubuh
                    PrayerName.DZUHUR -> config.iqomahDzuhur
                    PrayerName.ASHAR -> config.iqomahAshar
                    PrayerName.MAGHRIB -> config.iqomahMaghrib
                    PrayerName.ISYA -> config.iqomahIsya
                    PrayerName.IDUL_FITRI -> config.idulFitriIqomahMinutes
                    PrayerName.IDUL_ADHA -> config.idulAdhaIqomahMinutes
                    else -> 10
                }
                var iqomahSeconds = iqomahMinutes * 60
                _uiState.update {
                    it.copy(
                        displayMode = TVDisplayMode.IQOMAH_COUNTDOWN,
                        adhanPrayerName = prayer,
                        iqomahRemainingSeconds = iqomahSeconds,
                        activeImamName = officers.imam,
                        activeMuadzinName = officers.muadzin,
                        activeKhotibName = officers.khotib,
                        activeBilalName = officers.bilal,
                        isFridayPrayer = officers.isFriday,
                        isHariRaya = officers.isHariRaya,
                        hariRayaEventTitle = officers.eventTitle
                    )
                }

                while (iqomahSeconds > 0) {
                    delay(1000)
                    iqomahSeconds--
                    _uiState.update { it.copy(iqomahRemainingSeconds = iqomahSeconds) }
                    if (iqomahSeconds in 1..5 && config.soundAlertEnabled) {
                        BuzzerSoundPlayer.playCountdownBeep(false, config, getApplication())
                    }
                }

                // Final Iqomah Beep
                if (config.soundAlertEnabled) {
                    BuzzerSoundPlayer.playCountdownBeep(true, config, getApplication())
                }

                // 3. Sholat Silent / Dimmed Mode (Mode Layar Hemat Daya Sholat Berjamaah)
                val sholatMinutes = when (prayer) {
                    PrayerName.IDUL_FITRI -> config.idulFitriSholatMinutes
                    PrayerName.IDUL_ADHA -> config.idulAdhaSholatMinutes
                    else -> config.sholatDurationMinutes
                }
                var sholatSeconds = (sholatMinutes.coerceAtLeast(3)) * 60
                _uiState.update {
                    it.copy(
                        displayMode = TVDisplayMode.SHOLAT_SILENT,
                        adhanPrayerName = prayer,
                        sholatSilentRemainingSeconds = sholatSeconds,
                        activeImamName = officers.imam,
                        activeMuadzinName = officers.muadzin,
                        activeKhotibName = officers.khotib,
                        activeBilalName = officers.bilal,
                        isFridayPrayer = officers.isFriday,
                        isHariRaya = officers.isHariRaya,
                        hariRayaEventTitle = officers.eventTitle
                    )
                }

                while (sholatSeconds > 0) {
                    delay(1000)
                    sholatSeconds--
                    _uiState.update { it.copy(sholatSilentRemainingSeconds = sholatSeconds) }
                }
            }

            // 4. Return to normal or Auto-Play CCTV after prayer
            if (config.cctvAutoPlayAfterPrayer) {
                val prayerStr = prayer.name.uppercase()
                val isFridayDzhur = officers.isFriday && prayer == PrayerName.DZUHUR
                val waktuList = config.cctvAfterPrayerWaktu.uppercase().split(",").map { it.trim() }
                val isWaktuMatched = waktuList.contains(prayerStr) || (isFridayDzhur && (waktuList.contains("JUMAT") || waktuList.contains("JUM'AT")))
                if (isWaktuMatched) {
                    val cameras = config.getCctvCameras()
                    val targetCam = if (config.cctvAfterPrayerCameraId.isNotBlank()) {
                        cameras.firstOrNull { it.id == config.cctvAfterPrayerCameraId } ?: config.getActiveCctvCamera()
                    } else {
                        config.getActiveCctvCamera()
                    }
                    if (targetCam != null && targetCam.streamUrl.isNotBlank()) {
                        startCctvAutoPlayAfterPrayer(targetCam, config.cctvAfterPrayerDurationMinutes)
                        return@launch
                    }
                }
            }

            resetToNormalMode()
        }
    }

    fun triggerIdulFitriManual() {
        countdownModeJob?.cancel()
        MurottalAudioPlayer.stop()
        countdownModeJob = viewModelScope.launch {
            val cal = _uiState.value.currentCalendar
            val todayDateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(cal.time)
            val config = _uiState.value.config
            val officers = repository.getActivePrayerOfficers(todayDateStr, PrayerName.IDUL_FITRI, false, config, _uiState.value.fridaySchedule)
            startPreAdhanCountdownFlow(PrayerName.IDUL_FITRI, 15, officers, config)
        }
    }

    fun triggerIdulAdhaManual() {
        countdownModeJob?.cancel()
        MurottalAudioPlayer.stop()
        countdownModeJob = viewModelScope.launch {
            val cal = _uiState.value.currentCalendar
            val todayDateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(cal.time)
            val config = _uiState.value.config
            val officers = repository.getActivePrayerOfficers(todayDateStr, PrayerName.IDUL_ADHA, false, config, _uiState.value.fridaySchedule)
            startPreAdhanCountdownFlow(PrayerName.IDUL_ADHA, 15, officers, config)
        }
    }

    fun triggerTarawihManual() {
        countdownModeJob?.cancel()
        MurottalAudioPlayer.stop()
        countdownModeJob = viewModelScope.launch {
            val night = _uiState.value.activeTarawihNight
            val schedule = _uiState.value.activeTarawihSchedule 
                ?: repository.getTarawihScheduleForNight(night)
                ?: repository.getTarawihSchedules().firstOrNull()
            val kultumTitle = if (schedule?.judulKultum?.isNotBlank() == true) " • ${schedule.judulKultum}" else ""
            val officers = ActivePrayerOfficers(
                imam = schedule?.imamTarawih?.takeIf { it.isNotBlank() } ?: "Ust. H. Ahmad Dahlan, Lc.",
                muadzin = schedule?.bilalTarawih?.takeIf { it.isNotBlank() } ?: "Akhi Muhammad Syahril",
                khotib = (schedule?.penceramah?.takeIf { it.isNotBlank() } ?: "Ust. Dr. H. Fathurrahman, M.Ag") + kultumTitle,
                bilal = schedule?.imamWitir?.takeIf { it.isNotBlank() } ?: "Ust. Farhan Al-Hafizh",
                isFriday = false,
                isHariRaya = true,
                eventTitle = "SHOLAT TARAWIH & KULTUM (MALAM KE-$night RAMADHAN)"
            )
            startPreAdhanCountdownFlow(PrayerName.ISYA, 15, officers, _uiState.value.config)
        }
    }



    fun triggerPreAdhanManual(prayer: PrayerName = PrayerName.DZUHUR, durationSeconds: Int = 30, forceFriday: Boolean = false) {
        countdownModeJob?.cancel()
        countdownModeJob = viewModelScope.launch {
            val cal = _uiState.value.currentCalendar
            val isFriday = forceFriday || cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
            val todayDateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(cal.time)
            val officers = repository.getActivePrayerOfficers(todayDateStr, prayer, isFriday, _uiState.value.config, _uiState.value.fridaySchedule)
            startPreAdhanCountdownFlow(prayer, durationSeconds, officers, _uiState.value.config)
        }
    }

    fun triggerAdhanManual(prayer: PrayerName = PrayerName.DZUHUR, forceFriday: Boolean = false) {
        countdownModeJob?.cancel()
        countdownModeJob = viewModelScope.launch {
            val cal = _uiState.value.currentCalendar
            val isFriday = forceFriday || cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
            val todayDateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(cal.time)
            val officers = repository.getActivePrayerOfficers(todayDateStr, prayer, isFriday, _uiState.value.config, _uiState.value.fridaySchedule)
            if (_uiState.value.config.soundAlertEnabled) {
                BuzzerSoundPlayer.playAdhanArrivalChime(viewModelScope)
            }
            _uiState.update {
                it.copy(
                    displayMode = TVDisplayMode.ADHAN,
                    adhanPrayerName = prayer,
                    activeImamName = officers.imam,
                    activeMuadzinName = officers.muadzin,
                    activeKhotibName = officers.khotib,
                    activeBilalName = officers.bilal,
                    isFridayPrayer = officers.isFriday,
                    isHariRaya = officers.isHariRaya,
                    hariRayaEventTitle = officers.eventTitle
                )
            }
            if (isFriday && prayer == PrayerName.DZUHUR) {
                // Untuk simulasi Jumat: setelah tayang adzan 10 detik, otomatis masuk Mode Hemat Daya Khutbah & Sholat
                delay(10_000)
                triggerSholatSilentManual(1, forceFriday = true)
            }
        }
    }

    fun triggerIqomahManual(prayer: PrayerName = PrayerName.DZUHUR, durationMinutes: Int = 1, forceFriday: Boolean = false) {
        countdownModeJob?.cancel()
        countdownModeJob = viewModelScope.launch {
            val cal = _uiState.value.currentCalendar
            val isFriday = forceFriday || cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
            val todayDateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(cal.time)
            val officers = repository.getActivePrayerOfficers(todayDateStr, prayer, isFriday, _uiState.value.config, _uiState.value.fridaySchedule)
            var secs = durationMinutes * 60
            _uiState.update {
                it.copy(
                    displayMode = TVDisplayMode.IQOMAH_COUNTDOWN,
                    adhanPrayerName = prayer,
                    iqomahRemainingSeconds = secs,
                    activeImamName = officers.imam,
                    activeMuadzinName = officers.muadzin,
                    activeKhotibName = officers.khotib,
                    activeBilalName = officers.bilal,
                    isFridayPrayer = officers.isFriday
                )
            }
            while (secs > 0) {
                delay(1000)
                secs--
                _uiState.update { it.copy(iqomahRemainingSeconds = secs) }
                if (secs in 1..5) {
                    BuzzerSoundPlayer.playCountdownBeep(false, _uiState.value.config, getApplication())
                }
            }
            BuzzerSoundPlayer.playCountdownBeep(true, _uiState.value.config, getApplication())
            triggerSholatSilentManual(1, forceFriday)
        }
    }

    fun triggerSholatSilentManual(durationMinutes: Int = 1, forceFriday: Boolean = false) {
        countdownModeJob?.cancel()
        countdownModeJob = viewModelScope.launch {
            val cal = _uiState.value.currentCalendar
            val isFriday = forceFriday || cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
            val prayer = if (isFriday) PrayerName.DZUHUR else _uiState.value.adhanPrayerName
            val todayDateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(cal.time)
            val officers = repository.getActivePrayerOfficers(todayDateStr, prayer, isFriday, _uiState.value.config, _uiState.value.fridaySchedule)
            var secs = durationMinutes * 60
            _uiState.update {
                it.copy(
                    displayMode = TVDisplayMode.SHOLAT_SILENT,
                    adhanPrayerName = prayer,
                    sholatSilentRemainingSeconds = secs,
                    activeImamName = officers.imam,
                    activeMuadzinName = officers.muadzin,
                    activeKhotibName = officers.khotib,
                    activeBilalName = officers.bilal,
                    isFridayPrayer = officers.isFriday
                )
            }
            while (secs > 0) {
                delay(1000)
                secs--
                _uiState.update { it.copy(sholatSilentRemainingSeconds = secs) }
            }
            resetToNormalMode()
        }
    }

    fun addDailyImamSchedule(date: String, prayerName: PrayerName, imamName: String, muadzinName: String = "", notes: String = "") {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addDailyImamSchedule(date, prayerName, imamName, muadzinName, notes)
        }
    }

    fun deleteDailyImamSchedule(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteDailyImamSchedule(id)
        }
    }

    fun saveTarawihSchedule(schedule: TarawihSchedule) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveTarawihSchedule(schedule)
        }
    }

    fun saveAllTarawihSchedules(schedules: List<TarawihSchedule>) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveAllTarawihSchedules(schedules)
        }
    }

    fun populateDefaultTarawihSchedules() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.populateDefaultTarawihSchedules()
        }
    }

    fun resetToNormalMode() {
        countdownModeJob?.cancel()
        MurottalAudioPlayer.stop()
        _uiState.update { it.copy(displayMode = TVDisplayMode.NORMAL) }
    }

    fun playMurottalForPrayer(prayer: PrayerName, config: MosqueConfig) {
        viewModelScope.launch {
            if (config.murottalSourceType == "MANUAL_UPLOAD") {
                val prayerAudios = repository.getMurottalAudiosForPrayer(prayer.name)
                val targetAudio = prayerAudios.find { it.isDefault } ?: prayerAudios.firstOrNull()
                if (targetAudio != null && File(targetAudio.filePath).exists()) {
                    MurottalAudioPlayer.playFile(
                        context = getApplication(),
                        filePath = targetAudio.filePath,
                        title = targetAudio.title,
                        qari = targetAudio.qari,
                        surah = targetAudio.surah,
                        volumePercent = config.murottalVolume
                    )
                    return@launch
                } else if (config.murottalCustomAudioPath.isNotBlank() && File(config.murottalCustomAudioPath).exists()) {
                    MurottalAudioPlayer.playFile(
                        context = getApplication(),
                        filePath = config.murottalCustomAudioPath,
                        title = "Murottal Kustom",
                        qari = "Qari Pilihan",
                        surah = "Tartil Al-Qur'an",
                        volumePercent = config.murottalVolume
                    )
                    return@launch
                }
            }

            // Default to Preset
            val presetId = if (prayer == PrayerName.SUBUH && config.murottalSelectedPresetId == "tarhim_subuh") {
                "tarhim_subuh"
            } else {
                config.murottalSelectedPresetId.ifBlank { "mishary_ar_rahman" }
            }
            MurottalAudioPlayer.playPresetById(presetId, config.murottalVolume)
        }
    }

    fun playMurottalManual(presetId: String? = null, filePath: String? = null, qari: String? = null, surah: String? = null) {
        val config = _uiState.value.config
        if (!filePath.isNullOrBlank()) {
            MurottalAudioPlayer.playFile(
                context = getApplication(),
                filePath = filePath,
                title = surah ?: "Murottal Al-Qur'an",
                qari = qari ?: "Qari Pilihan",
                surah = surah ?: "Tartil Al-Qur'an",
                volumePercent = config.murottalVolume
            )
        } else {
            val pId = presetId ?: config.murottalSelectedPresetId
            MurottalAudioPlayer.playPresetById(pId, config.murottalVolume)
        }
    }

    fun stopMurottalManual() {
        MurottalAudioPlayer.stop()
    }

    fun setMurottalPreset(presetId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.setMurottalPreset(presetId)
        }
    }

    fun updateYoutubeLiveConfig(
        url: String,
        enabled: Boolean,
        title: String = "Live Streaming Masjid",
        showSlide: Boolean = false,
        isMuted: Boolean = false
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateYoutubeLiveConfig(url, enabled, title, showSlide, isMuted)
        }
    }

    fun playFullscreenVideo(filePath: String, title: String = "", isMuted: Boolean = false) {
        viewModelScope.launch {
            repository.playFullscreenVideo(filePath, title, isMuted)
            _uiState.update { it.copy(displayMode = TVDisplayMode.FULLSCREEN_VIDEO) }
        }
    }

    fun stopFullscreenVideo() {
        viewModelScope.launch {
            repository.stopFullscreenVideo()
            _uiState.update { it.copy(displayMode = TVDisplayMode.NORMAL) }
        }
    }

    fun startScreensaver() {
        if (_uiState.value.displayMode == TVDisplayMode.NORMAL) {
            screensaverStartTime = System.currentTimeMillis()
            _uiState.update { it.copy(displayMode = TVDisplayMode.SCREENSAVER) }
        }
    }

    fun dismissScreensaver() {
        lastStandbyActivityTime = System.currentTimeMillis()
        if (_uiState.value.displayMode == TVDisplayMode.SCREENSAVER) {
            _uiState.update { it.copy(displayMode = TVDisplayMode.NORMAL) }
        }
    }

    fun onUserInteraction() {
        lastStandbyActivityTime = System.currentTimeMillis()
        if (_uiState.value.displayMode == TVDisplayMode.SCREENSAVER) {
            dismissScreensaver()
        }
        if (_uiState.value.isNightSleepActive) {
            dismissNightSleep()
        }
    }

    fun dismissNightSleep() {
        nightSleepTemporarilyDismissed = true
        _uiState.update { it.copy(isNightSleepActive = false) }
    }

    fun triggerNightSleepManual() {
        nightSleepTemporarilyDismissed = false
        _uiState.update { it.copy(isNightSleepActive = true) }
        if (_uiState.value.config.nightSleepMuteAudio && _uiState.value.isMurottalPlaying) {
            stopMurottalManual()
        }
    }

    fun saveNightSleepConfig(
        enabled: Boolean,
        startTime: String,
        endTime: String,
        style: String = "STANDBY",
        muteAudio: Boolean = true
    ) {
        viewModelScope.launch {
            val updated = _uiState.value.config.copyExtras(
                nightSleepEnabled = enabled,
                nightSleepStartTime = startTime,
                nightSleepEndTime = endTime,
                nightSleepStyle = style,
                nightSleepMuteAudio = muteAudio
            )
            repository.saveConfig(updated)
        }
    }

    fun setWelcomeBanner(
        guestName: String,
        subtitle: String = "",
        title: String = "Ahlan Wa Sahlan",
        durationMinutes: Int = 30
    ) {
        viewModelScope.launch {
            val updated = _uiState.value.config.copyExtras(
                welcomeBannerEnabled = true,
                welcomeBannerTitle = title,
                welcomeBannerGuestName = guestName,
                welcomeBannerSubtitle = subtitle,
                welcomeBannerDurationMinutes = durationMinutes,
                welcomeBannerTimestamp = System.currentTimeMillis()
            )
            repository.saveConfig(updated)
        }
    }

    fun clearWelcomeBanner() {
        viewModelScope.launch {
            val updated = _uiState.value.config.copyExtras(
                welcomeBannerEnabled = false,
                welcomeBannerTimestamp = 0L
            )
            repository.saveConfig(updated)
        }
    }

    fun setAutoDailyHadith(enabled: Boolean) {
        viewModelScope.launch {
            val updated = _uiState.value.config.copyExtras(autoDailyHadith = enabled)
            repository.saveConfig(updated)
        }
    }

    fun setBackgroundVideo(filePath: String, isEnabled: Boolean = true) {
        viewModelScope.launch {
            repository.setBackgroundVideo(filePath, isEnabled)
        }
    }


    fun toggleSettingsDialog(show: Boolean) {
        _uiState.update { it.copy(showSettingsDialog = show) }
    }

    fun setSettingsTab(tabIndex: Int) {
        _uiState.update { it.copy(settingsSelectedTab = tabIndex) }
    }

    fun saveConfig(newConfig: MosqueConfig) {
        viewModelScope.launch {
            repository.saveConfig(newConfig)
            checkAndStartClientSync(newConfig)
        }
    }

    fun addFinance(title: String, amount: Long, type: TransactionType, category: String, date: String, notes: String) {
        viewModelScope.launch {
            repository.addFinance(title, amount, type, category, date, notes)
        }
    }

    fun updateFinance(id: Long, title: String, amount: Long, type: TransactionType, category: String, date: String, notes: String) {
        viewModelScope.launch {
            repository.updateFinance(id, title, amount, type, category, date, notes)
        }
    }

    fun deleteFinance(id: Long) {
        viewModelScope.launch {
            repository.deleteFinance(id)
        }
    }

    fun saveFridaySchedule(schedule: FridaySchedule) {
        viewModelScope.launch {
            repository.saveFridaySchedule(schedule)
        }
    }

    fun addActivity(title: String, speaker: String, date: String, time: String, location: String, description: String, category: String, speakerPhone: String = "") {
        viewModelScope.launch {
            repository.addActivity(title, speaker, speakerPhone, date, time, location, description, category)
        }
    }

    fun updateActivity(id: Long, title: String, speaker: String, date: String, time: String, location: String, description: String, category: String, speakerPhone: String = "") {
        viewModelScope.launch {
            repository.updateActivity(id, title, speaker, speakerPhone, date, time, location, description, category)
        }
    }

    fun deleteActivity(id: Long) {
        viewModelScope.launch {
            repository.deleteActivity(id)
        }
    }

    fun addRunningText(text: String) {
        viewModelScope.launch {
            repository.addRunningText(text)
        }
    }

    fun deleteRunningText(id: Long) {
        viewModelScope.launch {
            repository.deleteRunningText(id)
        }
    }

    fun updateRunningText(id: Long, text: String, isActive: Boolean = true, order: Int = 0) {
        viewModelScope.launch {
            repository.updateRunningText(id, text, isActive, order)
        }
    }

    fun addMediaSlide(filePath: String, title: String, durationSeconds: Int = 15, isActive: Boolean = true, order: Int = 0) {
        viewModelScope.launch {
            repository.addMediaSlide(filePath, title, durationSeconds, isActive, order)
        }
    }

    fun updateMediaSlide(id: Long, title: String, durationSeconds: Int, isActive: Boolean, order: Int) {
        viewModelScope.launch {
            repository.updateMediaSlide(id, title, durationSeconds, isActive, order)
        }
    }

    fun toggleMediaSlideActive(id: Long) {
        viewModelScope.launch {
            val slides = repository.allMediaSlidesFlow.first()
            val slide = slides.find { it.id == id } ?: return@launch
            repository.updateMediaSlide(id, slide.title, slide.durationSeconds, !slide.isActive, slide.order)
        }
    }

    fun deleteMediaSlide(id: Long) {
        viewModelScope.launch {
            val slides = repository.allMediaSlidesFlow.first()
            val slide = slides.find { it.id == id }
            if (slide != null) {
                try {
                    val file = File(slide.filePath)
                    if (file.exists()) file.delete()
                    val name = file.name
                    getApplication<Application>().filesDir?.resolve("media")?.resolve(name)?.let { if (it.exists()) it.delete() }
                    getApplication<Application>().filesDir?.resolve("media_slides")?.resolve(name)?.let { if (it.exists()) it.delete() }
                } catch (_: Exception) {}
            }
            repository.deleteMediaSlide(id)
        }
    }

    fun playChimeTest() {
        BuzzerSoundPlayer.playPrayerArrivalAlert(getApplication(), _uiState.value.config, viewModelScope)
    }

    fun testPrayerBeep(beepType: String? = null) {
        val cfg = _uiState.value.config
        val typeToPlay = beepType ?: cfg.prayerBeepType
        BuzzerSoundPlayer.playPrayerArrivalAlertWithType(
            context = getApplication(),
            beepType = typeToPlay,
            volume = cfg.prayerBeepVolume,
            customPath = cfg.customPrayerBeepPath,
            scope = viewModelScope
        )
    }

    companion object {
        fun resolveActiveTarawihNight(config: MosqueConfig, hijriDateStr: String?): Int {
            if (!config.tarawihAutoDetectNight) {
                return config.tarawihManualNight.coerceIn(1, 30)
            }
            if (hijriDateStr != null && (hijriDateStr.contains("Ramadhan", ignoreCase = true) || hijriDateStr.contains("Ramadan", ignoreCase = true))) {
                val parts = hijriDateStr.trim().split(Regex("\\s+"))
                val dayNum = parts.firstOrNull()?.toIntOrNull()
                if (dayNum != null) {
                    return dayNum.coerceIn(1, 30)
                }
            }
            return config.tarawihManualNight.coerceIn(1, 30)
        }

        fun getUpcomingFridayWeekIndex(cal: Calendar): Int {
            val targetCal = cal.clone() as Calendar
            val currentDayOfWeek = targetCal.get(Calendar.DAY_OF_WEEK)
            val currentHour = targetCal.get(Calendar.HOUR_OF_DAY)

            var daysUntilFriday = (Calendar.FRIDAY - currentDayOfWeek + 7) % 7
            if (daysUntilFriday == 0 && currentHour >= 14) {
                daysUntilFriday = 7
            }
            targetCal.add(Calendar.DAY_OF_MONTH, daysUntilFriday)

            val dayOfMonth = targetCal.get(Calendar.DAY_OF_MONTH)
            return ((dayOfMonth - 1) / 7 + 1).coerceIn(1, 5)
        }

        fun resolveUpcomingFridaySchedule(allSchedules: List<FridaySchedule>, cal: Calendar): FridaySchedule {
            val targetCal = cal.clone() as Calendar
            val currentDayOfWeek = targetCal.get(Calendar.DAY_OF_WEEK)
            val currentHour = targetCal.get(Calendar.HOUR_OF_DAY)

            var daysUntilFriday = (Calendar.FRIDAY - currentDayOfWeek + 7) % 7
            if (daysUntilFriday == 0 && currentHour >= 14) {
                daysUntilFriday = 7
            }
            targetCal.add(Calendar.DAY_OF_MONTH, daysUntilFriday)

            val monthNames = arrayOf("Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember")
            val autoDate = "Jum'at, ${targetCal.get(Calendar.DAY_OF_MONTH)} ${monthNames[targetCal.get(Calendar.MONTH)]} ${targetCal.get(Calendar.YEAR)}"

            if (allSchedules.isEmpty()) {
                return FridaySchedule(
                    id = 1,
                    date = autoDate,
                    hijriDate = "",
                    khotib = "Ust. Dr. H. Ahmad Dahlan",
                    imam = "Ust. Farhan Al-Hafizh",
                    muadzin = "Ust. Bilal Ramadhan",
                    bilal = "Akhi Muhammad Syahril",
                    khutbahTopic = "Menjaga Keistiqomahan Ibadah & Keikhlasan Hati"
                )
            }

            val dayOfMonth = targetCal.get(Calendar.DAY_OF_MONTH)
            val fridayWeekNum = ((dayOfMonth - 1) / 7 + 1).coerceIn(1, 5)

            val base = allSchedules.find { it.id == fridayWeekNum.toLong() }
                ?: allSchedules.firstOrNull()
                ?: FridaySchedule(
                    id = 1,
                    date = autoDate,
                    hijriDate = "",
                    khotib = "Ust. Dr. H. Ahmad Dahlan",
                    imam = "Ust. Farhan Al-Hafizh",
                    muadzin = "Ust. Bilal Ramadhan",
                    bilal = "Akhi Muhammad Syahril",
                    khutbahTopic = "Menjaga Keistiqomahan Ibadah & Keikhlasan Hati"
                )

            val finalDate = if (base.date.isNotBlank() && !base.date.startsWith("Jum'at Ke-", ignoreCase = true) && !base.date.equals("Jum'at", ignoreCase = true)) {
                base.date
            } else {
                autoDate
            }

            return base.copy(
                date = finalDate,
                hijriDate = if (base.hijriDate.startsWith("Jum'at Ke-", ignoreCase = true)) "" else base.hijriDate
            )
        }
    }

    private var cctvAutoPlayJob: kotlinx.coroutines.Job? = null

    private fun startCctvAutoPlayAfterPrayer(camera: com.cyber004.masjidkutv.data.model.CctvCameraItem, durationMinutes: Int) {
        cctvAutoPlayJob?.cancel()
        _uiState.update {
            it.copy(
                displayMode = TVDisplayMode.FULLSCREEN_CCTV
            )
        }
        cctvAutoPlayJob = viewModelScope.launch {
            val totalSeconds = (durationMinutes.coerceIn(1, 120)) * 60
            var remaining = totalSeconds
            while (remaining > 0 && _uiState.value.displayMode == TVDisplayMode.FULLSCREEN_CCTV) {
                delay(1000)
                remaining--
            }
            if (_uiState.value.displayMode == TVDisplayMode.FULLSCREEN_CCTV) {
                resetToNormalMode()
            }
        }
    }

    fun stopFullscreenCctv() {
        cctvAutoPlayJob?.cancel()
        viewModelScope.launch {
            repository.stopFullscreenCctv()
            if (_uiState.value.displayMode == TVDisplayMode.FULLSCREEN_CCTV) {
                _uiState.update { it.copy(displayMode = TVDisplayMode.NORMAL) }
            }
        }
    }

    fun playFullscreenCctv(url: String = "", title: String = "", isMuted: Boolean = true) {
        viewModelScope.launch {
            repository.playFullscreenCctv(url, title, isMuted)
            _uiState.update { it.copy(displayMode = TVDisplayMode.FULLSCREEN_CCTV) }
        }
    }

    fun switchActiveCctvCamera(cameraId: String) {
        viewModelScope.launch {
            repository.switchActiveCctvCamera(cameraId)
        }
    }

    fun saveCctvCameras(
        cameras: List<com.cyber004.masjidkutv.data.model.CctvCameraItem>,
        activeCameraId: String? = null,
        autoRotate: Boolean? = null,
        autoRotateInterval: Int? = null,
        displayLayout: String? = null
    ) {
        viewModelScope.launch {
            repository.saveCctvCameras(cameras, activeCameraId, autoRotate, autoRotateInterval, displayLayout)
        }
    }

    fun saveCctvScheduleConfig(
        autoPlayAfterPrayer: Boolean,
        afterPrayerDuration: Int,
        afterPrayerWaktu: String,
        afterPrayerCameraId: String,
        scheduleEnabled: Boolean,
        scheduleStartTime: String,
        scheduleEndTime: String,
        scheduleDays: String,
        scheduleCameraId: String
    ) {
        viewModelScope.launch {
            repository.saveCctvScheduleConfig(
                autoPlayAfterPrayer,
                afterPrayerDuration,
                afterPrayerWaktu,
                afterPrayerCameraId,
                scheduleEnabled,
                scheduleStartTime,
                scheduleEndTime,
                scheduleDays,
                scheduleCameraId
            )
        }
    }

    fun savePhbiConfig(
        enabled: Boolean,
        daysBefore: Int,
        showInCarousel: Boolean,
        showInRunningText: Boolean
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.savePhbiConfig(enabled, daysBefore, showInCarousel, showInRunningText)
            updatePrayerCalculation()
        }
    }

    fun setPhbiSimulation(eventId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.setPhbiSimulation(eventId)
            updatePrayerCalculation()
        }
    }

    fun savePhbiEventText(
        id: String,
        title: String,
        arabicTitle: String,
        description: String,
        sunnahAmalan: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.savePhbiEventText(id, title, arabicTitle, description, sunnahAmalan)
            updatePrayerCalculation()
        }
    }

    fun resetPhbiEventText(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.resetPhbiEventText(id)
            updatePrayerCalculation()
        }
    }

    private fun checkAndTriggerImsakTts(diffSecs: Int, config: MosqueConfig, todayDateStr: String) {
        if (todayDateStr != lastImsakTtsDate) {
            lastImsakTtsDate = todayDateStr
            spokenImsakCheckpointsToday.clear()
        }

        val checkpoints = config.getImsakTtsCheckpoints().filter { it.isEnabled && it.text.isNotBlank() }
        for (cp in checkpoints) {
            val targetSec = cp.minutesBefore * 60
            if (!spokenImsakCheckpointsToday.contains(cp.minutesBefore) && diffSecs in (targetSec - 1)..(targetSec + 1)) {
                spokenImsakCheckpointsToday.add(cp.minutesBefore)
                ImsakTtsPlayer.speak(
                    context = getApplication<Application>(),
                    text = cp.text,
                    volumePercent = config.imsakTtsVolume,
                    speechRate = config.imsakTtsSpeechRate
                )
                break
            }
        }
    }

    fun testImsakTts(customText: String? = null) {
        val config = _uiState.value.config
        val textToSpeak = customText?.takeIf { it.isNotBlank() }
            ?: config.getImsakTtsCheckpoints().firstOrNull { it.text.isNotBlank() }?.text
            ?: "Pemberitahuan, waktu imsak tersisa dua puluh menit lagi. Selamat bersahur bagi kaum muslimin dan muslimat."
        ImsakTtsPlayer.speak(
            context = getApplication<Application>(),
            text = textToSpeak,
            volumePercent = config.imsakTtsVolume,
            speechRate = config.imsakTtsSpeechRate
        )
    }

    // --- Emergency Alert & Telegram Bot Control Functions ---
    fun triggerEmergencyAlert(text: String, durationMinutes: Int = 10) {
        val current = _uiState.value.config
        saveConfig(current.copyExtras(
            emergencyAlertText = text,
            emergencyAlertDurationMinutes = durationMinutes,
            emergencyAlertTimestamp = System.currentTimeMillis()
        ))
    }

    fun clearEmergencyAlert() {
        val current = _uiState.value.config
        if (current.emergencyAlertText.isNotBlank()) {
            saveConfig(current.copyExtras(
                emergencyAlertText = "",
                emergencyAlertTimestamp = 0L
            ))
        }
    }

    private var telegramPollingJob: Job? = null
    private var lastTelegramOffset: Long = 0L

    private var currentTelegramToken: String = ""
    private val pendingTelegramAction = java.util.concurrent.ConcurrentHashMap<Long, String>()

    private fun syncTelegramBotWorker(config: MosqueConfig, forceRestart: Boolean = false) {
        val cleanToken = config.telegramBotToken.trim()
        if (config.telegramBotEnabled && cleanToken.isNotBlank()) {
            if (forceRestart || telegramPollingJob == null || telegramPollingJob?.isActive != true || currentTelegramToken != cleanToken) {
                currentTelegramToken = cleanToken
                startTelegramPollingWorker(cleanToken)
            }
        } else {
            telegramPollingJob?.cancel()
            telegramPollingJob = null
            currentTelegramToken = ""
        }
    }

    private fun startTelegramPollingWorker(token: String) {
        telegramPollingJob?.cancel()
        telegramPollingJob = viewModelScope.launch(Dispatchers.IO) {
            android.util.Log.i("TelegramBot", "Telegram bot long polling worker starting for token: ${token.take(8)}...")
            // Ensure any conflicting webhook is deleted so getUpdates receives messages
            try {
                TelegramBotManager.deleteWebhook(token)
            } catch (e: Exception) {
                android.util.Log.w("TelegramBot", "deleteWebhook notice: ${e.message}")
            }

            while (isActive) {
                try {
                    val config = _uiState.value.config
                    if (!config.telegramBotEnabled || config.telegramBotToken.isBlank()) {
                        break
                    }

                    val jsonStr = TelegramBotManager.getUpdates(token, lastTelegramOffset, timeoutSeconds = 20)
                    if (!jsonStr.isNullOrBlank()) {
                        val root = JSONObject(jsonStr)
                        if (root.optBoolean("ok", false)) {
                            val result = root.optJSONArray("result")
                            if (result != null && result.length() > 0) {
                                for (i in 0 until result.length()) {
                                    val update = result.getJSONObject(i)
                                    val updateId = update.optLong("update_id", 0L)
                                    if (updateId >= lastTelegramOffset) {
                                        lastTelegramOffset = updateId + 1
                                    }
                                    try {
                                        handleTelegramUpdate(token, update)
                                    } catch (ex: Exception) {
                                        android.util.Log.e("TelegramBot", "Error handling update #$updateId: ${ex.message}", ex)
                                    }
                                }
                            }
                        }
                    }
                } catch (_: kotlinx.coroutines.CancellationException) {
                    break
                } catch (e: Exception) {
                    android.util.Log.d("TelegramBot", "Polling loop notice: ${e.message}")
                    delay(3000)
                }
            }
            android.util.Log.i("TelegramBot", "Telegram bot long polling worker stopped.")
        }
    }

    private fun isTelegramUserAuthorized(userId: Long): Boolean {
        val config = _uiState.value.config
        val whitelist = config.getTelegramAuthorizedIdList()
        // If whitelist is empty, auto-authorize and register the first user so they are not locked out
        if (whitelist.isEmpty()) {
            viewModelScope.launch {
                val updated = config.copy(telegramBotAuthorizedUserIds = userId.toString())
                repository.saveConfig(updated)
            }
            return true
        }
        return whitelist.contains(userId)
    }

    private suspend fun handleTelegramUpdate(token: String, update: JSONObject) {
        val config = _uiState.value.config

        // 1. Handle Callback Query (Button click)
        val cq = update.optJSONObject("callback_query")
        if (cq != null) {
            handleTelegramCallback(token, cq, config)
            return
        }

        // 2. Handle Regular Message (Text / Photo / Document)
        val msg = update.optJSONObject("message") ?: return
        val from = msg.optJSONObject("from")
        val fromId = from?.optLong("id", 0L) ?: 0L
        val chatId = msg.optJSONObject("chat")?.optLong("id", 0L) ?: fromId

        if (!isTelegramUserAuthorized(fromId)) {
            TelegramBotManager.sendMessage(
                token, chatId,
                "⛔ *Akses Ditolak*\nAkun Telegram Anda (ID: `$fromId`) belum terdaftar sebagai Pengurus resmi TV Masjid.\n\nSilakan buka Web Remote Admin TV MasjidKU, lalu masukkan ID `$fromId` ke daftar User ID yang diizinkan."
            )
            return
        }

        // Check if photo or uncompressed image document was sent
        val photos = msg.optJSONArray("photo")
        val doc = msg.optJSONObject("document")
        val isImageDoc = doc != null && (doc.optString("mime_type", "").startsWith("image/") ||
                listOf(".jpg", ".jpeg", ".png", ".webp").any { doc.optString("file_name", "").endsWith(it, true) })

        if ((photos != null && photos.length() > 0) || isImageDoc) {
            handleTelegramMediaUpload(token, chatId, msg, photos, doc)
            return
        }

        var text = msg.optString("text", "").trim()
        if (text.isBlank()) return

        // Strip @BotUsername if present, e.g. /menu@MasjidBot -> /menu
        if (text.startsWith("/")) {
            val cmdPart = text.substringBefore(" ")
            val argPart = if (text.contains(" ")) " " + text.substringAfter(" ") else ""
            val cleanCmd = cmdPart.substringBefore("@")
            text = cleanCmd + argPart
        }

        handleTelegramTextCommand(token, chatId, text, config)
    }

    private suspend fun handleTelegramCallback(token: String, cq: JSONObject, config: MosqueConfig) {
        val cqId = cq.optString("id", "")
        val from = cq.optJSONObject("from")
        val fromId = from?.optLong("id", 0L) ?: 0L
        val msg = cq.optJSONObject("message")
        val chatId = msg?.optJSONObject("chat")?.optLong("id", 0L) ?: fromId
        val data = cq.optString("data", "")

        if (!isTelegramUserAuthorized(fromId)) {
            TelegramBotManager.answerCallbackQuery(token, cqId, "⛔ Akun Anda belum terdaftar!")
            TelegramBotManager.sendMessage(
                token, chatId,
                "⛔ *Akses Ditolak*\nAkun Telegram Anda (ID: `$fromId`) belum terdaftar sebagai Pengurus resmi TV Masjid. Daftarkan ID Anda melalui Web Remote Admin."
            )
            return
        }

        TelegramBotManager.answerCallbackQuery(token, cqId)

        if (data.startsWith("jumat_week_")) {
            val week = data.removePrefix("jumat_week_").toIntOrNull() ?: 1
            val msgText = TelegramBotManager.formatFridayScheduleMessage(
                mosqueName = config.mosqueName,
                schedules = _uiState.value.allFridaySchedules,
                selectedWeek = week,
                activeWeek = _uiState.value.upcomingFridayWeekIndex
            )
            TelegramBotManager.sendMessage(token, chatId, msgText, TelegramBotManager.buildJumatMenuKeyboard(week))
            return
        }
        if (data.startsWith("jumat_edit_")) {
            val parts = data.removePrefix("jumat_edit_").split("_")
            val week = parts.getOrNull(0)?.toIntOrNull() ?: 1
            val field = parts.getOrNull(1) ?: "khotib"
            if (field == "all") {
                pendingTelegramAction[chatId] = "jumat_edit_${week}_all"
                TelegramBotManager.sendMessage(
                    token, chatId,
                    "⚡ *EDIT SEKALIGUS PETUGAS JUM'AT (MINGGU KE-$week)*\n━━━━━━━━━━━━━━━━━━━━\nSilakan ketik nama petugas dalam satu pesan dengan format pemisah garis tegak `|`:\n\n`<Khotib> | <Imam> | <Muadzin> | <Bilal>`\n\n*Contoh:*\n`Ust. Dr. Ahmad | Ust. Farhan | Bilal Ramadhan | Akhi Salman`\n\n_Ketik /batal jika ingin membatalkan._"
                )
            } else {
                pendingTelegramAction[chatId] = "jumat_edit_${week}_$field"
                val fieldLabel = when (field) {
                    "khotib" -> "Khotib"
                    "imam" -> "Imam"
                    "muadzin" -> "Muadzin"
                    else -> "Bilal / Muroqqi"
                }
                TelegramBotManager.sendMessage(
                    token, chatId,
                    "✏️ *UBAH $fieldLabel JUM'AT (MINGGU KE-$week)*\n━━━━━━━━━━━━━━━━━━━━\nSilakan balas chat ini dengan mengetikkan *nama $fieldLabel yang baru*.\n\n*Contoh:*\n`Ust. H. Muhammad Ridwan, Lc.`\n\n_Ketik /batal jika ingin membatalkan._"
                )
            }
            return
        }
        if (data.startsWith("jumat_copy_all_")) {
            val srcWeek = data.removePrefix("jumat_copy_all_").toIntOrNull() ?: 1
            val all = _uiState.value.allFridaySchedules
            val src = all.find { it.id == srcWeek.toLong() }
            if (src != null) {
                for (w in 1L..5L) {
                    val target = all.find { it.id == w } ?: FridaySchedule(id = w, date = "Jum'at Ke-$w", hijriDate = "", khotib = "", imam = "", muadzin = "", bilal = "", khutbahTopic = "")
                    val updated = target.copy(
                        khotib = src.khotib,
                        imam = src.imam,
                        muadzin = src.muadzin,
                        bilal = src.bilal
                    )
                    repository.saveFridaySchedule(updated)
                }
                delay(200)
                val updatedList = repository.allFridaySchedulesFlow.first()
                val msgText = TelegramBotManager.formatFridayScheduleMessage(
                    mosqueName = config.mosqueName,
                    schedules = updatedList,
                    selectedWeek = srcWeek,
                    activeWeek = _uiState.value.upcomingFridayWeekIndex
                )
                TelegramBotManager.sendMessage(
                    token, chatId,
                    "✅ *Jadwal petugas Minggu Ke-$srcWeek berhasil disalin ke seluruh Minggu (1 s/d 5)!*\n\n$msgText",
                    TelegramBotManager.buildJumatMenuKeyboard(srcWeek)
                )
            } else {
                TelegramBotManager.sendMessage(token, chatId, "⚠️ *Data jadwal minggu ke-$srcWeek belum tersedia.*")
            }
            return
        }

        when (data) {
                // --- Navigasi Sub Menu ---
                "menu_main" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🤖 *MENU UTAMA KONTROL MASJIDKU-TV*\n*${config.mosqueName.ifBlank { "Masjid" }}*\n━━━━━━━━━━━━━━━━━━━━\nPilih kategori menu yang ingin Anda kelola:",
                        TelegramBotManager.buildMainMenuKeyboard()
                    )
                }
                "menu_jumat" -> {
                    val currentWeek = _uiState.value.upcomingFridayWeekIndex.coerceIn(1, 5)
                    val msgText = TelegramBotManager.formatFridayScheduleMessage(
                        mosqueName = config.mosqueName,
                        schedules = _uiState.value.allFridaySchedules,
                        selectedWeek = currentWeek,
                        activeWeek = currentWeek
                    )
                    TelegramBotManager.sendMessage(token, chatId, msgText, TelegramBotManager.buildJumatMenuKeyboard(currentWeek))
                }
                "menu_sholat" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🕌 *PENGATURAN SHOLAT & WAKTU*\n━━━━━━━━━━━━━━━━━━━━\n• Format Jam TV: *${if (config.is12HourFormat) "12 Jam (AM/PM)" else "24 Jam"}*\n• Durasi Pra-Adzan: *${config.preAdhanCountdownSeconds} detik*\n• Hitung Mundur Pra-Adzan: *${if (config.enablePreAdhanCountdown) "Aktif" else "Nonaktif"}*\n• Suara Alarm Sholat: *${config.prayerBeepType}*\n• Iqomah Subuh: *${config.iqomahSubuh}m* | Dzuhur: *${config.iqomahDzuhur}m* | Ashar: *${config.iqomahAshar}m* | Maghrib: *${config.iqomahMaghrib}m* | Isya: *${config.iqomahIsya}m*",
                        TelegramBotManager.buildSholatMenuKeyboard()
                    )
                }
                "menu_beep" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🔔 *PILIH SUARA ALARM / BEEP SAAT MASUK SHOLAT*\n━━━━━━━━━━━━━━━━━━━━\nSaat ini aktif: *${config.prayerBeepType}*\n\nSilakan pilih nada alarm yang ingin digunakan di TV:",
                        TelegramBotManager.buildBeepMenuKeyboard()
                    )
                }
                "menu_tampilan" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🎨 *PENGATURAN TAMPILAN & FONT TV*\n━━━━━━━━━━━━━━━━━━━━\n• Tema Aktif: *${config.activeTheme}*\n• Font Jam: *${config.clockFontFamily}*\n• Skala Font Pra-Adzan: *${config.preAdhanFontSizeDelta} sp*\n\nPilih tema atau ukuran font di bawah:",
                        TelegramBotManager.buildTampilanMenuKeyboard()
                    )
                }
                "menu_kas" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "💰 *MANAJEMEN KAS KEUANGAN MASJID*\n━━━━━━━━━━━━━━━━━━━━\nSaldo Kas Saat Ini: *${TelegramBotManager.formatRupiah(_uiState.value.balance)}*\n\nPilih aksi keuangan:",
                        TelegramBotManager.buildKasMenuKeyboard()
                    )
                }
                "menu_audio" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🎧 *PENGATURAN AUDIO & SUARA TV*\n━━━━━━━━━━━━━━━━━━━━\n• Murottal Pra-Sholat: *${if (config.murottalEnabled) "Aktif" else "Nonaktif"}*\n• Durasi: *${config.murottalDurationMinutes} menit*\n• Volume: *${config.murottalVolume}%*\n\nPilih aksi kontrol audio:",
                        TelegramBotManager.buildAudioMenuKeyboard()
                    )
                }
                "menu_info" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "📢 *INFORMASI, RUNNING TEXT & DARURAT*\n━━━━━━━━━━━━━━━━━━━━\nKirim pengumuman darurat, lelayu, atau kirim foto poster langsung dari chat ini ke layar TV.",
                        TelegramBotManager.buildInfoMenuKeyboard()
                    )
                }
                "menu_kontrol" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "⚡ *KONTROL LAYAR & SIMULASI TV*\n━━━━━━━━━━━━━━━━━━━━\nUji coba tampilan layar TV secara langsung:",
                        TelegramBotManager.buildKontrolMenuKeyboard()
                    )
                }

                // --- Pengaturan Nada Beep ---
                "set_beep_custom_preset" -> {
                    val updated = config.copyExtras(prayerBeepType = "CUSTOM_PRESET")
                    repository.saveConfig(updated)
                    BuzzerSoundPlayer.playPrayerArrivalAlert(getApplication(), updated, viewModelScope)
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Nada Beep diubah ke: Preset Audio Khusus (MP3)*\n🔊 Suara telah diuji coba di TV.", TelegramBotManager.buildBeepMenuKeyboard())
                }
                "set_beep_islamic" -> {
                    val updated = config.copyExtras(prayerBeepType = "ISLAMIC_CHIME")
                    repository.saveConfig(updated)
                    BuzzerSoundPlayer.playPrayerArrivalAlert(getApplication(), updated, viewModelScope)
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Nada Beep diubah ke: Islamic Harp Chime*\n🔊 Suara telah diuji coba di TV.", TelegramBotManager.buildBeepMenuKeyboard())
                }
                "set_beep_gentle" -> {
                    val updated = config.copyExtras(prayerBeepType = "GENTLE_BEEP")
                    repository.saveConfig(updated)
                    BuzzerSoundPlayer.playPrayerArrivalAlert(getApplication(), updated, viewModelScope)
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Nada Beep diubah ke: Gentle Soft Beep*\n🔊 Suara telah diuji coba di TV.", TelegramBotManager.buildBeepMenuKeyboard())
                }
                "set_beep_default" -> {
                    val updated = config.copyExtras(prayerBeepType = "DEFAULT_TONE")
                    repository.saveConfig(updated)
                    BuzzerSoundPlayer.playPrayerArrivalAlert(getApplication(), updated, viewModelScope)
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Nada Beep diubah ke: Tone Standar*\n🔊 Suara telah diuji coba di TV.", TelegramBotManager.buildBeepMenuKeyboard())
                }
                "cmd_test_beep" -> {
                    BuzzerSoundPlayer.playPrayerArrivalAlert(getApplication(), config, viewModelScope)
                    TelegramBotManager.sendMessage(token, chatId, "🔔 *Memutar nada peringatan sholat aktif di TV...*", TelegramBotManager.buildBeepMenuKeyboard())
                }

                // --- Pengaturan Tema & Font ---
                "theme_emerald" -> {
                    val updated = config.copy(activeTheme = "EMERALD_GOLD", mainScreenBgPreset = "PRESET_EMERALD_MIHRAB")
                    repository.saveConfig(updated)
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Tema TV berhasil diubah ke: Emerald Gold*", TelegramBotManager.buildTampilanMenuKeyboard())
                }
                "theme_midnight" -> {
                    val updated = config.copy(activeTheme = "MIDNIGHT_CHARCOAL", mainScreenBgPreset = "PRESET_MIDNIGHT_KISWAH")
                    repository.saveConfig(updated)
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Tema TV berhasil diubah ke: Midnight Kiswah*", TelegramBotManager.buildTampilanMenuKeyboard())
                }
                "theme_sapphire" -> {
                    val updated = config.copy(activeTheme = "ROYAL_NAVY", mainScreenBgPreset = "PRESET_OTTOMAN_SAPPHIRE")
                    repository.saveConfig(updated)
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Tema TV berhasil diubah ke: Ottoman Sapphire*", TelegramBotManager.buildTampilanMenuKeyboard())
                }
                "theme_pearl" -> {
                    val updated = config.copy(activeTheme = "WHITE_PEARL_GOLD", mainScreenBgPreset = "PRESET_WHITE_PEARL_GOLD")
                    repository.saveConfig(updated)
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Tema TV berhasil diubah ke: White Pearl Gold*", TelegramBotManager.buildTampilanMenuKeyboard())
                }
                "font_pra_normal" -> {
                    val updated = config.copyExtras(preAdhanFontSizeDelta = 0)
                    repository.saveConfig(updated)
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Ukuran font countdown Pra-Adzan diatur ke: Normal (135sp)*", TelegramBotManager.buildTampilanMenuKeyboard())
                }
                "font_pra_besar" -> {
                    val updated = config.copyExtras(preAdhanFontSizeDelta = 25)
                    repository.saveConfig(updated)
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Ukuran font countdown Pra-Adzan diatur ke: Besar (+25sp)*", TelegramBotManager.buildTampilanMenuKeyboard())
                }
                "font_pra_jumbo" -> {
                    val updated = config.copyExtras(preAdhanFontSizeDelta = 50)
                    repository.saveConfig(updated)
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Ukuran font countdown Pra-Adzan diatur ke: Jumbo (+50sp)*", TelegramBotManager.buildTampilanMenuKeyboard())
                }
                "cmd_font_clock" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🕐 *GANTI FONT JAM DIGITAL TV*\n\nKetik format:\n`/fontjam <RADIOLAND / ORBITRON / RAJDHANI / MONOSPACE>`\n*Contoh:* `/fontjam RADIOLAND`"
                    )
                }
                "cmd_font_prayer" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🕌 *GANTI FONT & UKURAN TEKS SHOLAT*\n\nKetik format:\n`/fontsholat <RAJDHANI / ORBITRON / RADIOLAND> <ukuran delta>`\n*Contoh:* `/fontsholat RAJDHANI 4`"
                    )
                }

                // --- Format Waktu ---
                "cmd_set_24h" -> {
                    val updated = config.copy(is12HourFormat = false)
                    repository.saveConfig(updated)
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Format waktu jam TV berhasil diubah ke 24 Jam (misal 18:30)*", TelegramBotManager.buildSholatMenuKeyboard())
                }
                "cmd_set_12h" -> {
                    val updated = config.copy(is12HourFormat = true)
                    repository.saveConfig(updated)
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Format waktu jam TV berhasil diubah ke 12 Jam (misal 06:30 PM)*", TelegramBotManager.buildSholatMenuKeyboard())
                }
                "cmd_set_preadzan" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "⏳ *ATUR DURASI PRA-ADZAN*\n\nKetik format:\n`/preadzan <detik>` (10 - 600 detik)\natau `/preadzan on` / `/preadzan off`\n\n*Contoh:* `/preadzan 45`"
                    )
                }
                "cmd_set_iqomah" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "⏱️ *ATUR DURASI IQOMAH (MENIT)*\n\nKetik format:\n`/iqomah <waktu> <menit>`\n\n*Contoh:*\n• `/iqomah subuh 12`\n• `/iqomah dzuhur 10`\n• `/iqomah ashar 10`\n• `/iqomah maghrib 7`\n• `/iqomah isya 10`\n• `/iqomah jumat 0`"
                    )
                }
                "cmd_imam_info" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "👳 *DAFTAR IMAM RAWATIB 5 WAKTU*\n━━━━━━━━━━━━━━━━━━━━\n• Subuh: *${config.imamSubuh}*\n• Dzuhur: *${config.imamDzuhur}*\n• Ashar: *${config.imamAshar}*\n• Maghrib: *${config.imamMaghrib}*\n• Isya: *${config.imamIsya}*\n\nUntuk mengubah nama imam, ketik:\n`/setimam <waktu> <Nama Imam>`\n*Contoh:* `/setimam maghrib Ust. Ahmad Zaki`",
                        TelegramBotManager.buildSholatMenuKeyboard()
                    )
                }

                // --- Simulasi & Kontrol TV ---
                "cmd_sim_preadzan" -> {
                    triggerPreAdhanManual(PrayerName.DZUHUR, config.preAdhanCountdownSeconds.coerceIn(10, 60), forceFriday = false)
                    TelegramBotManager.sendMessage(token, chatId, "⏳ *Simulasi Pra-Adzan Harian (${config.preAdhanCountdownSeconds}s) sedang berjalan di TV...*", TelegramBotManager.buildKontrolMenuKeyboard())
                }
                "cmd_sim_preadzan_friday" -> {
                    triggerPreAdhanManual(PrayerName.DZUHUR, config.preAdhanCountdownSeconds.coerceIn(10, 60), forceFriday = true)
                    TelegramBotManager.sendMessage(token, chatId, "🕌 *Simulasi Pra-Adzan Jum'at (${config.preAdhanCountdownSeconds}s) sedang berjalan di TV...*", TelegramBotManager.buildKontrolMenuKeyboard())
                }
                "cmd_sim_adhan" -> {
                    triggerAdhanManual(PrayerName.DZUHUR, forceFriday = false)
                    TelegramBotManager.sendMessage(token, chatId, "📢 *Simulasi Layar Adzan sedang ditayangkan di TV...*", TelegramBotManager.buildKontrolMenuKeyboard())
                }
                "cmd_sim_iqomah" -> {
                    triggerIqomahManual(PrayerName.DZUHUR, 1, forceFriday = false)
                    TelegramBotManager.sendMessage(token, chatId, "⏱️ *Simulasi Hitung Mundur Iqomah (1 menit) sedang berjalan di TV...*", TelegramBotManager.buildKontrolMenuKeyboard())
                }

                // --- Pesan & Informasi ---
                "cmd_darurat" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "📢 *PENGUMUMAN DARURAT*\n\nKetik format:\n`/darurat <pesan Anda>`\n\n*Contoh:*\n`/darurat Mobil Avanza Plat B 1234 XX harap dipindahkan karena menghalangi gerbang.`\n\n⏳ Teks akan tampil di TV selama ${config.emergencyAlertDurationMinutes} menit."
                    )
                }
                "cmd_info" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "📜 *TAMBAH RUNNING TEXT*\n\nKetik format:\n`/info <pesan teks berjalan>`\n\n*Contoh:*\n`/info Ditemukan kunci motor Honda di serambi masjid.`"
                    )
                }
                "cmd_lelayu" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🕋 *BERITA DUKA CITA (LELAYU)*\n\nKetik format:\n`/lelayu <Nama Almarhum/ah> | <Usia/Alamat> | <Pemakaman>`\n\n*Contoh:*\n`/lelayu Bpk H. Ahmad Dahlan | 68 Th, RT 02/03 | Ba'da Ashar di TPU Muslimin`"
                    )
                }
                "cmd_sambut_info" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "💐 *BANNER SAMBUTAN TAMU KHUSUS*\n\nKetik format:\n`/sambut <Nama Tamu> | <Keterangan/Acara>`\n\n*Contoh:*\n`/sambut Syaikh Dr. Shalih Al-Fauzan | Safari Dakwah Ba'da Maghrib`"
                    )
                }
                "cmd_kirim_foto" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🖼️ *UPLOAD POSTER / FOTO SLIDE KE TV*\n\nCukup *kirimkan file foto/gambar* langsung ke chat bot ini dengan caption judul poster (opsional).\nSistem otomatis mengunduh dan menayangkannya pada carousel slide TV!"
                    )
                }
                "cmd_slides" -> {
                    sendSlideListTelegram(token, chatId)
                }
                "cmd_clear" -> {
                    clearEmergencyAlert()
                    clearWelcomeBanner()
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Semua banner/pengumuman darurat di layar TV berhasil ditutup!*")
                }
                "cmd_tts" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🎙️ *SUARA TEXT-TO-SPEECH (TTS)*\n\nKetik:\n`/tts <kalimat yang ingin diucapkan di TV>`\n\n*Contoh:*\n`/tts Perhatian jamaah, kajian ba'da Maghrib akan dimulai dalam 10 menit.`"
                    )
                }
                "cmd_murottal_on" -> {
                    playMurottalManual()
                    TelegramBotManager.sendMessage(token, chatId, "🎧 *Audio Murottal berhasil diputar di TV Masjid.*")
                }
                "cmd_murottal_off" -> {
                    stopMurottalManual()
                    ImsakTtsPlayer.stop()
                    BuzzerSoundPlayer.stopActivePlayer()
                    TelegramBotManager.sendMessage(token, chatId, "⏹️ *Semua audio/suara TV berhasil dimatikan.*")
                }
                "cmd_volume_info" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🔊 *PENGATURAN VOLUME AUDIO TV*\n\nKetik format:\n`/volume <0-100>` (Volume murottal)\n`/volumett <0-100>` (Volume suara TTS)\n`/volumebeep <0-100>` (Volume alarm sholat)\n\n*Contoh:* `/volume 85`"
                    )
                }
                "cmd_saldo" -> {
                    sendSaldoTelegram(token, chatId, _uiState.value)
                }
                "cmd_rekap_all" -> {
                    sendRekapLengkapTelegram(token, chatId, _uiState.value)
                }
                "cmd_rekap_masuk" -> {
                    sendRekapPemasukanTelegram(token, chatId, _uiState.value)
                }
                "cmd_rekap_keluar" -> {
                    sendRekapPengeluaranTelegram(token, chatId, _uiState.value)
                }
                "cmd_masuk" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🟢 *INPUT PEMASUKAN KAS*\n\nKetik format:\n`/masuk <nominal> <keterangan>`\n\n*Contoh:*\n`/masuk 500000 Infaq Kotak Amal Jumat`\natau\n`/masuk 1.5jt Hamba Allah Renovasi Tempat Wudhu`"
                    )
                }
                "cmd_keluar" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🔴 *INPUT PENGELUARAN KAS*\n\nKetik format:\n`/keluar <nominal> <keterangan>`\n\n*Contoh:*\n`/keluar 250000 Beli Token Listrik Masjid`\natau\n`/keluar 150rb Beli Sabun Lantai`"
                    )
                }
                "cmd_batalkas" -> {
                    val deleted = repository.deleteLastFinanceTransaction()
                    if (deleted != null) {
                        delay(200)
                        val state = _uiState.value
                        TelegramBotManager.sendMessage(
                            token, chatId,
                            "↩️ *TRANSAKSI KAS BERHASIL DIBATALKAN (UNDO)!*\n━━━━━━━━━━━━━━━━━━━━\nTransaksi terakhir:\n• *${deleted.title}* (${if (deleted.type == TransactionType.INCOME) "+" else "-"}${TelegramBotManager.formatRupiah(deleted.amount)})\ntelah dihapus dari sistem.\n━━━━━━━━━━━━━━━━━━━━\n💰 *Saldo Kas Sekarang: ${TelegramBotManager.formatRupiah(state.balance)}*"
                        )
                    } else {
                        TelegramBotManager.sendMessage(token, chatId, "⚠️ *Tidak ada riwayat transaksi kas yang bisa dibatalkan.*")
                    }
                }
                "cmd_jadwal" -> {
                    val schedule = _uiState.value.prayerSchedule
                    if (schedule != null) {
                        TelegramBotManager.sendMessage(
                            token, chatId,
                            "🕌 *JADWAL WAKTU SHOLAT HARI INI*\n${schedule.dateStr} / ${schedule.hijriDateStr}\n━━━━━━━━━━━━━━━━━━━━\n• Imsak: `${schedule.imsak}`\n• Subuh: `${schedule.subuh}`\n• Terbit: `${schedule.terbit}`\n• Dhuha: `${schedule.dhuha}`\n• Dzuhur: `${schedule.dzuhur}`\n• Ashar: `${schedule.ashar}`\n• Maghrib: `${schedule.maghrib}`\n• Isya: `${schedule.isya}`\n━━━━━━━━━━━━━━━━━━━━\n⏳ *Sholat Berikutnya:* ${_uiState.value.nextPrayerInfo?.prayer?.displayName ?: "-"} (${_uiState.value.nextPrayerInfo?.timeStr ?: "-"})"
                        )
                    } else {
                        TelegramBotManager.sendMessage(token, chatId, "🕌 *Jadwal sholat belum termuat di TV.*")
                    }
                }
                "cmd_standby" -> {
                    startScreensaver()
                    TelegramBotManager.sendMessage(token, chatId, "🌙 *Layar TV Masjid berhasil dialihkan ke mode Standby/Screensaver.*")
                }
                "cmd_normal" -> {
                    resetToNormalMode()
                    TelegramBotManager.sendMessage(token, chatId, "☀️ *Layar TV Masjid kembali ke tampilan Normal.*")
                }
                "cmd_malam" -> {
                    triggerNightSleepManual()
                    TelegramBotManager.sendMessage(token, chatId, "💤 *Layar TV Masjid berhasil dialihkan ke Mode Redup Malam Hari.*")
                }
                "cmd_status" -> {
                    val msgText = TelegramBotManager.formatStatusMessage(
                        config = _uiState.value.config,
                        schedule = _uiState.value.prayerSchedule,
                        nextPrayerInfo = _uiState.value.nextPrayerInfo,
                        balance = _uiState.value.balance,
                        localIp = _uiState.value.localIpAddress
                    )
                    TelegramBotManager.sendMessage(token, chatId, msgText, TelegramBotManager.buildMainMenuKeyboard())
                }
                "cmd_bantuan_all" -> {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        """
                        📖 *DAFTAR LENGKAP PERINTAH (COMMANDS)*
                        ━━━━━━━━━━━━━━━━━━━━
                        🕌 *Sholat & Waktu:*
                        • `/format12h` atau `/format24h`
                        • `/preadzan <detik>` (misal: `/preadzan 45`)
                        • `/fontpra <delta>` (misal: `/fontpra 20`)
                        • `/setbeep <custom/chime/gentle/default>`
                        • `/iqomah <waktu> <menit>`
                        • `/setimam <waktu> <nama>`
                        • `/jumat` atau `/petugasjumat` (Menu Petugas Jum'at)
                        • `/setjumat <minggu> <khotib> | <imam> | <muadzin> | <bilal>`
                        
                        🎨 *Tampilan & Identitas:*
                        • `/setnama <Nama Masjid>`
                        • `/setalamat <Alamat Masjid>`
                        • `/settema <emerald/midnight/sapphire/pearl>`
                        • `/fontjam <RADIOLAND/ORBITRON/RAJDHANI>`
                        
                        💰 *Kas & Keuangan:*
                        • `/rekap` (Rekap lengkap semua transaksi kas)
                        • `/rekap masuk` (Rincian semua pemasukan kas)
                        • `/rekap keluar` (Rincian semua pengeluaran kas)
                        • `/saldo` atau `/kas` (Ringkasan saldo TV)
                        • `/masuk <nominal> <keterangan>`
                        • `/keluar <nominal> <keterangan>`
                        • `/batalkas` atau `/undokas`
                        
                        🖼️ *Poster Slideshow TV:*
                        • Kirim Foto / Gambar / Dokumen langsung ke chat bot ini
                        • `/slides` (Lihat daftar poster & status)
                        • `/hapusslide <ID>` (Hapus poster dari TV)
                        • `/durasislide <ID> <detik>` (Ubah durasi slide)
                        • `/toggleslide <ID>` (On/Off tayangan poster)
                        • `/editslide <ID> <judul baru>` (Ganti judul poster)
                        
                        📢 *Media & Informasi:*
                        • `/darurat <pesan>`
                        • `/info <teks berjalan>`
                        • `/lelayu <Nama> | <Usia/Alamat> | <Pemakaman>`
                        • `/sambut <Nama Tamu> | <Acara>`
                        • `/clear` (Tutup pengumuman darurat)
                        • `/tts <teks>` (Suara speaker TV)
                        • `/murottal on` atau `/murottal off`
                        • `/volume <0-100>`
                        
                        ⚡ *Simulasi Layar & Remote:*
                        • `/remote` (Cek IP Address & PIN Web Remote TV)
                        • `/tes_preadzan` atau `/tes_preadzan_jumat`
                        • `/tes_adzan` atau `/tes_iqomah`
                        • `/standby` atau `/normal` atau `/malam`
                        """.trimIndent(),
                        TelegramBotManager.buildMainMenuKeyboard()
                    )
                }
            }
        }

    private suspend fun handleTelegramMediaUpload(
        token: String,
        chatId: Long,
        msg: JSONObject,
        photos: JSONArray?,
        doc: JSONObject?
    ) {
        val fileId = if (photos != null && photos.length() > 0) {
            photos.getJSONObject(photos.length() - 1).getString("file_id")
        } else {
            doc!!.getString("file_id")
        }
        val caption = msg.optString("caption", "").trim()
        val timeStr = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date())
        val title = if (caption.isNotBlank()) caption.removePrefix("/slide").trim().ifBlank { "Poster Telegram ($timeStr)" } else "Poster Telegram ($timeStr)"

        val savedPath = TelegramBotManager.downloadTelegramPhoto(getApplication(), token, fileId)
        if (savedPath != null) {
            addMediaSlide(
                filePath = savedPath,
                title = title,
                durationSeconds = 15,
                isActive = true
            )
            TelegramBotManager.sendMessage(
                token, chatId,
                "✅ *FOTO/POSTER BERHASIL DITAYANGKAN!*\n\n🖼️ Judul: *$title*\n⏱️ Durasi: 15 detik • 🟢 Status: Aktif\n\nFoto otomatis masuk ke tayangan slide carousel TV Masjid.\n\n💡 *Kelola Slide via Telegram:*\n• Ketik `/slides` untuk melihat daftar & status\n• Ketik `/hapusslide <ID>` untuk menghapus\n• Ketik `/durasislide <ID> <detik>` untuk ubah durasi\n• Ketik `/toggleslide <ID>` untuk on/off slide\nAtau kelola via Web Remote TV (`/remote`)."
            )
        } else {
            TelegramBotManager.sendMessage(token, chatId, "❌ *Gagal mengunduh foto dari Telegram. Silakan coba kembali.*")
        }
    }

    private suspend fun handleTelegramSlideCommand(token: String, chatId: Long, text: String): Boolean {
        when {
            text == "/slides" || text == "/slide" || text == "/posters" || text.equals("slides", ignoreCase = true) || text.equals("daftar slide", ignoreCase = true) -> {
                sendSlideListTelegram(token, chatId)
                return true
            }
            text.startsWith("/hapusslide", ignoreCase = true) -> {
                val idStr = text.substringAfter("/hapusslide").trim()
                val id = idStr.toLongOrNull()
                if (id == null) {
                    TelegramBotManager.sendMessage(token, chatId, "⚠️ *Format salah.*\nKetik `/hapusslide <ID>`\nContoh: `/hapusslide 1`\n\nKetik `/slides` untuk melihat daftar ID poster.")
                } else {
                    val slides = repository.allMediaSlidesFlow.first()
                    val target = slides.find { it.id == id }
                    if (target == null) {
                        TelegramBotManager.sendMessage(token, chatId, "⚠️ *Poster dengan ID `$id` tidak ditemukan.*\nKetik `/slides` untuk melihat daftar poster.")
                    } else {
                        deleteMediaSlide(id)
                        TelegramBotManager.sendMessage(
                            token, chatId,
                            "🗑️ *POSTER BERHASIL DIHAPUS!*\n━━━━━━━━━━━━━━━━━━━━\n🖼️ Judul: *${target.title}* (ID: `$id`)\nPoster telah dihapus dari penayangan TV Masjid."
                        )
                    }
                }
                return true
            }
            text.startsWith("/toggleslide", ignoreCase = true) -> {
                val idStr = text.substringAfter("/toggleslide").trim()
                val id = idStr.toLongOrNull()
                if (id == null) {
                    TelegramBotManager.sendMessage(token, chatId, "⚠️ *Format salah.*\nKetik `/toggleslide <ID>`\nContoh: `/toggleslide 1`\n\nKetik `/slides` untuk melihat daftar ID poster.")
                } else {
                    val slides = repository.allMediaSlidesFlow.first()
                    val target = slides.find { it.id == id }
                    if (target == null) {
                        TelegramBotManager.sendMessage(token, chatId, "⚠️ *Poster dengan ID `$id` tidak ditemukan.*")
                    } else {
                        val newActive = !target.isActive
                        updateMediaSlide(target.id, target.title, target.durationSeconds, newActive, target.order)
                        TelegramBotManager.sendMessage(
                            token, chatId,
                            "🔄 *STATUS POSTER DIUBAH!*\n━━━━━━━━━━━━━━━━━━━━\n🖼️ Judul: *${target.title}* (ID: `$id`)\nStatus: ${if (newActive) "🟢 Aktif (Ditayangkan di TV)" else "⚪ Nonaktif (Disembunyikan)"}"
                        )
                    }
                }
                return true
            }
            text.startsWith("/durasislide", ignoreCase = true) -> {
                val param = text.substringAfter("/durasislide").trim()
                val parts = param.split(" ", limit = 2)
                val id = parts.getOrNull(0)?.toLongOrNull()
                val dur = parts.getOrNull(1)?.toIntOrNull()
                if (id == null || dur == null || dur < 3) {
                    TelegramBotManager.sendMessage(token, chatId, "⚠️ *Format salah.*\nKetik `/durasislide <ID> <detik>`\nContoh: `/durasislide 1 20` (minimal 3 detik)")
                } else {
                    val slides = repository.allMediaSlidesFlow.first()
                    val target = slides.find { it.id == id }
                    if (target == null) {
                        TelegramBotManager.sendMessage(token, chatId, "⚠️ *Poster dengan ID `$id` tidak ditemukan.*")
                    } else {
                        updateMediaSlide(target.id, target.title, dur, target.isActive, target.order)
                        TelegramBotManager.sendMessage(
                            token, chatId,
                            "⏱️ *DURASI POSTER DIUBAH!*\n━━━━━━━━━━━━━━━━━━━━\n🖼️ Judul: *${target.title}* (ID: `$id`)\nDurasi Tayang: *$dur detik*"
                        )
                    }
                }
                return true
            }
            text.startsWith("/editslide", ignoreCase = true) -> {
                val param = text.substringAfter("/editslide").trim()
                val parts = param.split(" ", limit = 2)
                val id = parts.getOrNull(0)?.toLongOrNull()
                val newTitle = parts.getOrNull(1)?.trim() ?: ""
                if (id == null || newTitle.isBlank()) {
                    TelegramBotManager.sendMessage(token, chatId, "⚠️ *Format salah.*\nKetik `/editslide <ID> <judul baru>`\nContoh: `/editslide 1 Tabligh Akbar Ustadz Abdul Somad`")
                } else {
                    val slides = repository.allMediaSlidesFlow.first()
                    val target = slides.find { it.id == id }
                    if (target == null) {
                        TelegramBotManager.sendMessage(token, chatId, "⚠️ *Poster dengan ID `$id` tidak ditemukan.*")
                    } else {
                        updateMediaSlide(target.id, newTitle, target.durationSeconds, target.isActive, target.order)
                        TelegramBotManager.sendMessage(
                            token, chatId,
                            "✏️ *JUDUL POSTER DIUBAH!*\n━━━━━━━━━━━━━━━━━━━━\n🖼️ Judul Baru: *$newTitle* (ID: `$id`)"
                        )
                    }
                }
                return true
            }
            else -> return false
        }
    }

    private suspend fun handleTelegramFinanceCommand(token: String, chatId: Long, text: String): Boolean {
        val clean = text.trim()
        val lower = clean.lowercase()

        when {
            // 1. Rekap Pemasukan
            lower == "/rekap masuk" || lower == "rekap masuk" ||
            lower == "/rekap pemasukan" || lower == "rekap pemasukan" ||
            lower == "/rekap_masuk" || lower == "/rekapmasuk" ||
            lower == "/laporan masuk" || lower == "laporan masuk" ||
            lower == "/laporan pemasukan" || lower == "laporan pemasukan" ||
            lower == "/laporan_masuk" || lower == "rekap in" || lower == "/rekap in" -> {
                sendRekapPemasukanTelegram(token, chatId, _uiState.value)
                return true
            }

            // 2. Rekap Pengeluaran
            lower == "/rekap keluar" || lower == "rekap keluar" ||
            lower == "/rekap pengeluaran" || lower == "rekap pengeluaran" ||
            lower == "/rekap_keluar" || lower == "/rekapkeluar" ||
            lower == "/laporan keluar" || lower == "laporan keluar" ||
            lower == "/laporan pengeluaran" || lower == "laporan pengeluaran" ||
            lower == "/laporan_keluar" || lower == "rekap out" || lower == "/rekap out" -> {
                sendRekapPengeluaranTelegram(token, chatId, _uiState.value)
                return true
            }

            // 3. Rekap Semua / Lengkap
            lower == "/rekap" || lower == "rekap" ||
            lower == "/rekap all" || lower == "rekap all" ||
            lower == "/rekap semua" || lower == "rekap semua" ||
            lower == "/rekap kas" || lower == "rekap kas" ||
            lower == "/laporan" || lower == "laporan" ||
            lower == "/laporan kas" || lower == "laporan kas" ||
            lower == "/laporan semua" || lower == "laporan semua" ||
            lower == "/rekapitulasi" || lower == "rekapitulasi" -> {
                sendRekapLengkapTelegram(token, chatId, _uiState.value)
                return true
            }

            // 4. Input Pemasukan
            clean.startsWith("/masuk", ignoreCase = true) || clean.startsWith("masuk ", ignoreCase = true) -> {
                val param = if (clean.startsWith("/masuk", ignoreCase = true)) {
                    clean.substringAfter("/masuk").trim()
                } else {
                    clean.substringAfter("masuk ").trim()
                }
                val parts = param.split(" ", limit = 2)
                val rawNominal = parts.getOrNull(0) ?: ""
                val amount = TelegramBotManager.parseAmount(rawNominal)
                val title = if (parts.size > 1) parts[1].trim() else "Pemasukan via Telegram"

                if (amount == null || amount <= 0) {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "⚠️ *Format nominal salah.*\nContoh: `/masuk 500000 Infaq Kotak Amal`\natau `/masuk 500rb Kotak Jumat`"
                    )
                } else {
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val today = sdf.format(Date())
                    addFinance(
                        title = title,
                        amount = amount,
                        type = TransactionType.INCOME,
                        category = "Infaq/Sedekah",
                        date = today,
                        notes = "Dicatat via Telegram Bot"
                    )
                    delay(300)
                    val newBalance = _uiState.value.balance
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🟢 *PEMASUKAN BERHASIL DICATAT!*\n━━━━━━━━━━━━━━━━━━━━\n📝 *Keterangan:* $title\n💵 *Nominal:* +${TelegramBotManager.formatRupiah(amount)}\n📅 *Tanggal:* $today\n━━━━━━━━━━━━━━━━━━━━\n💰 *Total Saldo Kas TV Sekarang: ${TelegramBotManager.formatRupiah(newBalance)}*\n\n📺 *Layar laporan kas TV otomatis ter-update.*"
                    )
                }
                return true
            }

            // 5. Input Pengeluaran
            clean.startsWith("/keluar", ignoreCase = true) || clean.startsWith("keluar ", ignoreCase = true) -> {
                val param = if (clean.startsWith("/keluar", ignoreCase = true)) {
                    clean.substringAfter("/keluar").trim()
                } else {
                    clean.substringAfter("keluar ").trim()
                }
                val parts = param.split(" ", limit = 2)
                val rawNominal = parts.getOrNull(0) ?: ""
                val amount = TelegramBotManager.parseAmount(rawNominal)
                val title = if (parts.size > 1) parts[1].trim() else "Pengeluaran via Telegram"

                if (amount == null || amount <= 0) {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "⚠️ *Format nominal salah.*\nContoh: `/keluar 250000 Beli Token Listrik`\natau `/keluar 150rb Beli Sabun Lantai`"
                    )
                } else {
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val today = sdf.format(Date())
                    addFinance(
                        title = title,
                        amount = amount,
                        type = TransactionType.EXPENSE,
                        category = "Operasional",
                        date = today,
                        notes = "Dicatat via Telegram Bot"
                    )
                    delay(300)
                    val newBalance = _uiState.value.balance
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🔴 *PENGELUARAN BERHASIL DICATAT!*\n━━━━━━━━━━━━━━━━━━━━\n📝 *Keterangan:* $title\n💵 *Nominal:* -${TelegramBotManager.formatRupiah(amount)}\n📅 *Tanggal:* $today\n━━━━━━━━━━━━━━━━━━━━\n💰 *Total Saldo Kas TV Sekarang: ${TelegramBotManager.formatRupiah(newBalance)}*\n\n📺 *Layar laporan kas TV otomatis ter-update.*"
                    )
                }
                return true
            }

            // 6. Batalkan Transaksi Kas Terakhir
            lower == "/batalkas" || lower == "batalkas" || lower == "/undokas" || lower == "undokas" -> {
                val deleted = repository.deleteLastFinanceTransaction()
                if (deleted != null) {
                    delay(200)
                    val state = _uiState.value
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "↩️ *TRANSAKSI KAS DIBATALKAN (UNDO)!*\n━━━━━━━━━━━━━━━━━━━━\nTransaksi:\n• *${deleted.title}* (${if (deleted.type == TransactionType.INCOME) "+" else "-"}${TelegramBotManager.formatRupiah(deleted.amount)})\ntelah dihapus dari sistem.\n━━━━━━━━━━━━━━━━━━━━\n💰 *Saldo Kas Sekarang: ${TelegramBotManager.formatRupiah(state.balance)}*"
                    )
                } else {
                    TelegramBotManager.sendMessage(token, chatId, "⚠️ *Tidak ada riwayat transaksi kas yang bisa dibatalkan.*")
                }
                return true
            }

            // 7. Cek Saldo Ringkas
            lower == "/saldo" || lower == "saldo" || lower == "/kas" || lower == "kas" -> {
                sendSaldoTelegram(token, chatId, _uiState.value)
                return true
            }

            else -> return false
        }
    }

    private suspend fun handleTelegramTextCommand(token: String, chatId: Long, text: String, config: MosqueConfig) {
        // 0. Handle pending conversational input
        val pending = pendingTelegramAction[chatId]
        if (pending != null) {
            if (text == "/batal" || text.equals("batal", ignoreCase = true)) {
                pendingTelegramAction.remove(chatId)
                val week = pending.substringAfter("jumat_edit_").substringBefore("_").toIntOrNull() ?: 1
                val msgText = TelegramBotManager.formatFridayScheduleMessage(
                    mosqueName = config.mosqueName,
                    schedules = _uiState.value.allFridaySchedules,
                    selectedWeek = week,
                    activeWeek = _uiState.value.upcomingFridayWeekIndex
                )
                TelegramBotManager.sendMessage(token, chatId, "❌ *Pengeditan dibatalkan.*\n\n$msgText", TelegramBotManager.buildJumatMenuKeyboard(week))
                return
            }
            if (pending.startsWith("jumat_edit_")) {
                val parts = pending.substringAfter("jumat_edit_").split("_")
                val week = parts.getOrNull(0)?.toIntOrNull() ?: 1
                val field = parts.getOrNull(1) ?: "khotib"
                val all = _uiState.value.allFridaySchedules
                val current = all.find { it.id == week.toLong() }
                    ?: FridaySchedule(id = week.toLong(), date = "Jum'at Ke-$week", hijriDate = "", khotib = "", imam = "", muadzin = "", bilal = "", khutbahTopic = "")

                if (field == "all") {
                    val split = text.split("|").map { it.trim() }
                    val khotib = split.getOrElse(0) { "" }
                    val imam = split.getOrElse(1) { "" }
                    val muadzin = split.getOrElse(2) { "" }
                    val bilal = split.getOrElse(3) { "" }
                    val updated = current.copy(
                        khotib = if (khotib.isNotBlank()) khotib else current.khotib,
                        imam = if (imam.isNotBlank()) imam else current.imam,
                        muadzin = if (muadzin.isNotBlank()) muadzin else current.muadzin,
                        bilal = if (bilal.isNotBlank()) bilal else current.bilal
                    )
                    repository.saveFridaySchedule(updated)
                    pendingTelegramAction.remove(chatId)
                    delay(200)
                    val updatedList = repository.allFridaySchedulesFlow.first()
                    val msgText = TelegramBotManager.formatFridayScheduleMessage(
                        mosqueName = config.mosqueName,
                        schedules = updatedList,
                        selectedWeek = week,
                        activeWeek = _uiState.value.upcomingFridayWeekIndex
                    )
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Petugas Sholat Jum'at Minggu Ke-$week berhasil diperbarui!*\n\n$msgText", TelegramBotManager.buildJumatMenuKeyboard(week))
                    return
                } else {
                    val newName = text.trim()
                    val updated = when (field) {
                        "khotib" -> current.copy(khotib = newName)
                        "imam" -> current.copy(imam = newName)
                        "muadzin" -> current.copy(muadzin = newName)
                        "bilal" -> current.copy(bilal = newName)
                        else -> current
                    }
                    repository.saveFridaySchedule(updated)
                    pendingTelegramAction.remove(chatId)
                    delay(200)
                    val fieldLabel = when (field) {
                        "khotib" -> "Khotib"
                        "imam" -> "Imam"
                        "muadzin" -> "Muadzin"
                        else -> "Bilal / Muroqqi"
                    }
                    val updatedList = repository.allFridaySchedulesFlow.first()
                    val msgText = TelegramBotManager.formatFridayScheduleMessage(
                        mosqueName = config.mosqueName,
                        schedules = updatedList,
                        selectedWeek = week,
                        activeWeek = _uiState.value.upcomingFridayWeekIndex
                    )
                    TelegramBotManager.sendMessage(token, chatId, "✅ *$fieldLabel Jum'at Minggu Ke-$week berhasil diubah ke:*\n👤 *$newName*\n\n$msgText", TelegramBotManager.buildJumatMenuKeyboard(week))
                    return
                }
            }
        }

        if (handleTelegramSlideCommand(token, chatId, text)) return
        if (handleTelegramFinanceCommand(token, chatId, text)) return

        when {
            text == "/start" || text == "/menu" || text.equals("menu", ignoreCase = true) || text.equals("bantuan", ignoreCase = true) -> {
                TelegramBotManager.sendMessage(
                    token, chatId,
                    "🤖 *KONTROL REMOTE MASJIDKU-TV*\n*${config.mosqueName.ifBlank { "Masjid" }}*\n━━━━━━━━━━━━━━━━━━━━\nSilakan pilih menu kontrol cepat di bawah ini:",
                    TelegramBotManager.buildMainMenuKeyboard()
                )
            }
            text.startsWith("/darurat", ignoreCase = true) -> {
                val param = text.substringAfter("/darurat").trim()
                if (param.isBlank()) {
                    TelegramBotManager.sendMessage(token, chatId, "⚠️ *Ketik pesan daruratnya.*\nContoh: `/darurat Mobil Avanza Hitam B 1234 XX harap dipindahkan`")
                } else {
                    triggerEmergencyAlert(param)
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🚨 *PENGUMUMAN DARURAT DITAMPILKAN DI TV!*\n━━━━━━━━━━━━━━━━━━━━\n📝 *$param*\n⏳ Ditayangkan selama ${config.emergencyAlertDurationMinutes} menit.\nKetik `/clear` untuk menutup kapan saja."
                    )
                }
            }
            text == "/clear" || text == "/hapus" || text.equals("clear", ignoreCase = true) -> {
                clearEmergencyAlert()
                TelegramBotManager.sendMessage(token, chatId, "✅ *Pengumuman darurat telah ditutup/dibersihkan dari layar TV.*")
            }
            text.startsWith("/info", ignoreCase = true) -> {
                val param = text.substringAfter("/info").trim()
                if (param.isBlank()) {
                    TelegramBotManager.sendMessage(token, chatId, "⚠️ *Ketik teks running text-nya.*\nContoh: `/info Ditemukan kunci motor Honda di serambi`")
                } else {
                    addRunningText(param)
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "📜 *RUNNING TEXT BERHASIL DITAMBAHKAN!*\n━━━━━━━━━━━━━━━━━━━━\n\"$param\"\nLayar TV Masjid langsung menayangkan teks berjalan ini."
                    )
                }
            }
            text.startsWith("/lelayu", ignoreCase = true) -> {
                val param = text.substringAfter("/lelayu").trim()
                if (param.isBlank()) {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🕋 *Format Berita Lelayu:*\n`/lelayu <Nama> | <Usia/Alamat> | <Pemakaman>`\nContoh: `/lelayu Bpk H. Ahmad | 65 Th, RT 01 | Ba'da Ashar di TPU Muslimin`"
                    )
                } else {
                    triggerEmergencyAlert("BERITA DUKA CITA: $param")
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🕋 *BERITA DUKA CITA DITAMPILKAN DI TV!*\n━━━━━━━━━━━━━━━━━━━━\n$param"
                    )
                }
            }
            text.startsWith("/sambut", ignoreCase = true) -> {
                val param = text.substringAfter("/sambut").trim()
                val parts = param.split("|", limit = 2)
                val guestName = parts.getOrNull(0)?.trim() ?: ""
                val subtitle = if (parts.size > 1) parts[1].trim() else ""
                if (guestName.isBlank()) {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "⚠️ *Format Sambutan Tamu:*\n`/sambut <Nama Tamu> | <Keterangan/Acara>`\n*Contoh:*\n`/sambut Ustadz Dr. Fulan, Lc., MA | Tabligh Akbar Ba'da Isya`"
                    )
                } else {
                    setWelcomeBanner(guestName = guestName, subtitle = subtitle)
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🕌 *BANNER SAMBUTAN TAMU DITAMPILKAN DI TV!*\n━━━━━━━━━━━━━━━━━━━━\n👤 *Nama:* $guestName\n📝 *Keterangan:* ${subtitle.ifBlank { "-" }}\n⏳ Ditayangkan selama 30 menit."
                    )
                }
            }
            text == "/clearsambut" -> {
                clearWelcomeBanner()
                TelegramBotManager.sendMessage(token, chatId, "✅ *Banner sambutan tamu telah ditutup dari layar TV.*")
            }
            text == "/malam" -> {
                triggerNightSleepManual()
                TelegramBotManager.sendMessage(token, chatId, "🌙 *Layar TV Masjid berhasil dialihkan ke Mode Redup Malam Hari.*")
            }
            text.startsWith("/tts", ignoreCase = true) -> {
                val param = text.substringAfter("/tts").trim()
                if (param.isBlank()) {
                    TelegramBotManager.sendMessage(token, chatId, "⚠️ *Ketik kalimat yang ingin disuarakan di TV.*\nContoh: `/tts Pengumuman sholat jenazah setelah Ashar`")
                } else {
                    ImsakTtsPlayer.speak(
                        context = getApplication(),
                        text = param,
                        volumePercent = config.imsakTtsVolume,
                        speechRate = config.imsakTtsSpeechRate
                    )
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🎙️ *SUARA TTS BERHASIL DIUCAPKAN DI TV!*\n\n🗣️ \"$param\""
                    )
                }
            }
            text.startsWith("/murottal", ignoreCase = true) -> {
                val param = text.substringAfter("/murottal").trim().lowercase()
                if (param == "on" || param == "play" || param == "mulai") {
                    playMurottalManual()
                    TelegramBotManager.sendMessage(token, chatId, "🎧 *Murottal berhasil diputar di speaker TV.*")
                } else {
                    stopMurottalManual()
                    ImsakTtsPlayer.stop()
                    TelegramBotManager.sendMessage(token, chatId, "⏹️ *Murottal / audio TV berhasil dihentikan.*")
                }
            }
            text == "/jadwal" -> {
                val schedule = _uiState.value.prayerSchedule
                if (schedule != null) {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "🕌 *JADWAL WAKTU SHOLAT HARI INI*\n${schedule.dateStr} / ${schedule.hijriDateStr}\n━━━━━━━━━━━━━━━━━━━━\n• Imsak: `${schedule.imsak}`\n• Subuh: `${schedule.subuh}`\n• Terbit: `${schedule.terbit}`\n• Dhuha: `${schedule.dhuha}`\n• Dzuhur: `${schedule.dzuhur}`\n• Ashar: `${schedule.ashar}`\n• Maghrib: `${schedule.maghrib}`\n• Isya: `${schedule.isya}`\n━━━━━━━━━━━━━━━━━━━━\n⏳ *Sholat Berikutnya:* ${_uiState.value.nextPrayerInfo?.prayer?.displayName ?: "-"} (${_uiState.value.nextPrayerInfo?.timeStr ?: "-"})"
                    )
                } else {
                    TelegramBotManager.sendMessage(token, chatId, "🕌 *Jadwal sholat belum termuat di TV.*")
                }
            }
            text == "/standby" -> {
                startScreensaver()
                TelegramBotManager.sendMessage(token, chatId, "🌙 *Layar TV Masjid berhasil dialihkan ke mode Standby/Screensaver.*")
            }
            text == "/normal" -> {
                resetToNormalMode()
                TelegramBotManager.sendMessage(token, chatId, "☀️ *Layar TV Masjid kembali ke tampilan Normal.*")
            }
            text == "/status" -> {
                val msgText = TelegramBotManager.formatStatusMessage(
                    config = _uiState.value.config,
                    schedule = _uiState.value.prayerSchedule,
                    nextPrayerInfo = _uiState.value.nextPrayerInfo,
                    balance = _uiState.value.balance,
                    localIp = _uiState.value.localIpAddress
                )
                TelegramBotManager.sendMessage(token, chatId, msgText, TelegramBotManager.buildMainMenuKeyboard())
            }
            text == "/remote" || text == "/web" -> {
                val ip = _uiState.value.localIpAddress
                val port = 8080
                val pin = config.webAdminPassword.ifBlank { "123456" }
                TelegramBotManager.sendMessage(
                    token, chatId,
                    "🌐 *WEB REMOTE & DISPLAY MASJIDKU-TV*\n━━━━━━━━━━━━━━━━━━━━\n📱 *Remote HP/Laptop:* (Satu Wi-Fi)\n🔗 `http://$ip:$port`\n🔑 PIN Sandi: `$pin`\n\n📺 *Layar TV Tambahan / Kiosk:* (Smart TV/Monitor)\n🔗 `http://$ip:$port/display`\n*(Tanpa PIN, otomatis sinkron realtime dengan TV Utama)*"
                )
            }
            text == "/format12h" || text == "/12h" -> {
                val updated = config.copy(is12HourFormat = true)
                repository.saveConfig(updated)
                TelegramBotManager.sendMessage(token, chatId, "✅ *Format jam TV diatur ke 12 Jam (AM/PM)*")
            }
            text == "/format24h" || text == "/24h" -> {
                val updated = config.copy(is12HourFormat = false)
                repository.saveConfig(updated)
                TelegramBotManager.sendMessage(token, chatId, "✅ *Format jam TV diatur ke 24 Jam*")
            }
            text.startsWith("/preadzan", ignoreCase = true) -> {
                val param = text.substringAfter("/preadzan").trim().lowercase()
                when {
                    param == "on" || param == "aktif" -> {
                        val updated = config.copy(enablePreAdhanCountdown = true)
                        repository.saveConfig(updated)
                        TelegramBotManager.sendMessage(token, chatId, "✅ *Hitung mundur Pra-Adzan diaktifkan (${config.preAdhanCountdownSeconds}s)*")
                    }
                    param == "off" || param == "mati" -> {
                        val updated = config.copy(enablePreAdhanCountdown = false)
                        repository.saveConfig(updated)
                        TelegramBotManager.sendMessage(token, chatId, "✅ *Hitung mundur Pra-Adzan dinonaktifkan.*")
                    }
                    param.toIntOrNull() != null -> {
                        val secs = param.toInt().coerceIn(10, 600)
                        val updated = config.copy(enablePreAdhanCountdown = true, preAdhanCountdownSeconds = secs)
                        repository.saveConfig(updated)
                        TelegramBotManager.sendMessage(token, chatId, "✅ *Durasi hitung mundur Pra-Adzan diatur ke: $secs detik*")
                    }
                    else -> {
                        TelegramBotManager.sendMessage(token, chatId, "⚠️ *Format salah.*\nContoh:\n• `/preadzan 45`\n• `/preadzan on`\n• `/preadzan off`")
                    }
                }
            }
            text.startsWith("/fontpra", ignoreCase = true) -> {
                val param = text.substringAfter("/fontpra").trim().lowercase()
                val delta = when (param) {
                    "normal", "standar", "0" -> 0
                    "besar", "+25", "25" -> 25
                    "jumbo", "+50", "50" -> 50
                    else -> param.toIntOrNull() ?: 0
                }
                val updated = config.copyExtras(preAdhanFontSizeDelta = delta.coerceIn(-40, 80))
                repository.saveConfig(updated)
                TelegramBotManager.sendMessage(token, chatId, "✅ *Ukuran font countdown Pra-Adzan diatur ke delta: ${updated.preAdhanFontSizeDelta} sp*")
            }
            text.startsWith("/setbeep", ignoreCase = true) || text.startsWith("/beep", ignoreCase = true) -> {
                val param = (if (text.startsWith("/setbeep")) text.substringAfter("/setbeep") else text.substringAfter("/beep")).trim().lowercase()
                when {
                    param.contains("custom") || param.contains("preset") || param.contains("mp3") -> {
                        val updated = config.copyExtras(prayerBeepType = "CUSTOM_PRESET")
                        repository.saveConfig(updated)
                        BuzzerSoundPlayer.playPrayerArrivalAlert(getApplication(), updated, viewModelScope)
                        TelegramBotManager.sendMessage(token, chatId, "✅ *Suara beep sholat diatur ke: Preset Audio Khusus (MP3)*")
                    }
                    param.contains("chime") || param.contains("harpa") || param.contains("islam") -> {
                        val updated = config.copyExtras(prayerBeepType = "ISLAMIC_CHIME")
                        repository.saveConfig(updated)
                        BuzzerSoundPlayer.playPrayerArrivalAlert(getApplication(), updated, viewModelScope)
                        TelegramBotManager.sendMessage(token, chatId, "✅ *Suara beep sholat diatur ke: Islamic Harp Chime*")
                    }
                    param.contains("gentle") || param.contains("lembut") -> {
                        val updated = config.copyExtras(prayerBeepType = "GENTLE_BEEP")
                        repository.saveConfig(updated)
                        BuzzerSoundPlayer.playPrayerArrivalAlert(getApplication(), updated, viewModelScope)
                        TelegramBotManager.sendMessage(token, chatId, "✅ *Suara beep sholat diatur ke: Gentle Soft Beep*")
                    }
                    param.contains("default") || param.contains("standar") || param.contains("tone") -> {
                        val updated = config.copyExtras(prayerBeepType = "DEFAULT_TONE")
                        repository.saveConfig(updated)
                        BuzzerSoundPlayer.playPrayerArrivalAlert(getApplication(), updated, viewModelScope)
                        TelegramBotManager.sendMessage(token, chatId, "✅ *Suara beep sholat diatur ke: Tone Standar*")
                    }
                    param.isBlank() -> {
                        BuzzerSoundPlayer.playPrayerArrivalAlert(getApplication(), config, viewModelScope)
                        TelegramBotManager.sendMessage(token, chatId, "🔔 *Memutar nada pengingat sholat saat ini di TV (${config.prayerBeepType})*")
                    }
                    else -> {
                        TelegramBotManager.sendMessage(token, chatId, "⚠️ *Pilihan suara:*\n• `/setbeep custom` (Preset Audio MP3)\n• `/setbeep chime` (Islamic Harp Chime)\n• `/setbeep gentle` (Gentle Soft)\n• `/setbeep default` (Tone Standar)")
                    }
                }
            }
            text.startsWith("/setimam", ignoreCase = true) -> {
                val param = text.substringAfter("/setimam").trim()
                val parts = param.split(" ", limit = 2)
                val waktu = parts.getOrNull(0)?.lowercase() ?: ""
                val nama = if (parts.size > 1) parts[1].trim() else ""
                if (waktu.isBlank() || nama.isBlank()) {
                    TelegramBotManager.sendMessage(token, chatId, "⚠️ *Format salah.*\nContoh:\n`/setimam subuh Ust. Ahmad Dahlan`\n`/setimam maghrib Ust. Muhammad Ridwan`")
                } else {
                    val updated = when (waktu) {
                        "subuh" -> config.copy(imamSubuh = nama)
                        "dzuhur" -> config.copy(imamDzuhur = nama)
                        "ashar" -> config.copy(imamAshar = nama)
                        "maghrib" -> config.copy(imamMaghrib = nama)
                        "isya" -> config.copy(imamIsya = nama)
                        else -> null
                    }
                    if (updated != null) {
                        repository.saveConfig(updated)
                        TelegramBotManager.sendMessage(token, chatId, "✅ *Imam sholat ${waktu.uppercase()} berhasil diubah ke:*\n👳 *$nama*")
                    } else {
                        TelegramBotManager.sendMessage(token, chatId, "⚠️ *Waktu sholat tidak valid.* Gunakan: subuh, dzuhur, ashar, maghrib, isya.")
                    }
                }
            }
            text == "/jumat" || text == "/petugasjumat" || text.startsWith("/jumat ") || text.startsWith("/petugasjumat ") -> {
                val arg = if (text.startsWith("/jumat ")) text.substringAfter("/jumat ").trim()
                          else if (text.startsWith("/petugasjumat ")) text.substringAfter("/petugasjumat ").trim()
                          else ""
                val targetWeek = arg.toIntOrNull()?.coerceIn(1, 5) ?: _uiState.value.upcomingFridayWeekIndex.coerceIn(1, 5)
                val msgText = TelegramBotManager.formatFridayScheduleMessage(
                    mosqueName = config.mosqueName,
                    schedules = _uiState.value.allFridaySchedules,
                    selectedWeek = targetWeek,
                    activeWeek = _uiState.value.upcomingFridayWeekIndex
                )
                TelegramBotManager.sendMessage(token, chatId, msgText, TelegramBotManager.buildJumatMenuKeyboard(targetWeek))
            }
            text.startsWith("/setjumat", ignoreCase = true) -> {
                val param = text.substringAfter("/setjumat").trim()
                val firstWord = param.substringBefore(" ").trim()
                val (targetWeek, rawOfficers) = if (firstWord.toIntOrNull() != null && firstWord.toInt() in 1..5) {
                    Pair(firstWord.toInt(), param.substringAfter(" ").trim())
                } else {
                    Pair(_uiState.value.upcomingFridayWeekIndex.coerceIn(1, 5), param)
                }

                val parts = rawOfficers.split("|").map { it.trim() }
                if (parts.size < 2) {
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "⚠️ *Format Petugas Jum'at:*\n`/setjumat <Minggu 1-5> <Khotib> | <Imam> | <Muadzin> | <Bilal>`\n\n*Contoh:*\n`/setjumat 1 Dr. H. Fathurrahman | Ust. Ridwan | Ust. Bilal | Akhi Syahril`\n\n_Atau ketik /jumat untuk membuka menu interaktif tombol._"
                    )
                } else {
                    val khotib = parts.getOrElse(0) { "" }
                    val imam = parts.getOrElse(1) { "" }
                    val muadzin = parts.getOrElse(2) { "" }
                    val bilal = parts.getOrElse(3) { "" }
                    val all = _uiState.value.allFridaySchedules
                    val current = all.find { it.id == targetWeek.toLong() }
                        ?: FridaySchedule(id = targetWeek.toLong(), date = "Jum'at Ke-$targetWeek", hijriDate = "", khotib = "", imam = "", muadzin = "", bilal = "", khutbahTopic = "")
                    val updated = current.copy(
                        khotib = if (khotib.isNotBlank()) khotib else current.khotib,
                        imam = if (imam.isNotBlank()) imam else current.imam,
                        muadzin = if (muadzin.isNotBlank()) muadzin else current.muadzin,
                        bilal = if (bilal.isNotBlank()) bilal else current.bilal,
                        notes = "Diperbarui via Telegram Bot"
                    )
                    repository.saveFridaySchedule(updated)
                    delay(200)
                    val updatedList = repository.allFridaySchedulesFlow.first()
                    val msgText = TelegramBotManager.formatFridayScheduleMessage(
                        mosqueName = config.mosqueName,
                        schedules = updatedList,
                        selectedWeek = targetWeek,
                        activeWeek = _uiState.value.upcomingFridayWeekIndex
                    )
                    TelegramBotManager.sendMessage(
                        token, chatId,
                        "✅ *JADWAL PETUGAS JUM'AT MINGGU KE-$targetWeek BERHASIL DIPERBARUI!*\n\n$msgText",
                        TelegramBotManager.buildJumatMenuKeyboard(targetWeek)
                    )
                }
            }
            text.startsWith("/iqomah", ignoreCase = true) -> {
                val param = text.substringAfter("/iqomah").trim()
                val parts = param.split(" ", limit = 2)
                val waktu = parts.getOrNull(0)?.lowercase() ?: ""
                val mins = parts.getOrNull(1)?.toIntOrNull()
                if (waktu.isBlank() || mins == null) {
                    TelegramBotManager.sendMessage(token, chatId, "⚠️ *Format Iqomah:*\n`/iqomah <waktu> <menit>`\nContoh: `/iqomah subuh 12` atau `/iqomah maghrib 7`")
                } else {
                    val validMins = mins.coerceIn(0, 30)
                    val updated = when (waktu) {
                        "subuh" -> config.copy(iqomahSubuh = validMins)
                        "dzuhur" -> config.copy(iqomahDzuhur = validMins)
                        "ashar" -> config.copy(iqomahAshar = validMins)
                        "maghrib" -> config.copy(iqomahMaghrib = validMins)
                        "isya" -> config.copy(iqomahIsya = validMins)
                        "jumat" -> config.copy(iqomahJumat = validMins)
                        else -> null
                    }
                    if (updated != null) {
                        repository.saveConfig(updated)
                        TelegramBotManager.sendMessage(token, chatId, "✅ *Durasi Iqomah ${waktu.uppercase()} diatur ke: $validMins menit*")
                    } else {
                        TelegramBotManager.sendMessage(token, chatId, "⚠️ *Waktu tidak valid.* Pilihan: subuh, dzuhur, ashar, maghrib, isya, jumat.")
                    }
                }
            }
            text.startsWith("/setnama", ignoreCase = true) -> {
                val param = text.substringAfter("/setnama").trim()
                if (param.isNotBlank()) {
                    val updated = config.copy(mosqueName = param)
                    repository.saveConfig(updated)
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Nama Masjid diubah menjadi:*\n🏛️ *$param*")
                }
            }
            text.startsWith("/setalamat", ignoreCase = true) -> {
                val param = text.substringAfter("/setalamat").trim()
                if (param.isNotBlank()) {
                    val updated = config.copy(address = param)
                    repository.saveConfig(updated)
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Alamat Masjid diubah menjadi:*\n📍 *$param*")
                }
            }
            text.startsWith("/settema", ignoreCase = true) -> {
                val param = text.substringAfter("/settema").trim().lowercase()
                val updated = when {
                    param.contains("emerald") || param.contains("hijau") -> config.copy(activeTheme = "EMERALD_GOLD", mainScreenBgPreset = "PRESET_EMERALD_MIHRAB")
                    param.contains("midnight") || param.contains("kiswah") || param.contains("hitam") -> config.copy(activeTheme = "MIDNIGHT_CHARCOAL", mainScreenBgPreset = "PRESET_MIDNIGHT_KISWAH")
                    param.contains("sapphire") || param.contains("ottoman") || param.contains("biru") -> config.copy(activeTheme = "ROYAL_NAVY", mainScreenBgPreset = "PRESET_OTTOMAN_SAPPHIRE")
                    param.contains("pearl") || param.contains("putih") -> config.copy(activeTheme = "WHITE_PEARL_GOLD", mainScreenBgPreset = "PRESET_WHITE_PEARL_GOLD")
                    else -> null
                }
                if (updated != null) {
                    repository.saveConfig(updated)
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Tema TV berhasil diubah ke: ${updated.activeTheme}*")
                } else {
                    TelegramBotManager.sendMessage(token, chatId, "⚠️ *Pilihan tema:*\n• `/settema emerald`\n• `/settema midnight`\n• `/settema sapphire`\n• `/settema pearl`")
                }
            }
            text.startsWith("/fontjam", ignoreCase = true) -> {
                val param = text.substringAfter("/fontjam").trim().uppercase()
                if (param in listOf("RADIOLAND", "ORBITRON", "RAJDHANI", "MONOSPACE", "SANS_SERIF")) {
                    val updated = config.copy(clockFontFamily = param)
                    repository.saveConfig(updated)
                    TelegramBotManager.sendMessage(token, chatId, "✅ *Font Jam Digital TV diubah ke: $param*")
                } else {
                    TelegramBotManager.sendMessage(token, chatId, "⚠️ *Pilihan font: RADIOLAND, ORBITRON, RAJDHANI, MONOSPACE*")
                }
            }
            text.startsWith("/volume", ignoreCase = true) -> {
                val param = text.substringAfter("/volume").trim().toIntOrNull()
                if (param != null) {
                    val vol = param.coerceIn(0, 100)
                    val updated = config.copy(murottalVolume = vol).copyExtras(prayerBeepVolume = vol)
                    repository.saveConfig(updated)
                    TelegramBotManager.sendMessage(token, chatId, "🔊 *Volume audio TV diatur ke: $vol%*")
                }
            }
            text == "/tes_preadzan" -> {
                triggerPreAdhanManual(PrayerName.DZUHUR, config.preAdhanCountdownSeconds.coerceIn(10, 60), forceFriday = false)
                TelegramBotManager.sendMessage(token, chatId, "⏳ *Simulasi Pra-Adzan Harian (${config.preAdhanCountdownSeconds}s) dijalankan di TV.*")
            }
            text == "/tes_preadzan_jumat" -> {
                triggerPreAdhanManual(PrayerName.DZUHUR, config.preAdhanCountdownSeconds.coerceIn(10, 60), forceFriday = true)
                TelegramBotManager.sendMessage(token, chatId, "🕌 *Simulasi Pra-Adzan Jum'at (${config.preAdhanCountdownSeconds}s) dijalankan di TV.*")
            }
            text == "/tes_adzan" -> {
                triggerAdhanManual(PrayerName.DZUHUR, forceFriday = false)
                TelegramBotManager.sendMessage(token, chatId, "📢 *Simulasi Layar Adzan dijalankan di TV.*")
            }
            text == "/tes_iqomah" -> {
                triggerIqomahManual(PrayerName.DZUHUR, 1, forceFriday = false)
                TelegramBotManager.sendMessage(token, chatId, "⏱️ *Simulasi Iqomah (1 menit) dijalankan di TV.*")
            }
            else -> {
                TelegramBotManager.sendMessage(
                    token, chatId,
                    "Perintah tidak dikenal. Ketik /menu untuk melihat daftar tombol kontrol cepat atau /bantuan untuk melihat daftar command.",
                    TelegramBotManager.buildMainMenuKeyboard()
                )
            }
        }
    }

    private fun formatDisplayDate(raw: String): String {
        return try {
            val parts = raw.split("-")
            if (parts.size == 3) {
                "${parts[2]}/${parts[1]}/${parts[0]}"
            } else raw
        } catch (_: Exception) {
            raw
        }
    }

    private suspend fun sendLongTelegramMessage(
        token: String,
        chatId: Long,
        text: String,
        replyMarkupJson: String? = null
    ) {
        if (text.length <= 3800) {
            TelegramBotManager.sendMessage(token, chatId, text, replyMarkupJson)
            return
        }

        val lines = text.split("\n")
        val chunk = StringBuilder()
        var part = 1

        for (line in lines) {
            if (chunk.length + line.length + 1 > 3500) {
                val headerPart = if (part == 1) "" else "*(Lanjutan Bagian $part)*\n━━━━━━━━━━━━━━━━━━━━\n"
                TelegramBotManager.sendMessage(token, chatId, headerPart + chunk.toString().trimEnd())
                chunk.clear()
                part++
                delay(200)
            }
            chunk.append(line).append("\n")
        }

        if (chunk.isNotBlank()) {
            val headerPart = if (part == 1) "" else "*(Lanjutan Bagian $part)*\n━━━━━━━━━━━━━━━━━━━━\n"
            TelegramBotManager.sendMessage(token, chatId, headerPart + chunk.toString().trimEnd(), replyMarkupJson)
        }
    }

    private suspend fun sendSaldoTelegram(token: String, chatId: Long, state: MasjidTVUiState) {
        val lastTransactions = state.finances.take(5).joinToString("\n") { f ->
            val sign = if (f.type == TransactionType.INCOME) "🟢 +" else "🔴 -"
            "• $sign${TelegramBotManager.formatRupiah(f.amount)}: ${f.title} (${formatDisplayDate(f.date)})"
        }

        val text = """
            💰 *LAPORAN KAS KEUANGAN MASJID*
            *${state.config.mosqueName.ifBlank { "Masjid" }}*
            ━━━━━━━━━━━━━━━━━━━━
            🟢 *Total Pemasukan:* ${TelegramBotManager.formatRupiah(state.totalIncome)}
            🔴 *Total Pengeluaran:* ${TelegramBotManager.formatRupiah(state.totalExpense)}
            ━━━━━━━━━━━━━━━━━━━━
            💵 *SISA SALDO KAS: ${TelegramBotManager.formatRupiah(state.balance)}*
            ━━━━━━━━━━━━━━━━━━━━
            ${if (lastTransactions.isNotBlank()) "*5 Transaksi Terakhir:*\n$lastTransactions" else "_Belum ada transaksi kas._"}
            ━━━━━━━━━━━━━━━━━━━━
            💡 _Ketik `/rekap` untuk melihat rincian seluruh transaksi kas._
        """.trimIndent()

        TelegramBotManager.sendMessage(token, chatId, text)
    }

    private suspend fun sendRekapLengkapTelegram(token: String, chatId: Long, state: MasjidTVUiState) {
        val sortedFinances = state.finances.sortedWith(compareBy<FinanceTransaction> { it.date }.thenBy { it.id })
        val incomes = sortedFinances.filter { it.type == TransactionType.INCOME }
        val expenses = sortedFinances.filter { it.type == TransactionType.EXPENSE }

        val sb = StringBuilder()
        sb.append("📊 *REKAP KEUANGAN & KAS MASJID*\n")
        sb.append("🏛️ *${state.config.mosqueName.ifBlank { "Masjid" }}*\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━\n\n")

        sb.append("🟢 *RINCIAN PEMASUKAN (${incomes.size} Transaksi):*\n")
        if (incomes.isEmpty()) {
            sb.append("_Belum ada catatan transaksi pemasukan._\n")
        } else {
            incomes.forEachIndexed { idx, f ->
                val cat = if (f.category.isNotBlank() && f.category != "Umum") " _(${f.category})_" else ""
                sb.append("${idx + 1}. [${formatDisplayDate(f.date)}] ${f.title}: *${TelegramBotManager.formatRupiah(f.amount)}*$cat\n")
            }
        }
        sb.append("━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("🟢 *Subtotal Pemasukan: ${TelegramBotManager.formatRupiah(state.totalIncome)}*\n\n")

        sb.append("🔴 *RINCIAN PENGELUARAN (${expenses.size} Transaksi):*\n")
        if (expenses.isEmpty()) {
            sb.append("_Belum ada catatan transaksi pengeluaran._\n")
        } else {
            expenses.forEachIndexed { idx, f ->
                val cat = if (f.category.isNotBlank() && f.category != "Umum") " _(${f.category})_" else ""
                sb.append("${idx + 1}. [${formatDisplayDate(f.date)}] ${f.title}: *${TelegramBotManager.formatRupiah(f.amount)}*$cat\n")
            }
        }
        sb.append("━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("🔴 *Subtotal Pengeluaran: ${TelegramBotManager.formatRupiah(state.totalExpense)}*\n\n")

        sb.append("━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("💰 *RINGKASAN SALDO KAS AKHIR:*\n")
        sb.append("• Total Pemasukan  : *${TelegramBotManager.formatRupiah(state.totalIncome)}*\n")
        sb.append("• Total Pengeluaran: *${TelegramBotManager.formatRupiah(state.totalExpense)}*\n")
        sb.append("💵 *SISA SALDO KAS : ${TelegramBotManager.formatRupiah(state.balance)}*\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("💡 _Perintah: `/rekap masuk` | `/rekap keluar` | `/masuk` | `/keluar`_")

        sendLongTelegramMessage(token, chatId, sb.toString())
    }

    private suspend fun sendRekapPemasukanTelegram(token: String, chatId: Long, state: MasjidTVUiState) {
        val sortedFinances = state.finances.sortedWith(compareBy<FinanceTransaction> { it.date }.thenBy { it.id })
        val incomes = sortedFinances.filter { it.type == TransactionType.INCOME }

        val sb = StringBuilder()
        sb.append("🟢 *REKAP RINCIAN SELURUH PEMASUKAN KAS*\n")
        sb.append("🏛️ *${state.config.mosqueName.ifBlank { "Masjid" }}*\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("Total: *${incomes.size} Transaksi Pemasukan*\n\n")

        if (incomes.isEmpty()) {
            sb.append("_Belum ada catatan transaksi pemasukan kas._\n")
        } else {
            incomes.forEachIndexed { idx, f ->
                val cat = if (f.category.isNotBlank() && f.category != "Umum") " | Kategori: _${f.category}_" else ""
                val notes = if (f.notes.isNotBlank() && !f.notes.startsWith("Dicatat via")) " | Catatan: _${f.notes}_" else ""
                sb.append("${idx + 1}. [${formatDisplayDate(f.date)}] *${f.title}*\n")
                sb.append("   • Nominal: *+${TelegramBotManager.formatRupiah(f.amount)}*$cat$notes\n")
            }
        }

        sb.append("━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("🟢 *TOTAL SELURUH PEMASUKAN: ${TelegramBotManager.formatRupiah(state.totalIncome)}*\n")
        sb.append("💵 *Sisa Saldo Kas Sekarang : ${TelegramBotManager.formatRupiah(state.balance)}*\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("💡 _Gunakan `/masuk <nominal> <keterangan>` untuk menambah pemasukan baru._")

        sendLongTelegramMessage(token, chatId, sb.toString())
    }

    private suspend fun sendRekapPengeluaranTelegram(token: String, chatId: Long, state: MasjidTVUiState) {
        val sortedFinances = state.finances.sortedWith(compareBy<FinanceTransaction> { it.date }.thenBy { it.id })
        val expenses = sortedFinances.filter { it.type == TransactionType.EXPENSE }

        val sb = StringBuilder()
        sb.append("🔴 *REKAP RINCIAN SELURUH PENGELUARAN KAS*\n")
        sb.append("🏛️ *${state.config.mosqueName.ifBlank { "Masjid" }}*\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("Total: *${expenses.size} Transaksi Pengeluaran*\n\n")

        if (expenses.isEmpty()) {
            sb.append("_Belum ada catatan transaksi pengeluaran kas._\n")
        } else {
            expenses.forEachIndexed { idx, f ->
                val cat = if (f.category.isNotBlank() && f.category != "Umum") " | Kategori: _${f.category}_" else ""
                val notes = if (f.notes.isNotBlank() && !f.notes.startsWith("Dicatat via")) " | Catatan: _${f.notes}_" else ""
                sb.append("${idx + 1}. [${formatDisplayDate(f.date)}] *${f.title}*\n")
                sb.append("   • Nominal: *-${TelegramBotManager.formatRupiah(f.amount)}*$cat$notes\n")
            }
        }

        sb.append("━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("🔴 *TOTAL SELURUH PENGELUARAN: ${TelegramBotManager.formatRupiah(state.totalExpense)}*\n")
        sb.append("💵 *Sisa Saldo Kas Sekarang  : ${TelegramBotManager.formatRupiah(state.balance)}*\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("💡 _Gunakan `/keluar <nominal> <keterangan>` untuk menambah pengeluaran baru._")

        sendLongTelegramMessage(token, chatId, sb.toString())
    }

    private suspend fun sendSlideListTelegram(token: String, chatId: Long) {
        val slides = repository.allMediaSlidesFlow.first()
        if (slides.isEmpty()) {
            TelegramBotManager.sendMessage(
                token, chatId,
                "🖼️ *DAFTAR POSTER SLIDESHOW TV*\n━━━━━━━━━━━━━━━━━━━━\n_Belum ada poster/foto slideshow yang tersimpan di TV._\n\n📸 *Cara Tambah Poster:*\nLangsung kirimkan file foto/gambar/dokumen ke chat bot ini dengan caption nama poster."
            )
            return
        }

        val sb = StringBuilder()
        sb.append("🖼️ *DAFTAR POSTER SLIDESHOW TV (${slides.size})*\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━\n")
        slides.forEachIndexed { idx, s ->
            val status = if (s.isActive) "🟢 Aktif" else "⚪ Nonaktif"
            sb.append("${idx + 1}. *${s.title}*\n")
            sb.append("   • ID: `${s.id}` | ⏱️ ${s.durationSeconds}s | $status\n")
        }
        sb.append("━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("💡 *Perintah Cepat Kelola Slide:*\n")
        sb.append("• Hapus: `/hapusslide <ID>`\n  _Contoh: `/hapusslide ${slides.first().id}`_\n")
        sb.append("• On/Off: `/toggleslide <ID>`\n")
        sb.append("• Durasi: `/durasislide <ID> <detik>`\n  _Contoh: `/durasislide ${slides.first().id} 20`_\n")
        sb.append("• Judul: `/editslide <ID> <judul baru>`\n\n")
        sb.append("🌐 _Atau gunakan Web Remote TV untuk preview & edit visual._")

        TelegramBotManager.sendMessage(token, chatId, sb.toString())
    }

    // =========================================================================
    // MULTI-TV CLIENT MODE (NATIVE SYNC & MIRROR ENGINE)
    // =========================================================================

    fun testMasterConnection(ip: String, port: Int = 8080, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val url = URL("http://$ip:$port/api/status")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 3000
                    readTimeout = 3000
                    requestMethod = "GET"
                }
                val code = conn.responseCode
                if (code == 200) {
                    val reader = BufferedReader(InputStreamReader(conn.inputStream, StandardCharsets.UTF_8))
                    val jsonStr = reader.readText()
                    reader.close()
                    conn.disconnect()
                    val json = JSONObject(jsonStr)
                    val masterConfig = json.optJSONObject("config")
                    val mosqueName = masterConfig?.optString("mosqueName") ?: "Masjid TV"
                    withContext(Dispatchers.Main) {
                        onResult(true, "Berhasil terhubung ke TV Master:\n$mosqueName ($ip:$port)")
                    }
                } else {
                    conn.disconnect()
                    withContext(Dispatchers.Main) {
                        onResult(false, "Server TV Master merespons kode HTTP $code")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Gagal menghubungi TV Master ($ip:$port): ${e.localizedMessage ?: e.message}")
                }
            }
        }
    }

    private fun checkAndStartClientSync(config: MosqueConfig) {
        if (config.isClientMode && config.masterServerIp.isNotBlank()) {
            if (clientSyncJob == null || clientSyncJob?.isActive != true) {
                clientSyncJob = viewModelScope.launch(Dispatchers.IO) {
                    runClientSyncLoop(config.masterServerIp.trim(), config.masterServerPort)
                }
            }
        } else {
            clientSyncJob?.cancel()
            clientSyncJob = null
            _uiState.update { it.copy(clientSyncStatus = "idle") }
        }
    }

    private suspend fun runClientSyncLoop(masterIp: String, masterPort: Int) {
        _uiState.update { it.copy(clientSyncStatus = "connecting") }

        while (kotlinx.coroutines.currentCoroutineContext().isActive) {
            try {
                val url = URL("http://$masterIp:$masterPort/api/status")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 3000
                    readTimeout = 4000
                    requestMethod = "GET"
                }
                if (conn.responseCode == 200) {
                    val reader = BufferedReader(InputStreamReader(conn.inputStream, StandardCharsets.UTF_8))
                    val jsonStr = reader.readText()
                    reader.close()
                    conn.disconnect()
                    val json = JSONObject(jsonStr)

                    applyMasterStatus(json, masterIp, masterPort)
                } else {
                    conn.disconnect()
                    _uiState.update { it.copy(clientSyncStatus = "error: HTTP ${conn.responseCode}") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(clientSyncStatus = "error: ${e.localizedMessage ?: "Terputus"}") }
            }
            delay(2000L)
        }
    }

    private suspend fun applyMasterStatus(json: JSONObject, masterIp: String, masterPort: Int) {
        val masterCfgJson = json.optJSONObject("config") ?: return
        val currentLocalConfig = repository.configFlow.first()

        // 1. Sync custom media files in background
        val masterBg = masterCfgJson.optString("customBackgroundImagePath", "")
        val localBg = if (masterBg.isNotBlank()) {
            val bgExt = masterBg.substringAfterLast(".", "jpg")
            ensureMediaFileSynced("http://$masterIp:$masterPort/media/background", "client_synced_bg.$bgExt")
        } else ""

        val masterBgVideo = masterCfgJson.optString("backgroundVideoPath", "")
        val localBgVideo = if (masterBgVideo.isNotBlank()) {
            val vExt = masterBgVideo.substringAfterLast(".", "mp4")
            ensureMediaFileSynced("http://$masterIp:$masterPort/media/video/background", "client_synced_bg_video.$vExt")
        } else ""

        val masterFsVideo = masterCfgJson.optString("fullscreenVideoPath", "")
        val localFsVideo = if (masterFsVideo.isNotBlank()) {
            val fExt = masterFsVideo.substringAfterLast(".", "mp4")
            ensureMediaFileSynced("http://$masterIp:$masterPort/media/video/fullscreen", "client_synced_fs_video.$fExt")
        } else ""

        val masterLogo = masterCfgJson.optString("customLogoImagePath", "")
        val localLogo = if (masterLogo.isNotBlank()) {
            val lExt = masterLogo.substringAfterLast(".", "png")
            val lFileName = masterLogo.substringAfterLast("/", masterLogo.substringAfterLast("\\", "logo.$lExt"))
            ensureMediaFileSynced("http://$masterIp:$masterPort/media/logo/$lFileName", "client_synced_logo.$lExt")
        } else ""

        val masterQris = masterCfgJson.optString("qrisImagePath", "")
        val localQris = if (masterQris.isNotBlank()) {
            val qExt = masterQris.substringAfterLast(".", "png")
            val qFileName = masterQris.substringAfterLast("/", masterQris.substringAfterLast("\\", "qris.$qExt"))
            ensureMediaFileSynced("http://$masterIp:$masterPort/media/$qFileName", "client_synced_qris.$qExt")
        } else ""

        // 2. Build Synced MosqueConfig, preserving client's identity
        val syncedConfig = currentLocalConfig.copy(
            mosqueName = masterCfgJson.optString("mosqueName", currentLocalConfig.mosqueName),
            tagline = masterCfgJson.optString("tagline", currentLocalConfig.tagline),
            address = masterCfgJson.optString("address", currentLocalConfig.address),
            city = masterCfgJson.optString("city", currentLocalConfig.city),
            phone = masterCfgJson.optString("phone", currentLocalConfig.phone),
            bankName = masterCfgJson.optString("bankName", currentLocalConfig.bankName),
            bankAccount = masterCfgJson.optString("bankAccount", currentLocalConfig.bankAccount),
            bankAccountName = masterCfgJson.optString("bankAccountName", currentLocalConfig.bankAccountName),
            latitude = masterCfgJson.optDouble("latitude", currentLocalConfig.latitude),
            longitude = masterCfgJson.optDouble("longitude", currentLocalConfig.longitude),
            timezone = masterCfgJson.optDouble("timezone", currentLocalConfig.timezone),
            showImsak = masterCfgJson.optBoolean("showImsak", currentLocalConfig.showImsak),
            showSubuh = masterCfgJson.optBoolean("showSubuh", currentLocalConfig.showSubuh),
            showTerbit = masterCfgJson.optBoolean("showTerbit", currentLocalConfig.showTerbit),
            showDhuha = masterCfgJson.optBoolean("showDhuha", currentLocalConfig.showDhuha),
            showDzuhur = masterCfgJson.optBoolean("showDzuhur", currentLocalConfig.showDzuhur),
            showAshar = masterCfgJson.optBoolean("showAshar", currentLocalConfig.showAshar),
            showMaghrib = masterCfgJson.optBoolean("showMaghrib", currentLocalConfig.showMaghrib),
            showIsya = masterCfgJson.optBoolean("showIsya", currentLocalConfig.showIsya),
            showFinancialReport = masterCfgJson.optBoolean("showFinancialReport", currentLocalConfig.showFinancialReport),
            showFridayOfficers = masterCfgJson.optBoolean("showFridayOfficers", currentLocalConfig.showFridayOfficers),
            showActivities = masterCfgJson.optBoolean("showActivities", currentLocalConfig.showActivities),
            showDailyMaklumat = masterCfgJson.optBoolean("showDailyMaklumat", currentLocalConfig.showDailyMaklumat),
            offsetImsak = masterCfgJson.optInt("offsetImsak", currentLocalConfig.offsetImsak),
            offsetSubuh = masterCfgJson.optInt("offsetSubuh", currentLocalConfig.offsetSubuh),
            offsetTerbit = masterCfgJson.optInt("offsetTerbit", currentLocalConfig.offsetTerbit),
            offsetDhuha = masterCfgJson.optInt("offsetDhuha", currentLocalConfig.offsetDhuha),
            offsetDzuhur = masterCfgJson.optInt("offsetDzuhur", currentLocalConfig.offsetDzuhur),
            offsetAshar = masterCfgJson.optInt("offsetAshar", currentLocalConfig.offsetAshar),
            offsetMaghrib = masterCfgJson.optInt("offsetMaghrib", currentLocalConfig.offsetMaghrib),
            offsetIsya = masterCfgJson.optInt("offsetIsya", currentLocalConfig.offsetIsya),
            iqomahSubuh = masterCfgJson.optInt("iqomahSubuh", currentLocalConfig.iqomahSubuh),
            iqomahDzuhur = masterCfgJson.optInt("iqomahDzuhur", currentLocalConfig.iqomahDzuhur),
            iqomahJumat = masterCfgJson.optInt("iqomahJumat", currentLocalConfig.iqomahJumat),
            iqomahAshar = masterCfgJson.optInt("iqomahAshar", currentLocalConfig.iqomahAshar),
            iqomahMaghrib = masterCfgJson.optInt("iqomahMaghrib", currentLocalConfig.iqomahMaghrib),
            iqomahIsya = masterCfgJson.optInt("iqomahIsya", currentLocalConfig.iqomahIsya),
            sholatDurationMinutes = masterCfgJson.optInt("sholatDurationMinutes", currentLocalConfig.sholatDurationMinutes),
            hijriAdjustmentDays = masterCfgJson.optInt("hijriAdjustmentDays", currentLocalConfig.hijriAdjustmentDays),
            activeTheme = masterCfgJson.optString("activeTheme", currentLocalConfig.activeTheme),
            displayLayoutModel = masterCfgJson.optString("displayLayoutModel", currentLocalConfig.displayLayoutModel),
            customBackgroundImagePath = if (localBg.isNotBlank()) localBg else currentLocalConfig.customBackgroundImagePath,
            customBackgroundDim = masterCfgJson.optDouble("customBackgroundDim", currentLocalConfig.customBackgroundDim.toDouble()).toFloat(),
            mainScreenBgPreset = masterCfgJson.optString("mainScreenBgPreset", currentLocalConfig.mainScreenBgPreset),
            financeBgPreset = masterCfgJson.optString("financeBgPreset", currentLocalConfig.financeBgPreset),
            fridayOfficerBgPreset = masterCfgJson.optString("fridayOfficerBgPreset", currentLocalConfig.fridayOfficerBgPreset),
            countdownBgPreset = masterCfgJson.optString("countdownBgPreset", currentLocalConfig.countdownBgPreset),
            centerCardTransparency = masterCfgJson.optDouble("centerCardTransparency", currentLocalConfig.centerCardTransparency.toDouble()).toFloat(),
            qrisLabel = masterCfgJson.optString("qrisLabel", currentLocalConfig.qrisLabel),
            qrisImagePath = if (localQris.isNotBlank()) localQris else currentLocalConfig.qrisImagePath,
            donationProgramTitle = masterCfgJson.optString("donationProgramTitle", currentLocalConfig.donationProgramTitle),
            donationTargetAmount = masterCfgJson.optLong("donationTargetAmount", currentLocalConfig.donationTargetAmount),
            donationCollectedAmount = masterCfgJson.optLong("donationCollectedAmount", currentLocalConfig.donationCollectedAmount),
            showQrisCard = masterCfgJson.optBoolean("showQrisCard", currentLocalConfig.showQrisCard),
            showDailyHadith = masterCfgJson.optBoolean("showDailyHadith", currentLocalConfig.showDailyHadith),
            enablePreAdhanCountdown = masterCfgJson.optBoolean("enablePreAdhanCountdown", currentLocalConfig.enablePreAdhanCountdown),
            preAdhanCountdownSeconds = masterCfgJson.optInt("preAdhanCountdownSeconds", currentLocalConfig.preAdhanCountdownSeconds),
            imamSubuh = masterCfgJson.optString("imamSubuh", currentLocalConfig.imamSubuh),
            imamDzuhur = masterCfgJson.optString("imamDzuhur", currentLocalConfig.imamDzuhur),
            imamAshar = masterCfgJson.optString("imamAshar", currentLocalConfig.imamAshar),
            imamMaghrib = masterCfgJson.optString("imamMaghrib", currentLocalConfig.imamMaghrib),
            imamIsya = masterCfgJson.optString("imamIsya", currentLocalConfig.imamIsya),
            muadzinSubuh = masterCfgJson.optString("muadzinSubuh", currentLocalConfig.muadzinSubuh),
            muadzinDzuhur = masterCfgJson.optString("muadzinDzuhur", currentLocalConfig.muadzinDzuhur),
            muadzinAshar = masterCfgJson.optString("muadzinAshar", currentLocalConfig.muadzinAshar),
            muadzinMaghrib = masterCfgJson.optString("muadzinMaghrib", currentLocalConfig.muadzinMaghrib),
            muadzinIsya = masterCfgJson.optString("muadzinIsya", currentLocalConfig.muadzinIsya),
            runningTextFontSize = masterCfgJson.optInt("runningTextFontSize", currentLocalConfig.runningTextFontSize),
            customLogoImagePath = if (localLogo.isNotBlank()) localLogo else currentLocalConfig.customLogoImagePath,
            youtubeLiveUrl = masterCfgJson.optString("youtubeLiveUrl", currentLocalConfig.youtubeLiveUrl),
            youtubeLiveEnabled = masterCfgJson.optBoolean("youtubeLiveEnabled", currentLocalConfig.youtubeLiveEnabled),
            youtubeLiveTitle = masterCfgJson.optString("youtubeLiveTitle", currentLocalConfig.youtubeLiveTitle),
            showYoutubeLiveSlide = masterCfgJson.optBoolean("showYoutubeLiveSlide", currentLocalConfig.showYoutubeLiveSlide),
            cctvStreamUrl = masterCfgJson.optString("cctvStreamUrl", currentLocalConfig.cctvStreamUrl),
            cctvStreamEnabled = masterCfgJson.optBoolean("cctvStreamEnabled", currentLocalConfig.cctvStreamEnabled),
            cctvStreamTitle = masterCfgJson.optString("cctvStreamTitle", currentLocalConfig.cctvStreamTitle),
            showCctvSlide = masterCfgJson.optBoolean("showCctvSlide", currentLocalConfig.showCctvSlide),
            cctvDisplayLayout = masterCfgJson.optString("cctvDisplayLayout", currentLocalConfig.cctvDisplayLayout),
            cctvCamerasJson = masterCfgJson.optString("cctvCamerasJson", currentLocalConfig.cctvCamerasJson),
            cctvActiveCameraId = masterCfgJson.optString("cctvActiveCameraId", currentLocalConfig.cctvActiveCameraId),
            backgroundType = masterCfgJson.optString("backgroundType", currentLocalConfig.backgroundType),
            backgroundVideoPath = if (localBgVideo.isNotBlank()) localBgVideo else currentLocalConfig.backgroundVideoPath,
            backgroundCctvCameraId = masterCfgJson.optString("backgroundCctvCameraId", currentLocalConfig.backgroundCctvCameraId),
            fullscreenVideoPath = if (localFsVideo.isNotBlank()) localFsVideo else currentLocalConfig.fullscreenVideoPath,
            fullscreenVideoTitle = masterCfgJson.optString("fullscreenVideoTitle", currentLocalConfig.fullscreenVideoTitle),
            fullscreenVideoMuted = masterCfgJson.optBoolean("fullscreenVideoMuted", currentLocalConfig.fullscreenVideoMuted),
            fullscreenVideoPlaying = masterCfgJson.optBoolean("fullscreenVideoPlaying", currentLocalConfig.fullscreenVideoPlaying),
            clockFontFamily = masterCfgJson.optString("clockFontFamily", currentLocalConfig.clockFontFamily),
            clockColor = masterCfgJson.optString("clockColor", currentLocalConfig.clockColor),
            clockColonColor = masterCfgJson.optString("clockColonColor", currentLocalConfig.clockColonColor),
            clockSecondsColor = masterCfgJson.optString("clockSecondsColor", currentLocalConfig.clockSecondsColor),
            is12HourFormat = masterCfgJson.optBoolean("is12HourFormat", currentLocalConfig.is12HourFormat),
            prayerTimeFontSizeDelta = masterCfgJson.optInt("prayerTimeFontSizeDelta", currentLocalConfig.prayerTimeFontSizeDelta),
            prayerTimeFontFamily = masterCfgJson.optString("prayerTimeFontFamily", currentLocalConfig.prayerTimeFontFamily),
            prayerCardBgColor = masterCfgJson.optString("prayerCardBgColor", currentLocalConfig.prayerCardBgColor),
            prayerCardBorderColor = masterCfgJson.optString("prayerCardBorderColor", currentLocalConfig.prayerCardBorderColor),
            prayerCardTextColor = masterCfgJson.optString("prayerCardTextColor", currentLocalConfig.prayerCardTextColor),
            prayerCardTimeColor = masterCfgJson.optString("prayerCardTimeColor", currentLocalConfig.prayerCardTimeColor),
            prayerCardActiveBgColor = masterCfgJson.optString("prayerCardActiveBgColor", currentLocalConfig.prayerCardActiveBgColor),
            prayerCardActiveTextColor = masterCfgJson.optString("prayerCardActiveTextColor", currentLocalConfig.prayerCardActiveTextColor),
            extras = currentLocalConfig.extras.copy(
                preAdhanFontSizeDelta = masterCfgJson.optInt("preAdhanFontSizeDelta", currentLocalConfig.preAdhanFontSizeDelta),
                prayerBeepType = masterCfgJson.optString("prayerBeepType", currentLocalConfig.prayerBeepType),
                prayerBeepVolume = masterCfgJson.optInt("prayerBeepVolume", currentLocalConfig.prayerBeepVolume),
                emergencyAlertText = masterCfgJson.optString("emergencyAlertText", currentLocalConfig.emergencyAlertText),
                emergencyAlertDurationMinutes = masterCfgJson.optInt("emergencyAlertDurationMinutes", currentLocalConfig.emergencyAlertDurationMinutes),
                emergencyAlertTimestamp = masterCfgJson.optLong("emergencyAlertTimestamp", currentLocalConfig.emergencyAlertTimestamp),
                welcomeBannerEnabled = masterCfgJson.optBoolean("welcomeBannerEnabled", currentLocalConfig.welcomeBannerEnabled),
                welcomeBannerTitle = masterCfgJson.optString("welcomeBannerTitle", currentLocalConfig.welcomeBannerTitle),
                welcomeBannerGuestName = masterCfgJson.optString("welcomeBannerGuestName", currentLocalConfig.welcomeBannerGuestName),
                welcomeBannerSubtitle = masterCfgJson.optString("welcomeBannerSubtitle", currentLocalConfig.welcomeBannerSubtitle),
                welcomeBannerDurationMinutes = masterCfgJson.optInt("welcomeBannerDurationMinutes", currentLocalConfig.welcomeBannerDurationMinutes),
                welcomeBannerTimestamp = masterCfgJson.optLong("welcomeBannerTimestamp", currentLocalConfig.welcomeBannerTimestamp)
            ),
            financeTitleText = masterCfgJson.optString("financeTitleText", currentLocalConfig.financeTitleText),
            financeTitleColor = masterCfgJson.optString("financeTitleColor", currentLocalConfig.financeTitleColor),
            financeBalanceColor = masterCfgJson.optString("financeBalanceColor", currentLocalConfig.financeBalanceColor),
            financeIncomeColor = masterCfgJson.optString("financeIncomeColor", currentLocalConfig.financeIncomeColor),
            financeExpenseColor = masterCfgJson.optString("financeExpenseColor", currentLocalConfig.financeExpenseColor),
            financeFooterColor = masterCfgJson.optString("financeFooterColor", currentLocalConfig.financeFooterColor),
            fridayTitleText = masterCfgJson.optString("fridayTitleText", currentLocalConfig.fridayTitleText),
            fridayTitleColor = masterCfgJson.optString("fridayTitleColor", currentLocalConfig.fridayTitleColor),
            fridayOfficerNameColor = masterCfgJson.optString("fridayOfficerNameColor", currentLocalConfig.fridayOfficerNameColor),
            fridayOfficerLabelColor = masterCfgJson.optString("fridayOfficerLabelColor", currentLocalConfig.fridayOfficerLabelColor),
            hadithTitleText = masterCfgJson.optString("hadithTitleText", currentLocalConfig.hadithTitleText),
            hadithTitleColor = masterCfgJson.optString("hadithTitleColor", currentLocalConfig.hadithTitleColor),
            hadithThemeText = masterCfgJson.optString("hadithThemeText", currentLocalConfig.hadithThemeText),
            hadithThemeColor = masterCfgJson.optString("hadithThemeColor", currentLocalConfig.hadithThemeColor),
            hadithArabicText = masterCfgJson.optString("hadithArabicText", currentLocalConfig.hadithArabicText),
            hadithArabicColor = masterCfgJson.optString("hadithArabicColor", currentLocalConfig.hadithArabicColor),
            hadithTranslationText = masterCfgJson.optString("hadithTranslationText", currentLocalConfig.hadithTranslationText),
            hadithTranslationColor = masterCfgJson.optString("hadithTranslationColor", currentLocalConfig.hadithTranslationColor),
            hadithNarratorText = masterCfgJson.optString("hadithNarratorText", currentLocalConfig.hadithNarratorText),
            hadithNarratorColor = masterCfgJson.optString("hadithNarratorColor", currentLocalConfig.hadithNarratorColor),
            maklumatTitleLeft = masterCfgJson.optString("maklumatTitleLeft", currentLocalConfig.maklumatTitleLeft),
            maklumatTitleLeftColor = masterCfgJson.optString("maklumatTitleLeftColor", currentLocalConfig.maklumatTitleLeftColor),
            maklumatTextLeft = masterCfgJson.optString("maklumatTextLeft", currentLocalConfig.maklumatTextLeft),
            maklumatTextLeftColor = masterCfgJson.optString("maklumatTextLeftColor", currentLocalConfig.maklumatTextLeftColor),
            maklumatTitleRight = masterCfgJson.optString("maklumatTitleRight", currentLocalConfig.maklumatTitleRight),
            maklumatTitleRightColor = masterCfgJson.optString("maklumatTitleRightColor", currentLocalConfig.maklumatTitleRightColor),
            maklumatPoint1 = masterCfgJson.optString("maklumatPoint1", currentLocalConfig.maklumatPoint1),
            maklumatPoint2 = masterCfgJson.optString("maklumatPoint2", currentLocalConfig.maklumatPoint2),
            maklumatPoint3 = masterCfgJson.optString("maklumatPoint3", currentLocalConfig.maklumatPoint3),
            maklumatPointsColor = masterCfgJson.optString("maklumatPointsColor", currentLocalConfig.maklumatPointsColor),
            idulFitriEnabled = masterCfgJson.optBoolean("idulFitriEnabled", currentLocalConfig.idulFitriEnabled),
            idulFitriDate = masterCfgJson.optString("idulFitriDate", currentLocalConfig.idulFitriDate),
            idulFitriTime = masterCfgJson.optString("idulFitriTime", currentLocalConfig.idulFitriTime),
            idulAdhaEnabled = masterCfgJson.optBoolean("idulAdhaEnabled", currentLocalConfig.idulAdhaEnabled),
            idulAdhaDate = masterCfgJson.optString("idulAdhaDate", currentLocalConfig.idulAdhaDate),
            idulAdhaTime = masterCfgJson.optString("idulAdhaTime", currentLocalConfig.idulAdhaTime),
            tarawihEnabled = masterCfgJson.optBoolean("tarawihEnabled", currentLocalConfig.tarawihEnabled),
            tarawihTitleText = masterCfgJson.optString("tarawihTitleText", currentLocalConfig.tarawihTitleText),
            tarawihTitleColor = masterCfgJson.optString("tarawihTitleColor", currentLocalConfig.tarawihTitleColor),
            tarawihOfficerNameColor = masterCfgJson.optString("tarawihOfficerNameColor", currentLocalConfig.tarawihOfficerNameColor),
            tarawihOfficerLabelColor = masterCfgJson.optString("tarawihOfficerLabelColor", currentLocalConfig.tarawihOfficerLabelColor),
            tarawihBgPreset = masterCfgJson.optString("tarawihBgPreset", currentLocalConfig.tarawihBgPreset)
        )

        if (syncedConfig != currentLocalConfig) {
            repository.saveConfig(syncedConfig)
        }

        // 3. Parse Finances
        val finArr = json.optJSONArray("finances")
        val syncedFinances = mutableListOf<FinanceTransaction>()
        if (finArr != null) {
            for (i in 0 until finArr.length()) {
                val fo = finArr.getJSONObject(i)
                syncedFinances.add(
                    FinanceTransaction(
                        id = fo.optLong("id", (i + 1).toLong()),
                        title = fo.optString("title", ""),
                        amount = fo.optLong("amount", 0L),
                        type = try { TransactionType.valueOf(fo.optString("type", "INCOME")) } catch (_: Exception) { TransactionType.INCOME },
                        category = fo.optString("category", "Umum"),
                        date = fo.optString("date", ""),
                        notes = fo.optString("notes", "")
                    )
                )
            }
        }

        // 4. Parse Friday Schedule
        val friObj = json.optJSONObject("friday")
        val syncedFriday = if (friObj != null) {
            FridaySchedule(
                id = friObj.optLong("id", 1L),
                date = friObj.optString("date", ""),
                hijriDate = friObj.optString("hijriDate", ""),
                khotib = friObj.optString("khotib", ""),
                khotibPhone = friObj.optString("khotibPhone", ""),
                imam = friObj.optString("imam", ""),
                imamPhone = friObj.optString("imamPhone", ""),
                muadzin = friObj.optString("muadzin", ""),
                muadzinPhone = friObj.optString("muadzinPhone", ""),
                bilal = friObj.optString("bilal", ""),
                bilalPhone = friObj.optString("bilalPhone", ""),
                khutbahTopic = friObj.optString("khutbahTopic", ""),
                notes = friObj.optString("notes", "")
            )
        } else null

        // 5. Parse Running Texts
        val rtArr = json.optJSONArray("runningTexts")
        val syncedTexts = mutableListOf<RunningTextItem>()
        if (rtArr != null) {
            for (i in 0 until rtArr.length()) {
                val rto = rtArr.getJSONObject(i)
                syncedTexts.add(
                    RunningTextItem(
                        id = rto.optLong("id", (i + 1).toLong()),
                        text = rto.optString("text", ""),
                        isActive = rto.optBoolean("isActive", true),
                        order = i
                    )
                )
            }
        }

        // 6. Parse Activities
        val actArr = json.optJSONArray("activities")
        val syncedActivities = mutableListOf<MosqueActivity>()
        if (actArr != null) {
            for (i in 0 until actArr.length()) {
                val ao = actArr.getJSONObject(i)
                syncedActivities.add(
                    MosqueActivity(
                        id = ao.optLong("id", (i + 1).toLong()),
                        title = ao.optString("title", ""),
                        speaker = ao.optString("speaker", ""),
                        speakerPhone = ao.optString("speakerPhone", ""),
                        date = ao.optString("date", ""),
                        time = ao.optString("time", ""),
                        location = ao.optString("location", "Ruang Utama Masjid"),
                        description = "",
                        category = ao.optString("category", "Kajian Rutin")
                    )
                )
            }
        }

        // 7. Parse Media Slides
        val msArr = json.optJSONArray("mediaSlides")
        val syncedSlides = mutableListOf<MediaSlide>()
        if (msArr != null) {
            for (i in 0 until msArr.length()) {
                val mo = msArr.getJSONObject(i)
                val webUrl = mo.optString("webUrl", "")
                val slideFileName = if (webUrl.isNotBlank()) webUrl.substringAfterLast("/") else "slide_$i.jpg"
                val localSlidePath = if (webUrl.isNotBlank()) {
                    ensureMediaFileSynced(
                        urlStr = "http://$masterIp:$masterPort$webUrl",
                        targetFileName = "slides/$slideFileName"
                    )
                } else ""
                syncedSlides.add(
                    MediaSlide(
                        id = mo.optLong("id", (i + 1).toLong()),
                        filePath = if (localSlidePath.isNotBlank()) localSlidePath else mo.optString("filePath", ""),
                        title = mo.optString("title", ""),
                        durationSeconds = mo.optInt("durationSeconds", 15),
                        isActive = mo.optBoolean("isActive", true),
                        order = mo.optInt("order", i)
                    )
                )
            }
        }

        // 8. Live mode & countdown state from Master TV
        val masterDisplayModeStr = json.optString("displayMode", "NORMAL")
        val masterDisplayMode = try {
            TVDisplayMode.valueOf(masterDisplayModeStr)
        } catch (_: Exception) {
            TVDisplayMode.NORMAL
        }
        val masterSlideIndex = json.optInt("currentSlideIndex", 0)
        val masterPreAdhanSec = json.optInt("preAdhanRemainingSeconds", 0)
        val masterIqomahSec = json.optInt("iqomahRemainingSeconds", 0)
        val masterSholatSilentSec = json.optInt("sholatSilentRemainingSeconds", 0)
        val masterAdhanPrayerStr = json.optString("adhanPrayerName", "DZUHUR")
        val masterAdhanPrayer = try {
            PrayerName.valueOf(masterAdhanPrayerStr)
        } catch (_: Exception) {
            PrayerName.DZUHUR
        }
        val masterIsFriday = json.optBoolean("isFridayPrayer", false)
        val masterIsHariRaya = json.optBoolean("isHariRaya", false)
        val masterHariRayaTitle = json.optString("hariRayaEventTitle", "")

        val inc = json.optLong("totalIncome", 0L)
        val exp = json.optLong("totalExpense", 0L)
        val bal = json.optLong("balance", 0L)

        _uiState.update { current ->
            current.copy(
                config = syncedConfig,
                finances = if (syncedFinances.isNotEmpty()) syncedFinances else current.finances,
                totalIncome = if (syncedFinances.isNotEmpty()) inc else current.totalIncome,
                totalExpense = if (syncedFinances.isNotEmpty()) exp else current.totalExpense,
                balance = if (syncedFinances.isNotEmpty()) bal else current.balance,
                fridaySchedule = syncedFriday ?: current.fridaySchedule,
                activeRunningTexts = if (syncedTexts.isNotEmpty()) syncedTexts else current.activeRunningTexts,
                activities = if (syncedActivities.isNotEmpty()) syncedActivities else current.activities,
                activeMediaSlides = if (syncedSlides.isNotEmpty()) syncedSlides else current.activeMediaSlides,
                displayMode = masterDisplayMode,
                currentSlideIndex = masterSlideIndex,
                preAdhanRemainingSeconds = masterPreAdhanSec,
                iqomahRemainingSeconds = masterIqomahSec,
                sholatSilentRemainingSeconds = masterSholatSilentSec,
                adhanPrayerName = masterAdhanPrayer,
                isFridayPrayer = masterIsFriday,
                isHariRaya = masterIsHariRaya,
                hariRayaEventTitle = masterHariRayaTitle,
                clientSyncStatus = "connected"
            )
        }
    }

    private fun ensureMediaFileSynced(urlStr: String, targetFileName: String): String {
        return try {
            val app = getApplication<Application>()
            val baseDir = File(app.filesDir, "client_synced")
            if (!baseDir.exists()) baseDir.mkdirs()
            val targetFile = File(baseDir, targetFileName)
            val parent = targetFile.parentFile
            if (parent != null && !parent.exists()) {
                parent.mkdirs()
            }

            val url = URL(urlStr)
            val headConn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 2000
                readTimeout = 2000
                requestMethod = "HEAD"
            }
            val remoteLen = headConn.contentLengthLong
            headConn.disconnect()

            if (targetFile.exists() && targetFile.length() > 0 && remoteLen > 0 && targetFile.length() == remoteLen) {
                return targetFile.absolutePath
            }

            val getConn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 3000
                readTimeout = 10000
                requestMethod = "GET"
            }
            if (getConn.responseCode == 200) {
                val tempFile = File(targetFile.parentFile ?: baseDir, "${targetFile.name}.tmp")
                getConn.inputStream.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                getConn.disconnect()
                if (tempFile.exists() && tempFile.length() > 0) {
                    if (targetFile.exists()) targetFile.delete()
                    tempFile.renameTo(targetFile)
                }
                targetFile.absolutePath
            } else {
                getConn.disconnect()
                if (targetFile.exists()) targetFile.absolutePath else ""
            }
        } catch (_: Exception) {
            val fallback = File(File(getApplication<Application>().filesDir, "client_synced"), targetFileName)
            if (fallback.exists()) fallback.absolutePath else ""
        }
    }

    private var dismissAttendanceJob: kotlinx.coroutines.Job? = null

    fun processRfidScan(rawUid: String) {
        val cleanUid = rawUid.trim()
        if (cleanUid.isBlank()) return

        _uiState.update { it.copy(lastScannedRfid = cleanUid) }

        viewModelScope.launch(Dispatchers.IO) {
            val student = repository.getStudentByRfid(cleanUid)
            val config = repository.getAttendanceConfigSync()
            val mosqueConfig = _uiState.value.config
            val now = Calendar.getInstance()
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            val dateDisplayFormat = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID"))
            val dateStr = dateFormat.format(now.time)
            val timeStr = timeFormat.format(now.time)
            val dateDisplay = dateDisplayFormat.format(now.time)

            if (student != null) {
                // Check existing attendance today
                val todayRecords = repository.getAttendanceByDateAndStudent(dateStr, student.id)
                val isCheckOut = todayRecords.any { it.type == "IN" } && (timeStr >= config.checkOutStart)

                val type = if (isCheckOut) "OUT" else "IN"
                val status = if (isCheckOut) {
                    "PULANG"
                } else {
                    if (timeStr > config.checkInEnd) "TERLAMBAT" else "HADIR"
                }

                val statusLabel = when (status) {
                    "HADIR" -> "HADIR TEPAT WAKTU"
                    "TERLAMBAT" -> "HADIR TERLAMBAT"
                    "PULANG" -> "PRESENSI PULANG"
                    else -> "HADIR"
                }

                // Save record to DB
                val recordId = repository.recordAttendance(
                    AttendanceRecordEntity(
                        studentId = student.id,
                        nis = student.nis,
                        name = student.name,
                        className = student.className,
                        role = student.role,
                        date = dateStr,
                        time = timeStr,
                        type = type,
                        status = status,
                        rfidUid = cleanUid,
                        photoPath = student.photoPath,
                        waSent = false
                    )
                )

                // TTS Audio Feedback (Indonesian Voice)
                if (config.ttsVoiceEnabled) {
                    val ttsText = when (status) {
                        "HADIR" -> "Presensi berhasil. ${student.name}. Kelas ${student.className}. Hadir tepat waktu."
                        "TERLAMBAT" -> "Presensi masuk. ${student.name}. Terlambat."
                        "PULANG" -> "Presensi pulang berhasil. Hati-hati di jalan, ${student.name}."
                        else -> "Presensi berhasil. ${student.name}."
                    }
                    AttendanceTtsPlayer.speak(ttsText)
                }

                // WhatsApp Notification via active provider (Fonnte / MPWA)
                var waSuccess = false
                if (config.waNotifyEnabled && WhatsAppGatewayManager.isConfigured(mosqueConfig) && student.parentPhone.isNotBlank()) {
                    val waRes = if (mosqueConfig.waGatewayProvider.equals("MPWA", ignoreCase = true)) {
                        val tpl = config.waTemplate.ifBlank {
                            """
                            Assalamu'alaikum Warahmatullahi Wabarakatuh,
                            Yth. Orang Tua / Wali dari *${student.name}*,
                            Ananda telah melakukan presensi pada $dateDisplay pukul ${timeStr.substringBeforeLast(":")} WIB dengan status: *$statusLabel*.
                            — *${mosqueConfig.mosqueName}*
                            """.trimIndent()
                        }
                            .replace("{nama}", student.name)
                            .replace("{kelas}", student.className)
                            .replace("{tanggal}", dateDisplay)
                            .replace("{waktu}", timeStr.substringBeforeLast(":"))
                            .replace("{status}", statusLabel)
                            .replace("{lembaga}", mosqueConfig.mosqueName)
                        WhatsAppGatewayManager.sendMessage(mosqueConfig, student.parentPhone, tpl)
                    } else {
                        WhatsAppGatewayManager.sendAttendanceNotification(
                            token = mosqueConfig.waGatewayToken,
                            targetPhone = student.parentPhone,
                            studentName = student.name,
                            className = student.className,
                            status = statusLabel,
                            time = timeStr.substringBeforeLast(":"),
                            date = dateDisplay,
                            institutionName = mosqueConfig.mosqueName,
                            customTemplate = config.waTemplate
                        )
                    }
                    waSuccess = waRes.success
                    if (waSuccess) {
                        repository.updateAttendanceWaSent(recordId, true)
                    }
                }

                // Update UI State with Popup
                val popup = AttendancePopupData(
                    studentId = student.id,
                    nis = student.nis,
                    name = student.name,
                    className = student.className,
                    role = student.role,
                    photoPath = student.photoPath,
                    time = timeStr.substringBeforeLast(":"),
                    date = dateDisplay,
                    status = status,
                    statusLabel = statusLabel,
                    isSuccess = true,
                    rfidUid = cleanUid,
                    waSent = waSuccess
                )

                withContext(Dispatchers.Main) {
                    _uiState.update { it.copy(attendancePopupEvent = popup) }
                    dismissAttendanceJob?.cancel()
                    dismissAttendanceJob = viewModelScope.launch {
                        delay(4500)
                        _uiState.update { it.copy(attendancePopupEvent = null) }
                    }
                }
                refreshAttendanceSummary()
            } else {
                // Unregistered card
                val popup = AttendancePopupData(
                    name = "Kartu Belum Terdaftar",
                    rfidUid = cleanUid,
                    status = "UNREGISTERED",
                    statusLabel = "KARTU BELUM TERDAFTAR",
                    time = timeStr.substringBeforeLast(":"),
                    date = dateDisplay,
                    isSuccess = false
                )

                if (config.ttsVoiceEnabled) {
                    AttendanceTtsPlayer.speak("Maaf, kartu belum terdaftar.")
                }

                withContext(Dispatchers.Main) {
                    _uiState.update { it.copy(attendancePopupEvent = popup) }
                    dismissAttendanceJob?.cancel()
                    dismissAttendanceJob = viewModelScope.launch {
                        delay(3500)
                        _uiState.update { it.copy(attendancePopupEvent = null) }
                    }
                }
            }
        }
    }

    fun dismissAttendancePopup() {
        dismissAttendanceJob?.cancel()
        _uiState.update { it.copy(attendancePopupEvent = null) }
    }

    fun toggleAttendanceDialog(show: Boolean) {
        _uiState.update { it.copy(showAttendanceDialog = show) }
        if (show) {
            refreshAttendanceSummary()
        }
    }

    fun refreshAttendanceSummary() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val records = repository.getAttendanceByDate(todayStr)
                val students = repository.getStudentsSync()
                _uiState.update {
                    it.copy(
                        todayAttendanceRecords = records,
                        totalStudentsCount = students.size
                    )
                }
            } catch (e: Exception) {
                Log.e("MasjidTVViewModel", "Error refreshing attendance summary: ${e.message}", e)
            }
        }
    }

    fun setAttendanceSelectedTab(tab: Int) {
        _uiState.update { it.copy(attendanceSelectedTab = tab) }
    }

    fun addStudent(student: StudentEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveStudent(student)
            refreshAttendanceSummary()
        }
    }

    fun updateStudent(student: StudentEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateStudent(student)
            refreshAttendanceSummary()
        }
    }

    fun deleteStudent(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteStudent(id)
            refreshAttendanceSummary()
        }
    }

    fun addClass(item: SchoolClassEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveClass(item)
        }
    }

    fun updateClass(item: SchoolClassEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateClass(item)
        }
    }

    fun deleteClass(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteClass(id)
        }
    }

    fun saveAttendanceConfig(config: AttendanceConfigEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveAttendanceConfig(config)
        }
    }

    override fun onCleared() {
        super.onCleared()
        clientSyncJob?.cancel()
        telegramPollingJob?.cancel()
        dismissAttendanceJob?.cancel()
        ImsakTtsPlayer.shutdown()
        AttendanceTtsPlayer.destroy()
        httpServer?.stop()
        clockJob?.cancel()
        carouselJob?.cancel()
        countdownModeJob?.cancel()
        cctvAutoPlayJob?.cancel()
    }
}
