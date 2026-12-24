package com.cyber004.masjidkutv.ui.components

import android.graphics.BitmapFactory
import com.cyber004.masjidkutv.data.prayer.IndonesiaCityData
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cyber004.masjidkutv.ui.theme.parseHexColor
import com.cyber004.masjidkutv.R
import com.cyber004.masjidkutv.data.model.*
import com.cyber004.masjidkutv.data.prayer.DailyHadithProvider
import java.io.File
import java.text.NumberFormat
import java.util.Locale

// =========================================================================
// MODEL 9: KIOSK TOTEM NABAWI (Layar Portrait / Vertikal 9:16 untuk Lobby & Pintu Masuk)
// =========================================================================
@Composable
fun LayoutPortraitTotemNabawi(
    config: MosqueConfig,
    schedule: PrayerSchedule?,
    nextPrayerInfo: NextPrayerInfo?,
    currentTime: String,
    currentSeconds: String,
    isBlinkColon: Boolean,
    gregorianDate: String,
    hijriDate: String,
    finances: List<FinanceTransaction>,
    totalIncome: Long,
    totalExpense: Long,
    balance: Long,
    fridaySchedule: FridaySchedule,
    activeMediaSlides: List<MediaSlide>,
    slideIndex: Int = 0,
    localIp: String = "",
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. TOP HEADER: Nama Masjid, Jam Digital Megah & Countdown Sholat
        PortraitHeaderCard(
            config = config,
            currentTime = currentTime,
            currentSeconds = currentSeconds,
            isBlinkColon = isBlinkColon,
            gregorianDate = gregorianDate,
            hijriDate = hijriDate,
            nextPrayerInfo = nextPrayerInfo,
            localIp = localIp,
            onOpenSettings = onOpenSettings
        )

        // 2. PRAYER SCHEDULE: 8 Waktu Sholat dalam Format Grid 2 Kolom x 4 Baris
        PortraitPrayerGrid(
            schedule = schedule,
            nextPrayer = nextPrayerInfo?.prayer,
            config = config
        )

        // 3. MAIN VERTICAL CONTENT CONTAINER (Poster Flyer / Infaq QRIS / Kas / Hadits)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xCC031911))
                .border(1.5.dp, Color(0xFFD4AF37), RoundedCornerShape(18.dp))
        ) {
            PortraitDynamicContent(
                config = config,
                activeMediaSlides = activeMediaSlides,
                slideIndex = slideIndex,
                finances = finances,
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                balance = balance,
                fridaySchedule = fridaySchedule
            )
        }
    }
}

// =========================================================================
// MODEL 10: PILLAR SLIM DISPLAY (Khusus TV Vertikal Menempel di Tiang Masjid)
// =========================================================================
@Composable
fun LayoutPortraitPillarSlim(
    config: MosqueConfig,
    schedule: PrayerSchedule?,
    nextPrayerInfo: NextPrayerInfo?,
    currentTime: String,
    currentSeconds: String,
    isBlinkColon: Boolean,
    gregorianDate: String,
    hijriDate: String,
    finances: List<FinanceTransaction>,
    totalIncome: Long,
    totalExpense: Long,
    balance: Long,
    fridaySchedule: FridaySchedule,
    activeMediaSlides: List<MediaSlide>,
    slideIndex: Int = 0,
    localIp: String = "",
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Minimalist high-contrast header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xEE011F15), Color(0xDD000D09))
                    )
                )
                .border(2.dp, Color(0xFFE5A93C), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = config.mosqueName.ifBlank { "MASJID BESAR" },
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFFFE082),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (config.address.isNotBlank()) {
                    Text(
                        text = config.address,
                        fontSize = 12.sp,
                        color = Color(0xFFCFD8DC),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Huge Digital Clock
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = currentTime,
                        fontSize = 58.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFFFFFF),
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = ":$currentSeconds",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF59E0B),
                        modifier = Modifier.padding(top = 16.dp, start = 4.dp)
                    )
                }

                Text(
                    text = "$gregorianDate • $hijriDate",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFECEFF1)
                )

                if (nextPrayerInfo != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF854D0E))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Menuju ${nextPrayerInfo.prayer.displayName}: ${nextPrayerInfo.timeStr} (${nextPrayerInfo.formattedCountdown})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFEF08A)
                        )
                    }
                }
            }
        }

        // Prayer Times Slim List
        PortraitPrayerGrid(
            schedule = schedule,
            nextPrayer = nextPrayerInfo?.prayer,
            config = config
        )

        // Content Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xDD00140D))
                .border(1.5.dp, Color(0xFFE5A93C), RoundedCornerShape(16.dp))
        ) {
            PortraitDynamicContent(
                config = config,
                activeMediaSlides = activeMediaSlides,
                slideIndex = slideIndex,
                finances = finances,
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                balance = balance,
                fridaySchedule = fridaySchedule
            )
        }
    }
}

// -------------------------------------------------------------------------
// Sub-Components for Portrait Displays
// -------------------------------------------------------------------------

@Composable
private fun PortraitHeaderCard(
    config: MosqueConfig,
    currentTime: String,
    currentSeconds: String,
    isBlinkColon: Boolean,
    gregorianDate: String,
    hijriDate: String,
    nextPrayerInfo: NextPrayerInfo?,
    localIp: String,
    onOpenSettings: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xEE03281C), Color(0xDD01140E))
                )
            )
            .border(2.dp, Color(0xFFD4AF37), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Top Row: Mosque Logo + Name + Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD4AF37).copy(alpha = 0.2f))
                            .border(1.5.dp, Color(0xFFD4AF37), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🕌", fontSize = 22.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = config.mosqueName.ifBlank { "MASJID BESAR" },
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFFFD700),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (config.address.isNotBlank()) {
                            Text(
                                text = config.address,
                                fontSize = 11.sp,
                                color = Color(0xFFD1E7DD),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = Color(0xFFD4AF37).copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Grand Digital Clock
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = currentTime,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFFFFFFF),
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = 1.sp
                )
                Text(
                    text = ":$currentSeconds",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE5A93C),
                    modifier = Modifier.padding(top = 16.dp, start = 4.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = IndonesiaCityData.getTimezoneName(config.timezone),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF81C784),
                    modifier = Modifier.padding(top = 22.dp)
                )
            }

            // Dates Badge
            Text(
                text = "$gregorianDate | $hijriDate",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFC8E6C9)
            )

            // Countdown to Next Prayer
            if (nextPrayerInfo != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF92400E), Color(0xFFB45309), Color(0xFF92400E))
                            )
                        )
                        .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "⏳ Menuju ${nextPrayerInfo.prayer.displayName}: ",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFFBEB)
                    )
                    Text(
                        text = "${nextPrayerInfo.timeStr} • ${nextPrayerInfo.formattedCountdown}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFFEF08A)
                    )
                }
            }
        }
    }
}

@Composable
private fun PortraitPrayerGrid(
    schedule: PrayerSchedule?,
    nextPrayer: PrayerName?,
    config: MosqueConfig = MosqueConfig()
) {
    val items = listOf(
        Triple("IMSAK", schedule?.imsak ?: "--:--", PrayerName.IMSAK),
        Triple("SUBUH", schedule?.subuh ?: "--:--", PrayerName.SUBUH),
        Triple("TERBIT", schedule?.terbit ?: "--:--", PrayerName.TERBIT),
        Triple("DHUHA", schedule?.dhuha ?: "--:--", PrayerName.DHUHA),
        Triple("DZUHUR", schedule?.dzuhur ?: "--:--", PrayerName.DZUHUR),
        Triple("ASHAR", schedule?.ashar ?: "--:--", PrayerName.ASHAR),
        Triple("MAGHRIB", schedule?.maghrib ?: "--:--", PrayerName.MAGHRIB),
        Triple("ISYA", schedule?.isya ?: "--:--", PrayerName.ISYA)
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (i in items.indices step 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PrayerItemCard(
                    title = items[i].first,
                    time = items[i].second,
                    isNext = items[i].third == nextPrayer,
                    config = config,
                    modifier = Modifier.weight(1f)
                )
                if (i + 1 < items.size) {
                    PrayerItemCard(
                        title = items[i + 1].first,
                        time = items[i + 1].second,
                        isNext = items[i + 1].third == nextPrayer,
                        config = config,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PrayerItemCard(
    title: String,
    time: String,
    isNext: Boolean,
    config: MosqueConfig = MosqueConfig(),
    modifier: Modifier = Modifier
) {
    val customNormalBg = parseHexColor(config.prayerCardBgColor, Color.Transparent)
    val customActiveBg = parseHexColor(config.prayerCardActiveBgColor, Color.Transparent)
    val customBorder = parseHexColor(config.prayerCardBorderColor, Color.Transparent)

    val bgColor = if (isNext) {
        if (config.prayerCardActiveBgColor.isNotBlank()) customActiveBg else Color(0xFF92400E)
    } else {
        if (config.prayerCardBgColor.isNotBlank()) customNormalBg else Color(0xCC012317)
    }

    val borderColor = if (isNext) {
        if (config.prayerCardBorderColor.isNotBlank()) customBorder else Color(0xFFFDE68A)
    } else {
        if (config.prayerCardBorderColor.isNotBlank()) customBorder else Color(0xFFD4AF37).copy(alpha = 0.4f)
    }

    val customTitleColor = parseHexColor(config.prayerCardTextColor, Color.Transparent)
    val customTimeColor = parseHexColor(config.prayerCardTimeColor, Color.Transparent)
    val customActiveText = parseHexColor(config.prayerCardActiveTextColor, Color.Transparent)

    val titleColor = if (isNext) {
        if (config.prayerCardActiveTextColor.isNotBlank()) customActiveText else Color(0xFFFEF08A)
    } else {
        if (config.prayerCardTextColor.isNotBlank()) customTitleColor else Color(0xFFD1E7DD)
    }

    val timeColor = if (isNext) {
        if (config.prayerCardActiveTextColor.isNotBlank()) customActiveText else Color(0xFFFFFFFF)
    } else {
        if (config.prayerCardTimeColor.isNotBlank()) customTimeColor else Color(0xFFFFD700)
    }

    val prayerFont = getPrayerFontFamily(config.prayerTimeFontFamily)
    val fontDelta = config.prayerTimeFontSizeDelta
    val displayTime = formatPrayerDisplayTime(time, config.is12HourFormat)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(if (isNext) 2.dp else 1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontSize = (12.5f + (fontDelta * 0.25f)).coerceIn(10.5f, 16f).sp,
            fontWeight = if (isNext) FontWeight.ExtraBold else FontWeight.Bold,
            color = titleColor
        )
        Text(
            text = displayTime,
            fontSize = (17 + fontDelta).coerceIn(13, 26).sp,
            fontWeight = FontWeight.Black,
            fontFamily = prayerFont,
            color = timeColor
        )
    }
}

@Composable
private fun PortraitDynamicContent(
    config: MosqueConfig,
    activeMediaSlides: List<MediaSlide>,
    slideIndex: Int,
    finances: List<FinanceTransaction>,
    totalIncome: Long,
    totalExpense: Long,
    balance: Long,
    fridaySchedule: FridaySchedule
) {
    // Collect possible views for portrait dynamic carousel
    val contentTypes = mutableListOf<String>()
    if (activeMediaSlides.isNotEmpty()) {
        contentTypes.add("MEDIA")
    }
    if (config.qrisImagePath.isNotBlank()) {
        contentTypes.add("QRIS")
    }
    contentTypes.add("HADITH")
    contentTypes.add("FINANCE")
    contentTypes.add("FRIDAY")

    val activeType = if (contentTypes.isNotEmpty()) {
        contentTypes[slideIndex % contentTypes.size]
    } else "HADITH"

    AnimatedContent(
        targetState = activeType,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "PortraitContentAnim"
    ) { target ->
        when (target) {
            "MEDIA" -> {
                val currentMedia = activeMediaSlides.getOrNull(slideIndex % activeMediaSlides.size)
                if (currentMedia != null) {
                    val bitmap = remember(currentMedia.filePath) {
                        try {
                            val f = File(currentMedia.filePath)
                            if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
                        } catch (_: Exception) { null }
                    }
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = currentMedia.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        PortraitHadithCard(config)
                    }
                } else {
                    PortraitHadithCard(config)
                }
            }
            "QRIS" -> {
                PortraitQrisCard(config)
            }
            "FINANCE" -> {
                PortraitFinanceCard(totalIncome, totalExpense, balance, finances)
            }
            "FRIDAY" -> {
                PortraitFridayCard(fridaySchedule)
            }
            else -> {
                PortraitHadithCard(config)
            }
        }
    }
}

@Composable
private fun PortraitHadithCard(config: MosqueConfig) {
    val hadith = remember { DailyHadithProvider.getHadithForToday() }
    val themeText = if (config.autoDailyHadith) hadith.theme else config.hadithThemeText.ifBlank { hadith.theme }
    val arabicText = if (config.autoDailyHadith) hadith.arabic else config.hadithArabicText.ifBlank { hadith.arabic }
    val translationText = if (config.autoDailyHadith) hadith.translation else config.hadithTranslationText.ifBlank { hadith.translation }
    val narratorText = if (config.autoDailyHadith) hadith.narrator else config.hadithNarratorText.ifBlank { hadith.narrator }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFD4AF37).copy(alpha = 0.2f))
                .border(1.dp, Color(0xFFD4AF37), RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text = "📖 MUTIARA HADITS SHAHIH HARI INI",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFD700)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = themeText,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFDE68A),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = arabicText,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFFFFF),
            textAlign = TextAlign.Center,
            lineHeight = 32.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "\"$translationText\"",
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFFE2E8F0),
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = narratorText,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF94A3B8),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PortraitQrisCard(config: MosqueConfig) {
    val bitmap = remember(config.qrisImagePath) {
        try {
            val f = File(config.qrisImagePath)
            if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
        } catch (_: Exception) { null }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "📱 INFAQ & SEDEKAH DIGITAL",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFD700)
        )
        Text(
            text = config.donationProgramTitle.ifBlank { "Kotak Amal Digital Masjid" },
            fontSize = 13.sp,
            color = Color(0xFFFDE68A),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (bitmap != null) {
            Box(
                modifier = Modifier
                    .size(190.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = bitmap,
                    contentDescription = "QRIS Infaq",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Scan QRIS di atas menggunakan GoPay, OVO, Dana, ShopeePay, atau Mobile Banking.",
            fontSize = 11.sp,
            color = Color(0xFFCBD5E1),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PortraitFinanceCard(
    totalIncome: Long,
    totalExpense: Long,
    balance: Long,
    finances: List<FinanceTransaction>
) {
    val nf = remember { NumberFormat.getCurrencyInstance(Locale("id", "ID")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "💳 LAPORAN KAS KEUANGAN MASJID",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFD700)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Balance Big Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF065F46))
                .border(1.5.dp, Color(0xFF34D399), RoundedCornerShape(14.dp))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "SISA SALDO KAS SAAT INI", fontSize = 11.sp, color = Color(0xFFA7F3D0))
                Text(
                    text = nf.format(balance).replace(",00", ""),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF064E3B))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Total Masuk", fontSize = 10.sp, color = Color(0xFF6EE7B7))
                    Text(
                        text = nf.format(totalIncome).replace(",00", ""),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF7F1D1D))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Total Keluar", fontSize = 10.sp, color = Color(0xFFFCA5A5))
                    Text(
                        text = nf.format(totalExpense).replace(",00", ""),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun PortraitFridayCard(friday: FridaySchedule) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "👥 PETUGAS SHOLAT JUM'AT",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFD700)
        )
        Text(
            text = "${friday.date} / ${friday.hijriDate}",
            fontSize = 11.sp,
            color = Color(0xFFC8E6C9)
        )

        Spacer(modifier = Modifier.height(14.dp))

        OfficerRow(role = "Khotib", name = friday.khotib)
        OfficerRow(role = "Imam", name = friday.imam)
        OfficerRow(role = "Muadzin", name = friday.muadzin)
        OfficerRow(role = "Bilal", name = friday.bilal)

        if (friday.khutbahTopic.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Tema: \"${friday.khutbahTopic}\"",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFFDE68A),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun OfficerRow(role: String, name: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0x88012317))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = role, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF94A3B8))
        Text(text = name.ifBlank { "-" }, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}
