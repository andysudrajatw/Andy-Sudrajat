package com.example.data.local

import androidx.room.*
import com.example.data.model.Student
import com.example.data.model.CounselingLog
import com.example.data.model.ViolationRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    // --- SISWA (STUDENTS) ---
    @Query("SELECT * FROM students ORDER BY name ASC")
    fun getAllStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE nis = :nis LIMIT 1")
    suspend fun getStudentByNis(nis: String): Student?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudents(students: List<Student>)

    @Query("UPDATE students SET behaviorPoints = :points WHERE nis = :nis")
    suspend fun updateStudentPoints(nis: String, points: Int)

    @Delete
    suspend fun deleteStudent(student: Student)

    // --- LOG BIMBINGAN (COUNSELING LOGS) ---
    @Query("SELECT * FROM counseling_logs ORDER BY date DESC")
    fun getAllCounselingLogs(): Flow<List<CounselingLog>>

    @Query("SELECT * FROM counseling_logs WHERE studentNis = :nis ORDER BY date DESC")
    fun getLogsForStudent(nis: String): Flow<List<CounselingLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCounselingLog(log: CounselingLog)

    @Query("DELETE FROM counseling_logs WHERE id = :id")
    suspend fun deleteCounselingLog(id: Int)

    // --- REKOR PELANGGARAN (VIOLATIONS) ---
    @Query("SELECT * FROM violation_records ORDER BY date DESC")
    fun getAllViolationRecords(): Flow<List<ViolationRecord>>

    @Query("SELECT * FROM violation_records WHERE studentNis = :nis ORDER BY date DESC")
    fun getViolationsForStudent(nis: String): Flow<List<ViolationRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertViolationRecord(record: ViolationRecord)

    @Query("DELETE FROM violation_records WHERE id = :id")
    suspend fun deleteViolationRecord(id: Int)
}
