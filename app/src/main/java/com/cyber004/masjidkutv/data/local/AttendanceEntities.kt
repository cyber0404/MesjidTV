package com.cyber004.masjidkutv.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "attendance_students",
    indices = [
        Index(value = ["rfidUid"]),
        Index(value = ["nis"])
    ]
)
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nis: String = "",
    val name: String = "",
    val role: String = "SANTRI", // SANTRI, MURID, GURU, KARYAWAN
    val gender: String = "L", // L, P
    val className: String = "",
    val rfidUid: String = "",
    val parentPhone: String = "",
    val parentName: String = "",
    val pob: String = "",
    val dob: String = "",
    val photoPath: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "attendance_classes")
data class SchoolClassEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val academicYear: String = "2026/2027",
    val homeroomTeacher: String = "",
    val homeroomPhone: String = ""
)

@Entity(
    tableName = "attendance_records",
    indices = [
        Index(value = ["studentId"]),
        Index(value = ["date"]),
        Index(value = ["rfidUid"])
    ]
)
data class AttendanceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long = 0,
    val nis: String = "",
    val name: String = "",
    val className: String = "",
    val role: String = "SANTRI",
    val date: String = "", // yyyy-MM-dd
    val time: String = "", // HH:mm:ss
    val type: String = "IN", // IN, OUT
    val status: String = "HADIR", // HADIR, TERLAMBAT, PULANG
    val rfidUid: String = "",
    val photoPath: String = "",
    val waSent: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "attendance_config")
data class AttendanceConfigEntity(
    @PrimaryKey val id: Int = 1,
    val institutionTerm: String = "SANTRI", // SANTRI, MURID, KARYAWAN
    val checkInStart: String = "05:30",
    val checkInEnd: String = "07:00",
    val lateToleranceMinutes: Int = 15,
    val checkOutStart: String = "14:00",
    val checkOutEnd: String = "17:00",
    val ttsVoiceEnabled: Boolean = true,
    val waNotifyEnabled: Boolean = false,
    val waTemplate: String = "Assalamu'alaikum Wr. Wb. Diberitahukan bahwa ananda *{nama}* ({kelas}) telah melakukan presensi *{status}* pada pukul {waktu} WIB. Terima kasih."
)
