package com.cyber004.masjidkutv.ui.components

import android.graphics.BitmapFactory
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cyber004.masjidkutv.data.model.AttendancePopupData
import java.io.File

@Composable
fun AttendancePopupOverlay(
    data: AttendancePopupData,
    institutionName: String = "SMART SCHOOL & PESANTREN",
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val photoBitmap = remember(data.photoPath) {
        if (data.photoPath.isNotBlank()) {
            val file = File(data.photoPath)
            if (file.exists() && file.isFile) {
                try {
                    BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                } catch (_: Exception) {
                    null
                }
            } else null
        } else null
    }

    val statusTheme = when (data.status) {
        "HADIR" -> AttendanceStatusTheme(
            Brush.horizontalGradient(listOf(Color(0xFF047857), Color(0xFF10B981))),
            Color(0xFF34D399),
            "✓ HADIR TEPAT WAKTU",
            Icons.Default.CheckCircle
        )
        "TERLAMBAT" -> AttendanceStatusTheme(
            Brush.horizontalGradient(listOf(Color(0xFFB45309), Color(0xFFF59E0B))),
            Color(0xFFFBBF24),
            "⚠️ HADIR TERLAMBAT",
            Icons.Default.Warning
        )
        "PULANG" -> AttendanceStatusTheme(
            Brush.horizontalGradient(listOf(Color(0xFF0369A1), Color(0xFF0EA5E9))),
            Color(0xFF38BDF8),
            "🏠 PRESENSI PULANG",
            Icons.Default.CheckCircle
        )
        else -> AttendanceStatusTheme(
            Brush.horizontalGradient(listOf(Color(0xFFB91C1C), Color(0xFFEF4444))),
            Color(0xFFF87171),
            "❌ KARTU BELUM TERDAFTAR",
            Icons.Default.Warning
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        // Modal Card Container
        Box(
            modifier = Modifier
                .widthIn(min = 400.dp, max = 560.dp)
                .padding(24.dp)
                .shadow(elevation = 24.dp, shape = RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF03261C),
                            Color(0xFF01150F)
                        )
                    )
                )
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color(0xFFF59E0B).copy(alpha = 0.8f),
                            Color(0xFF10B981).copy(alpha = 0.5f),
                            Color(0xFFF59E0B).copy(alpha = 0.8f)
                        )
                    ),
                    shape = RoundedCornerShape(26.dp)
                )
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { /* Consume clicks to prevent dismissing card */ }
                .padding(horizontal = 28.dp, vertical = 24.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Header Bar: Institution Name & Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = institutionName.uppercase(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFDE68A),
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "KONFIRMASI PRESENSI DIGITAL",
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = Color(0xFF94A3B8)
                        )
                    }
                }

                // Student Photo Avatar
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF064E3B))
                        .border(3.dp, statusTheme.border, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoBitmap != null) {
                        Image(
                            bitmap = photoBitmap,
                            contentDescription = data.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color(0xFFA7F3D0),
                            modifier = Modifier.size(68.dp)
                        )
                    }
                }

                // Name & Identity
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (data.isSuccess) data.name else "Kartu Tidak Dikenal",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (data.isSuccess) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (data.className.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF065F46))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = data.className,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFD1FAE5)
                                    )
                                }
                            }

                            if (data.nis.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF1E293B))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "NIS: ${data.nis}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFFCBD5E1)
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "UID: ${data.rfidUid}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFCA5A5)
                        )
                    }
                }

                // Status Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(statusTheme.bg)
                        .border(1.dp, statusTheme.border, RoundedCornerShape(12.dp))
                        .padding(vertical = 10.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = statusTheme.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = data.statusLabel.ifBlank { statusTheme.text },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                // Time & Date Info Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.35f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⏰ ${data.time} WIB",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFDE68A)
                    )
                    Text(
                        text = data.date,
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                }

                // WhatsApp Status Notification Badge
                if (data.waSent) {
                    Text(
                        text = "📲 Notifikasi WhatsApp Berhasil Terkirim ke Orang Tua",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF34D399),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private data class AttendanceStatusTheme(
    val bg: Brush,
    val border: Color,
    val text: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
