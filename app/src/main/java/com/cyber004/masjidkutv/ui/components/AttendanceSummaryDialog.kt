package com.cyber004.masjidkutv.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cyber004.masjidkutv.data.local.AttendanceConfigEntity
import com.cyber004.masjidkutv.data.local.AttendanceRecordEntity
import com.cyber004.masjidkutv.data.local.SchoolClassEntity
import com.cyber004.masjidkutv.data.local.StudentEntity
import com.cyber004.masjidkutv.ui.theme.*

@Composable
fun AttendanceSummaryDialog(
    records: List<AttendanceRecordEntity>,
    students: List<StudentEntity>,
    classes: List<SchoolClassEntity>,
    totalStudents: Int,
    config: AttendanceConfigEntity,
    localIp: String,
    serverUrl: String,
    qrBitmap: ImageBitmap?,
    lastScannedRfid: String,
    selectedTab: Int = 0,
    onSelectTab: (Int) -> Unit = {},
    onAddStudent: (StudentEntity) -> Unit = {},
    onUpdateStudent: (StudentEntity) -> Unit = {},
    onDeleteStudent: (Long) -> Unit = {},
    onAddClass: (SchoolClassEntity) -> Unit = {},
    onUpdateClass: (SchoolClassEntity) -> Unit = {},
    onDeleteClass: (Long) -> Unit = {},
    onSaveConfig: (AttendanceConfigEntity) -> Unit = {},
    onDismiss: () -> Unit
) {
    var activeTab by remember(selectedTab) { mutableStateOf(selectedTab) }

    val hadirCount = records.count { it.status == "HADIR" }
    val terlambatCount = records.count { it.status == "TERLAMBAT" }
    val pulangCount = records.count { it.status == "PULANG" }
    val totalTap = records.size

    val term = when (config.institutionTerm.uppercase()) {
        "MURID" -> "Murid"
        "KARYAWAN" -> "Karyawan"
        else -> "Santri"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.90f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            border = BorderStroke(2.dp, Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF10B981)))),
            elevation = CardDefaults.cardElevation(defaultElevation = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // 1. Header Dialog
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFF0284C7), Color(0xFF0D9488)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🎓", fontSize = 24.sp)
                        }
                        Column {
                            Text(
                                text = "PORTAL PRESENSI $term.uppercase() & RFID",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFF8FAFC),
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Pusat Manajemen Kehadiran, Data Siswa, Kelas & Aturan Presensi Terpisah dari Jam TV",
                                fontSize = 11.5.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0x33EF4444))
                            .border(1.dp, Color(0xFFEF4444), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = Color(0xFFFCA5A5),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 2. Navigation Tabs (Menu Presensi Khusus)
                val navTabs = listOf(
                    "📊 Rekap Presensi" to 0,
                    "👥 Data $term (CRUD)" to 1,
                    "🏫 Data Kelas (CRUD)" to 2,
                    "⏱️ Aturan Jam" to 3,
                    "📱 Web Remote" to 4
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E293B), RoundedCornerShape(10.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    navTabs.forEach { (title, tabIdx) ->
                        val isSelected = activeTab == tabIdx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .then(
                                    if (isSelected) Modifier.background(Brush.linearGradient(listOf(Color(0xFF0284C7), Color(0xFF0D9488))))
                                    else Modifier.background(Color.Transparent)
                                )
                                .clickable {
                                    activeTab = tabIdx
                                    onSelectTab(tabIdx)
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Color(0xFF94A3B8)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3. Tab Content
                Box(modifier = Modifier.weight(1f)) {
                    when (activeTab) {
                        0 -> TabRekapContent(
                            records = records,
                            totalStudents = totalStudents,
                            term = term,
                            hadirCount = hadirCount,
                            terlambatCount = terlambatCount,
                            pulangCount = pulangCount,
                            totalTap = totalTap,
                            config = config,
                            lastScannedRfid = lastScannedRfid,
                            qrBitmap = qrBitmap,
                            serverUrl = serverUrl
                        )
                        1 -> TabStudentsContent(
                            students = students,
                            classes = classes,
                            term = term,
                            lastScannedRfid = lastScannedRfid,
                            onAddStudent = onAddStudent,
                            onUpdateStudent = onUpdateStudent,
                            onDeleteStudent = onDeleteStudent
                        )
                        2 -> TabClassesContent(
                            classes = classes,
                            onAddClass = onAddClass,
                            onUpdateClass = onUpdateClass,
                            onDeleteClass = onDeleteClass
                        )
                        3 -> TabConfigContent(
                            config = config,
                            term = term,
                            onSaveConfig = onSaveConfig
                        )
                        4 -> TabWebRemoteContent(
                            serverUrl = serverUrl,
                            qrBitmap = qrBitmap,
                            lastScannedRfid = lastScannedRfid
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 4. Footer Dialog
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🌐 Web Remote: $serverUrl/#presensi",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8),
                        fontFamily = FontFamily.Monospace
                    )
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(text = "Tutup Dialog", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

/** TAB 0: REKAP & RIWAYAT PRESENSI HARI INI */
@Composable
private fun TabRekapContent(
    records: List<AttendanceRecordEntity>,
    totalStudents: Int,
    term: String,
    hadirCount: Int,
    terlambatCount: Int,
    pulangCount: Int,
    totalTap: Int,
    config: AttendanceConfigEntity,
    lastScannedRfid: String,
    qrBitmap: ImageBitmap?,
    serverUrl: String
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AttendanceStatBox("TEPAT WAKTU", hadirCount, Color(0xFF10B981), "✓", Modifier.weight(1f))
            AttendanceStatBox("TERLAMBAT", terlambatCount, Color(0xFFF59E0B), "⚠️", Modifier.weight(1f))
            AttendanceStatBox("PULANG", pulangCount, Color(0xFF38BDF8), "🏠", Modifier.weight(1f))
            AttendanceStatBox("TOTAL $term.uppercase()", totalStudents, Color(0xFFA855F7), "👥", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: Live Tap Table
            Card(
                modifier = Modifier.weight(1.4f).fillMaxHeight(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📋 Riwayat Tap Presensi Hari Ini ($totalTap Tap)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF1F5F9))
                        Text("Masuk: ${config.checkInStart} - ${config.checkInEnd}", fontSize = 11.sp, color = Color(0xFF64748B))
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    if (records.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize().background(Color(0xFF0F172A), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("💳", fontSize = 32.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Belum ada presensi yang di-tap hari ini", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
                                Text("Tempelkan kartu RFID ke USB Reader untuk mencatat presensi", fontSize = 11.sp, color = Color(0xFF64748B))
                            }
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(records.reversed()) { record ->
                                AttendanceRecordRow(record = record)
                            }
                        }
                    }
                }
            }

            // Right: Hardware Status & Quick Info
            Card(
                modifier = Modifier.weight(0.8f).fillMaxHeight(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Status USB RFID Reader", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF1F5F9))
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFF0F172A),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.Nfc, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                                    Text("USB RFID Reader: READY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF34D399))
                                }
                                if (lastScannedRfid.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("UID Terakhir: $lastScannedRfid", fontSize = 10.5.sp, color = Color(0xFF94A3B8), fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Kelola via Web Remote HP/PC", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier.size(100.dp).clip(RoundedCornerShape(8.dp)).background(Color.White).padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (qrBitmap != null) {
                                Image(bitmap = qrBitmap, contentDescription = null, modifier = Modifier.fillMaxSize())
                            } else {
                                Icon(Icons.Default.QrCode2, contentDescription = null, tint = Color.Black, modifier = Modifier.size(60.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(serverUrl, fontSize = 10.5.sp, color = Color(0xFFCBD5E1), fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}

/** TAB 1: DATA SANTRI / SISWA (CRUD LENGKAP) */
@Composable
private fun TabStudentsContent(
    students: List<StudentEntity>,
    classes: List<SchoolClassEntity>,
    term: String,
    lastScannedRfid: String,
    onAddStudent: (StudentEntity) -> Unit,
    onUpdateStudent: (StudentEntity) -> Unit,
    onDeleteStudent: (Long) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedClassFilter by remember { mutableStateOf("") }
    var showForm by remember { mutableStateOf(false) }
    var editingStudent by remember { mutableStateOf<StudentEntity?>(null) }

    // Form inputs state
    var formName by remember { mutableStateOf("") }
    var formNis by remember { mutableStateOf("") }
    var formRole by remember { mutableStateOf("SANTRI") }
    var formGender by remember { mutableStateOf("L") }
    var formClass by remember { mutableStateOf("") }
    var formRfid by remember { mutableStateOf("") }
    var formParentPhone by remember { mutableStateOf("") }
    var formParentName by remember { mutableStateOf("") }

    fun openNewForm() {
        editingStudent = null
        formName = ""
        formNis = ""
        formRole = "SANTRI"
        formGender = "L"
        formClass = classes.firstOrNull()?.name ?: ""
        formRfid = lastScannedRfid
        formParentPhone = ""
        formParentName = ""
        showForm = true
    }

    fun openEditForm(s: StudentEntity) {
        editingStudent = s
        formName = s.name
        formNis = s.nis
        formRole = s.role
        formGender = s.gender
        formClass = s.className
        formRfid = s.rfidUid
        formParentPhone = s.parentPhone
        formParentName = s.parentName
        showForm = true
    }

    val filteredStudents = remember(students, searchQuery, selectedClassFilter) {
        students.filter { s ->
            val matchQuery = searchQuery.isBlank() || s.name.contains(searchQuery, ignoreCase = true) || s.nis.contains(searchQuery, ignoreCase = true) || s.rfidUid.contains(searchQuery, ignoreCase = true)
            val matchClass = selectedClassFilter.isBlank() || s.className == selectedClassFilter
            matchQuery && matchClass
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("🔍 Cari Nama / NIS / UID RFID...", fontSize = 11.5.sp, color = Color(0xFF64748B)) },
                    modifier = Modifier.weight(1.5f).height(46.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color(0xFFE2E8F0),
                        focusedContainerColor = Color(0xFF1E293B),
                        unfocusedContainerColor = Color(0xFF1E293B),
                        focusedBorderColor = Color(0xFF38BDF8),
                        unfocusedBorderColor = Color(0xFF334155)
                    ),
                    singleLine = true
                )

                if (classes.isNotEmpty()) {
                    Surface(
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFF334155)),
                        modifier = Modifier.height(46.dp)
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Kelas: ", fontSize = 11.sp, color = Color(0xFF94A3B8))
                            Text(
                                text = if (selectedClassFilter.isBlank()) "Semua" else selectedClassFilter,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF38BDF8),
                                modifier = Modifier.clickable {
                                    val classNames = listOf("") + classes.map { it.name }
                                    val curIdx = classNames.indexOf(selectedClassFilter)
                                    val nextIdx = (curIdx + 1) % classNames.size
                                    selectedClassFilter = classNames[nextIdx]
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = { openNewForm() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("+ Tambah $term", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Form Editor (Jika Aktif)
        if (showForm) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                border = BorderStroke(1.5.dp, Color(0xFF0284C7))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (editingStudent != null) "✏️ Edit Data $term: ${editingStudent?.name}" else "✨ Tambah Data $term Baru",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = formName,
                            onValueChange = { formName = it },
                            label = { Text("Nama Lengkap *", fontSize = 11.sp) },
                            modifier = Modifier.weight(1.5f).height(50.dp),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = formNis,
                            onValueChange = { formNis = it },
                            label = { Text("NIS / Nomor Induk", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f).height(50.dp),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = formClass,
                            onValueChange = { formClass = it },
                            label = { Text("Kelas (contoh: 7A, Tahfidz 1)", fontSize = 11.sp) },
                            modifier = Modifier.weight(1.2f).height(50.dp),
                            singleLine = true
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = formRfid,
                            onValueChange = { formRfid = it },
                            label = { Text("UID Kartu RFID (10 digit)", fontSize = 11.sp) },
                            modifier = Modifier.weight(1.5f).height(50.dp),
                            singleLine = true
                        )
                        Button(
                            onClick = { if (lastScannedRfid.isNotBlank()) formRfid = lastScannedRfid },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(46.dp)
                        ) {
                            Text("⚡ Scan Terakhir: ${if (lastScannedRfid.isBlank()) "(Belum ada)" else lastScannedRfid}", fontSize = 11.sp)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = formParentPhone,
                            onValueChange = { formParentPhone = it },
                            label = { Text("No. WhatsApp Orang Tua (08...)", fontSize = 11.sp) },
                            modifier = Modifier.weight(1.2f).height(50.dp),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = formParentName,
                            onValueChange = { formParentName = it },
                            label = { Text("Nama Orang Tua / Wali", fontSize = 11.sp) },
                            modifier = Modifier.weight(1.2f).height(50.dp),
                            singleLine = true
                        )
                        // Gender Toggle
                        Button(
                            onClick = { formGender = if (formGender == "L") "P" else "L" },
                            colors = ButtonDefaults.buttonColors(containerColor = if (formGender == "L") Color(0xFF0284C7) else Color(0xFFEC4899)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(46.dp).weight(0.8f)
                        ) {
                            Text(if (formGender == "L") "👦 Laki-laki" else "👧 Perempuan", fontSize = 11.sp)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { showForm = false }) {
                            Text("Batal", color = Color(0xFF94A3B8), fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (formName.isNotBlank()) {
                                    val entity = StudentEntity(
                                        id = editingStudent?.id ?: 0L,
                                        nis = formNis.trim(),
                                        name = formName.trim(),
                                        role = formRole,
                                        gender = formGender,
                                        className = formClass.trim(),
                                        rfidUid = formRfid.trim(),
                                        parentPhone = formParentPhone.trim(),
                                        parentName = formParentName.trim(),
                                        isActive = true
                                    )
                                    if (editingStudent != null) {
                                        onUpdateStudent(entity)
                                    } else {
                                        onAddStudent(entity)
                                    }
                                    showForm = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("💾 Simpan $term", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Students Table / List
        if (filteredStudents.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color(0xFF1E293B), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("Belum ada data $term. Silakan klik tombol '+ Tambah $term' di atas.", fontSize = 12.sp, color = Color(0xFF94A3B8))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filteredStudents, key = { it.id }) { s ->
                    StudentRowCard(
                        student = s,
                        onEdit = { openEditForm(s) },
                        onDelete = { onDeleteStudent(s.id) }
                    )
                }
            }
        }
    }
}

/** ROW CARD SANTRI */
@Composable
private fun StudentRowCard(
    student: StudentEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF1E293B),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(if (student.gender == "P") Color(0xFFBE185D) else Color(0xFF0369A1)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (student.gender == "P") "👧" else "👦", fontSize = 18.sp)
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(student.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF8FAFC))
                        Surface(color = Color(0xFF064E3B), shape = RoundedCornerShape(4.dp)) {
                            Text(student.className.ifBlank { "Tanpa Kelas" }, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF34D399), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                        if (student.nis.isNotBlank()) {
                            Text("NIS: ${student.nis}", fontSize = 11.sp, color = Color(0xFF94A3B8))
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (student.rfidUid.isNotBlank()) "UID: ${student.rfidUid}" else "UID: Belum Ada",
                            fontSize = 10.5.sp,
                            fontFamily = FontFamily.Monospace,
                            color = if (student.rfidUid.isNotBlank()) Color(0xFF38BDF8) else Color(0xFFEF4444)
                        )
                        if (student.parentPhone.isNotBlank()) {
                            Text("WA: ${student.parentPhone}", fontSize = 10.5.sp, color = Color(0xFF10B981))
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFF0F172A))
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0x33EF4444))
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

/** TAB 2: DATA KELAS & WALI (CRUD LENGKAP) */
@Composable
private fun TabClassesContent(
    classes: List<SchoolClassEntity>,
    onAddClass: (SchoolClassEntity) -> Unit,
    onUpdateClass: (SchoolClassEntity) -> Unit,
    onDeleteClass: (Long) -> Unit
) {
    var showClassForm by remember { mutableStateOf(false) }
    var editingClass by remember { mutableStateOf<SchoolClassEntity?>(null) }

    var formClassName by remember { mutableStateOf("") }
    var formAcademicYear by remember { mutableStateOf("2026/2027") }
    var formTeacher by remember { mutableStateOf("") }
    var formTeacherPhone by remember { mutableStateOf("") }

    fun openNewClassForm() {
        editingClass = null
        formClassName = ""
        formAcademicYear = "2026/2027"
        formTeacher = ""
        formTeacherPhone = ""
        showClassForm = true
    }

    fun openEditClassForm(c: SchoolClassEntity) {
        editingClass = c
        formClassName = c.name
        formAcademicYear = c.academicYear
        formTeacher = c.homeroomTeacher
        formTeacherPhone = c.homeroomPhone
        showClassForm = true
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Daftar Kelas & Wali Pengajar (${classes.size} Kelas)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF1F5F9))
            Button(
                onClick = { openNewClassForm() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("+ Tambah Kelas", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (showClassForm) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                border = BorderStroke(1.5.dp, Color(0xFF0284C7))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (editingClass != null) "✏️ Edit Kelas: ${editingClass?.name}" else "✨ Tambah Kelas Baru",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = formClassName,
                            onValueChange = { formClassName = it },
                            label = { Text("Nama Kelas * (contoh: 7A, Tahfidz 1)", fontSize = 11.sp) },
                            modifier = Modifier.weight(1.5f).height(50.dp),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = formAcademicYear,
                            onValueChange = { formAcademicYear = it },
                            label = { Text("Tahun Ajaran", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f).height(50.dp),
                            singleLine = true
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = formTeacher,
                            onValueChange = { formTeacher = it },
                            label = { Text("Wali Kelas / Ustadz Pembimbing", fontSize = 11.sp) },
                            modifier = Modifier.weight(1.5f).height(50.dp),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = formTeacherPhone,
                            onValueChange = { formTeacherPhone = it },
                            label = { Text("No. HP / WhatsApp Wali", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f).height(50.dp),
                            singleLine = true
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showClassForm = false }) {
                            Text("Batal", color = Color(0xFF94A3B8), fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (formClassName.isNotBlank()) {
                                    val item = SchoolClassEntity(
                                        id = editingClass?.id ?: 0L,
                                        name = formClassName.trim(),
                                        academicYear = formAcademicYear.trim(),
                                        homeroomTeacher = formTeacher.trim(),
                                        homeroomPhone = formTeacherPhone.trim()
                                    )
                                    if (editingClass != null) {
                                        onUpdateClass(item)
                                    } else {
                                        onAddClass(item)
                                    }
                                    showClassForm = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("💾 Simpan Kelas", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (classes.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color(0xFF1E293B), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("Belum ada data kelas. Silakan klik tombol '+ Tambah Kelas' di atas.", fontSize = 12.sp, color = Color(0xFF94A3B8))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(classes, key = { it.id }) { c ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(c.name, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF8FAFC))
                                    Surface(color = Color(0xFF0F172A), shape = RoundedCornerShape(4.dp)) {
                                        Text(c.academicYear, fontSize = 10.5.sp, color = Color(0xFF38BDF8), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                                Text("Wali Kelas: ${c.homeroomTeacher.ifBlank { "-" }} ${if (c.homeroomPhone.isNotBlank()) "(${c.homeroomPhone})" else ""}", fontSize = 11.5.sp, color = Color(0xFF94A3B8))
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(
                                    onClick = { openEditClassForm(c) },
                                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFF0F172A))
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = { onDeleteClass(c.id) },
                                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0x33EF4444))
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** TAB 3: ATURAN & JAM PRESENSI */
@Composable
private fun TabConfigContent(
    config: AttendanceConfigEntity,
    term: String,
    onSaveConfig: (AttendanceConfigEntity) -> Unit
) {
    var inStart by remember(config) { mutableStateOf(config.checkInStart) }
    var inEnd by remember(config) { mutableStateOf(config.checkInEnd) }
    var lateTol by remember(config) { mutableStateOf(config.lateToleranceMinutes.toString()) }
    var outStart by remember(config) { mutableStateOf(config.checkOutStart) }
    var outEnd by remember(config) { mutableStateOf(config.checkOutEnd) }
    var ttsEnabled by remember(config) { mutableStateOf(config.ttsVoiceEnabled) }
    var waEnabled by remember(config) { mutableStateOf(config.waNotifyEnabled) }
    var waTemplate by remember(config) { mutableStateOf(config.waTemplate) }
    var instTerm by remember(config) { mutableStateOf(config.institutionTerm) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            border = BorderStroke(1.dp, Color(0xFF334155))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("⏱️ Aturan Jam Masuk & Pulang", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = inStart,
                        onValueChange = { inStart = it },
                        label = { Text("Jam Masuk Mulai (HH:mm)", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f).height(50.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = inEnd,
                        onValueChange = { inEnd = it },
                        label = { Text("Batas Tepat Waktu (HH:mm)", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f).height(50.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = lateTol,
                        onValueChange = { lateTol = it },
                        label = { Text("Toleransi Terlambat (menit)", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f).height(50.dp),
                        singleLine = true
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = outStart,
                        onValueChange = { outStart = it },
                        label = { Text("Jam Pulang Mulai (HH:mm)", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f).height(50.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = outEnd,
                        onValueChange = { outEnd = it },
                        label = { Text("Jam Pulang Selesai (HH:mm)", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f).height(50.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = instTerm,
                        onValueChange = { instTerm = it },
                        label = { Text("Sebutan (SANTRI/MURID)", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f).height(50.dp),
                        singleLine = true
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            border = BorderStroke(1.dp, Color(0xFF334155))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("🔊 Notifikasi Suara TTS & WhatsApp Gateway", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Suara Suara Manusia Natural (TTS Indonesia)", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF1F5F9))
                        Text("Menyebutkan nama dan status kehadiran dengan aksen Indonesia natural saat tap RFID", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    }
                    Switch(
                        checked = ttsEnabled,
                        onCheckedChange = { ttsEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF10B981), checkedTrackColor = Color(0xFF064E3B))
                    )
                }

                Divider(color = Color(0xFF334155))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Kirim Notifikasi WhatsApp Otomatis ke Orang Tua (Fonnte)", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF1F5F9))
                        Text("Kirim pesan otomatis ke WA orang tua/wali saat siswa tap RFID masuk atau pulang", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    }
                    Switch(
                        checked = waEnabled,
                        onCheckedChange = { waEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF10B981), checkedTrackColor = Color(0xFF064E3B))
                    )
                }
            }
        }

        Button(
            onClick = {
                val updated = config.copy(
                    checkInStart = inStart.trim(),
                    checkInEnd = inEnd.trim(),
                    lateToleranceMinutes = lateTol.toIntOrNull() ?: 15,
                    checkOutStart = outStart.trim(),
                    checkOutEnd = outEnd.trim(),
                    ttsVoiceEnabled = ttsEnabled,
                    waNotifyEnabled = waEnabled,
                    waTemplate = waTemplate.trim(),
                    institutionTerm = instTerm.trim().uppercase()
                )
                onSaveConfig(updated)
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().height(44.dp)
        ) {
            Text("💾 Simpan Perubahan Aturan Presensi", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

/** TAB 4: WEB REMOTE & QR CODE */
@Composable
private fun TabWebRemoteContent(
    serverUrl: String,
    qrBitmap: ImageBitmap?,
    lastScannedRfid: String
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            border = BorderStroke(1.5.dp, Color(0xFF0284C7)),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("📱 Buka Web Remote Presensi", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text(
                    "Scan QR Code menggunakan kamera HP atau buka tautan di browser laptop Anda",
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Box(
                    modifier = Modifier.size(160.dp).clip(RoundedCornerShape(12.dp)).background(Color.White).padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (qrBitmap != null) {
                        Image(bitmap = qrBitmap, contentDescription = null, modifier = Modifier.fillMaxSize())
                    } else {
                        Icon(Icons.Default.QrCode2, contentDescription = null, tint = Color.Black, modifier = Modifier.size(100.dp))
                    }
                }

                Surface(
                    color = Color(0xFF0F172A),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFF0284C7))
                ) {
                    Text(
                        text = "$serverUrl/#presensi",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8),
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                if (lastScannedRfid.isNotBlank()) {
                    Text("Kartu RFID Terakhir Ditempel: $lastScannedRfid", fontSize = 11.5.sp, color = Color(0xFF34D399), fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

/** ROW RIWAYAT PRESENSI */
@Composable
private fun AttendanceRecordRow(record: AttendanceRecordEntity) {
    val (statusBg, statusFg, statusLabel) = when (record.status) {
        "HADIR" -> Triple(Color(0xFF064E3B), Color(0xFF34D399), "✓ TEPAT WAKTU")
        "TERLAMBAT" -> Triple(Color(0xFF78350F), Color(0xFFFBBF24), "⚠️ TERLAMBAT")
        "PULANG" -> Triple(Color(0xFF0C4A6E), Color(0xFF38BDF8), "🏠 PULANG")
        else -> Triple(Color(0xFF7F1D1D), Color(0xFFF87171), record.status)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF0F172A),
        border = BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(record.time.substringBeforeLast(":"), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF1F5F9), fontFamily = FontFamily.Monospace)
                Column {
                    Text(record.name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF8FAFC))
                    Text(record.className, fontSize = 10.5.sp, color = Color(0xFF94A3B8))
                }
            }

            Surface(shape = RoundedCornerShape(4.dp), color = statusBg) {
                Text(statusLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = statusFg, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
            }
        }
    }
}

/** STAT BOX KECIL */
@Composable
private fun AttendanceStatBox(title: String, count: Int, color: Color, icon: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF1E293B),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color, letterSpacing = 0.5.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(icon, fontSize = 13.sp)
                Text(count.toString(), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF8FAFC))
            }
        }
    }
}
