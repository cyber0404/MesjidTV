package com.cyber004.masjidkutv.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cyber004.masjidkutv.R
import com.cyber004.masjidkutv.data.model.PrayerName
import com.cyber004.masjidkutv.ui.theme.*

import android.graphics.BitmapFactory
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.clickable
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.cyber004.masjidkutv.data.model.BackgroundPresetHelper
import com.cyber004.masjidkutv.data.model.MediaSlide
import com.cyber004.masjidkutv.data.model.MosqueConfig
import com.cyber004.masjidkutv.data.model.NextPrayerInfo
import com.cyber004.masjidkutv.data.prayer.IndonesiaCityData
import java.io.File

// ----------------------------------------------------
// RESPONSIVE PRAYER OFFICER BADGES (2-BARIS / MULTI-KOLOM)
// ----------------------------------------------------
private data class PrayerOfficerBadgeInfo(
    val icon: String,
    val roleTitle: String,
    val name: String,
    val borderColor: Color,
    val titleColor: Color
)

@Composable
fun PrayerOfficersBadges(
    imamName: String = "",
    muadzinName: String = "",
    khotibName: String = "",
    bilalName: String = "",
    isFridayDzuhur: Boolean = false,
    isHariRaya: Boolean = false,
    modifier: Modifier = Modifier
) {
    val badges = remember(imamName, muadzinName, khotibName, bilalName, isFridayDzuhur, isHariRaya) {
        val list = mutableListOf<PrayerOfficerBadgeInfo>()

        if ((isFridayDzuhur || isHariRaya) && khotibName.isNotBlank()) {
            list.add(
                PrayerOfficerBadgeInfo(
                    icon = "🎙️",
                    roleTitle = if (isHariRaya) "KHOTIB HARI RAYA:" else "KHOTIB JUM'AT:",
                    name = khotibName,
                    borderColor = SleekAmber400.copy(alpha = 0.85f),
                    titleColor = SleekAmber300
                )
            )
        }

        if (imamName.isNotBlank()) {
            list.add(
                PrayerOfficerBadgeInfo(
                    icon = "👳",
                    roleTitle = if (isHariRaya) "IMAM SHOLAT IED:" else "IMAM SHOLAT:",
                    name = imamName,
                    borderColor = SleekEmerald400.copy(alpha = 0.85f),
                    titleColor = SleekEmerald300
                )
            )
        }

        if (muadzinName.isNotBlank()) {
            list.add(
                PrayerOfficerBadgeInfo(
                    icon = if (isHariRaya) "🌙" else "📢",
                    roleTitle = if (isHariRaya) "PEMANDU TAKBIR:" else "MUADZIN:",
                    name = muadzinName,
                    borderColor = Color(0x9934D399),
                    titleColor = SleekEmerald300
                )
            )
        }

        if ((isFridayDzuhur || isHariRaya) && bilalName.isNotBlank()) {
            list.add(
                PrayerOfficerBadgeInfo(
                    icon = "📜",
                    roleTitle = if (isHariRaya) "BILAL / PROTOKOL:" else "BILAL:",
                    name = bilalName,
                    borderColor = Color(0x9934D399),
                    titleColor = SleekEmerald300
                )
            )
        }

        list
    }

    if (badges.isEmpty()) return

    if (badges.size <= 2) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            badges.forEach { badge ->
                OfficerBadgeCardItem(
                    badge = badge,
                    modifier = Modifier.widthIn(min = 260.dp, max = 380.dp)
                )
            }
        }
    } else {
        // 2 Baris x 2 Kolom untuk responsive nama panjang di TV
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                badges.take(2).forEach { badge ->
                    OfficerBadgeCardItem(
                        badge = badge,
                        modifier = Modifier.widthIn(min = 280.dp, max = 400.dp)
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                badges.drop(2).forEach { badge ->
                    OfficerBadgeCardItem(
                        badge = badge,
                        modifier = Modifier.widthIn(min = 280.dp, max = 400.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OfficerBadgeCardItem(
    badge: PrayerOfficerBadgeInfo,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x40000000))
            .border(1.5.dp, badge.borderColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(badge.borderColor.copy(alpha = 0.15f))
                .border(1.dp, badge.borderColor.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(badge.icon, fontSize = 20.sp)
        }

        Column(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = badge.roleTitle,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = badge.titleColor,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = badge.name,
                fontSize = if (badge.name.length > 22) 16.sp else 19.sp,
                lineHeight = if (badge.name.length > 22) 20.sp else 24.sp,
                fontWeight = FontWeight.Black,
                color = TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ----------------------------------------------------
// ----------------------------------------------------
// 0. PRE-ADHAN COUNTDOWN OVERLAY (JELANG WAKTU SHOLAT)
// ----------------------------------------------------
@Composable
fun PreAdhanCountdownOverlay(
    prayerName: PrayerName,
    remainingSeconds: Int,
    imamName: String = "",
    muadzinName: String = "",
    khotibName: String = "",
    bilalName: String = "",
    isFriday: Boolean = false,
    config: MosqueConfig? = null,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val timeFormatted = if (mins > 0) {
        String.format(java.util.Locale.getDefault(), "%02d:%02d", mins, secs)
    } else {
        String.format(java.util.Locale.getDefault(), "%02d", secs)
    }

    val isUrgent = remainingSeconds in 1..10
    val isHariRaya = prayerName == PrayerName.IDUL_FITRI || prayerName == PrayerName.IDUL_ADHA
    val isFridayDzuhur = (isFriday && prayerName == PrayerName.DZUHUR) && !isHariRaya
    val prayerTitle = when {
        isHariRaya -> prayerName.displayName.uppercase()
        isFridayDzuhur -> "JUM'AT"
        else -> prayerName.displayName.uppercase()
    }

    val customCountdownBitmap = remember(config?.customCountdownBgPath) {
        val path = config?.customCountdownBgPath.orEmpty()
        if (path.isNotBlank()) {
            try {
                val f = File(path)
                if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
            } catch (_: Exception) { null }
        } else null
    }

    val countdownResId = remember(config?.countdownBgPreset) {
        val preset = config?.countdownBgPreset ?: BackgroundPresetHelper.PRESET_COUNTDOWN_PLAQUE
        BackgroundPresetHelper.getDrawableResId(preset) ?: R.drawable.bg_preset_countdown_plaque
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // High quality Islamic Stage / Plaque Background
        if (customCountdownBitmap != null) {
            Image(
                bitmap = customCountdownBitmap,
                contentDescription = "Countdown Background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Image(
                painter = painterResource(id = countdownResId),
                contentDescription = "Countdown Background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        // Center-translucent contrast scrim: lets corners & lanterns shine, keeping center texts razor sharp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isUrgent) {
                        Brush.radialGradient(
                            colors = listOf(Color(0xD97F1D1D), Color(0x99000000), Color(0x40000000)),
                            radius = 950f
                        )
                    } else {
                        Brush.radialGradient(
                            colors = listOf(Color(0xB8000000), Color(0x73000000), Color(0x26000000)),
                            radius = 950f
                        )
                    }
                )
        )
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0x26FFFFFF))
        ) {
            Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color.White, modifier = Modifier.size(24.dp))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Header Tag
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0x33D4AF37))
                    .border(1.2.dp, SleekAmber400.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 24.dp, vertical = 7.dp)
            ) {
                Text(
                    text = when {
                        isHariRaya -> "🌙 GEMA TAKBIR & PERSIAPAN $prayerTitle"
                        isFridayDzuhur -> "⏳ HITUNG MUNDUR MENJELANG SHOLAT JUM'AT"
                        else -> "⏳ HITUNG MUNDUR MENJELANG WAKTU SHOLAT"
                    },
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SleekAmber300,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isHariRaya) "PERSIAPAN $prayerTitle" else "PERSIAPAN SHOLAT $prayerTitle",
                fontSize = if (isHariRaya) 38.sp else 44.sp,
                lineHeight = if (isHariRaya) 46.sp else 52.sp,
                fontWeight = FontWeight.Black,
                color = TextWhite,
                textAlign = TextAlign.Center,
                letterSpacing = 0.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Big Digital Countdown Box (Bolder, Larger Islamic Digits, Dynamic Font Size)
            val fontDelta = (config?.preAdhanFontSizeDelta ?: 0).coerceIn(-40, 80)
            val baseCountdownSize = 145 + fontDelta
            val baseLineHeight = 135 + fontDelta
            val customFontFamily = when (config?.prayerTimeFontFamily?.uppercase()) {
                "RADIOLAND" -> RadiolandFont
                "ORBITRON" -> OrbitronFont
                "RAJDHANI" -> RajdhaniFont
                else -> FontFamily.Monospace
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xF0000000))
                    .border(
                        3.5.dp,
                        if (isUrgent) Brush.linearGradient(listOf(ExpenseRed, Color(0xFFF87171)))
                        else Brush.linearGradient(listOf(Color(0xFFFFE082), Color(0xFFF59E0B), Color(0xFFFFD54F))),
                        RoundedCornerShape(26.dp)
                    )
                    .padding(horizontal = (56 + (fontDelta / 4).coerceAtLeast(0)).dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = timeFormatted,
                        fontSize = baseCountdownSize.sp,
                        lineHeight = baseLineHeight.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isUrgent) ExpenseRed else SleekAmber400,
                        fontFamily = customFontFamily,
                        letterSpacing = (-2).sp
                    )
                    if (mins == 0) {
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "detik",
                            fontSize = (32 + (fontDelta / 4)).coerceAtLeast(18).sp,
                            fontWeight = FontWeight.Black,
                            color = if (isUrgent) Color(0xFFFCA5A5) else SleekAmber300,
                            modifier = Modifier.padding(bottom = (20 + (fontDelta / 6)).coerceAtLeast(8).dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Imam, Khotib, Muadzin, Bilal Badges (Responsive 2 Baris / Multi Kolom)
            PrayerOfficersBadges(
                imamName = imamName,
                muadzinName = muadzinName,
                khotibName = khotibName,
                bilalName = bilalName,
                isFridayDzuhur = isFridayDzuhur,
                isHariRaya = isHariRaya
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Reminder message
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0x1AFFFFFF))
                    .border(1.dp, Color(0x3334D399), RoundedCornerShape(20.dp))
                    .padding(horizontal = 28.dp, vertical = 9.dp)
            ) {
                Text(
                    text = when {
                        isHariRaya -> "🌸 Disunnahkan mandi hari raya, berwudhu, memakai pakaian terbaik & memperbanyak Takbir"
                        isFridayDzuhur -> "💧 Silakan mandi sunnah, berwudhu, memakai wewangian & mengisi shaf terdepan"
                        else -> "💧 Silakan mengambil air wudhu & bersiap mengisi shaf terdepan"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = SleekEmerald200
                )
            }
        }
    }
}

// ----------------------------------------------------
// 1. ADHAN FULLSCREEN OVERLAY (SLEEK MODERN)
// ----------------------------------------------------
@Composable
fun AdhanOverlay(
    prayerName: PrayerName,
    imamName: String = "",
    muadzinName: String = "",
    khotibName: String = "",
    bilalName: String = "",
    isFriday: Boolean = false,
    config: MosqueConfig? = null,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val adhanDelta = (config?.adhanFontSizeDelta ?: 0).coerceIn(-20, 50)
    val infiniteTransition = rememberInfiniteTransition(label = "adhan_pulse")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_scale"
    )

    val isHariRaya = prayerName == PrayerName.IDUL_FITRI || prayerName == PrayerName.IDUL_ADHA
    val isFridayDzuhur = (isFriday && prayerName == PrayerName.DZUHUR) && !isHariRaya
    val prayerTitle = when {
        isHariRaya -> prayerName.displayName.uppercase()
        isFridayDzuhur -> "JUM'AT"
        else -> prayerName.displayName.uppercase()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(
                        Color(0xFF065F46),
                        Color(0xFF022C22),
                        Color(0xFF011611)
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Top Right Close button for TV remote/click
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0x26FFFFFF))
        ) {
            Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color.White, modifier = Modifier.size(24.dp))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Sleek Illuminated Mosque Logo Badge
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(SleekAmber400, SleekAmber500)
                        )
                    )
                    .border(2.5.dp, SleekAmber100.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_masjid_logo),
                    contentDescription = "Logo Adzan",
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = when {
                    isHariRaya -> "WAKTU PELAKSANAAN $prayerTitle TELAH TIBA"
                    isFridayDzuhur -> "WAKTU SHOLAT JUM'AT TELAH TIBA"
                    else -> "WAKTU SHOLAT TELAH TIBA"
                },
                fontSize = (16 + (adhanDelta / 5)).sp,
                lineHeight = (22 + (adhanDelta / 5)).sp,
                fontWeight = FontWeight.Bold,
                color = SleekEmerald300,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isHariRaya) "GEMA TAKBIR $prayerTitle BERKUMANDANG" else "ADZAN $prayerTitle BERKUMANDANG",
                fontSize = ((if (isHariRaya) 38 else 48) + adhanDelta).sp,
                lineHeight = ((if (isHariRaya) 48 else 58) + adhanDelta).sp,
                fontWeight = FontWeight.Black,
                color = TextWhite,
                textAlign = TextAlign.Center,
                letterSpacing = 0.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Arabic Call to Prayer / Takbiran
            Text(
                text = if (isHariRaya) "اللهُ أَكْبَرُ اللهُ أَكْبَرُ • لَا إِلٰهَ إِلَّا اللهُ وَاللهُ أَكْبَرُ" else "حَيَّ عَلَى الصَّلَاةِ • حَيَّ عَلَى الْفَلَاحِ",
                fontSize = ((if (isHariRaya) 32 else 40) + adhanDelta).sp,
                lineHeight = ((if (isHariRaya) 50 else 56) + adhanDelta).sp,
                fontWeight = FontWeight.Bold,
                color = SleekAmber400,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Imam & Muadzin & Khotib & Bilal Badges (Responsive 2 Baris / Multi Kolom)
            PrayerOfficersBadges(
                imamName = imamName,
                muadzinName = muadzinName,
                khotibName = khotibName,
                bilalName = bilalName,
                isFridayDzuhur = isFridayDzuhur,
                isHariRaya = isHariRaya
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0x26FFFFFF))
                    .border(1.dp, Color(0x3334D399), RoundedCornerShape(22.dp))
                    .padding(horizontal = 26.dp, vertical = 8.dp)
            ) {
                Text(
                    text = when {
                        isHariRaya -> "Mari bersama-sama mengumandangkan takbir, tahmid & tahlil dengan penuh khusyuk"
                        isFridayDzuhur -> "Mari mendengarkan adzan & khutbah Jum'at dengan khusyuk serta seksama"
                        else -> "Mari menjawab seruan adzan & bersiap mendirikan sholat berjamaah"
                    },
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SleekEmerald200,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ----------------------------------------------------
// 2. IQOMAH COUNTDOWN OVERLAY (SLEEK MODERN)
// ----------------------------------------------------
@Composable
fun IqomahOverlay(
    prayerName: PrayerName,
    remainingSeconds: Int,
    imamName: String = "",
    khotibName: String = "",
    bilalName: String = "",
    isFriday: Boolean = false,
    config: MosqueConfig? = null,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val timeFormatted = String.format(java.util.Locale.getDefault(), "%02d:%02d", mins, secs)

    val isLastSeconds = remainingSeconds in 1..10
    val isHariRaya = prayerName == PrayerName.IDUL_FITRI || prayerName == PrayerName.IDUL_ADHA
    val isFridayDzuhur = (isFriday && prayerName == PrayerName.DZUHUR) && !isHariRaya
    val prayerTitle = when {
        isHariRaya -> prayerName.displayName.uppercase()
        isFridayDzuhur -> "JUM'AT"
        else -> prayerName.displayName.uppercase()
    }

    val customCountdownBitmap = remember(config?.customCountdownBgPath) {
        val path = config?.customCountdownBgPath.orEmpty()
        if (path.isNotBlank()) {
            try {
                val f = File(path)
                if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
            } catch (_: Exception) { null }
        } else null
    }

    val countdownResId = remember(config?.countdownBgPreset) {
        val preset = config?.countdownBgPreset ?: BackgroundPresetHelper.PRESET_COUNTDOWN_PLAQUE
        BackgroundPresetHelper.getDrawableResId(preset) ?: R.drawable.bg_preset_countdown_plaque
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // High quality Islamic Stage / Plaque Background
        if (customCountdownBitmap != null) {
            Image(
                bitmap = customCountdownBitmap,
                contentDescription = "Iqomah Background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Image(
                painter = painterResource(id = countdownResId),
                contentDescription = "Iqomah Background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        // Center-translucent contrast scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isLastSeconds) {
                        Brush.radialGradient(
                            colors = listOf(Color(0xD9881337), Color(0x99000000), Color(0x40000000)),
                            radius = 950f
                        )
                    } else {
                        Brush.radialGradient(
                            colors = listOf(Color(0xB8000000), Color(0x73000000), Color(0x26000000)),
                            radius = 950f
                        )
                    }
                )
        )
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0x26FFFFFF))
        ) {
            Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color.White, modifier = Modifier.size(24.dp))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (isHariRaya) "HITUNG MUNDUR MENJELANG SHOLAT" else "HITUNG MUNDUR MENUJU IQOMAH",
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
                color = SleekEmerald300,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isHariRaya) "$prayerTitle BERJAMAAH" else "SHOLAT $prayerTitle BERJAMAAH",
                fontSize = if (isHariRaya) 36.sp else 40.sp,
                lineHeight = if (isHariRaya) 44.sp else 48.sp,
                fontWeight = FontWeight.Black,
                color = TextWhite,
                letterSpacing = 0.sp,
                textAlign = TextAlign.Center
            )

            // Imam, Khotib, Bilal Badges (Responsive - tampil semua petugas untuk Jumat/Hari Raya)
            if (imamName.isNotBlank() || khotibName.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                PrayerOfficersBadges(
                    imamName = imamName,
                    muadzinName = "",
                    khotibName = khotibName,
                    bilalName = bilalName,
                    isFridayDzuhur = isFridayDzuhur,
                    isHariRaya = isHariRaya
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Massive Digital Countdown Box (Bolder, Larger Islamic Digits, Scalable Font Size)
            val fontDelta = (config?.preAdhanFontSizeDelta ?: 0).coerceIn(-40, 80)
            val baseCountdownSize = 145 + fontDelta
            val baseLineHeight = 135 + fontDelta
            val customFontFamily = when (config?.prayerTimeFontFamily?.uppercase()) {
                "RADIOLAND" -> RadiolandFont
                "ORBITRON" -> OrbitronFont
                "RAJDHANI" -> RajdhaniFont
                else -> FontFamily.Monospace
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xF0000000))
                    .border(
                        3.5.dp,
                        if (isLastSeconds) Brush.linearGradient(listOf(ExpenseRed, Color(0xFFF87171)))
                        else Brush.linearGradient(listOf(Color(0xFFFFE082), Color(0xFFF59E0B), Color(0xFFFFD54F))),
                        RoundedCornerShape(26.dp)
                    )
                    .padding(horizontal = (64 + (fontDelta / 4).coerceAtLeast(0)).dp, vertical = 8.dp)
            ) {
                Text(
                    text = timeFormatted,
                    fontSize = baseCountdownSize.sp,
                    lineHeight = baseLineHeight.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isLastSeconds) ExpenseRed else SleekAmber400,
                    fontFamily = customFontFamily,
                    letterSpacing = (-2).sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Guidance & Reminder Badges
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x1AFFFFFF))
                        .border(1.dp, Color(0x3334D399), RoundedCornerShape(16.dp))
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = "Silent HP", tint = SleekAmber400, modifier = Modifier.size(24.dp))
                    Text("Matikan / Senyapkan Nada Dering HP", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x1AFFFFFF))
                        .border(1.dp, Color(0x3334D399), RoundedCornerShape(16.dp))
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = "Shaf", tint = SleekAmber400, modifier = Modifier.size(24.dp))
                    Text(
                        text = if (isHariRaya) "Luruskan dan Rapatkan Shaf Sholat Ied" else "Luruskan dan Rapatkan Shaf Sholat",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------
// 3. SHOLAT SILENT (MODE LAYAR HEMAT DAYA SHOLAT - LAYAR HITAM & HANYA JAM DIGITAL)
// ----------------------------------------------------
@Composable
fun SholatSilentOverlay(
    prayerName: PrayerName = PrayerName.DZUHUR,
    remainingSeconds: Int = 0,
    imamName: String = "",
    khotibName: String = "",
    bilalName: String = "",
    isFriday: Boolean = false,
    currentTime: String = "",
    is12Hour: Boolean = false,
    sholatClockType: String = "BOTH",
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Anti-Burn-In Pixel Shift (Slow Sinusoidal Drift to Protect TV Panel)
    val infiniteTransition = rememberInfiniteTransition(label = "SholatBurnInShift")
    val shiftX by infiniteTransition.animateFloat(
        initialValue = -35f,
        targetValue = 35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 180_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ShiftX"
    )
    val shiftY by infiniteTransition.animateFloat(
        initialValue = -25f,
        targetValue = 25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 240_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ShiftY"
    )

    val displayClock = if (currentTime.isNotBlank()) {
        if (is12Hour) {
            val parts = currentTime.split(":")
            val h = parts.getOrNull(0)?.toIntOrNull() ?: 12
            val m = parts.getOrNull(1) ?: "00"
            val s = parts.getOrNull(2) ?: "00"
            val h12 = when {
                h == 0 -> 12
                h > 12 -> h - 12
                else -> h
            }
            val ampm = if (h >= 12) "PM" else "AM"
            String.format("%02d:%s:%s %s", h12, m, s, ampm)
        } else {
            currentTime
        }
    } else {
        val pattern = if (is12Hour) "hh:mm:ss a" else "HH:mm:ss"
        java.text.SimpleDateFormat(pattern, java.util.Locale.getDefault()).format(java.util.Date())
    }

    val calendar = remember(currentTime) {
        java.util.Calendar.getInstance().apply {
            if (currentTime.isNotBlank()) {
                val parts = currentTime.split(":")
                val h = parts.getOrNull(0)?.toIntOrNull()
                val m = parts.getOrNull(1)?.toIntOrNull()
                val s = parts.getOrNull(2)?.toIntOrNull()
                if (h != null && m != null) {
                    set(java.util.Calendar.HOUR_OF_DAY, h)
                    set(java.util.Calendar.MINUTE, m)
                    set(java.util.Calendar.SECOND, s ?: 0)
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        when (sholatClockType.uppercase()) {
            "ANALOG" -> {
                AnalogClock(
                    calendar = calendar,
                    clockTheme = AnalogClockTheme.NIGHT_GOLD,
                    modifier = Modifier
                        .size(310.dp)
                        .offset(x = shiftX.dp, y = shiftY.dp)
                )
            }
            "DIGITAL" -> {
                // Layar Hitam Murni & HANYA Jam Digital (Bebas Gangguan, Efisiensi Daya Penuh)
                Text(
                    text = displayClock,
                    fontSize = 86.sp,
                    fontWeight = FontWeight.Light,
                    color = Color(0xFFD4AF37).copy(alpha = 0.85f),
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = 4.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.offset(x = shiftX.dp, y = shiftY.dp)
                )
            }
            else -> {
                // BOTH: Jam Analog Mewah + Jam Digital di bawahnya
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.offset(x = shiftX.dp, y = shiftY.dp)
                ) {
                    AnalogClock(
                        calendar = calendar,
                        clockTheme = AnalogClockTheme.NIGHT_GOLD,
                        modifier = Modifier.size(260.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = displayClock,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Light,
                        color = Color(0xFFD4AF37).copy(alpha = 0.85f),
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = 4.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------
// 5. FULLSCREEN VIDEO OVERLAY (PENAYANGAN VIDEO LOKAL)
// ----------------------------------------------------
@Composable
fun FullscreenVideoOverlay(
    videoPath: String,
    title: String,
    isMuted: Boolean = false,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        LocalVideoPlayerView(
            videoPath = videoPath,
            modifier = Modifier.fillMaxSize(),
            isMuted = isMuted,
            isLooping = false,
            volume = 1.0f,
            onCompletion = onDismiss,
            onError = onDismiss
        )

        // Subtle Top Bar Info
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.75f), Color.Transparent)
                    )
                )
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFEF4444))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "▶ TAYANGAN VIDEO",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = title.ifBlank { "Video Dokumentasi Masjid" },
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Tutup Video",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ----------------------------------------------------
// 8. FULLSCREEN CCTV / IP CAMERA LIVE OVERLAY
// ----------------------------------------------------
@Composable
fun FullscreenCctvOverlay(
    cctvUrl: String,
    title: String = "Live Kamera Masjid",
    isMuted: Boolean = true,
    cameras: List<com.cyber004.masjidkutv.data.model.CctvCameraItem> = emptyList(),
    activeCameraId: String = "",
    displayLayout: String = "SINGLE",
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (cameras.isNotEmpty()) {
            MultiCctvPlayerGrid(
                cameras = cameras,
                activeCameraId = activeCameraId,
                displayLayout = displayLayout,
                modifier = Modifier.fillMaxSize(),
                isMuted = isMuted
            )
        } else {
            RtspCctvPlayerView(
                rtspUrl = cctvUrl,
                modifier = Modifier.fillMaxSize(),
                isMuted = isMuted
            )
        }

        // Top sleek title bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.85f), Color.Transparent)
                    )
                )
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFDC2626))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                        Text(
                            text = "LIVE CCTV MASJID",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                val currentCamName = cameras.firstOrNull { it.id == activeCameraId }?.name ?: title
                Text(
                    text = if (displayLayout != "SINGLE" && cameras.size > 1) "Multi-Kamera CCTV ($displayLayout)" else currentCamName.ifBlank { "Siaran Langsung CCTV Masjid" },
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                if (isMuted) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Black.copy(alpha = 0.5f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "🔇 Audio Senyap",
                            color = Color(0xFFCBD5E1),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Tutup Siaran CCTV",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ----------------------------------------------------
// 7. FULLSCREEN SCREENSAVER / SLIDESHOW OVERLAY DENGAN JAM BERJALAN
// ----------------------------------------------------
@Composable
fun ScreensaverOverlay(
    config: MosqueConfig,
    mediaSlides: List<MediaSlide>,
    nextPrayerInfo: NextPrayerInfo?,
    currentTime: String,
    hijriDate: String,
    gregorianDate: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSlides = remember(mediaSlides) {
        mediaSlides.filter { it.isActive }
    }

    var currentSlideIdx by remember(activeSlides.size) { mutableStateOf(0) }
    val intervalSeconds = config.screensaverImageIntervalSeconds.coerceAtLeast(3)

    // Slideshow image auto-cycle timer
    LaunchedEffect(activeSlides.size, intervalSeconds) {
        if (config.screensaverType != "VIDEO" && activeSlides.size > 1) {
            while (true) {
                kotlinx.coroutines.delay(intervalSeconds * 1000L)
                currentSlideIdx = (currentSlideIdx + 1) % activeSlides.size
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { onDismiss() }
    ) {
        // 1. FULLSCREEN CONTENT: VIDEO OR IMAGE SLIDESHOW
        if (config.screensaverType == "VIDEO" && config.screensaverVideoPath.isNotBlank()) {
            LocalVideoPlayerView(
                videoPath = config.screensaverVideoPath,
                modifier = Modifier.fillMaxSize(),
                isMuted = config.screensaverVideoMuted,
                isLooping = true,
                volume = 1.0f,
                onCompletion = {},
                onError = {}
            )
        } else if (activeSlides.isNotEmpty()) {
            val currentSlide = activeSlides.getOrNull(currentSlideIdx) ?: activeSlides.first()
            val bitmap = remember(currentSlide.filePath) {
                try {
                    val f = File(currentSlide.filePath)
                    if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
                } catch (_: Exception) { null }
            }

            Crossfade(
                targetState = bitmap,
                animationSpec = tween(durationMillis = 1000),
                label = "ScreensaverCrossfade"
            ) { bmp ->
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = "Screensaver Slide",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.bg_preset_emerald_mihrab),
                        contentDescription = "Screensaver Default",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        } else {
            // Default elegant rotating Islamic scenic wallpapers
            val defaultWallpapers = listOf(
                R.drawable.bg_preset_emerald_mihrab,
                R.drawable.bg_preset_midnight_lanterns,
                R.drawable.bg_preset_white_pearl_gold,
                R.drawable.bg_preset_ottoman_sapphire,
                R.drawable.bg_preset_midnight_kiswah
            )
            var defaultIdx by remember { mutableStateOf(0) }
            LaunchedEffect(intervalSeconds) {
                while (true) {
                    kotlinx.coroutines.delay(intervalSeconds * 1000L)
                    defaultIdx = (defaultIdx + 1) % defaultWallpapers.size
                }
            }
            Crossfade(
                targetState = defaultWallpapers[defaultIdx],
                animationSpec = tween(durationMillis = 1000),
                label = "DefaultWallpaperCrossfade"
            ) { resId ->
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = "Islamic Scenic Screensaver",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }

        // 2. LIVE RUNNING DIGITAL CLOCK & NEXT PRAYER FLOATING BAR ("jam tetap berjalan")
        if (config.screensaverShowClock) {
            // Top Subtle Shadow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent)
                        )
                    )
            )

            // Bottom Floating Glassmorphic Bar with Real-Time Clock & Next Prayer Info
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                        )
                    )
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xDD031911))
                        .border(1.5.dp, Color(0xFFD4AF37), RoundedCornerShape(16.dp))
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Mosque Name & Location
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("🕌", fontSize = 26.sp)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = config.mosqueName.ifBlank { "MASJIDKU" },
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                color = IslamicGoldBright,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "$gregorianDate • $hijriDate",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF1F5F9)
                            )
                        }
                    }

                    // Center / Right: Next Prayer Countdown Badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (nextPrayerInfo != null && nextPrayerInfo.prayer.displayName.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x4D059669))
                                    .border(1.dp, Color(0xFF10B981), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("⏳", fontSize = 15.sp)
                                    Column {
                                        Text(
                                            text = "MENUJU ${nextPrayerInfo.prayer.displayName.uppercase()}",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF6EE7B7)
                                        )
                                        Text(
                                            text = "${nextPrayerInfo.timeStr} • ${nextPrayerInfo.formattedCountdown}",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        // Right: Big Real-Time Digital Clock
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = currentTime,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Black,
                                color = IslamicGoldBright,
                                letterSpacing = 2.sp
                            )
                            Text(
                                text = IndonesiaCityData.getTimezoneName(config.timezone),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmergencyAlertOverlay(
    alertText: String,
    durationMinutes: Int = 10,
    timestamp: Long = 0L,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLelayu = alertText.contains("BERITA DUKA", ignoreCase = true) || alertText.contains("LELAYU", ignoreCase = true)
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_alert")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val remainingMinutes = remember(timestamp, durationMinutes) {
        val elapsedMillis = System.currentTimeMillis() - timestamp
        val totalMillis = durationMinutes * 60 * 1000L
        val rem = ((totalMillis - elapsedMillis) / 60000L).coerceAtLeast(1)
        rem
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (isLelayu) 0.88f else 0.75f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(if (isLelayu) 0.85f else 0.78f)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    if (isLelayu) {
                        Brush.verticalGradient(
                            listOf(Color(0xFF0F172A), Color(0xFF022C22), Color(0xFF064E3B))
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(Color(0xFF450A0A), Color(0xFF7F1D1D), Color(0xFF1E293B))
                        )
                    }
                )
                .border(
                    width = 2.dp,
                    color = if (isLelayu) IslamicGoldLight.copy(alpha = pulseAlpha) else Color(0xFFF87171).copy(alpha = pulseAlpha),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isLelayu) "🕋" else "🚨",
                        fontSize = 28.sp
                    )
                    Column {
                        Text(
                            text = if (isLelayu) "BERITA DUKA CITA (LELAYU)" else "PENGUMUMAN PENTING / DARURAT",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isLelayu) IslamicGoldBright else Color(0xFFFCA5A5),
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Ditayangkan dari Bot Telegram • Otomatis hilang dalam ~$remainingMinutes mnt",
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color.White.copy(alpha = 0.15f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup Pengumuman",
                        tint = Color.White
                    )
                }
            }

            if (isLelayu) {
                Text(
                    text = "إِنَّا لِلَّٰهِ وَإِنَّا إِلَيْهِ رَاجِعُونَ",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = IslamicGoldLight,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            // Message Content Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                val cleanText = alertText.removePrefix("BERITA DUKA CITA:").removePrefix("BERITA DUKA CITA (LELAYU):").trim()
                Text(
                    text = cleanText,
                    fontSize = if (cleanText.length > 100) 18.sp else 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    lineHeight = 32.sp
                )
            }
        }
    }
}

// ----------------------------------------------------
// NIGHT SLEEP / AUTO DIMMER OVERLAY (23:00 - MENJELANG SUBUH)
// ----------------------------------------------------
@Composable
fun NightSleepOverlay(
    config: MosqueConfig,
    currentTime: String,
    currentSeconds: String,
    hijriDate: String,
    gregorianDate: String,
    nextPrayerInfo: NextPrayerInfo?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Subtle Anti-Burn-In Pixel Shift (Slow Sinusoidal Drift)
    val infiniteTransition = rememberInfiniteTransition(label = "BurnInShift")
    val shiftX by infiniteTransition.animateFloat(
        initialValue = -35f,
        targetValue = 35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 180_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ShiftX"
    )
    val shiftY by infiniteTransition.animateFloat(
        initialValue = -25f,
        targetValue = 25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 240_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ShiftY"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .offset(x = shiftX.dp, y = shiftY.dp)
                .padding(24.dp)
        ) {
            // Subtle night moon icon
            Text(
                text = "🌙",
                fontSize = 36.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            // Warm Low-Luminance Amber Clock (Non-glaring in dark mosque)
            Text(
                text = "$currentTime:$currentSeconds",
                fontSize = 72.sp,
                fontWeight = FontWeight.Light,
                color = Color(0xFFD4AF37).copy(alpha = 0.85f),
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 4.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "$gregorianDate • $hijriDate",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF94A3B8)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Subuh Countdown Badge
            if (nextPrayerInfo != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF1E293B).copy(alpha = 0.6f))
                        .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "⏳ Menuju ${nextPrayerInfo.prayer.displayName}: ${nextPrayerInfo.timeStr} • ${nextPrayerInfo.formattedCountdown} lagi",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFDE68A).copy(alpha = 0.85f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Mode Hemat Daya Malam Hari • Sentuh layar atau tekan tombol remote untuk menyalakan",
                fontSize = 11.5.sp,
                color = Color(0xFF475569)
            )
        }
    }
}

// ----------------------------------------------------
// WELCOME BANNER OVERLAY (AHLAN WA SAHLAN / TAMU KHUSUS / PENGANTIN)
// ----------------------------------------------------
@Composable
fun WelcomeBannerOverlay(
    config: MosqueConfig,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF022C22), Color(0xFF064E3B), Color(0xFF022C22))
                    )
                )
                .border(3.dp, Color(0xFFFFD700), RoundedCornerShape(28.dp))
                .padding(32.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Top Dismiss Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.White.copy(alpha = 0.15f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = Color.White
                        )
                    }
                }

                Text(
                    text = "🕌 " + config.welcomeBannerTitle.ifBlank { "AHLAN WA SAHLAN" },
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFD700),
                    textAlign = TextAlign.Center,
                    letterSpacing = 2.sp
                )

                Text(
                    text = config.mosqueName.ifBlank { "MASJID BESAR" },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFC8E6C9),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Guest / Couple Name Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x66000000))
                        .border(1.5.dp, Color(0xFFFDE68A), RoundedCornerShape(16.dp))
                        .padding(vertical = 20.dp, horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = config.welcomeBannerGuestName.ifBlank { "Tamu Kehormatan" },
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFFFFFFF),
                        textAlign = TextAlign.Center
                    )
                }

                if (config.welcomeBannerSubtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = config.welcomeBannerSubtitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFEF08A),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}




