package com.cyber004.masjidkutv.data.repository

import com.cyber004.masjidkutv.data.local.*
import com.cyber004.masjidkutv.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class MasjidRepository(
    private val database: MasjidDatabase,
    private val context: android.content.Context? = null
) {

    val configFlow: Flow<MosqueConfig> = database.mosqueConfigDao().getConfigFlow().map { entity ->
        if (entity != null) {
            MosqueConfig(
                mosqueName = entity.mosqueName,
                tagline = entity.tagline,
                address = entity.address,
                city = entity.city,
                phone = entity.phone,
                bankName = entity.bankName,
                bankAccount = entity.bankAccount,
                bankAccountName = entity.bankAccountName,
                latitude = entity.latitude,
                longitude = entity.longitude,
                timezone = entity.timezone,
                calculationMethod = entity.calculationMethod,
                offsetImsak = entity.offsetImsak,
                offsetSubuh = entity.offsetSubuh,
                offsetTerbit = entity.offsetTerbit,
                offsetDhuha = entity.offsetDhuha,
                offsetDzuhur = entity.offsetDzuhur,
                offsetAshar = entity.offsetAshar,
                offsetMaghrib = entity.offsetMaghrib,
                offsetIsya = entity.offsetIsya,
                iqomahSubuh = entity.iqomahSubuh,
                iqomahDzuhur = entity.iqomahDzuhur,
                iqomahJumat = entity.iqomahJumat,
                iqomahAshar = entity.iqomahAshar,
                iqomahMaghrib = entity.iqomahMaghrib,
                iqomahIsya = entity.iqomahIsya,
                idulFitriEnabled = entity.idulFitriEnabled,
                idulFitriDate = entity.idulFitriDate,
                idulFitriTime = entity.idulFitriTime,
                idulFitriIqomahMinutes = entity.idulFitriIqomahMinutes,
                idulFitriSholatMinutes = entity.idulFitriSholatMinutes,
                idulAdhaEnabled = entity.idulAdhaEnabled,
                idulAdhaDate = entity.idulAdhaDate,
                idulAdhaTime = entity.idulAdhaTime,
                idulAdhaIqomahMinutes = entity.idulAdhaIqomahMinutes,
                idulAdhaSholatMinutes = entity.idulAdhaSholatMinutes,
                tarawihEnabled = entity.tarawihEnabled,
                tarawihAutoDetectNight = entity.tarawihAutoDetectNight,
                tarawihManualNight = entity.tarawihManualNight,
                tarawihShowSlide = entity.tarawihShowSlide,
                tarawihKultumMinutes = entity.tarawihKultumMinutes,
                tarawihSholatMinutes = entity.tarawihSholatMinutes,
                tarawihTitleText = entity.tarawihTitleText,
                tarawihTitleColor = entity.tarawihTitleColor,
                tarawihOfficerNameColor = entity.tarawihOfficerNameColor,
                tarawihOfficerLabelColor = entity.tarawihOfficerLabelColor,
                tarawihBgPreset = entity.tarawihBgPreset,
                customTarawihBgPath = entity.customTarawihBgPath,
                sholatDurationMinutes = entity.sholatDurationMinutes,
                hijriAdjustmentDays = entity.hijriAdjustmentDays,
                activeTheme = entity.activeTheme,
                displayLayoutModel = entity.displayLayoutModel,
                carouselIntervalSeconds = entity.carouselIntervalSeconds,
                soundAlertEnabled = entity.soundAlertEnabled,
                showImsak = entity.showImsak,
                showSubuh = entity.showSubuh,
                showTerbit = entity.showTerbit,
                showDhuha = entity.showDhuha,
                showDzuhur = entity.showDzuhur,
                showAshar = entity.showAshar,
                showMaghrib = entity.showMaghrib,
                showIsya = entity.showIsya,
                showFinancialReport = entity.showFinancialReport,
                showFridayOfficers = entity.showFridayOfficers,
                showActivities = entity.showActivities,
                showDailyMaklumat = entity.showDailyMaklumat,
                customBackgroundImagePath = entity.customBackgroundImagePath,
                customBackgroundDim = entity.customBackgroundDim,
                mainScreenBgPreset = entity.mainScreenBgPreset,
                financeBgPreset = entity.financeBgPreset,
                fridayOfficerBgPreset = entity.fridayOfficerBgPreset,
                countdownBgPreset = entity.countdownBgPreset,
                customFinanceBgPath = entity.customFinanceBgPath,
                customFridayOfficerBgPath = entity.customFridayOfficerBgPath,
                customCountdownBgPath = entity.customCountdownBgPath,
                centerCardTransparency = entity.centerCardTransparency,
                qrisImagePath = entity.qrisImagePath,
                qrisLabel = entity.qrisLabel,
                donationProgramTitle = entity.donationProgramTitle,
                donationTargetAmount = entity.donationTargetAmount,
                donationCollectedAmount = entity.donationCollectedAmount,
                showQrisCard = entity.showQrisCard,
                showDailyHadith = entity.showDailyHadith,
                webAdminPassword = entity.webAdminPassword,
                enablePreAdhanCountdown = entity.enablePreAdhanCountdown,
                preAdhanCountdownSeconds = entity.preAdhanCountdownSeconds,
                imamSubuh = entity.imamSubuh,
                imamDzuhur = entity.imamDzuhur,
                imamAshar = entity.imamAshar,
                imamMaghrib = entity.imamMaghrib,
                imamIsya = entity.imamIsya,
                muadzinSubuh = entity.muadzinSubuh,
                muadzinDzuhur = entity.muadzinDzuhur,
                muadzinAshar = entity.muadzinAshar,
                muadzinMaghrib = entity.muadzinMaghrib,
                muadzinIsya = entity.muadzinIsya,
                runningTextFontSize = entity.runningTextFontSize,
                murottalEnabled = entity.murottalEnabled,
                murottalSubuh = entity.murottalSubuh,
                murottalDzuhur = entity.murottalDzuhur,
                murottalAshar = entity.murottalAshar,
                murottalMaghrib = entity.murottalMaghrib,
                murottalIsya = entity.murottalIsya,
                murottalJumat = entity.murottalJumat,
                murottalDurationMinutes = entity.murottalDurationMinutes,
                murottalVolume = entity.murottalVolume,
                murottalSourceType = entity.murottalSourceType,
                murottalSelectedPresetId = entity.murottalSelectedPresetId,
                murottalCustomAudioPath = entity.murottalCustomAudioPath,
                customLogoImagePath = entity.customLogoImagePath,
                youtubeLiveUrl = entity.youtubeLiveUrl,
                youtubeLiveEnabled = entity.youtubeLiveEnabled,
                youtubeLiveTitle = entity.youtubeLiveTitle,
                showYoutubeLiveSlide = entity.showYoutubeLiveSlide,
                youtubeLiveMuted = entity.youtubeLiveMuted,

                // --- Video Lokal (Background & Fullscreen) & CCTV Background ---
                backgroundType = entity.backgroundType,
                backgroundVideoPath = entity.backgroundVideoPath,
                backgroundCctvCameraId = entity.backgroundCctvCameraId,
                fullscreenVideoPath = entity.fullscreenVideoPath,
                fullscreenVideoTitle = entity.fullscreenVideoTitle,
                fullscreenVideoMuted = entity.fullscreenVideoMuted,
                fullscreenVideoPlaying = entity.fullscreenVideoPlaying,

                // --- CCTV / IP Camera Live Streaming (RTSP) & Multi-Camera ---
                cctvStreamUrl = entity.cctvStreamUrl,
                cctvStreamEnabled = entity.cctvStreamEnabled,
                cctvStreamTitle = entity.cctvStreamTitle,
                showCctvSlide = entity.showCctvSlide,
                cctvStreamMuted = entity.cctvStreamMuted,
                liveStreamType = entity.liveStreamType,
                cctvCamerasJson = entity.cctvCamerasJson,
                cctvActiveCameraId = entity.cctvActiveCameraId,
                cctvAutoRotateEnabled = entity.cctvAutoRotateEnabled,
                cctvAutoRotateIntervalSeconds = entity.cctvAutoRotateIntervalSeconds,
                cctvDisplayLayout = entity.cctvDisplayLayout,
                cctvAutoPlayAfterPrayer = entity.cctvAutoPlayAfterPrayer,
                cctvAfterPrayerDurationMinutes = entity.cctvAfterPrayerDurationMinutes,
                cctvAfterPrayerWaktu = entity.cctvAfterPrayerWaktu,
                cctvAfterPrayerCameraId = entity.cctvAfterPrayerCameraId,
                cctvScheduleEnabled = entity.cctvScheduleEnabled,
                cctvScheduleStartTime = entity.cctvScheduleStartTime,
                cctvScheduleEndTime = entity.cctvScheduleEndTime,
                cctvScheduleDays = entity.cctvScheduleDays,
                cctvScheduleCameraId = entity.cctvScheduleCameraId,

                // --- Kustomisasi Teks & Warna Laporan Keuangan ---
                financeTitleText = entity.financeTitleText,
                financeTitleColor = entity.financeTitleColor,
                financeBalanceColor = entity.financeBalanceColor,
                financeIncomeColor = entity.financeIncomeColor,
                financeExpenseColor = entity.financeExpenseColor,
                financeFooterColor = entity.financeFooterColor,

                // --- Kustomisasi Teks & Warna Petugas Jum'at ---
                fridayTitleText = entity.fridayTitleText,
                fridayTitleColor = entity.fridayTitleColor,
                fridayOfficerNameColor = entity.fridayOfficerNameColor,
                fridayOfficerLabelColor = entity.fridayOfficerLabelColor,

                // --- Kustomisasi Teks & Warna Mutiara Hadits ---
                hadithTitleText = entity.hadithTitleText,
                hadithTitleColor = entity.hadithTitleColor,
                hadithThemeText = entity.hadithThemeText,
                hadithThemeColor = entity.hadithThemeColor,
                hadithArabicText = entity.hadithArabicText,
                hadithArabicColor = entity.hadithArabicColor,
                hadithTranslationText = entity.hadithTranslationText,
                hadithTranslationColor = entity.hadithTranslationColor,
                hadithNarratorText = entity.hadithNarratorText,
                hadithNarratorColor = entity.hadithNarratorColor,

                // --- Kustomisasi Teks & Warna Maklumat & Adab Masjid ---
                maklumatTitleLeft = entity.maklumatTitleLeft,
                maklumatTitleLeftColor = entity.maklumatTitleLeftColor,
                maklumatTextLeft = entity.maklumatTextLeft,
                maklumatTextLeftColor = entity.maklumatTextLeftColor,
                maklumatTitleRight = entity.maklumatTitleRight,
                maklumatTitleRightColor = entity.maklumatTitleRightColor,
                maklumatPoint1 = entity.maklumatPoint1,
                maklumatPoint2 = entity.maklumatPoint2,
                maklumatPoint3 = entity.maklumatPoint3,
                maklumatPointsColor = entity.maklumatPointsColor,

                // --- Kustomisasi Font & Warna Jam Digital TV ---
                clockFontFamily = entity.clockFontFamily,
                clockColor = entity.clockColor,
                clockColonColor = entity.clockColonColor,
                clockSecondsColor = entity.clockSecondsColor,

                // --- Kustomisasi Format Jam & Card/Font Jadwal Sholat TV ---
                is12HourFormat = entity.is12HourFormat,
                prayerTimeFontSizeDelta = entity.prayerTimeFontSizeDelta,
                prayerTimeFontFamily = entity.prayerTimeFontFamily,
                prayerCardBgColor = entity.prayerCardBgColor,
                prayerCardBorderColor = entity.prayerCardBorderColor,
                prayerCardTextColor = entity.prayerCardTextColor,
                prayerCardTimeColor = entity.prayerCardTimeColor,
                prayerCardActiveBgColor = entity.prayerCardActiveBgColor,
                prayerCardActiveTextColor = entity.prayerCardActiveTextColor,

                // --- Pengaturan WhatsApp Gateway (Fonnte) ---
                waGatewayEnabled = entity.waGatewayEnabled,
                waGatewayProvider = entity.waGatewayProvider,
                waGatewayToken = entity.waGatewayToken,
                waGatewaySendThursdayHour = entity.waGatewaySendThursdayHour,
                waGatewaySendFridayHour = entity.waGatewaySendFridayHour,
                waGatewayLastSentThursdayDate = entity.waGatewayLastSentThursdayDate,
                waGatewayLastSentFridayDate = entity.waGatewayLastSentFridayDate,
                waGatewayTemplateThursday = entity.waGatewayTemplateThursday,
                waGatewayTemplateFriday = entity.waGatewayTemplateFriday,
                waGatewayTemplateKajian = entity.waGatewayTemplateKajian,
                waGatewayLastLogJson = entity.waGatewayLastLogJson,

                // --- Screensaver & Fullscreen Slideshow Mode ---
                screensaverEnabled = entity.screensaverEnabled,
                screensaverType = entity.screensaverType,
                screensaverIdleMinutes = entity.screensaverIdleMinutes,
                screensaverDurationMinutes = entity.screensaverDurationMinutes,
                screensaverImageIntervalSeconds = entity.screensaverImageIntervalSeconds,
                screensaverVideoPath = entity.screensaverVideoPath,
                screensaverVideoMuted = entity.screensaverVideoMuted,
                screensaverShowClock = entity.screensaverShowClock,

                // --- Pengingat & Hitung Mundur PHBI (Peringatan Hari Besar Islam) ---
                phbiReminderEnabled = entity.phbiReminderEnabled,
                phbiDaysBefore = entity.phbiDaysBefore,
                phbiShowInCarousel = entity.phbiShowInCarousel,
                phbiSlideDurationSeconds = entity.phbiSlideDurationSeconds,
                phbiShowInRunningText = entity.phbiShowInRunningText,
                phbiSimulationEventId = entity.phbiSimulationEventId,
                phbiCustomEventsJson = entity.phbiCustomEventsJson,

                // --- Pengingat Imsak dengan Text to Speech (TTS) ---
                imsakTtsEnabled = entity.imsakTtsEnabled,
                imsakTtsCheckpointsJson = entity.imsakTtsCheckpointsJson,
                imsakTtsSpeechRate = entity.imsakTtsSpeechRate,
                imsakTtsVolume = entity.imsakTtsVolume,

                // --- Kontrol Jarak Jauh Bot Telegram ---
                telegramBotEnabled = entity.telegramBotEnabled,
                telegramBotToken = entity.telegramBotToken,
                telegramBotAuthorizedUserIds = entity.telegramBotAuthorizedUserIds,
                extras = entity.extras
            )
        } else {
            MosqueConfig()
        }
    }

    val financesFlow: Flow<List<FinanceTransaction>> = database.financeDao().getAllTransactionsFlow().map { list ->
        list.map { entity ->
            FinanceTransaction(
                id = entity.id,
                title = entity.title,
                amount = entity.amount,
                type = if (entity.type == "EXPENSE") TransactionType.EXPENSE else TransactionType.INCOME,
                category = entity.category,
                date = entity.date,
                notes = entity.notes
            )
        }
    }

    private fun FridayOfficerEntity.toModel(): FridaySchedule = FridaySchedule(
        id = id,
        date = date,
        hijriDate = hijriDate,
        khotib = khotib,
        khotibPhone = khotibPhone,
        imam = imam,
        imamPhone = imamPhone,
        muadzin = muadzin,
        muadzinPhone = muadzinPhone,
        bilal = bilal,
        bilalPhone = bilalPhone,
        khutbahTopic = khutbahTopic,
        notes = notes
    )

    val allFridaySchedulesFlow: Flow<List<FridaySchedule>> = database.fridayOfficerDao().getAllSchedulesFlow().map { list ->
        list.map { it.toModel() }
    }

    val fridayScheduleFlow: Flow<FridaySchedule> = database.fridayOfficerDao().getScheduleFlow(1).map { entity ->
        if (entity != null) {
            FridaySchedule(
                id = entity.id,
                date = entity.date,
                hijriDate = entity.hijriDate,
                khotib = entity.khotib,
                khotibPhone = entity.khotibPhone,
                imam = entity.imam,
                imamPhone = entity.imamPhone,
                muadzin = entity.muadzin,
                muadzinPhone = entity.muadzinPhone,
                bilal = entity.bilal,
                bilalPhone = entity.bilalPhone,
                khutbahTopic = entity.khutbahTopic,
                notes = entity.notes
            )
        } else {
            FridaySchedule(
                id = 1,
                date = "Jum'at",
                hijriDate = "Jum'at Barakah",
                khotib = "Prof. Dr. KH. Ahmad Syakir, M.A.",
                khotibPhone = "",
                imam = "Ustadz H. M. Firdaus Al-Hafidz",
                imamPhone = "",
                muadzin = "Ustadz Bilal Ramadhan",
                muadzinPhone = "",
                bilal = "Akhi Muhammad Syahril",
                bilalPhone = "",
                khutbahTopic = "Menjaga Keistiqomahan Ibadah & Keikhlasan Hati"
            )
        }
    }

    val activitiesFlow: Flow<List<MosqueActivity>> = database.mosqueActivityDao().getAllActivitiesFlow().map { list ->
        list.map { entity ->
            MosqueActivity(
                id = entity.id,
                title = entity.title,
                speaker = entity.speaker,
                speakerPhone = entity.speakerPhone,
                date = entity.date,
                time = entity.time,
                location = entity.location,
                description = entity.description,
                category = entity.category
            )
        }
    }

    val activeRunningTextsFlow: Flow<List<RunningTextItem>> = database.runningTextDao().getActiveRunningTextsFlow().map { list ->
        list.map { entity ->
            RunningTextItem(
                id = entity.id,
                text = entity.text,
                isActive = entity.isActive,
                order = entity.itemOrder
            )
        }
    }

    val allRunningTextsFlow: Flow<List<RunningTextItem>> = database.runningTextDao().getAllRunningTextsFlow().map { list ->
        list.map { entity ->
            RunningTextItem(
                id = entity.id,
                text = entity.text,
                isActive = entity.isActive,
                order = entity.itemOrder
            )
        }
    }

    val activeMediaSlidesFlow: Flow<List<MediaSlide>> = database.mediaSlideDao().getActiveSlidesFlow().map { list ->
        list.map { entity ->
            MediaSlide(
                id = entity.id,
                filePath = entity.filePath,
                title = entity.title,
                durationSeconds = entity.durationSeconds,
                isActive = entity.isActive,
                order = entity.itemOrder
            )
        }
    }

    val dailyImamSchedulesFlow: Flow<List<DailyImamSchedule>> = database.dailyImamScheduleDao().getAllSchedulesFlow().map { list ->
        list.map { entity ->
            val pName = try {
                PrayerName.valueOf(entity.prayerName)
            } catch (_: Exception) {
                PrayerName.DZUHUR
            }
            DailyImamSchedule(
                id = entity.id,
                date = entity.date,
                prayerName = pName,
                imamName = entity.imamName,
                muadzinName = entity.muadzinName,
                notes = entity.notes
            )
        }
    }

    val allMediaSlidesFlow: Flow<List<MediaSlide>> = database.mediaSlideDao().getAllSlidesFlow().map { list ->
        list.map { entity ->
            MediaSlide(
                id = entity.id,
                filePath = entity.filePath,
                title = entity.title,
                durationSeconds = entity.durationSeconds,
                isActive = entity.isActive,
                order = entity.itemOrder
            )
        }
    }

    val allMurottalAudiosFlow: Flow<List<MurottalAudioItem>> = database.murottalAudioDao().getAllAudiosFlow().map { list ->
        list.map { entity ->
            MurottalAudioItem(
                id = entity.id,
                title = entity.title,
                qari = entity.qari,
                surah = entity.surah,
                durationSeconds = entity.durationSeconds,
                filePath = entity.filePath,
                prayerTime = entity.prayerTime,
                isDefault = entity.isDefault,
                createdAt = entity.createdAt
            )
        }
    }

    val tarawihSchedulesFlow: Flow<List<TarawihSchedule>> = database.tarawihScheduleDao().getAllSchedulesFlow().map { list ->
        list.map { entity ->
            TarawihSchedule(
                night = entity.night,
                date = entity.date,
                penceramah = entity.penceramah,
                penceramahPhone = entity.penceramahPhone,
                judulKultum = entity.judulKultum,
                imamTarawih = entity.imamTarawih,
                imamTarawihPhone = entity.imamTarawihPhone,
                imamWitir = entity.imamWitir,
                imamWitirPhone = entity.imamWitirPhone,
                bilalTarawih = entity.bilalTarawih,
                bilalTarawihPhone = entity.bilalTarawihPhone,
                notes = entity.notes
            )
        }
    }


    suspend fun saveConfig(config: MosqueConfig) {
        database.mosqueConfigDao().insertOrUpdate(
            MosqueConfigEntity(
                id = 1,
                mosqueName = config.mosqueName,
                tagline = config.tagline,
                address = config.address,
                city = config.city,
                phone = config.phone,
                bankName = config.bankName,
                bankAccount = config.bankAccount,
                bankAccountName = config.bankAccountName,
                latitude = config.latitude,
                longitude = config.longitude,
                timezone = config.timezone,
                calculationMethod = config.calculationMethod,
                offsetImsak = config.offsetImsak,
                offsetSubuh = config.offsetSubuh,
                offsetTerbit = config.offsetTerbit,
                offsetDhuha = config.offsetDhuha,
                offsetDzuhur = config.offsetDzuhur,
                offsetAshar = config.offsetAshar,
                offsetMaghrib = config.offsetMaghrib,
                offsetIsya = config.offsetIsya,
                iqomahSubuh = config.iqomahSubuh,
                iqomahDzuhur = config.iqomahDzuhur,
                iqomahJumat = config.iqomahJumat,
                iqomahAshar = config.iqomahAshar,
                iqomahMaghrib = config.iqomahMaghrib,
                iqomahIsya = config.iqomahIsya,
                idulFitriEnabled = config.idulFitriEnabled,
                idulFitriDate = config.idulFitriDate,
                idulFitriTime = config.idulFitriTime,
                idulFitriIqomahMinutes = config.idulFitriIqomahMinutes,
                idulFitriSholatMinutes = config.idulFitriSholatMinutes,
                idulAdhaEnabled = config.idulAdhaEnabled,
                idulAdhaDate = config.idulAdhaDate,
                idulAdhaTime = config.idulAdhaTime,
                idulAdhaIqomahMinutes = config.idulAdhaIqomahMinutes,
                idulAdhaSholatMinutes = config.idulAdhaSholatMinutes,
                tarawihEnabled = config.tarawihEnabled,
                tarawihAutoDetectNight = config.tarawihAutoDetectNight,
                tarawihManualNight = config.tarawihManualNight,
                tarawihShowSlide = config.tarawihShowSlide,
                tarawihKultumMinutes = config.tarawihKultumMinutes,
                tarawihSholatMinutes = config.tarawihSholatMinutes,
                tarawihTitleText = config.tarawihTitleText,
                tarawihTitleColor = config.tarawihTitleColor,
                tarawihOfficerNameColor = config.tarawihOfficerNameColor,
                tarawihOfficerLabelColor = config.tarawihOfficerLabelColor,
                tarawihBgPreset = config.tarawihBgPreset,
                customTarawihBgPath = config.customTarawihBgPath,
                sholatDurationMinutes = config.sholatDurationMinutes,
                hijriAdjustmentDays = config.hijriAdjustmentDays,
                activeTheme = config.activeTheme,
                displayLayoutModel = config.displayLayoutModel,
                carouselIntervalSeconds = config.carouselIntervalSeconds,
                soundAlertEnabled = config.soundAlertEnabled,
                showImsak = config.showImsak,
                showSubuh = config.showSubuh,
                showTerbit = config.showTerbit,
                showDhuha = config.showDhuha,
                showDzuhur = config.showDzuhur,
                showAshar = config.showAshar,
                showMaghrib = config.showMaghrib,
                showIsya = config.showIsya,
                showFinancialReport = config.showFinancialReport,
                showFridayOfficers = config.showFridayOfficers,
                showActivities = config.showActivities,
                showDailyMaklumat = config.showDailyMaklumat,
                customBackgroundImagePath = config.customBackgroundImagePath,
                customBackgroundDim = config.customBackgroundDim,
                mainScreenBgPreset = config.mainScreenBgPreset,
                financeBgPreset = config.financeBgPreset,
                fridayOfficerBgPreset = config.fridayOfficerBgPreset,
                countdownBgPreset = config.countdownBgPreset,
                customFinanceBgPath = config.customFinanceBgPath,
                customFridayOfficerBgPath = config.customFridayOfficerBgPath,
                customCountdownBgPath = config.customCountdownBgPath,
                centerCardTransparency = config.centerCardTransparency,
                qrisImagePath = config.qrisImagePath,
                qrisLabel = config.qrisLabel,
                donationProgramTitle = config.donationProgramTitle,
                donationTargetAmount = config.donationTargetAmount,
                donationCollectedAmount = config.donationCollectedAmount,
                showQrisCard = config.showQrisCard,
                showDailyHadith = config.showDailyHadith,
                webAdminPassword = config.webAdminPassword,
                enablePreAdhanCountdown = config.enablePreAdhanCountdown,
                preAdhanCountdownSeconds = config.preAdhanCountdownSeconds,
                imamSubuh = config.imamSubuh,
                imamDzuhur = config.imamDzuhur,
                imamAshar = config.imamAshar,
                imamMaghrib = config.imamMaghrib,
                imamIsya = config.imamIsya,
                muadzinSubuh = config.muadzinSubuh,
                muadzinDzuhur = config.muadzinDzuhur,
                muadzinAshar = config.muadzinAshar,
                muadzinMaghrib = config.muadzinMaghrib,
                muadzinIsya = config.muadzinIsya,
                runningTextFontSize = config.runningTextFontSize,
                murottalEnabled = config.murottalEnabled,
                murottalSubuh = config.murottalSubuh,
                murottalDzuhur = config.murottalDzuhur,
                murottalAshar = config.murottalAshar,
                murottalMaghrib = config.murottalMaghrib,
                murottalIsya = config.murottalIsya,
                murottalJumat = config.murottalJumat,
                murottalDurationMinutes = config.murottalDurationMinutes,
                murottalVolume = config.murottalVolume,
                murottalSourceType = config.murottalSourceType,
                murottalSelectedPresetId = config.murottalSelectedPresetId,
                murottalCustomAudioPath = config.murottalCustomAudioPath,
                customLogoImagePath = config.customLogoImagePath,
                youtubeLiveUrl = config.youtubeLiveUrl,
                youtubeLiveEnabled = config.youtubeLiveEnabled,
                youtubeLiveTitle = config.youtubeLiveTitle,
                showYoutubeLiveSlide = config.showYoutubeLiveSlide,
                youtubeLiveMuted = config.youtubeLiveMuted,

                // --- Video Lokal (Background & Fullscreen) & CCTV Background ---
                backgroundType = config.backgroundType,
                backgroundVideoPath = config.backgroundVideoPath,
                backgroundCctvCameraId = config.backgroundCctvCameraId,
                fullscreenVideoPath = config.fullscreenVideoPath,
                fullscreenVideoTitle = config.fullscreenVideoTitle,
                fullscreenVideoMuted = config.fullscreenVideoMuted,
                fullscreenVideoPlaying = config.fullscreenVideoPlaying,

                // --- CCTV / IP Camera Live Streaming (RTSP) & Multi-Camera ---
                cctvStreamUrl = config.cctvStreamUrl,
                cctvStreamEnabled = config.cctvStreamEnabled,
                cctvStreamTitle = config.cctvStreamTitle,
                showCctvSlide = config.showCctvSlide,
                cctvStreamMuted = config.cctvStreamMuted,
                liveStreamType = config.liveStreamType,
                cctvCamerasJson = config.cctvCamerasJson,
                cctvActiveCameraId = config.cctvActiveCameraId,
                cctvAutoRotateEnabled = config.cctvAutoRotateEnabled,
                cctvAutoRotateIntervalSeconds = config.cctvAutoRotateIntervalSeconds,
                cctvDisplayLayout = config.cctvDisplayLayout,
                cctvAutoPlayAfterPrayer = config.cctvAutoPlayAfterPrayer,
                cctvAfterPrayerDurationMinutes = config.cctvAfterPrayerDurationMinutes,
                cctvAfterPrayerWaktu = config.cctvAfterPrayerWaktu,
                cctvAfterPrayerCameraId = config.cctvAfterPrayerCameraId,
                cctvScheduleEnabled = config.cctvScheduleEnabled,
                cctvScheduleStartTime = config.cctvScheduleStartTime,
                cctvScheduleEndTime = config.cctvScheduleEndTime,
                cctvScheduleDays = config.cctvScheduleDays,
                cctvScheduleCameraId = config.cctvScheduleCameraId,

                // --- Kustomisasi Teks & Warna Laporan Keuangan ---
                financeTitleText = config.financeTitleText,
                financeTitleColor = config.financeTitleColor,
                financeBalanceColor = config.financeBalanceColor,
                financeIncomeColor = config.financeIncomeColor,
                financeExpenseColor = config.financeExpenseColor,
                financeFooterColor = config.financeFooterColor,

                // --- Kustomisasi Teks & Warna Petugas Jum'at ---
                fridayTitleText = config.fridayTitleText,
                fridayTitleColor = config.fridayTitleColor,
                fridayOfficerNameColor = config.fridayOfficerNameColor,
                fridayOfficerLabelColor = config.fridayOfficerLabelColor,

                // --- Kustomisasi Teks & Warna Mutiara Hadits ---
                hadithTitleText = config.hadithTitleText,
                hadithTitleColor = config.hadithTitleColor,
                hadithThemeText = config.hadithThemeText,
                hadithThemeColor = config.hadithThemeColor,
                hadithArabicText = config.hadithArabicText,
                hadithArabicColor = config.hadithArabicColor,
                hadithTranslationText = config.hadithTranslationText,
                hadithTranslationColor = config.hadithTranslationColor,
                hadithNarratorText = config.hadithNarratorText,
                hadithNarratorColor = config.hadithNarratorColor,

                // --- Kustomisasi Teks & Warna Maklumat & Adab Masjid ---
                maklumatTitleLeft = config.maklumatTitleLeft,
                maklumatTitleLeftColor = config.maklumatTitleLeftColor,
                maklumatTextLeft = config.maklumatTextLeft,
                maklumatTextLeftColor = config.maklumatTextLeftColor,
                maklumatTitleRight = config.maklumatTitleRight,
                maklumatTitleRightColor = config.maklumatTitleRightColor,
                maklumatPoint1 = config.maklumatPoint1,
                maklumatPoint2 = config.maklumatPoint2,
                maklumatPoint3 = config.maklumatPoint3,
                maklumatPointsColor = config.maklumatPointsColor,

                // --- Kustomisasi Font & Warna Jam Digital TV ---
                clockFontFamily = config.clockFontFamily,
                clockColor = config.clockColor,
                clockColonColor = config.clockColonColor,
                clockSecondsColor = config.clockSecondsColor,

                // --- Kustomisasi Format Jam & Card/Font Jadwal Sholat TV ---
                is12HourFormat = config.is12HourFormat,
                prayerTimeFontSizeDelta = config.prayerTimeFontSizeDelta,
                prayerTimeFontFamily = config.prayerTimeFontFamily,
                prayerCardBgColor = config.prayerCardBgColor,
                prayerCardBorderColor = config.prayerCardBorderColor,
                prayerCardTextColor = config.prayerCardTextColor,
                prayerCardTimeColor = config.prayerCardTimeColor,
                prayerCardActiveBgColor = config.prayerCardActiveBgColor,
                prayerCardActiveTextColor = config.prayerCardActiveTextColor,

                // --- Pengaturan WhatsApp Gateway (Fonnte) ---
                waGatewayEnabled = config.waGatewayEnabled,
                waGatewayProvider = config.waGatewayProvider,
                waGatewayToken = config.waGatewayToken,
                waGatewaySendThursdayHour = config.waGatewaySendThursdayHour,
                waGatewaySendFridayHour = config.waGatewaySendFridayHour,
                waGatewayLastSentThursdayDate = config.waGatewayLastSentThursdayDate,
                waGatewayLastSentFridayDate = config.waGatewayLastSentFridayDate,
                waGatewayTemplateThursday = config.waGatewayTemplateThursday,
                waGatewayTemplateFriday = config.waGatewayTemplateFriday,
                waGatewayTemplateKajian = config.waGatewayTemplateKajian,
                waGatewayLastLogJson = config.waGatewayLastLogJson,

                // --- Screensaver & Fullscreen Slideshow Mode ---
                screensaverEnabled = config.screensaverEnabled,
                screensaverType = config.screensaverType,
                screensaverIdleMinutes = config.screensaverIdleMinutes,
                screensaverDurationMinutes = config.screensaverDurationMinutes,
                screensaverImageIntervalSeconds = config.screensaverImageIntervalSeconds,
                screensaverVideoPath = config.screensaverVideoPath,
                screensaverVideoMuted = config.screensaverVideoMuted,
                screensaverShowClock = config.screensaverShowClock,

                // --- Pengingat & Hitung Mundur PHBI (Peringatan Hari Besar Islam) ---
                phbiReminderEnabled = config.phbiReminderEnabled,
                phbiDaysBefore = config.phbiDaysBefore,
                phbiShowInCarousel = config.phbiShowInCarousel,
                phbiSlideDurationSeconds = config.phbiSlideDurationSeconds,
                phbiShowInRunningText = config.phbiShowInRunningText,
                phbiSimulationEventId = config.phbiSimulationEventId,
                phbiCustomEventsJson = config.phbiCustomEventsJson,

                // --- Pengingat Imsak dengan Text to Speech (TTS) ---
                imsakTtsEnabled = config.imsakTtsEnabled,
                imsakTtsCheckpointsJson = config.imsakTtsCheckpointsJson,
                imsakTtsSpeechRate = config.imsakTtsSpeechRate,
                imsakTtsVolume = config.imsakTtsVolume,

                // --- Kontrol Jarak Jauh Bot Telegram ---
                telegramBotEnabled = config.telegramBotEnabled,
                telegramBotToken = config.telegramBotToken,
                telegramBotAuthorizedUserIds = config.telegramBotAuthorizedUserIds,
                extras = config.extras
            )
        )
    }

    suspend fun deleteLastFinanceTransaction(): FinanceTransaction? {
        val all = database.financeDao().getAllTransactions()
        val latest = all.firstOrNull() ?: return null
        database.financeDao().deleteById(latest.id)
        return FinanceTransaction(
            id = latest.id,
            title = latest.title,
            amount = latest.amount,
            type = if (latest.type == "INCOME") TransactionType.INCOME else TransactionType.EXPENSE,
            category = latest.category,
            date = latest.date,
            notes = latest.notes
        )
    }

    suspend fun updateWaGatewayLastSent(thursdayDate: String? = null, fridayDate: String? = null, logJson: String? = null) {
        val current = configFlow.first()
        saveConfig(
            current.copy(
                waGatewayLastSentThursdayDate = thursdayDate ?: current.waGatewayLastSentThursdayDate,
                waGatewayLastSentFridayDate = fridayDate ?: current.waGatewayLastSentFridayDate,
                waGatewayLastLogJson = logJson ?: current.waGatewayLastLogJson
            )
        )
    }

    suspend fun addFinance(title: String, amount: Long, type: TransactionType, category: String, date: String, notes: String): Long {
        return database.financeDao().insert(
            FinanceEntity(
                title = title,
                amount = amount,
                type = type.name,
                category = category,
                date = date,
                notes = notes
            )
        )
    }

    suspend fun updateFinance(id: Long, title: String, amount: Long, type: TransactionType, category: String, date: String, notes: String) {
        database.financeDao().update(
            FinanceEntity(
                id = id,
                title = title,
                amount = amount,
                type = type.name,
                category = category,
                date = date,
                notes = notes
            )
        )
    }

    suspend fun deleteFinance(id: Long) {
        database.financeDao().deleteById(id)
    }

    suspend fun saveFridaySchedule(schedule: FridaySchedule) {
        val targetId = if (schedule.id > 0) schedule.id else 1L
        database.fridayOfficerDao().insertOrUpdate(
            FridayOfficerEntity(
                id = targetId,
                date = schedule.date,
                hijriDate = schedule.hijriDate,
                khotib = schedule.khotib,
                khotibPhone = schedule.khotibPhone,
                imam = schedule.imam,
                imamPhone = schedule.imamPhone,
                muadzin = schedule.muadzin,
                muadzinPhone = schedule.muadzinPhone,
                bilal = schedule.bilal,
                bilalPhone = schedule.bilalPhone,
                khutbahTopic = schedule.khutbahTopic,
                notes = schedule.notes
            )
        )
    }

    suspend fun savePhbiEventText(
        id: String,
        title: String,
        arabicTitle: String,
        description: String,
        sunnahAmalan: String
    ) {
        val current = configFlow.first()
        val jsonArray = try {
            if (current.phbiCustomEventsJson.isNotBlank()) org.json.JSONArray(current.phbiCustomEventsJson)
            else org.json.JSONArray()
        } catch (_: Exception) {
            org.json.JSONArray()
        }

        val newArray = org.json.JSONArray()
        var replaced = false
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            if (obj.optString("id") == id) {
                obj.put("title", title)
                obj.put("arabicTitle", arabicTitle)
                obj.put("description", description)
                obj.put("sunnahAmalan", sunnahAmalan)
                newArray.put(obj)
                replaced = true
            } else {
                newArray.put(obj)
            }
        }
        if (!replaced) {
            val obj = org.json.JSONObject().apply {
                put("id", id)
                put("title", title)
                put("arabicTitle", arabicTitle)
                put("description", description)
                put("sunnahAmalan", sunnahAmalan)
            }
            newArray.put(obj)
        }

        saveConfig(current.copy(phbiCustomEventsJson = newArray.toString()))
    }

    suspend fun resetPhbiEventText(id: String) {
        val current = configFlow.first()
        if (current.phbiCustomEventsJson.isBlank()) return
        val jsonArray = try {
            org.json.JSONArray(current.phbiCustomEventsJson)
        } catch (_: Exception) {
            return
        }

        val newArray = org.json.JSONArray()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            if (obj.optString("id") != id) {
                newArray.put(obj)
            }
        }
        saveConfig(current.copy(phbiCustomEventsJson = newArray.toString()))
    }

    suspend fun addActivity(title: String, speaker: String, speakerPhone: String = "", date: String, time: String, location: String, description: String, category: String): Long {
        return database.mosqueActivityDao().insert(
            MosqueActivityEntity(
                title = title,
                speaker = speaker,
                speakerPhone = speakerPhone,
                date = date,
                time = time,
                location = location,
                description = description,
                category = category
            )
        )
    }

    suspend fun updateActivity(id: Long, title: String, speaker: String, speakerPhone: String = "", date: String, time: String, location: String, description: String, category: String) {
        database.mosqueActivityDao().update(
            MosqueActivityEntity(
                id = id,
                title = title,
                speaker = speaker,
                speakerPhone = speakerPhone,
                date = date,
                time = time,
                location = location,
                description = description,
                category = category
            )
        )
    }

    suspend fun deleteActivity(id: Long) {
        database.mosqueActivityDao().deleteById(id)
    }

    suspend fun addRunningText(text: String, isActive: Boolean = true, order: Int = 0): Long {
        return database.runningTextDao().insert(
            RunningTextEntity(
                text = text,
                isActive = isActive,
                itemOrder = order
            )
        )
    }

    suspend fun updateRunningText(id: Long, text: String, isActive: Boolean, order: Int) {
        database.runningTextDao().update(
            RunningTextEntity(
                id = id,
                text = text,
                isActive = isActive,
                itemOrder = order
            )
        )
    }

    suspend fun deleteRunningText(id: Long) {
        database.runningTextDao().deleteById(id)
    }

    suspend fun addMediaSlide(filePath: String, title: String, durationSeconds: Int = 15, isActive: Boolean = true, order: Int = 0): Long {
        return database.mediaSlideDao().insert(
            MediaSlideEntity(
                filePath = filePath,
                title = title,
                durationSeconds = durationSeconds,
                isActive = isActive,
                itemOrder = order
            )
        )
    }

    suspend fun updateMediaSlide(id: Long, title: String, durationSeconds: Int, isActive: Boolean, order: Int) {
        val existing = database.mediaSlideDao().getById(id) ?: return
        database.mediaSlideDao().update(
            existing.copy(
                title = title,
                durationSeconds = durationSeconds,
                isActive = isActive,
                itemOrder = order
            )
        )
    }

    suspend fun deleteMediaSlide(id: Long) {
        database.mediaSlideDao().deleteById(id)
    }

    suspend fun savePhbiConfig(
        enabled: Boolean,
        daysBefore: Int,
        showInCarousel: Boolean,
        showInRunningText: Boolean
    ) {
        val current = database.mosqueConfigDao().getConfig() ?: MosqueConfigEntity(id = 1)
        database.mosqueConfigDao().insertOrUpdate(
            current.copy(
                phbiReminderEnabled = enabled,
                phbiDaysBefore = daysBefore,
                phbiShowInCarousel = showInCarousel,
                phbiShowInRunningText = showInRunningText
            )
        )
    }

    suspend fun setPhbiSimulation(eventId: String) {
        val current = database.mosqueConfigDao().getConfig() ?: MosqueConfigEntity(id = 1)
        database.mosqueConfigDao().insertOrUpdate(
            current.copy(
                phbiSimulationEventId = eventId
            )
        )
    }

    suspend fun seedInitialDataIfEmpty() {
        val prefs = context?.getSharedPreferences("masjid_seed_prefs", android.content.Context.MODE_PRIVATE)
        val hasSeeded = prefs?.getBoolean("has_seeded_initial_data_v2", false) ?: false
        if (hasSeeded) {
            // Seeding has already been completed on first run.
            // Do NOT overwrite user data or re-insert defaults!
            return
        }

        // 1. Initial Mosque Config (only if completely uninitialized)
        val currentConfig = database.mosqueConfigDao().getConfig()
        if (currentConfig == null) {
            database.mosqueConfigDao().insertOrUpdate(
                MosqueConfigEntity(
                    id = 1,
                    mosqueName = "MASJID BAITURROHMAN",
                    tagline = "Pusat Ibadah, Pembinaan Umat, & Dakwah Islam",
                    address = "Desa Ujunggebang, Kecamatan Sukra - Indramayu",
                    city = "Indramayu, Jawa Barat",
                    phone = "0812-2214-534",
                    bankName = "Bank BRI (Bank Rakyat Indonesia)",
                    bankAccount = "4206 0101 2214 534",
                    bankAccountName = "DKM BAITUR ROHMAN",
                    latitude = -6.3078,
                    longitude = 107.9945,
                    timezone = 7.0,
                    donationProgramTitle = "Renovasi & Pemakmuran Masjid Baiturrohman"
                )
            )
        }

        // 2. Initial Running Texts (only if empty)
        val runningTexts = database.runningTextDao().getAllRunningTexts()
        if (runningTexts.isEmpty()) {
            val newRunningTexts = listOf(
                RunningTextEntity(
                    text = "Selamat Datang di MASJID BAITURROHMAN Desa Ujunggebang Kecamatan Sukra - Indramayu Jawa Barat. Mohon luruskan dan rapatkan shaf sholat demi kesempurnaan sholat berjamaah.",
                    isActive = true,
                    itemOrder = 1
                ),
                RunningTextEntity(
                    text = "Rasulullah ﷺ bersabda: 'Barangsiapa membangun masjid karena Allah, maka Allah akan membangunkan baginya rumah di surga.' (HR. Bukhari & Muslim)",
                    isActive = true,
                    itemOrder = 2
                ),
                RunningTextEntity(
                    text = "Mohon menjaga kesucian dan kebersihan tempat wudhu, menonaktifkan nada dering handphone, dan menjaga ketertiban bersama.",
                    isActive = true,
                    itemOrder = 3
                ),
                RunningTextEntity(
                    text = "Infaq & Shadaqah dapat disalurkan melalui Bank BRI No. Rek: 4206 0101 2214 534 a.n DKM BAITUR ROHMAN atau melalui tromol kotak infaq masjid.",
                    isActive = true,
                    itemOrder = 4
                )
            )
            for (rt in newRunningTexts) {
                database.runningTextDao().insert(rt)
            }
        }

        // 3. Initial Finances (only if empty on first setup)
        val finances = database.financeDao().getAllTransactions()
        if (finances.isEmpty()) {
            database.financeDao().insert(
                FinanceEntity(
                    title = "Infaq Kotak Amal Jum'at",
                    amount = 14850000,
                    type = "INCOME",
                    category = "Kotak Amal Jum'at",
                    date = "Jum'at",
                    notes = "Kotak keliling jamaah"
                )
            )
            database.financeDao().insert(
                FinanceEntity(
                    title = "Infaq QRIS & Donatur Tetap",
                    amount = 6750000,
                    type = "INCOME",
                    category = "Infaq Digital",
                    date = "Senin",
                    notes = "Rekening BRI DKM BAITUR ROHMAN"
                )
            )
            database.financeDao().insert(
                FinanceEntity(
                    title = "Infaq Tromol / Kotak Harian",
                    amount = 3200000,
                    type = "INCOME",
                    category = "Kotak Harian",
                    date = "Rabu",
                    notes = "Kotak serbaguna selasar"
                )
            )
            database.financeDao().insert(
                FinanceEntity(
                    title = "Tagihan Listrik PLN & Air Bersih PAM",
                    amount = 2850000,
                    type = "EXPENSE",
                    category = "Operasional Listrik & Air",
                    date = "Selasa",
                    notes = "Beban daya AC & Sound System"
                )
            )
            database.financeDao().insert(
                FinanceEntity(
                    title = "Honor Penceramah & Imam Rawatib",
                    amount = 2500000,
                    type = "EXPENSE",
                    category = "Insentif Asatidz",
                    date = "Kamis",
                    notes = "Insentif bulanan"
                )
            )
        }

        // 4. Initial Friday Schedules (1..5)
        val sampleOfficers = listOf(
            Triple("Prof. Dr. KH. Ahmad Syakir, M.A.", "Ustadz H. M. Firdaus Al-Hafidz", "Menjaga Keistiqomahan Ibadah & Keikhlasan Hati"),
            Triple("Dr. KH. Abdullah Gymnastiar", "Ustadz M. Ridwan Al-Banjari", "Merajut Ukhuwah Islamiyah di Era Digital"),
            Triple("Ustadz Adi Hidayat, Lc., M.A.", "Ustadz H. Ahmad Dahlan, S.Q.", "Kunci Ketenangan Jiwa Melalui Sholat Khusyuk"),
            Triple("Prof. Dr. KH. Nasaruddin Umar, M.A.", "Ustadz Salman Al-Farisi", "Membangun Generasi Rabbani Pecinta Al-Qur'an"),
            Triple("Ustadz Abdul Somad, Lc., D.E.S.A.", "Ustadz H. M. Firdaus Al-Hafidz", "Urgensi Sedekah & Pembersihan Harta Jamaah")
        )

        val fridaySchedules = database.fridayOfficerDao().getAllSchedules()
        if (fridaySchedules.isEmpty()) {
            for (i in 1..5) {
                val (khotibName, imamName, topic) = sampleOfficers[i - 1]
                database.fridayOfficerDao().insertOrUpdate(
                    FridayOfficerEntity(
                        id = i.toLong(),
                        date = "Jum'at Ke-$i",
                        hijriDate = "Jum'at Barakah",
                        khotib = khotibName,
                        imam = imamName,
                        muadzin = "Ustadz Bilal Ramadhan",
                        bilal = "Akhi Muhammad Syahril",
                        khutbahTopic = topic,
                        notes = "Jadwal Petugas Sholat Jum'at Pekan Ke-$i"
                    )
                )
            }
        }

        // Ensure Idul Fitri (id=6) and Idul Adha (id=7) exist if not present
        val existingFridayList = database.fridayOfficerDao().getAllSchedules()
        val existingIds = existingFridayList.map { it.id }.toSet()
        if (!existingIds.contains(6L)) {
            database.fridayOfficerDao().insertOrUpdate(
                FridayOfficerEntity(
                    id = 6L,
                    date = "1 Syawal (Idul Fitri)",
                    hijriDate = "1 Syawal",
                    khotib = "KH. Ahmad Dahlan, M.A.",
                    imam = "Ustadz H. M. Firdaus Al-Hafidz",
                    muadzin = "Ustadz Bilal Ramadhan",
                    bilal = "Akhi Muhammad Syahril",
                    khutbahTopic = "Meraih Kemenangan Hakiki & Mempererat Ukhuwah Islamiyah",
                    notes = "Jadwal Petugas Sholat Idul Fitri"
                )
            )
        }
        if (!existingIds.contains(7L)) {
            database.fridayOfficerDao().insertOrUpdate(
                FridayOfficerEntity(
                    id = 7L,
                    date = "10 Dzulhijjah (Idul Adha)",
                    hijriDate = "10 Dzulhijjah",
                    khotib = "Dr. H. Muchlis Muhammad, Lc., M.A.",
                    imam = "Ustadz Hasan Basri Al-Hafidz",
                    muadzin = "Ustadz Salman Al-Farisi",
                    bilal = "Akhi Rizky Ramadhan",
                    khutbahTopic = "Meneladani Keikhlasan dan Semangat Berqurban Nabi Ibrahim AS",
                    notes = "Jadwal Petugas Sholat Idul Adha"
                )
            )
        }

        // 5. Seed Tarawih Schedules (30 malam) if empty
        val tarawihList = database.tarawihScheduleDao().getAllSchedules()
        if (tarawihList.isEmpty()) {
            val defaults = MasjidDatabase.generateDefaultTarawihSchedules()
            database.tarawihScheduleDao().insertAll(defaults)
        }

        // Mark initial seed as complete so it never overwrites user edits again
        prefs?.edit()?.putBoolean("has_seeded_initial_data_v2", true)?.apply()
    }

    suspend fun getTarawihSchedules(): List<TarawihSchedule> {
        val list = database.tarawihScheduleDao().getAllSchedules()
        if (list.isEmpty()) {
            val defaults = MasjidDatabase.generateDefaultTarawihSchedules()
            database.tarawihScheduleDao().insertAll(defaults)
            return defaults.map { entity ->
                TarawihSchedule(
                    night = entity.night,
                    date = entity.date,
                    penceramah = entity.penceramah,
                    penceramahPhone = entity.penceramahPhone,
                    judulKultum = entity.judulKultum,
                    imamTarawih = entity.imamTarawih,
                    imamTarawihPhone = entity.imamTarawihPhone,
                    imamWitir = entity.imamWitir,
                    imamWitirPhone = entity.imamWitirPhone,
                    bilalTarawih = entity.bilalTarawih,
                    bilalTarawihPhone = entity.bilalTarawihPhone,
                    notes = entity.notes
                )
            }
        }
        return list.map { entity ->
            TarawihSchedule(
                night = entity.night,
                date = entity.date,
                penceramah = entity.penceramah,
                penceramahPhone = entity.penceramahPhone,
                judulKultum = entity.judulKultum,
                imamTarawih = entity.imamTarawih,
                imamTarawihPhone = entity.imamTarawihPhone,
                imamWitir = entity.imamWitir,
                imamWitirPhone = entity.imamWitirPhone,
                bilalTarawih = entity.bilalTarawih,
                bilalTarawihPhone = entity.bilalTarawihPhone,
                notes = entity.notes
            )
        }
    }

    suspend fun getTarawihScheduleForNight(night: Int): TarawihSchedule? {
        val entity = database.tarawihScheduleDao().getScheduleByNight(night) ?: return null
        return TarawihSchedule(
            night = entity.night,
            date = entity.date,
            penceramah = entity.penceramah,
            penceramahPhone = entity.penceramahPhone,
            judulKultum = entity.judulKultum,
            imamTarawih = entity.imamTarawih,
            imamTarawihPhone = entity.imamTarawihPhone,
            imamWitir = entity.imamWitir,
            imamWitirPhone = entity.imamWitirPhone,
            bilalTarawih = entity.bilalTarawih,
            bilalTarawihPhone = entity.bilalTarawihPhone,
            notes = entity.notes
        )
    }

    suspend fun saveTarawihSchedule(schedule: TarawihSchedule) {
        val entity = TarawihScheduleEntity(
            night = schedule.night,
            date = schedule.date,
            penceramah = schedule.penceramah,
            penceramahPhone = schedule.penceramahPhone,
            judulKultum = schedule.judulKultum,
            imamTarawih = schedule.imamTarawih,
            imamTarawihPhone = schedule.imamTarawihPhone,
            imamWitir = schedule.imamWitir,
            imamWitirPhone = schedule.imamWitirPhone,
            bilalTarawih = schedule.bilalTarawih,
            bilalTarawihPhone = schedule.bilalTarawihPhone,
            notes = schedule.notes
        )
        database.tarawihScheduleDao().insertOrUpdate(entity)
    }

    suspend fun saveAllTarawihSchedules(schedules: List<TarawihSchedule>) {
        val entities = schedules.map { schedule ->
            TarawihScheduleEntity(
                night = schedule.night,
                date = schedule.date,
                penceramah = schedule.penceramah,
                penceramahPhone = schedule.penceramahPhone,
                judulKultum = schedule.judulKultum,
                imamTarawih = schedule.imamTarawih,
                imamTarawihPhone = schedule.imamTarawihPhone,
                imamWitir = schedule.imamWitir,
                imamWitirPhone = schedule.imamWitirPhone,
                bilalTarawih = schedule.bilalTarawih,
                bilalTarawihPhone = schedule.bilalTarawihPhone,
                notes = schedule.notes
            )
        }
        database.tarawihScheduleDao().insertAll(entities)
    }

    suspend fun populateDefaultTarawihSchedules() {
        val defaults = MasjidDatabase.generateDefaultTarawihSchedules()
        database.tarawihScheduleDao().insertAll(defaults)
    }

    suspend fun addDailyImamSchedule(date: String, prayerName: PrayerName, imamName: String, muadzinName: String = "", notes: String = ""): Long {
        return database.dailyImamScheduleDao().insert(
            DailyImamScheduleEntity(
                date = date,
                prayerName = prayerName.name,
                imamName = imamName,
                muadzinName = muadzinName,
                notes = notes
            )
        )
    }

    suspend fun deleteDailyImamSchedule(id: Long) {
        database.dailyImamScheduleDao().deleteById(id)
    }

    suspend fun getSpecificDailyImamSchedule(date: String, prayer: PrayerName): DailyImamSchedule? {
        val entity = database.dailyImamScheduleDao().getScheduleByDateAndPrayer(date, prayer.name) ?: return null
        return DailyImamSchedule(
            id = entity.id,
            date = entity.date,
            prayerName = try { PrayerName.valueOf(entity.prayerName) } catch (_: Exception) { PrayerName.DZUHUR },
            imamName = entity.imamName,
            muadzinName = entity.muadzinName,
            notes = entity.notes
        )
    }

    suspend fun getActivePrayerOfficers(
        date: String,
        prayer: PrayerName,
        isFriday: Boolean,
        config: MosqueConfig,
        fridaySchedule: FridaySchedule? = null
    ): ActivePrayerOfficers {
        val specific = database.dailyImamScheduleDao().getScheduleByDateAndPrayer(date, prayer.name)

        if (prayer == PrayerName.IDUL_FITRI) {
            val allFriday = database.fridayOfficerDao().getAllSchedules()
            val fri = allFriday.find { it.id == 6L }
            val imam = fri?.imam?.takeIf { it.isNotBlank() } ?: config.imamSubuh
            val muadzin = fri?.muadzin?.takeIf { it.isNotBlank() } ?: config.muadzinSubuh
            val khotib = fri?.khotib ?: ""
            val bilal = fri?.bilal ?: ""
            return ActivePrayerOfficers(
                imam = imam,
                muadzin = muadzin,
                khotib = khotib,
                bilal = bilal,
                isFriday = false,
                isHariRaya = true,
                eventTitle = "SHOLAT IDUL FITRI"
            )
        }

        if (prayer == PrayerName.IDUL_ADHA) {
            val allFriday = database.fridayOfficerDao().getAllSchedules()
            val fri = allFriday.find { it.id == 7L }
            val imam = fri?.imam?.takeIf { it.isNotBlank() } ?: config.imamSubuh
            val muadzin = fri?.muadzin?.takeIf { it.isNotBlank() } ?: config.muadzinSubuh
            val khotib = fri?.khotib ?: ""
            val bilal = fri?.bilal ?: ""
            return ActivePrayerOfficers(
                imam = imam,
                muadzin = muadzin,
                khotib = khotib,
                bilal = bilal,
                isFriday = false,
                isHariRaya = true,
                eventTitle = "SHOLAT IDUL ADHA"
            )
        }

        if (isFriday && prayer == PrayerName.DZUHUR) {
            val fri = fridaySchedule ?: database.fridayOfficerDao().getAllSchedules().let { list ->
                com.cyber004.masjidkutv.viewmodel.MasjidTVViewModel.resolveUpcomingFridaySchedule(
                    list.map { it.toModel() },
                    java.util.Calendar.getInstance()
                )
            }
            val imam = specific?.imamName?.takeIf { it.isNotBlank() }
                ?: fri.imam.takeIf { it.isNotBlank() }
                ?: fri.khotib.takeIf { it.isNotBlank() }
                ?: config.imamDzuhur
            val muadzin = specific?.muadzinName?.takeIf { it.isNotBlank() }
                ?: fri.muadzin.takeIf { it.isNotBlank() }
                ?: fri.bilal.takeIf { it.isNotBlank() }
                ?: config.muadzinDzuhur
            val khotib = fri.khotib
            val bilal = fri.bilal
            return ActivePrayerOfficers(
                imam = imam,
                muadzin = muadzin,
                khotib = khotib,
                bilal = bilal,
                isFriday = true
            )
        }

        if (specific != null && specific.imamName.isNotBlank()) {
            val mName = if (specific.muadzinName.isNotBlank()) specific.muadzinName else getDefaultMuadzinForPrayer(prayer, config)
            return ActivePrayerOfficers(imam = specific.imamName, muadzin = mName, isFriday = false)
        }
        val defaultImam = getDefaultImamForPrayer(prayer, config)
        val defaultMuadzin = getDefaultMuadzinForPrayer(prayer, config)
        return ActivePrayerOfficers(imam = defaultImam, muadzin = defaultMuadzin, isFriday = false)
    }

    suspend fun getActiveImamAndMuadzin(date: String, prayer: PrayerName, config: MosqueConfig): Pair<String, String> {
        val officers = getActivePrayerOfficers(date, prayer, false, config)
        return Pair(officers.imam, officers.muadzin)
    }

    fun getDefaultImamForPrayer(prayer: PrayerName, config: MosqueConfig): String {
        return when (prayer) {
            PrayerName.SUBUH -> config.imamSubuh
            PrayerName.DZUHUR -> config.imamDzuhur
            PrayerName.ASHAR -> config.imamAshar
            PrayerName.MAGHRIB -> config.imamMaghrib
            PrayerName.ISYA -> config.imamIsya
            else -> ""
        }
    }

    fun getDefaultMuadzinForPrayer(prayer: PrayerName, config: MosqueConfig): String {
        return when (prayer) {
            PrayerName.SUBUH -> config.muadzinSubuh
            PrayerName.DZUHUR -> config.muadzinDzuhur
            PrayerName.ASHAR -> config.muadzinAshar
            PrayerName.MAGHRIB -> config.muadzinMaghrib
            PrayerName.ISYA -> config.muadzinIsya
            else -> ""
        }
    }

    suspend fun addMurottalAudio(title: String, qari: String, surah: String, durationSeconds: Int, filePath: String, prayerTime: String = "ALL", isDefault: Boolean = false): Long {
        return database.murottalAudioDao().insert(
            MurottalAudioEntity(
                title = title,
                qari = qari,
                surah = surah,
                durationSeconds = durationSeconds,
                filePath = filePath,
                prayerTime = prayerTime,
                isDefault = isDefault
            )
        )
    }

    suspend fun updateMurottalAudio(id: Long, title: String, qari: String, surah: String, durationSeconds: Int, filePath: String, prayerTime: String, isDefault: Boolean) {
        database.murottalAudioDao().update(
            MurottalAudioEntity(
                id = id,
                title = title,
                qari = qari,
                surah = surah,
                durationSeconds = durationSeconds,
                filePath = filePath,
                prayerTime = prayerTime,
                isDefault = isDefault
            )
        )
    }

    suspend fun deleteMurottalAudio(id: Long) {
        database.murottalAudioDao().deleteById(id)
    }

    suspend fun getMurottalAudiosForPrayer(prayer: String): List<MurottalAudioItem> {
        return database.murottalAudioDao().getForPrayer(prayer).map { entity ->
            MurottalAudioItem(
                id = entity.id,
                title = entity.title,
                qari = entity.qari,
                surah = entity.surah,
                durationSeconds = entity.durationSeconds,
                filePath = entity.filePath,
                prayerTime = entity.prayerTime,
                isDefault = entity.isDefault,
                createdAt = entity.createdAt
            )
        }
    }

    suspend fun setDefaultMurottalAudio(id: Long) {
        database.murottalAudioDao().clearAllDefaults()
        database.murottalAudioDao().setDefaultById(id)
        val audio = database.murottalAudioDao().getById(id)
        if (audio != null) {
            val current = configFlow.first()
            saveConfig(
                current.copy(
                    murottalSourceType = "MANUAL_UPLOAD",
                    murottalCustomAudioPath = audio.filePath
                )
            )
        }
    }

    suspend fun setMurottalPreset(presetId: String) {
        val current = configFlow.first()
        saveConfig(
            current.copy(
                murottalSourceType = "PRESET",
                murottalSelectedPresetId = presetId
            )
        )
    }

    suspend fun updateYoutubeLiveConfig(
        url: String,
        enabled: Boolean,
        title: String = "Live Streaming Masjid",
        showSlide: Boolean = false,
        isMuted: Boolean = false
    ) {
        val current = configFlow.first()
        saveConfig(
            current.copy(
                youtubeLiveUrl = url.trim(),
                youtubeLiveEnabled = enabled,
                youtubeLiveTitle = title.trim().ifBlank { "Live Streaming Masjid" },
                showYoutubeLiveSlide = showSlide,
                youtubeLiveMuted = isMuted
            )
        )
    }

    // --- Video Lokal Management ---
    fun getLocalVideos(): List<com.cyber004.masjidkutv.data.model.LocalVideoItem> {
        val videoDir = context?.filesDir?.resolve("videos") ?: return emptyList()
        if (!videoDir.exists()) {
            videoDir.mkdirs()
            return emptyList()
        }

        val videoExtensions = setOf("mp4", "mkv", "webm", "avi", "mov", "3gp", "ts")

        val files = videoDir.listFiles() ?: return emptyList()
        return files.filter { it.isFile && it.extension.lowercase() in videoExtensions }
            .sortedByDescending { it.lastModified() }
            .map { file ->
                val sizeBytes = file.length()
                val sizeFormatted = when {
                    sizeBytes >= 1024 * 1024 -> String.format(java.util.Locale.US, "%.1f MB", sizeBytes / (1024.0 * 1024.0))
                    sizeBytes >= 1024 -> String.format(java.util.Locale.US, "%.1f KB", sizeBytes / 1024.0)
                    else -> "$sizeBytes B"
                }
                com.cyber004.masjidkutv.data.model.LocalVideoItem(
                    id = file.name,
                    title = file.nameWithoutExtension.replace("_", " "),
                    fileName = file.name,
                    filePath = file.absolutePath,
                    fileSize = sizeBytes,
                    formattedSize = sizeFormatted,
                    isBackgroundActive = false,
                    createdAt = file.lastModified()
                )
            }
    }

    suspend fun deleteLocalVideo(fileName: String): Boolean {
        val videoDir = context?.filesDir?.resolve("videos") ?: return false
        val file = videoDir.resolve(fileName)
        if (file.exists() && file.isFile) {
            val deleted = file.delete()
            val current = configFlow.first()
            if (current.backgroundVideoPath == file.absolutePath) {
                saveConfig(current.copy(backgroundVideoPath = "", backgroundType = "PRESET"))
            }
            if (current.fullscreenVideoPath == file.absolutePath) {
                saveConfig(current.copy(fullscreenVideoPath = "", fullscreenVideoPlaying = false))
            }
            return deleted
        }
        return false
    }

    suspend fun setBackgroundVideo(filePath: String, isEnabled: Boolean = true) {
        val current = configFlow.first()
        if (isEnabled && filePath.isNotBlank()) {
            saveConfig(
                current.copy(
                    backgroundType = "VIDEO",
                    backgroundVideoPath = filePath
                )
            )
        } else {
            saveConfig(
                current.copy(
                    backgroundType = "PRESET",
                    backgroundVideoPath = ""
                )
            )
        }
    }

    suspend fun setBackgroundCctv(cameraId: String = "", isEnabled: Boolean = true) {
        val current = configFlow.first()
        if (isEnabled) {
            val resolvedCamId = if (cameraId.isNotBlank()) {
                cameraId
            } else if (current.backgroundCctvCameraId.isNotBlank()) {
                current.backgroundCctvCameraId
            } else if (current.cctvActiveCameraId.isNotBlank()) {
                current.cctvActiveCameraId
            } else {
                current.getCctvCameras().firstOrNull { it.streamUrl.isNotBlank() }?.id ?: "cam_default"
            }
            saveConfig(
                current.copy(
                    backgroundType = "CCTV",
                    backgroundCctvCameraId = resolvedCamId,
                    cctvStreamEnabled = false
                )
            )
        } else {
            saveConfig(
                current.copy(
                    backgroundType = "PRESET",
                    backgroundCctvCameraId = ""
                )
            )
        }
    }

    suspend fun playFullscreenVideo(filePath: String, title: String = "", isMuted: Boolean = false) {
        val current = configFlow.first()
        saveConfig(
            current.copy(
                fullscreenVideoPath = filePath,
                fullscreenVideoTitle = title.ifBlank { "Video Dokumentasi Masjid" },
                fullscreenVideoMuted = isMuted,
                fullscreenVideoPlaying = true
            )
        )
    }

    suspend fun stopFullscreenVideo() {
        val current = configFlow.first()
        saveConfig(
            current.copy(
                fullscreenVideoPlaying = false,
                fullscreenVideoPath = ""
            )
        )
    }

    // --- CCTV / IP Camera Streaming Methods ---
    suspend fun updateCctvConfig(
        url: String,
        enabled: Boolean,
        title: String = "Live Kamera Masjid",
        showSlide: Boolean = false,
        isMuted: Boolean = true,
        liveStreamType: String = "RTSP_CCTV"
    ) {
        val current = configFlow.first()
        saveConfig(
            current.copy(
                cctvStreamUrl = url.trim(),
                cctvStreamEnabled = enabled,
                cctvStreamTitle = title.trim().ifBlank { "Live Kamera Masjid" },
                showCctvSlide = showSlide,
                cctvStreamMuted = isMuted,
                liveStreamType = liveStreamType
            )
        )
    }

    suspend fun playFullscreenCctv(url: String = "", title: String = "", isMuted: Boolean = true) {
        val current = configFlow.first()
        val streamUrl = url.ifBlank { current.cctvStreamUrl }
        val streamTitle = title.ifBlank { current.cctvStreamTitle }.ifBlank { "Live Kamera Masjid" }
        saveConfig(
            current.copy(
                cctvStreamUrl = streamUrl,
                cctvStreamTitle = streamTitle,
                cctvStreamMuted = isMuted,
                cctvStreamEnabled = true,
                liveStreamType = "RTSP_CCTV"
            )
        )
    }

    suspend fun stopFullscreenCctv() {
        val current = configFlow.first()
        saveConfig(
            current.copy(
                cctvStreamEnabled = false
            )
        )
    }

    suspend fun saveCctvCameras(
        cameras: List<CctvCameraItem>,
        activeCameraId: String? = null,
        autoRotate: Boolean? = null,
        autoRotateInterval: Int? = null,
        displayLayout: String? = null
    ) {
        val current = configFlow.first()
        val json = CctvCameraItem.listToJson(cameras)
        val activeId = activeCameraId ?: current.cctvActiveCameraId
        val activeCam = cameras.firstOrNull { it.id == activeId } ?: cameras.firstOrNull { it.isEnabled } ?: cameras.firstOrNull()

        saveConfig(
            current.copy(
                cctvCamerasJson = json,
                cctvActiveCameraId = activeCam?.id ?: activeId,
                cctvAutoRotateEnabled = autoRotate ?: current.cctvAutoRotateEnabled,
                cctvAutoRotateIntervalSeconds = autoRotateInterval ?: current.cctvAutoRotateIntervalSeconds,
                cctvDisplayLayout = displayLayout ?: current.cctvDisplayLayout,
                cctvStreamUrl = activeCam?.streamUrl ?: current.cctvStreamUrl,
                cctvStreamTitle = activeCam?.name ?: current.cctvStreamTitle,
                cctvStreamMuted = activeCam?.isMuted ?: current.cctvStreamMuted
            )
        )
    }

    suspend fun switchActiveCctvCamera(cameraId: String) {
        val current = configFlow.first()
        val cameras = current.getCctvCameras()
        val targetCam = cameras.firstOrNull { it.id == cameraId }
        if (targetCam != null) {
            saveConfig(
                current.copy(
                    cctvActiveCameraId = cameraId,
                    cctvStreamUrl = targetCam.streamUrl,
                    cctvStreamTitle = targetCam.name,
                    cctvStreamMuted = targetCam.isMuted,
                    cctvStreamEnabled = true,
                    liveStreamType = "RTSP_CCTV"
                )
            )
        }
    }

    suspend fun saveCctvScheduleConfig(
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
        val current = configFlow.first()
        saveConfig(
            current.copy(
                cctvAutoPlayAfterPrayer = autoPlayAfterPrayer,
                cctvAfterPrayerDurationMinutes = afterPrayerDuration,
                cctvAfterPrayerWaktu = afterPrayerWaktu,
                cctvAfterPrayerCameraId = afterPrayerCameraId,
                cctvScheduleEnabled = scheduleEnabled,
                cctvScheduleStartTime = scheduleStartTime,
                cctvScheduleEndTime = scheduleEndTime,
                cctvScheduleDays = scheduleDays,
                cctvScheduleCameraId = scheduleCameraId
            )
        )
    }

    // ==========================================
    // EXPORT & IMPORT BACKUP SYSTEM
    // ==========================================

    private fun configToJson(cfg: MosqueConfig): JSONObject {
        return JSONObject().apply {
            put("mosqueName", cfg.mosqueName)
            put("tagline", cfg.tagline)
            put("address", cfg.address)
            put("city", cfg.city)
            put("phone", cfg.phone)
            put("bankName", cfg.bankName)
            put("bankAccount", cfg.bankAccount)
            put("bankAccountName", cfg.bankAccountName)
            put("latitude", cfg.latitude)
            put("longitude", cfg.longitude)
            put("timezone", cfg.timezone)
            put("calculationMethod", cfg.calculationMethod)
            put("offsetImsak", cfg.offsetImsak)
            put("offsetSubuh", cfg.offsetSubuh)
            put("offsetTerbit", cfg.offsetTerbit)
            put("offsetDhuha", cfg.offsetDhuha)
            put("offsetDzuhur", cfg.offsetDzuhur)
            put("offsetAshar", cfg.offsetAshar)
            put("offsetMaghrib", cfg.offsetMaghrib)
            put("offsetIsya", cfg.offsetIsya)
            put("iqomahSubuh", cfg.iqomahSubuh)
            put("iqomahDzuhur", cfg.iqomahDzuhur)
            put("iqomahJumat", cfg.iqomahJumat)
            put("iqomahAshar", cfg.iqomahAshar)
            put("iqomahMaghrib", cfg.iqomahMaghrib)
            put("iqomahIsya", cfg.iqomahIsya)
            put("idulFitriEnabled", cfg.idulFitriEnabled)
            put("idulFitriDate", cfg.idulFitriDate)
            put("idulFitriTime", cfg.idulFitriTime)
            put("idulFitriIqomahMinutes", cfg.idulFitriIqomahMinutes)
            put("idulFitriSholatMinutes", cfg.idulFitriSholatMinutes)
            put("idulAdhaEnabled", cfg.idulAdhaEnabled)
            put("idulAdhaDate", cfg.idulAdhaDate)
            put("idulAdhaTime", cfg.idulAdhaTime)
            put("idulAdhaIqomahMinutes", cfg.idulAdhaIqomahMinutes)
            put("idulAdhaSholatMinutes", cfg.idulAdhaSholatMinutes)
            put("tarawihEnabled", cfg.tarawihEnabled)
            put("tarawihAutoDetectNight", cfg.tarawihAutoDetectNight)
            put("tarawihManualNight", cfg.tarawihManualNight)
            put("tarawihShowSlide", cfg.tarawihShowSlide)
            put("tarawihKultumMinutes", cfg.tarawihKultumMinutes)
            put("tarawihSholatMinutes", cfg.tarawihSholatMinutes)
            put("tarawihTitleText", cfg.tarawihTitleText)
            put("tarawihTitleColor", cfg.tarawihTitleColor)
            put("tarawihOfficerNameColor", cfg.tarawihOfficerNameColor)
            put("tarawihOfficerLabelColor", cfg.tarawihOfficerLabelColor)
            put("tarawihBgPreset", cfg.tarawihBgPreset)
            put("customTarawihBgPath", cfg.customTarawihBgPath)
            put("sholatDurationMinutes", cfg.sholatDurationMinutes)
            put("hijriAdjustmentDays", cfg.hijriAdjustmentDays)
            put("activeTheme", cfg.activeTheme)
            put("displayLayoutModel", cfg.displayLayoutModel)
            put("carouselIntervalSeconds", cfg.carouselIntervalSeconds)
            put("soundAlertEnabled", cfg.soundAlertEnabled)
            put("showImsak", cfg.showImsak)
            put("showSubuh", cfg.showSubuh)
            put("showTerbit", cfg.showTerbit)
            put("showDhuha", cfg.showDhuha)
            put("showDzuhur", cfg.showDzuhur)
            put("showAshar", cfg.showAshar)
            put("showMaghrib", cfg.showMaghrib)
            put("showIsya", cfg.showIsya)
            put("showFinancialReport", cfg.showFinancialReport)
            put("showFridayOfficers", cfg.showFridayOfficers)
            put("showActivities", cfg.showActivities)
            put("showDailyMaklumat", cfg.showDailyMaklumat)
            put("customBackgroundImagePath", cfg.customBackgroundImagePath)
            put("customBackgroundDim", cfg.customBackgroundDim.toDouble())
            put("mainScreenBgPreset", cfg.mainScreenBgPreset)
            put("financeBgPreset", cfg.financeBgPreset)
            put("fridayOfficerBgPreset", cfg.fridayOfficerBgPreset)
            put("countdownBgPreset", cfg.countdownBgPreset)
            put("customFinanceBgPath", cfg.customFinanceBgPath)
            put("customFridayOfficerBgPath", cfg.customFridayOfficerBgPath)
            put("customCountdownBgPath", cfg.customCountdownBgPath)
            put("centerCardTransparency", cfg.centerCardTransparency.toDouble())
            put("qrisImagePath", cfg.qrisImagePath)
            put("qrisLabel", cfg.qrisLabel)
            put("donationProgramTitle", cfg.donationProgramTitle)
            put("donationTargetAmount", cfg.donationTargetAmount)
            put("donationCollectedAmount", cfg.donationCollectedAmount)
            put("showQrisCard", cfg.showQrisCard)
            put("showDailyHadith", cfg.showDailyHadith)
            put("webAdminPassword", cfg.webAdminPassword)
            put("enablePreAdhanCountdown", cfg.enablePreAdhanCountdown)
            put("preAdhanCountdownSeconds", cfg.preAdhanCountdownSeconds)
            put("imamSubuh", cfg.imamSubuh)
            put("imamDzuhur", cfg.imamDzuhur)
            put("imamAshar", cfg.imamAshar)
            put("imamMaghrib", cfg.imamMaghrib)
            put("imamIsya", cfg.imamIsya)
            put("muadzinSubuh", cfg.muadzinSubuh)
            put("muadzinDzuhur", cfg.muadzinDzuhur)
            put("muadzinAshar", cfg.muadzinAshar)
            put("muadzinMaghrib", cfg.muadzinMaghrib)
            put("muadzinIsya", cfg.muadzinIsya)
            put("runningTextFontSize", cfg.runningTextFontSize)
            put("murottalEnabled", cfg.murottalEnabled)
            put("murottalSubuh", cfg.murottalSubuh)
            put("murottalDzuhur", cfg.murottalDzuhur)
            put("murottalAshar", cfg.murottalAshar)
            put("murottalMaghrib", cfg.murottalMaghrib)
            put("murottalIsya", cfg.murottalIsya)
            put("murottalJumat", cfg.murottalJumat)
            put("murottalDurationMinutes", cfg.murottalDurationMinutes)
            put("murottalVolume", cfg.murottalVolume)
            put("murottalSourceType", cfg.murottalSourceType)
            put("murottalSelectedPresetId", cfg.murottalSelectedPresetId)
            put("murottalCustomAudioPath", cfg.murottalCustomAudioPath)
            put("customLogoImagePath", cfg.customLogoImagePath)
            put("youtubeLiveUrl", cfg.youtubeLiveUrl)
            put("youtubeLiveEnabled", cfg.youtubeLiveEnabled)
            put("youtubeLiveTitle", cfg.youtubeLiveTitle)
            put("showYoutubeLiveSlide", cfg.showYoutubeLiveSlide)
            put("youtubeLiveMuted", cfg.youtubeLiveMuted)
            put("backgroundType", cfg.backgroundType)
            put("backgroundVideoPath", cfg.backgroundVideoPath)
            put("backgroundCctvCameraId", cfg.backgroundCctvCameraId)
            put("cctvStreamUrl", cfg.cctvStreamUrl)
            put("cctvStreamEnabled", cfg.cctvStreamEnabled)
            put("cctvStreamTitle", cfg.cctvStreamTitle)
            put("showCctvSlide", cfg.showCctvSlide)
            put("cctvStreamMuted", cfg.cctvStreamMuted)
            put("liveStreamType", cfg.liveStreamType)
            put("cctvCamerasJson", cfg.cctvCamerasJson)
            put("cctvActiveCameraId", cfg.cctvActiveCameraId)
            put("cctvAutoRotateEnabled", cfg.cctvAutoRotateEnabled)
            put("cctvAutoRotateIntervalSeconds", cfg.cctvAutoRotateIntervalSeconds)
            put("cctvDisplayLayout", cfg.cctvDisplayLayout)
            put("cctvAutoPlayAfterPrayer", cfg.cctvAutoPlayAfterPrayer)
            put("cctvAfterPrayerDurationMinutes", cfg.cctvAfterPrayerDurationMinutes)
            put("cctvAfterPrayerWaktu", cfg.cctvAfterPrayerWaktu)
            put("cctvAfterPrayerCameraId", cfg.cctvAfterPrayerCameraId)
            put("cctvScheduleEnabled", cfg.cctvScheduleEnabled)
            put("cctvScheduleStartTime", cfg.cctvScheduleStartTime)
            put("cctvScheduleEndTime", cfg.cctvScheduleEndTime)
            put("cctvScheduleDays", cfg.cctvScheduleDays)
            put("cctvScheduleCameraId", cfg.cctvScheduleCameraId)
            put("financeTitleText", cfg.financeTitleText)
            put("financeTitleColor", cfg.financeTitleColor)
            put("financeBalanceColor", cfg.financeBalanceColor)
            put("financeIncomeColor", cfg.financeIncomeColor)
            put("financeExpenseColor", cfg.financeExpenseColor)
            put("financeFooterColor", cfg.financeFooterColor)
            put("fridayTitleText", cfg.fridayTitleText)
            put("fridayTitleColor", cfg.fridayTitleColor)
            put("fridayOfficerNameColor", cfg.fridayOfficerNameColor)
            put("fridayOfficerLabelColor", cfg.fridayOfficerLabelColor)
            put("hadithTitleText", cfg.hadithTitleText)
            put("hadithTitleColor", cfg.hadithTitleColor)
            put("hadithThemeText", cfg.hadithThemeText)
            put("hadithThemeColor", cfg.hadithThemeColor)
            put("hadithArabicText", cfg.hadithArabicText)
            put("hadithArabicColor", cfg.hadithArabicColor)
            put("hadithTranslationText", cfg.hadithTranslationText)
            put("hadithTranslationColor", cfg.hadithTranslationColor)
            put("hadithNarratorText", cfg.hadithNarratorText)
            put("hadithNarratorColor", cfg.hadithNarratorColor)
            put("maklumatTitleLeft", cfg.maklumatTitleLeft)
            put("maklumatTitleLeftColor", cfg.maklumatTitleLeftColor)
            put("maklumatTextLeft", cfg.maklumatTextLeft)
            put("maklumatTextLeftColor", cfg.maklumatTextLeftColor)
            put("maklumatTitleRight", cfg.maklumatTitleRight)
            put("maklumatTitleRightColor", cfg.maklumatTitleRightColor)
            put("maklumatPoint1", cfg.maklumatPoint1)
            put("maklumatPoint2", cfg.maklumatPoint2)
            put("maklumatPoint3", cfg.maklumatPoint3)
            put("maklumatPointsColor", cfg.maklumatPointsColor)
            put("clockFontFamily", cfg.clockFontFamily)
            put("clockColor", cfg.clockColor)
            put("clockColonColor", cfg.clockColonColor)
            put("clockSecondsColor", cfg.clockSecondsColor)
            put("waGatewayEnabled", cfg.waGatewayEnabled)
            put("waGatewayProvider", cfg.waGatewayProvider)
            put("waGatewayToken", cfg.waGatewayToken)
            put("waGatewaySendThursdayHour", cfg.waGatewaySendThursdayHour)
            put("waGatewaySendFridayHour", cfg.waGatewaySendFridayHour)
            put("waGatewayTemplateThursday", cfg.waGatewayTemplateThursday)
            put("waGatewayTemplateFriday", cfg.waGatewayTemplateFriday)
            put("waGatewayTemplateKajian", cfg.waGatewayTemplateKajian)
            put("screensaverEnabled", cfg.screensaverEnabled)
            put("screensaverType", cfg.screensaverType)
            put("screensaverIdleMinutes", cfg.screensaverIdleMinutes)
            put("screensaverDurationMinutes", cfg.screensaverDurationMinutes)
            put("screensaverImageIntervalSeconds", cfg.screensaverImageIntervalSeconds)
            put("screensaverVideoPath", cfg.screensaverVideoPath)
            put("screensaverVideoMuted", cfg.screensaverVideoMuted)
            put("screensaverShowClock", cfg.screensaverShowClock)
        }
    }

    private fun jsonToConfig(obj: JSONObject, fallback: MosqueConfig): MosqueConfig {
        return fallback.copy(
            mosqueName = obj.optString("mosqueName", fallback.mosqueName),
            tagline = obj.optString("tagline", fallback.tagline),
            address = obj.optString("address", fallback.address),
            city = obj.optString("city", fallback.city),
            phone = obj.optString("phone", fallback.phone),
            bankName = obj.optString("bankName", fallback.bankName),
            bankAccount = obj.optString("bankAccount", fallback.bankAccount),
            bankAccountName = obj.optString("bankAccountName", fallback.bankAccountName),
            latitude = obj.optDouble("latitude", fallback.latitude),
            longitude = obj.optDouble("longitude", fallback.longitude),
            timezone = obj.optDouble("timezone", fallback.timezone),
            calculationMethod = obj.optString("calculationMethod", fallback.calculationMethod),
            offsetImsak = obj.optInt("offsetImsak", fallback.offsetImsak),
            offsetSubuh = obj.optInt("offsetSubuh", fallback.offsetSubuh),
            offsetTerbit = obj.optInt("offsetTerbit", fallback.offsetTerbit),
            offsetDhuha = obj.optInt("offsetDhuha", fallback.offsetDhuha),
            offsetDzuhur = obj.optInt("offsetDzuhur", fallback.offsetDzuhur),
            offsetAshar = obj.optInt("offsetAshar", fallback.offsetAshar),
            offsetMaghrib = obj.optInt("offsetMaghrib", fallback.offsetMaghrib),
            offsetIsya = obj.optInt("offsetIsya", fallback.offsetIsya),
            iqomahSubuh = obj.optInt("iqomahSubuh", fallback.iqomahSubuh),
            iqomahDzuhur = obj.optInt("iqomahDzuhur", fallback.iqomahDzuhur),
            iqomahJumat = obj.optInt("iqomahJumat", fallback.iqomahJumat),
            iqomahAshar = obj.optInt("iqomahAshar", fallback.iqomahAshar),
            iqomahMaghrib = obj.optInt("iqomahMaghrib", fallback.iqomahMaghrib),
            iqomahIsya = obj.optInt("iqomahIsya", fallback.iqomahIsya),
            idulFitriEnabled = obj.optBoolean("idulFitriEnabled", fallback.idulFitriEnabled),
            idulFitriDate = obj.optString("idulFitriDate", fallback.idulFitriDate),
            idulFitriTime = obj.optString("idulFitriTime", fallback.idulFitriTime),
            idulFitriIqomahMinutes = obj.optInt("idulFitriIqomahMinutes", fallback.idulFitriIqomahMinutes),
            idulFitriSholatMinutes = obj.optInt("idulFitriSholatMinutes", fallback.idulFitriSholatMinutes),
            idulAdhaEnabled = obj.optBoolean("idulAdhaEnabled", fallback.idulAdhaEnabled),
            idulAdhaDate = obj.optString("idulAdhaDate", fallback.idulAdhaDate),
            idulAdhaTime = obj.optString("idulAdhaTime", fallback.idulAdhaTime),
            idulAdhaIqomahMinutes = obj.optInt("idulAdhaIqomahMinutes", fallback.idulAdhaIqomahMinutes),
            idulAdhaSholatMinutes = obj.optInt("idulAdhaSholatMinutes", fallback.idulAdhaSholatMinutes),
            tarawihEnabled = obj.optBoolean("tarawihEnabled", fallback.tarawihEnabled),
            tarawihAutoDetectNight = obj.optBoolean("tarawihAutoDetectNight", fallback.tarawihAutoDetectNight),
            tarawihManualNight = obj.optInt("tarawihManualNight", fallback.tarawihManualNight),
            tarawihShowSlide = obj.optBoolean("tarawihShowSlide", fallback.tarawihShowSlide),
            tarawihKultumMinutes = obj.optInt("tarawihKultumMinutes", fallback.tarawihKultumMinutes),
            tarawihSholatMinutes = obj.optInt("tarawihSholatMinutes", fallback.tarawihSholatMinutes),
            tarawihTitleText = obj.optString("tarawihTitleText", fallback.tarawihTitleText),
            tarawihTitleColor = obj.optString("tarawihTitleColor", fallback.tarawihTitleColor),
            tarawihOfficerNameColor = obj.optString("tarawihOfficerNameColor", fallback.tarawihOfficerNameColor),
            tarawihOfficerLabelColor = obj.optString("tarawihOfficerLabelColor", fallback.tarawihOfficerLabelColor),
            tarawihBgPreset = obj.optString("tarawihBgPreset", fallback.tarawihBgPreset),
            customTarawihBgPath = obj.optString("customTarawihBgPath", fallback.customTarawihBgPath),
            sholatDurationMinutes = obj.optInt("sholatDurationMinutes", fallback.sholatDurationMinutes),
            hijriAdjustmentDays = obj.optInt("hijriAdjustmentDays", fallback.hijriAdjustmentDays),
            activeTheme = obj.optString("activeTheme", fallback.activeTheme),
            displayLayoutModel = obj.optString("displayLayoutModel", fallback.displayLayoutModel),
            carouselIntervalSeconds = obj.optInt("carouselIntervalSeconds", fallback.carouselIntervalSeconds),
            soundAlertEnabled = obj.optBoolean("soundAlertEnabled", fallback.soundAlertEnabled),
            showImsak = obj.optBoolean("showImsak", fallback.showImsak),
            showSubuh = obj.optBoolean("showSubuh", fallback.showSubuh),
            showTerbit = obj.optBoolean("showTerbit", fallback.showTerbit),
            showDhuha = obj.optBoolean("showDhuha", fallback.showDhuha),
            showDzuhur = obj.optBoolean("showDzuhur", fallback.showDzuhur),
            showAshar = obj.optBoolean("showAshar", fallback.showAshar),
            showMaghrib = obj.optBoolean("showMaghrib", fallback.showMaghrib),
            showIsya = obj.optBoolean("showIsya", fallback.showIsya),
            showFinancialReport = obj.optBoolean("showFinancialReport", fallback.showFinancialReport),
            showFridayOfficers = obj.optBoolean("showFridayOfficers", fallback.showFridayOfficers),
            showActivities = obj.optBoolean("showActivities", fallback.showActivities),
            showDailyMaklumat = obj.optBoolean("showDailyMaklumat", fallback.showDailyMaklumat),
            customBackgroundImagePath = obj.optString("customBackgroundImagePath", fallback.customBackgroundImagePath),
            customBackgroundDim = obj.optDouble("customBackgroundDim", fallback.customBackgroundDim.toDouble()).toFloat(),
            mainScreenBgPreset = obj.optString("mainScreenBgPreset", fallback.mainScreenBgPreset),
            financeBgPreset = obj.optString("financeBgPreset", fallback.financeBgPreset),
            fridayOfficerBgPreset = obj.optString("fridayOfficerBgPreset", fallback.fridayOfficerBgPreset),
            countdownBgPreset = obj.optString("countdownBgPreset", fallback.countdownBgPreset),
            customFinanceBgPath = obj.optString("customFinanceBgPath", fallback.customFinanceBgPath),
            customFridayOfficerBgPath = obj.optString("customFridayOfficerBgPath", fallback.customFridayOfficerBgPath),
            customCountdownBgPath = obj.optString("customCountdownBgPath", fallback.customCountdownBgPath),
            centerCardTransparency = obj.optDouble("centerCardTransparency", fallback.centerCardTransparency.toDouble()).toFloat(),
            qrisImagePath = obj.optString("qrisImagePath", fallback.qrisImagePath),
            qrisLabel = obj.optString("qrisLabel", fallback.qrisLabel),
            donationProgramTitle = obj.optString("donationProgramTitle", fallback.donationProgramTitle),
            donationTargetAmount = obj.optLong("donationTargetAmount", fallback.donationTargetAmount),
            donationCollectedAmount = obj.optLong("donationCollectedAmount", fallback.donationCollectedAmount),
            showQrisCard = obj.optBoolean("showQrisCard", fallback.showQrisCard),
            showDailyHadith = obj.optBoolean("showDailyHadith", fallback.showDailyHadith),
            webAdminPassword = obj.optString("webAdminPassword", fallback.webAdminPassword),
            enablePreAdhanCountdown = obj.optBoolean("enablePreAdhanCountdown", fallback.enablePreAdhanCountdown),
            preAdhanCountdownSeconds = obj.optInt("preAdhanCountdownSeconds", fallback.preAdhanCountdownSeconds),
            imamSubuh = obj.optString("imamSubuh", fallback.imamSubuh),
            imamDzuhur = obj.optString("imamDzuhur", fallback.imamDzuhur),
            imamAshar = obj.optString("imamAshar", fallback.imamAshar),
            imamMaghrib = obj.optString("imamMaghrib", fallback.imamMaghrib),
            imamIsya = obj.optString("imamIsya", fallback.imamIsya),
            muadzinSubuh = obj.optString("muadzinSubuh", fallback.muadzinSubuh),
            muadzinDzuhur = obj.optString("muadzinDzuhur", fallback.muadzinDzuhur),
            muadzinAshar = obj.optString("muadzinAshar", fallback.muadzinAshar),
            muadzinMaghrib = obj.optString("muadzinMaghrib", fallback.muadzinMaghrib),
            muadzinIsya = obj.optString("muadzinIsya", fallback.muadzinIsya),
            runningTextFontSize = obj.optInt("runningTextFontSize", fallback.runningTextFontSize),
            murottalEnabled = obj.optBoolean("murottalEnabled", fallback.murottalEnabled),
            murottalSubuh = obj.optBoolean("murottalSubuh", fallback.murottalSubuh),
            murottalDzuhur = obj.optBoolean("murottalDzuhur", fallback.murottalDzuhur),
            murottalAshar = obj.optBoolean("murottalAshar", fallback.murottalAshar),
            murottalMaghrib = obj.optBoolean("murottalMaghrib", fallback.murottalMaghrib),
            murottalIsya = obj.optBoolean("murottalIsya", fallback.murottalIsya),
            murottalJumat = obj.optBoolean("murottalJumat", fallback.murottalJumat),
            murottalDurationMinutes = obj.optInt("murottalDurationMinutes", fallback.murottalDurationMinutes),
            murottalVolume = obj.optInt("murottalVolume", fallback.murottalVolume),
            murottalSourceType = obj.optString("murottalSourceType", fallback.murottalSourceType),
            murottalSelectedPresetId = obj.optString("murottalSelectedPresetId", fallback.murottalSelectedPresetId),
            murottalCustomAudioPath = obj.optString("murottalCustomAudioPath", fallback.murottalCustomAudioPath),
            customLogoImagePath = obj.optString("customLogoImagePath", fallback.customLogoImagePath),
            youtubeLiveUrl = obj.optString("youtubeLiveUrl", fallback.youtubeLiveUrl),
            youtubeLiveEnabled = obj.optBoolean("youtubeLiveEnabled", fallback.youtubeLiveEnabled),
            youtubeLiveTitle = obj.optString("youtubeLiveTitle", fallback.youtubeLiveTitle),
            showYoutubeLiveSlide = obj.optBoolean("showYoutubeLiveSlide", fallback.showYoutubeLiveSlide),
            youtubeLiveMuted = obj.optBoolean("youtubeLiveMuted", fallback.youtubeLiveMuted),
            backgroundType = obj.optString("backgroundType", fallback.backgroundType),
            backgroundVideoPath = obj.optString("backgroundVideoPath", fallback.backgroundVideoPath),
            backgroundCctvCameraId = obj.optString("backgroundCctvCameraId", fallback.backgroundCctvCameraId),
            cctvStreamUrl = obj.optString("cctvStreamUrl", fallback.cctvStreamUrl),
            cctvStreamEnabled = obj.optBoolean("cctvStreamEnabled", fallback.cctvStreamEnabled),
            cctvStreamTitle = obj.optString("cctvStreamTitle", fallback.cctvStreamTitle),
            showCctvSlide = obj.optBoolean("showCctvSlide", fallback.showCctvSlide),
            cctvStreamMuted = obj.optBoolean("cctvStreamMuted", fallback.cctvStreamMuted),
            liveStreamType = obj.optString("liveStreamType", fallback.liveStreamType),
            cctvCamerasJson = obj.optString("cctvCamerasJson", fallback.cctvCamerasJson),
            cctvActiveCameraId = obj.optString("cctvActiveCameraId", fallback.cctvActiveCameraId),
            cctvAutoRotateEnabled = obj.optBoolean("cctvAutoRotateEnabled", fallback.cctvAutoRotateEnabled),
            cctvAutoRotateIntervalSeconds = obj.optInt("cctvAutoRotateIntervalSeconds", fallback.cctvAutoRotateIntervalSeconds),
            cctvDisplayLayout = obj.optString("cctvDisplayLayout", fallback.cctvDisplayLayout),
            cctvAutoPlayAfterPrayer = obj.optBoolean("cctvAutoPlayAfterPrayer", fallback.cctvAutoPlayAfterPrayer),
            cctvAfterPrayerDurationMinutes = obj.optInt("cctvAfterPrayerDurationMinutes", fallback.cctvAfterPrayerDurationMinutes),
            cctvAfterPrayerWaktu = obj.optString("cctvAfterPrayerWaktu", fallback.cctvAfterPrayerWaktu),
            cctvAfterPrayerCameraId = obj.optString("cctvAfterPrayerCameraId", fallback.cctvAfterPrayerCameraId),
            cctvScheduleEnabled = obj.optBoolean("cctvScheduleEnabled", fallback.cctvScheduleEnabled),
            cctvScheduleStartTime = obj.optString("cctvScheduleStartTime", fallback.cctvScheduleStartTime),
            cctvScheduleEndTime = obj.optString("cctvScheduleEndTime", fallback.cctvScheduleEndTime),
            cctvScheduleDays = obj.optString("cctvScheduleDays", fallback.cctvScheduleDays),
            cctvScheduleCameraId = obj.optString("cctvScheduleCameraId", fallback.cctvScheduleCameraId),
            financeTitleText = obj.optString("financeTitleText", fallback.financeTitleText),
            financeTitleColor = obj.optString("financeTitleColor", fallback.financeTitleColor),
            financeBalanceColor = obj.optString("financeBalanceColor", fallback.financeBalanceColor),
            financeIncomeColor = obj.optString("financeIncomeColor", fallback.financeIncomeColor),
            financeExpenseColor = obj.optString("financeExpenseColor", fallback.financeExpenseColor),
            financeFooterColor = obj.optString("financeFooterColor", fallback.financeFooterColor),
            fridayTitleText = obj.optString("fridayTitleText", fallback.fridayTitleText),
            fridayTitleColor = obj.optString("fridayTitleColor", fallback.fridayTitleColor),
            fridayOfficerNameColor = obj.optString("fridayOfficerNameColor", fallback.fridayOfficerNameColor),
            fridayOfficerLabelColor = obj.optString("fridayOfficerLabelColor", fallback.fridayOfficerLabelColor),
            hadithTitleText = obj.optString("hadithTitleText", fallback.hadithTitleText),
            hadithTitleColor = obj.optString("hadithTitleColor", fallback.hadithTitleColor),
            hadithThemeText = obj.optString("hadithThemeText", fallback.hadithThemeText),
            hadithThemeColor = obj.optString("hadithThemeColor", fallback.hadithThemeColor),
            hadithArabicText = obj.optString("hadithArabicText", fallback.hadithArabicText),
            hadithArabicColor = obj.optString("hadithArabicColor", fallback.hadithArabicColor),
            hadithTranslationText = obj.optString("hadithTranslationText", fallback.hadithTranslationText),
            hadithTranslationColor = obj.optString("hadithTranslationColor", fallback.hadithTranslationColor),
            hadithNarratorText = obj.optString("hadithNarratorText", fallback.hadithNarratorText),
            hadithNarratorColor = obj.optString("hadithNarratorColor", fallback.hadithNarratorColor),
            maklumatTitleLeft = obj.optString("maklumatTitleLeft", fallback.maklumatTitleLeft),
            maklumatTitleLeftColor = obj.optString("maklumatTitleLeftColor", fallback.maklumatTitleLeftColor),
            maklumatTextLeft = obj.optString("maklumatTextLeft", fallback.maklumatTextLeft),
            maklumatTextLeftColor = obj.optString("maklumatTextLeftColor", fallback.maklumatTextLeftColor),
            maklumatTitleRight = obj.optString("maklumatTitleRight", fallback.maklumatTitleRight),
            maklumatTitleRightColor = obj.optString("maklumatTitleRightColor", fallback.maklumatTitleRightColor),
            maklumatPoint1 = obj.optString("maklumatPoint1", fallback.maklumatPoint1),
            maklumatPoint2 = obj.optString("maklumatPoint2", fallback.maklumatPoint2),
            maklumatPoint3 = obj.optString("maklumatPoint3", fallback.maklumatPoint3),
            maklumatPointsColor = obj.optString("maklumatPointsColor", fallback.maklumatPointsColor),
            clockFontFamily = obj.optString("clockFontFamily", fallback.clockFontFamily),
            clockColor = obj.optString("clockColor", fallback.clockColor),
            clockColonColor = obj.optString("clockColonColor", fallback.clockColonColor),
            clockSecondsColor = obj.optString("clockSecondsColor", fallback.clockSecondsColor),
            waGatewayEnabled = obj.optBoolean("waGatewayEnabled", fallback.waGatewayEnabled),
            waGatewayProvider = obj.optString("waGatewayProvider", fallback.waGatewayProvider),
            waGatewayToken = obj.optString("waGatewayToken", fallback.waGatewayToken),
            waGatewaySendThursdayHour = obj.optInt("waGatewaySendThursdayHour", fallback.waGatewaySendThursdayHour),
            waGatewaySendFridayHour = obj.optInt("waGatewaySendFridayHour", fallback.waGatewaySendFridayHour),
            waGatewayTemplateThursday = obj.optString("waGatewayTemplateThursday", fallback.waGatewayTemplateThursday),
            waGatewayTemplateFriday = obj.optString("waGatewayTemplateFriday", fallback.waGatewayTemplateFriday),
            waGatewayTemplateKajian = obj.optString("waGatewayTemplateKajian", fallback.waGatewayTemplateKajian),
            screensaverEnabled = obj.optBoolean("screensaverEnabled", fallback.screensaverEnabled),
            screensaverType = obj.optString("screensaverType", fallback.screensaverType),
            screensaverIdleMinutes = obj.optInt("screensaverIdleMinutes", fallback.screensaverIdleMinutes),
            screensaverDurationMinutes = obj.optInt("screensaverDurationMinutes", fallback.screensaverDurationMinutes),
            screensaverImageIntervalSeconds = obj.optInt("screensaverImageIntervalSeconds", fallback.screensaverImageIntervalSeconds),
            screensaverVideoPath = obj.optString("screensaverVideoPath", fallback.screensaverVideoPath),
            screensaverVideoMuted = obj.optBoolean("screensaverVideoMuted", fallback.screensaverVideoMuted),
            screensaverShowClock = obj.optBoolean("screensaverShowClock", fallback.screensaverShowClock)
        )
    }

    suspend fun exportBackupJson(): String {
        val root = JSONObject()
        root.put("app", "MasjidKU-TV")
        root.put("version", "1.0.6")
        root.put("schemaVersion", 1)
        root.put("exportTimestamp", System.currentTimeMillis())
        root.put("exportDate", java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date()))

        // 1. Config
        val currentConfig = configFlow.first()
        val cfgObj = configToJson(currentConfig)
        root.put("config", cfgObj)

        // 2. Friday & Eid Schedules
        val allFriday = database.fridayOfficerDao().getAllSchedules()
        val fridayArray = JSONArray()
        for (f in allFriday) {
            val fObj = JSONObject().apply {
                put("id", f.id)
                put("date", f.date)
                put("hijriDate", f.hijriDate)
                put("khotib", f.khotib)
                put("khotibPhone", f.khotibPhone)
                put("imam", f.imam)
                put("imamPhone", f.imamPhone)
                put("muadzin", f.muadzin)
                put("muadzinPhone", f.muadzinPhone)
                put("bilal", f.bilal)
                put("bilalPhone", f.bilalPhone)
                put("khutbahTopic", f.khutbahTopic)
                put("notes", f.notes)
            }
            fridayArray.put(fObj)
        }
        root.put("fridaySchedules", fridayArray)

        // 3. Tarawih Schedules (30 nights)
        val allTarawih = database.tarawihScheduleDao().getAllSchedules()
        val tarawihArray = JSONArray()
        for (t in allTarawih) {
            val tObj = JSONObject().apply {
                put("night", t.night)
                put("date", t.date)
                put("imamTarawih", t.imamTarawih)
                put("imamTarawihPhone", t.imamTarawihPhone)
                put("imamWitir", t.imamWitir)
                put("imamWitirPhone", t.imamWitirPhone)
                put("bilalTarawih", t.bilalTarawih)
                put("bilalTarawihPhone", t.bilalTarawihPhone)
                put("penceramah", t.penceramah)
                put("penceramahPhone", t.penceramahPhone)
                put("judulKultum", t.judulKultum)
                put("notes", t.notes)
            }
            tarawihArray.put(tObj)
        }
        root.put("tarawihSchedules", tarawihArray)

        // 4. Finances
        val allFinances = database.financeDao().getAllTransactions()
        val finArray = JSONArray()
        for (fin in allFinances) {
            val finObj = JSONObject().apply {
                put("id", fin.id)
                put("title", fin.title)
                put("amount", fin.amount)
                put("type", fin.type)
                put("category", fin.category)
                put("date", fin.date)
                put("notes", fin.notes)
            }
            finArray.put(finObj)
        }
        root.put("finances", finArray)

        // 5. Activities / Agenda
        val allActivities = database.mosqueActivityDao().getAllActivities()
        val actArray = JSONArray()
        for (act in allActivities) {
            val actObj = JSONObject().apply {
                put("id", act.id)
                put("title", act.title)
                put("speaker", act.speaker)
                put("speakerPhone", act.speakerPhone)
                put("date", act.date)
                put("time", act.time)
                put("location", act.location)
                put("description", act.description)
                put("category", act.category)
            }
            actArray.put(actObj)
        }
        root.put("activities", actArray)

        // 6. Running Texts
        val allTexts = database.runningTextDao().getAllRunningTexts()
        val textArray = JSONArray()
        for (txt in allTexts) {
            val txtObj = JSONObject().apply {
                put("id", txt.id)
                put("text", txt.text)
                put("isActive", txt.isActive)
                put("itemOrder", txt.itemOrder)
            }
            textArray.put(txtObj)
        }
        root.put("runningTexts", textArray)

        // 7. Daily Imam Schedules
        val allImams = database.dailyImamScheduleDao().getAllSchedules()
        val imamArray = JSONArray()
        for (im in allImams) {
            val imObj = JSONObject().apply {
                put("id", im.id)
                put("date", im.date)
                put("prayerName", im.prayerName)
                put("imamName", im.imamName)
                put("muadzinName", im.muadzinName)
                put("notes", im.notes)
            }
            imamArray.put(imObj)
        }
        root.put("dailyImams", imamArray)

        return root.toString(2)
    }

    suspend fun importBackupJson(jsonStr: String): Pair<Boolean, String> {
        return try {
            if (jsonStr.isBlank()) {
                return Pair(false, "File backup kosong atau tidak valid.")
            }
            val root = JSONObject(jsonStr)
            val currentConfig = configFlow.first()

            // 1. Config
            var configRestored = false
            if (root.has("config")) {
                val cfgObj = root.getJSONObject("config")
                val importedCfg = jsonToConfig(cfgObj, currentConfig)
                saveConfig(importedCfg)
                configRestored = true
            }

            // 2. Friday Schedules
            var fridayCount = 0
            if (root.has("fridaySchedules")) {
                val fridayArray = root.getJSONArray("fridaySchedules")
                val fridayList = mutableListOf<FridayOfficerEntity>()
                for (i in 0 until fridayArray.length()) {
                    val obj = fridayArray.getJSONObject(i)
                    fridayList.add(
                        FridayOfficerEntity(
                            id = obj.optLong("id", (i + 1).toLong()),
                            date = obj.optString("date", ""),
                            hijriDate = obj.optString("hijriDate", ""),
                            khotib = obj.optString("khotib", ""),
                            khotibPhone = obj.optString("khotibPhone", ""),
                            imam = obj.optString("imam", ""),
                            imamPhone = obj.optString("imamPhone", ""),
                            muadzin = obj.optString("muadzin", ""),
                            muadzinPhone = obj.optString("muadzinPhone", ""),
                            bilal = obj.optString("bilal", ""),
                            bilalPhone = obj.optString("bilalPhone", ""),
                            khutbahTopic = obj.optString("khutbahTopic", ""),
                            notes = obj.optString("notes", "")
                        )
                    )
                }
                if (fridayList.isNotEmpty()) {
                    database.fridayOfficerDao().deleteAll()
                    database.fridayOfficerDao().insertAll(fridayList)
                    fridayCount = fridayList.size
                }
            }

            // 3. Tarawih Schedules
            var tarawihCount = 0
            if (root.has("tarawihSchedules")) {
                val tarawihArray = root.getJSONArray("tarawihSchedules")
                val tarawihList = mutableListOf<TarawihScheduleEntity>()
                for (i in 0 until tarawihArray.length()) {
                    val obj = tarawihArray.getJSONObject(i)
                    tarawihList.add(
                        TarawihScheduleEntity(
                            night = obj.optInt("night", i + 1),
                            date = obj.optString("date", ""),
                            imamTarawih = obj.optString("imamTarawih", ""),
                            imamTarawihPhone = obj.optString("imamTarawihPhone", ""),
                            imamWitir = obj.optString("imamWitir", ""),
                            imamWitirPhone = obj.optString("imamWitirPhone", ""),
                            bilalTarawih = obj.optString("bilalTarawih", ""),
                            bilalTarawihPhone = obj.optString("bilalTarawihPhone", ""),
                            penceramah = obj.optString("penceramah", ""),
                            penceramahPhone = obj.optString("penceramahPhone", ""),
                            judulKultum = obj.optString("judulKultum", ""),
                            notes = obj.optString("notes", "")
                        )
                    )
                }
                if (tarawihList.isNotEmpty()) {
                    database.tarawihScheduleDao().deleteAll()
                    database.tarawihScheduleDao().insertAll(tarawihList)
                    tarawihCount = tarawihList.size
                }
            }

            // 4. Finances
            var finCount = 0
            if (root.has("finances")) {
                val finArray = root.getJSONArray("finances")
                val finList = mutableListOf<FinanceEntity>()
                for (i in 0 until finArray.length()) {
                    val obj = finArray.getJSONObject(i)
                    finList.add(
                        FinanceEntity(
                            id = obj.optLong("id", 0L),
                            title = obj.optString("title", ""),
                            amount = obj.optLong("amount", 0L),
                            type = obj.optString("type", "INCOME"),
                            category = obj.optString("category", "Infaq"),
                            date = obj.optString("date", ""),
                            notes = obj.optString("notes", "")
                        )
                    )
                }
                if (finList.isNotEmpty()) {
                    database.financeDao().deleteAll()
                    database.financeDao().insertAll(finList)
                    finCount = finList.size
                }
            }

            // 5. Activities
            var actCount = 0
            if (root.has("activities")) {
                val actArray = root.getJSONArray("activities")
                val actList = mutableListOf<MosqueActivityEntity>()
                for (i in 0 until actArray.length()) {
                    val obj = actArray.getJSONObject(i)
                    actList.add(
                        MosqueActivityEntity(
                            id = obj.optLong("id", 0L),
                            title = obj.optString("title", ""),
                            speaker = obj.optString("speaker", ""),
                            speakerPhone = obj.optString("speakerPhone", ""),
                            date = obj.optString("date", ""),
                            time = obj.optString("time", ""),
                            location = obj.optString("location", ""),
                            description = obj.optString("description", ""),
                            category = obj.optString("category", "Kajian")
                        )
                    )
                }
                if (actList.isNotEmpty()) {
                    database.mosqueActivityDao().deleteAll()
                    database.mosqueActivityDao().insertAll(actList)
                    actCount = actList.size
                }
            }

            // 6. Running Texts
            var textCount = 0
            if (root.has("runningTexts")) {
                val textArray = root.getJSONArray("runningTexts")
                val textList = mutableListOf<RunningTextEntity>()
                for (i in 0 until textArray.length()) {
                    val obj = textArray.getJSONObject(i)
                    textList.add(
                        RunningTextEntity(
                            id = obj.optLong("id", 0L),
                            text = obj.optString("text", ""),
                            isActive = obj.optBoolean("isActive", true),
                            itemOrder = obj.optInt("itemOrder", i)
                        )
                    )
                }
                if (textList.isNotEmpty()) {
                    database.runningTextDao().deleteAll()
                    database.runningTextDao().insertAll(textList)
                    textCount = textList.size
                }
            }

            // 7. Daily Imam Schedules
            var imamCount = 0
            if (root.has("dailyImams")) {
                val imamArray = root.getJSONArray("dailyImams")
                val imamList = mutableListOf<DailyImamScheduleEntity>()
                for (i in 0 until imamArray.length()) {
                    val obj = imamArray.getJSONObject(i)
                    imamList.add(
                        DailyImamScheduleEntity(
                            id = obj.optLong("id", 0L),
                            date = obj.optString("date", ""),
                            prayerName = obj.optString("prayerName", "SUBUH"),
                            imamName = obj.optString("imamName", ""),
                            muadzinName = obj.optString("muadzinName", ""),
                            notes = obj.optString("notes", "")
                        )
                    )
                }
                if (imamList.isNotEmpty()) {
                    database.dailyImamScheduleDao().deleteAll()
                    database.dailyImamScheduleDao().insertAll(imamList)
                    imamCount = imamList.size
                }
            }

            val details = buildList {
                if (configRestored) add("Profil & Pengaturan Masjid")
                if (fridayCount > 0) add("$fridayCount Jadwal Jum'at/Hari Raya")
                if (tarawihCount > 0) add("$tarawihCount Jadwal Tarawih Ramadhan")
                if (finCount > 0) add("$finCount Catatan Kas Keuangan")
                if (actCount > 0) add("$actCount Agenda Kegiatan")
                if (textCount > 0) add("$textCount Running Text")
                if (imamCount > 0) add("$imamCount Jadwal Imam Harian")
            }.joinToString(", ")

            Pair(true, "Data backup berhasil dipulihkan ($details).")
        } catch (e: Exception) {
            Pair(false, "Gagal memulihkan backup: ${e.message}")
        }
    }

    // ==========================================
    // ATTENDANCE & RFID REPOSITORY METHODS
    // ==========================================

    fun getStudentsFlow(): Flow<List<StudentEntity>> = database.studentDao().getAll()
    suspend fun getStudentsSync(): List<StudentEntity> = database.studentDao().getAllSync()
    suspend fun getStudentByRfid(rfid: String): StudentEntity? = database.studentDao().getByRfid(rfid)
    suspend fun getStudentById(id: Long): StudentEntity? = database.studentDao().getById(id)
    suspend fun saveStudent(student: StudentEntity): Long = database.studentDao().insert(student)
    suspend fun updateStudent(student: StudentEntity) = database.studentDao().update(student)
    suspend fun deleteStudent(id: Long) = database.studentDao().deleteById(id)
    suspend fun importStudents(students: List<StudentEntity>) = database.studentDao().insertAll(students)

    fun getClassesFlow(): Flow<List<SchoolClassEntity>> = database.schoolClassDao().getAll()
    suspend fun getClassesSync(): List<SchoolClassEntity> = database.schoolClassDao().getAllSync()
    suspend fun saveClass(item: SchoolClassEntity): Long = database.schoolClassDao().insert(item)
    suspend fun updateClass(item: SchoolClassEntity) = database.schoolClassDao().update(item)
    suspend fun deleteClass(id: Long) = database.schoolClassDao().deleteById(id)

    fun getAttendanceRecordsFlow(): Flow<List<AttendanceRecordEntity>> = database.attendanceRecordDao().getAll()
    fun getRecentAttendanceFlow(limit: Int = 30): Flow<List<AttendanceRecordEntity>> = database.attendanceRecordDao().getRecent(limit)
    suspend fun getAttendanceByDate(date: String): List<AttendanceRecordEntity> = database.attendanceRecordDao().getByDateSync(date)
    suspend fun getAttendanceByDateAndStudent(date: String, studentId: Long): List<AttendanceRecordEntity> = database.attendanceRecordDao().getByDateAndStudent(date, studentId)
    suspend fun getAttendanceByDateRange(start: String, end: String): List<AttendanceRecordEntity> = database.attendanceRecordDao().getByDateRange(start, end)
    suspend fun recordAttendance(record: AttendanceRecordEntity): Long = database.attendanceRecordDao().insert(record)
    suspend fun deleteAttendance(id: Long) = database.attendanceRecordDao().deleteById(id)
    suspend fun deleteAttendanceByDate(date: String) = database.attendanceRecordDao().deleteByDate(date)
    suspend fun updateAttendanceWaSent(id: Long, sent: Boolean) = database.attendanceRecordDao().updateWaSent(id, sent)

    fun getAttendanceConfigFlow(): Flow<AttendanceConfigEntity?> = database.attendanceConfigDao().getConfigFlow()
    suspend fun getAttendanceConfigSync(): AttendanceConfigEntity = database.attendanceConfigDao().getConfigSync() ?: AttendanceConfigEntity()
    suspend fun saveAttendanceConfig(config: AttendanceConfigEntity) = database.attendanceConfigDao().insertOrUpdate(config)
}

