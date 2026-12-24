package com.cyber004.masjidkutv.data.prayer

import com.cyber004.masjidkutv.data.model.PhbiEvent
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class PhbiDefinition(
    val id: String,
    val title: String,
    val arabicTitle: String,
    val hijriDay: Int,
    val hijriMonth: Int,
    val hijriMonthName: String,
    val description: String,
    val sunnahAmalan: String
)

object PhbiHelper {

    val STANDARD_EVENTS = listOf(
        PhbiDefinition(
            id = "phbi_tahun_baru_islam",
            title = "Tahun Baru Islam (1 Muharram)",
            arabicTitle = "رَأْسُ السَّنَةِ الْهِجْرِيَّةِ الْجَدِيْدَة",
            hijriDay = 1,
            hijriMonth = 1,
            hijriMonthName = "Muharram",
            description = "Memasuki tahun baru hijriyah. Momentum muhasabah diri, berhijrah menuju pribadi yang lebih bertakwa kepada Allah SWT.",
            sunnahAmalan = "Membaca doa akhir & awal tahun, memperbanyak puasa sunnah di bulan Muharram, dan meningkatkan amal ibadah."
        ),
        PhbiDefinition(
            id = "phbi_asyura",
            title = "Puasa Tasu'a & 'Asyura",
            arabicTitle = "يَوْمُ عَاشُوْرَاء وَتَاسُوْعَاء",
            hijriDay = 10,
            hijriMonth = 1,
            hijriMonthName = "Muharram",
            description = "Hari ke-10 Muharram ('Asyura), hari bersejarah diselamatkannya Nabi Musa AS & kaumnya dari kejaran Fir'aun.",
            sunnahAmalan = "Puasa sunnah Tasu'a (9 Muharram) dan 'Asyura (10 Muharram) yang menghapus dosa setahun lalu, serta meluaskan nafkah keluarga."
        ),
        PhbiDefinition(
            id = "phbi_maulid_nabi",
            title = "Maulid Nabi Muhammad SAW",
            arabicTitle = "مَوْلِدُ النَّبِيِّ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ",
            hijriDay = 12,
            hijriMonth = 3,
            hijriMonthName = "Rabi'ul Awwal",
            description = "Peringatan hari kelahiran junjungan alam semesta, Baginda Nabi Agung Muhammad SAW pembawa risalah Islam rahmatan lil 'alamin.",
            sunnahAmalan = "Memperbanyak sholawat atas Nabi ﷺ, mempelajari Sirah Nabawiyah, meneladani akhlak mulia beliau, dan bersedekah."
        ),
        PhbiDefinition(
            id = "phbi_isra_miraj",
            title = "Isra' Mi'raj Nabi Muhammad SAW",
            arabicTitle = "إِسْرَاءُ وَمِعْرَاجُ الرَّسُوْلِ ﷺ",
            hijriDay = 27,
            hijriMonth = 7,
            hijriMonthName = "Rajab",
            description = "Perjalanan agung Rasulullah ﷺ dari Masjidil Haram ke Masjidil Aqsa hingga Sidratul Muntaha untuk menerima perintah sholat 5 waktu.",
            sunnahAmalan = "Memperbanyak istighfar, dzikir, serta menjaga kekhusyu'an dan kedisiplinan sholat fardhu 5 waktu berjamaah."
        ),
        PhbiDefinition(
            id = "phbi_nisfu_syaban",
            title = "Malam Nisfu Sya'ban",
            arabicTitle = "لَيْلَةُ نِصْفِ شَعْبَانَ الْمُبَارَك",
            hijriDay = 15,
            hijriMonth = 8,
            hijriMonthName = "Sya'ban",
            description = "Malam pertengahan bulan Sya'ban, malam penuh pengampunan dosa (maghfirah) dan pelaporan catatan amal tahunan kepada Allah SWT.",
            sunnahAmalan = "Membaca Surat Yasin, memperbanyak istighfar & doa keselamatan, serta menjalankan puasa sunnah Ayyamul Bidh."
        ),
        PhbiDefinition(
            id = "phbi_awal_ramadhan",
            title = "Awal Puasa Ramadhan",
            arabicTitle = "غُرَّةُ شَهْرِ رَمَضَانَ الْمُبَارَك",
            hijriDay = 1,
            hijriMonth = 9,
            hijriMonthName = "Ramadhan",
            description = "Memasuki bulan suci Ramadhan, bulan diturunkannya Al-Qur'an, pintu surga dibuka, dan dilipatgandakannya pahala kebaikan.",
            sunnahAmalan = "Menyambut gembira dengan niat puasa, sholat Tarawih berjamaah, tadarus Al-Qur'an, dan menyiapkan infaq terbaik."
        ),
        PhbiDefinition(
            id = "phbi_nuzulul_quran",
            title = "Nuzulul Qur'an (17 Ramadhan)",
            arabicTitle = "ذِكْرَى نُزُوْلِ الْقُرْآنِ الْكَرِيْمِ",
            hijriDay = 17,
            hijriMonth = 9,
            hijriMonthName = "Ramadhan",
            description = "Peringatan malam pertama kali diturunkannya wahyu suci Al-Qur'an melalui Malaikat Jibril kepada Nabi Muhammad SAW di Gua Hira.",
            sunnahAmalan = "Khataman Al-Qur'an, memperbanyak qiyamul lail, menghadiri majelis tadabbur Al-Qur'an, dan i'tikaf di masjid."
        ),
        PhbiDefinition(
            id = "phbi_lailatul_qadar",
            title = "10 Hari Terakhir Ramadhan",
            arabicTitle = "الْعَشْرُ الأَوَاخِرُ وَلَيْلَةُ الْقَدْرِ",
            hijriDay = 21,
            hijriMonth = 9,
            hijriMonthName = "Ramadhan",
            description = "Memasuki 10 malam terakhir Ramadhan untuk memburu keagungan malam Lailatul Qadar yang lebih baik dari 1.000 bulan.",
            sunnahAmalan = "I'tikaf di masjid, sholat tahajjud berjamaah, dan memperbanyak doa: 'Allahumma innaka 'afuwwun tuhibbul 'afwa fa'fu 'anni'."
        ),
        PhbiDefinition(
            id = "phbi_idul_fitri",
            title = "Hari Raya Idul Fitri (1 Syawwal)",
            arabicTitle = "عِيْدُ الْفِطْرِ الْمُبَارَك",
            hijriDay = 1,
            hijriMonth = 10,
            hijriMonthName = "Syawwal",
            description = "Hari kemenangan seluruh kaum muslimin setelah sebulan penuh berpuasa Ramadhan dan menunaikan kewajiban Zakat Fitrah.",
            sunnahAmalan = "Menggemakan Takbir, Sholat Idul Fitri berjamaah, silaturrahim, saling memaafkan, dan dilanjutkan puasa sunnah 6 hari Syawwal."
        ),
        PhbiDefinition(
            id = "phbi_puasa_arafah",
            title = "Puasa Sunnah Arafah (9 Dzulhijjah)",
            arabicTitle = "يَوْمُ عَرَفَةَ الْمُبَارَك",
            hijriDay = 9,
            hijriMonth = 12,
            hijriMonthName = "Dzulhijjah",
            description = "Hari wukuf jamaah haji di Padang Arafah. Hari yang sangat mulia di sisi Allah SWT dengan pengampunan dosa yang luas.",
            sunnahAmalan = "Puasa sunnah Arafah yang menghapus dosa 1 tahun lalu dan 1 tahun yang akan datang, memperbanyak takbir, tahlil & doa."
        ),
        PhbiDefinition(
            id = "phbi_idul_adha",
            title = "Hari Raya Idul Adha (10 Dzulhijjah)",
            arabicTitle = "عِيْدُ الأَضْحَى وَأَيَّامُ التَّشْرِيْقِ",
            hijriDay = 10,
            hijriMonth = 12,
            hijriMonthName = "Dzulhijjah",
            description = "Hari Raya Qurban meneladani ketaatan Nabi Ibrahim AS dan keikhlasan Nabi Ismail AS, dilanjutkan hari Tasyrik 11-13 Dzulhijjah.",
            sunnahAmalan = "Sholat Idul Adha, menyembelih hewan qurban terbaik, takbir muqayyad seusai sholat fardhu, dan berbagi kebahagiaan daging qurban."
        )
    )

    fun getAllPhbiDefinitions(customEventsJson: String = ""): List<PhbiDefinition> {
        if (customEventsJson.isBlank()) return STANDARD_EVENTS
        return try {
            val jsonArray = org.json.JSONArray(customEventsJson)
            val customMap = mutableMapOf<String, PhbiDefinition>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val id = obj.optString("id")
                if (id.isNotBlank()) {
                    val std = STANDARD_EVENTS.find { it.id == id }
                    customMap[id] = PhbiDefinition(
                        id = id,
                        title = obj.optString("title").ifBlank { std?.title ?: "" },
                        arabicTitle = obj.optString("arabicTitle").ifBlank { std?.arabicTitle ?: "" },
                        hijriDay = obj.optInt("hijriDay", std?.hijriDay ?: 1),
                        hijriMonth = obj.optInt("hijriMonth", std?.hijriMonth ?: 1),
                        hijriMonthName = obj.optString("hijriMonthName").ifBlank { std?.hijriMonthName ?: "" },
                        description = obj.optString("description").ifBlank { std?.description ?: "" },
                        sunnahAmalan = obj.optString("sunnahAmalan").ifBlank { std?.sunnahAmalan ?: "" }
                    )
                }
            }
            STANDARD_EVENTS.map { std ->
                customMap[std.id] ?: std
            }
        } catch (_: Exception) {
            STANDARD_EVENTS
        }
    }

    fun calculateActivePhbi(
        calendar: Calendar,
        adjustmentDays: Int = 0,
        daysBefore: Int = 3,
        simulationEventId: String = "",
        customEventsJson: String = ""
    ): PhbiEvent? {
        val safeDaysBefore = daysBefore.coerceIn(1, 7)
        val allEvents = getAllPhbiDefinitions(customEventsJson)

        // 1. Cek Mode Simulasi / Preview Langsung
        if (simulationEventId.isNotBlank()) {
            val matchedDef = allEvents.firstOrNull {
                it.id.equals(simulationEventId, ignoreCase = true) ||
                simulationEventId.contains(it.id, ignoreCase = true)
            } ?: allEvents.getOrNull(2) ?: STANDARD_EVENTS[2] // Default Maulid Nabi

            val simulatedDays = when {
                simulationEventId.endsWith("_0") -> 0
                simulationEventId.endsWith("_1") -> 1
                simulationEventId.endsWith("_2") -> 2
                simulationEventId.endsWith("_3") -> 3
                else -> 3
            }

            val statusText = when (simulatedDays) {
                0 -> "HARI INI (HARI H)"
                1 -> "BESOK (H-1)"
                else -> "H-$simulatedDays ($simulatedDays HARI LAGI)"
            }

            val calSim = (calendar.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, simulatedDays)
            }
            val dateFmt = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID")).apply {
                timeZone = calendar.timeZone
            }
            val gregorianStr = dateFmt.format(calSim.time)
            val hDateSim = HijriCalendarHelper.getHijriDate(calSim, adjustmentDays)

            return PhbiEvent(
                id = matchedDef.id,
                title = matchedDef.title,
                arabicTitle = matchedDef.arabicTitle,
                hijriDay = matchedDef.hijriDay,
                hijriMonth = matchedDef.hijriMonth,
                hijriMonthName = matchedDef.hijriMonthName,
                description = matchedDef.description,
                sunnahAmalan = matchedDef.sunnahAmalan,
                daysRemaining = simulatedDays,
                statusText = statusText,
                isToday = (simulatedDays == 0),
                targetDateGregorianStr = "$gregorianStr (${matchedDef.hijriDay} ${matchedDef.hijriMonthName} ${hDateSim.year} H)"
            )
        }

        // 2. Simulasi forward 0..safeDaysBefore untuk mencari event PHBI yang jatuh pada rentang tanggal
        val dateFmt = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID")).apply {
            timeZone = calendar.timeZone
        }

        for (offset in 0..safeDaysBefore) {
            val checkCal = (calendar.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, offset)
            }
            val hDate = HijriCalendarHelper.getHijriDate(checkCal, adjustmentDays)

            val matchedDef = allEvents.firstOrNull { def ->
                def.hijriDay == hDate.day && def.hijriMonth == hDate.month
            }

            if (matchedDef != null) {
                val statusText = when (offset) {
                    0 -> "HARI INI (HARI H)"
                    1 -> "BESOK (H-1)"
                    else -> "H-$offset ($offset HARI LAGI)"
                }
                val gregorianStr = dateFmt.format(checkCal.time)

                return PhbiEvent(
                    id = matchedDef.id,
                    title = matchedDef.title,
                    arabicTitle = matchedDef.arabicTitle,
                    hijriDay = matchedDef.hijriDay,
                    hijriMonth = matchedDef.hijriMonth,
                    hijriMonthName = matchedDef.hijriMonthName,
                    description = matchedDef.description,
                    sunnahAmalan = matchedDef.sunnahAmalan,
                    daysRemaining = offset,
                    statusText = statusText,
                    isToday = (offset == 0),
                    targetDateGregorianStr = "$gregorianStr (${matchedDef.hijriDay} ${matchedDef.hijriMonthName} ${hDate.year} H)"
                )
            }
        }

        return null
    }
}
