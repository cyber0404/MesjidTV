package com.cyber004.masjidkutv.data.model

data class AttendancePopupData(
    val studentId: Long = 0,
    val nis: String = "",
    val name: String = "",
    val className: String = "",
    val role: String = "SANTRI",
    val photoPath: String = "",
    val time: String = "",
    val date: String = "",
    val status: String = "HADIR", // HADIR, TERLAMBAT, PULANG, UNREGISTERED
    val statusLabel: String = "HADIR TEPAT WAKTU",
    val isSuccess: Boolean = true,
    val rfidUid: String = "",
    val waSent: Boolean = false,
    val message: String = ""
)
