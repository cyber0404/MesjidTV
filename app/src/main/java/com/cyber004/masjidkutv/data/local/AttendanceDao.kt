package com.cyber004.masjidkutv.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Query("SELECT * FROM attendance_students ORDER BY name ASC")
    fun getAll(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM attendance_students ORDER BY name ASC")
    suspend fun getAllSync(): List<StudentEntity>

    @Query("SELECT * FROM attendance_students WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): StudentEntity?

    @Query("SELECT * FROM attendance_students WHERE LOWER(TRIM(rfidUid)) = LOWER(TRIM(:uid)) AND isActive = 1 LIMIT 1")
    suspend fun getByRfid(uid: String): StudentEntity?

    @Query("SELECT * FROM attendance_students WHERE nis = :nis LIMIT 1")
    suspend fun getByNis(nis: String): StudentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(student: StudentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(students: List<StudentEntity>)

    @Update
    suspend fun update(student: StudentEntity)

    @Query("DELETE FROM attendance_students WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM attendance_students")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM attendance_students")
    suspend fun count(): Int
}

@Dao
interface SchoolClassDao {
    @Query("SELECT * FROM attendance_classes ORDER BY name ASC")
    fun getAll(): Flow<List<SchoolClassEntity>>

    @Query("SELECT * FROM attendance_classes ORDER BY name ASC")
    suspend fun getAllSync(): List<SchoolClassEntity>

    @Query("SELECT * FROM attendance_classes WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SchoolClassEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SchoolClassEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SchoolClassEntity>)

    @Update
    suspend fun update(item: SchoolClassEntity)

    @Query("DELETE FROM attendance_classes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM attendance_classes")
    suspend fun count(): Int
}

@Dao
interface AttendanceRecordDao {
    @Query("SELECT * FROM attendance_records ORDER BY id DESC")
    fun getAll(): Flow<List<AttendanceRecordEntity>>

    @Query("SELECT * FROM attendance_records ORDER BY id DESC")
    suspend fun getAllSync(): List<AttendanceRecordEntity>

    @Query("SELECT * FROM attendance_records ORDER BY id DESC LIMIT :limit")
    fun getRecent(limit: Int = 30): Flow<List<AttendanceRecordEntity>>

    @Query("SELECT * FROM attendance_records WHERE date = :date ORDER BY id DESC")
    fun getByDate(date: String): Flow<List<AttendanceRecordEntity>>

    @Query("SELECT * FROM attendance_records WHERE date = :date ORDER BY id DESC")
    suspend fun getByDateSync(date: String): List<AttendanceRecordEntity>

    @Query("SELECT * FROM attendance_records WHERE date = :date AND studentId = :studentId ORDER BY id DESC")
    suspend fun getByDateAndStudent(date: String, studentId: Long): List<AttendanceRecordEntity>

    @Query("SELECT * FROM attendance_records WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC, id DESC")
    suspend fun getByDateRange(startDate: String, endDate: String): List<AttendanceRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: AttendanceRecordEntity): Long

    @Query("DELETE FROM attendance_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM attendance_records WHERE date = :date")
    suspend fun deleteByDate(date: String)

    @Query("DELETE FROM attendance_records")
    suspend fun deleteAll()

    @Query("UPDATE attendance_records SET waSent = :sent WHERE id = :id")
    suspend fun updateWaSent(id: Long, sent: Boolean)

    @Query("SELECT COUNT(*) FROM attendance_records WHERE date = :date")
    suspend fun countToday(date: String): Int
}

@Dao
interface AttendanceConfigDao {
    @Query("SELECT * FROM attendance_config WHERE id = 1 LIMIT 1")
    fun getConfigFlow(): Flow<AttendanceConfigEntity?>

    @Query("SELECT * FROM attendance_config WHERE id = 1 LIMIT 1")
    suspend fun getConfigSync(): AttendanceConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(config: AttendanceConfigEntity)
}
