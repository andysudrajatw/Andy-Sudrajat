package com.example.data.repository

import com.example.data.local.StudentDao
import com.example.data.model.Student
import com.example.data.model.CounselingLog
import com.example.data.model.ViolationRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class BKRepository(private val studentDao: StudentDao) {

    val allStudents: Flow<List<Student>> = studentDao.getAllStudents()
    val allCounselingLogs: Flow<List<CounselingLog>> = studentDao.getAllCounselingLogs()
    val allViolationRecords: Flow<List<ViolationRecord>> = studentDao.getAllViolationRecords()

    suspend fun insertStudent(student: Student) {
        studentDao.insertStudent(student)
    }

    suspend fun getStudentByNis(nis: String): Student? {
        return studentDao.getStudentByNis(nis)
    }

    suspend fun deleteStudent(student: Student) {
        studentDao.deleteStudent(student)
    }

    // Insert counseling log
    suspend fun insertCounselingLog(log: CounselingLog) {
        studentDao.insertCounselingLog(log)
    }

    // Delete counseling log
    suspend fun deleteCounselingLog(id: Int) {
        studentDao.deleteCounselingLog(id)
    }

    // Insert a violation and update student points
    suspend fun addViolation(record: ViolationRecord) {
        studentDao.insertViolationRecord(record)
        val student = studentDao.getStudentByNis(record.studentNis)
        if (student != null) {
            val newPoints = student.behaviorPoints + record.pointsAdded
            studentDao.updateStudentPoints(record.studentNis, newPoints)
        }
    }

    // Delete a violation and roll back points
    suspend fun deleteViolation(record: ViolationRecord) {
        studentDao.deleteViolationRecord(record.id)
        val student = studentDao.getStudentByNis(record.studentNis)
        if (student != null) {
            val newPoints = (student.behaviorPoints - record.pointsAdded).coerceAtLeast(0)
            studentDao.updateStudentPoints(record.studentNis, newPoints)
        }
    }

    // Seed data if empty
    suspend fun seedIfEmpty() {
        val existing = studentDao.getAllStudents().first()
        if (existing.isNotEmpty()) return

        // Populate realistic students
        val sampleStudents = listOf(
            Student("24001", "Lalu Ahmad Nuruddin", "X RPL 1", "Rekayasa Perangkat Lunak", "Laki-laki", "Lalu Wirasentana", "081234567801", 15),
            Student("24002", "Baiq Rina Anggraini", "X RPL 1", "Rekayasa Perangkat Lunak", "Perempuan", "Baiq Herlina", "081234567802", 0),
            Student("24003", "Ni Putu Ayu Pradnya", "X DPIB 2", "Desain Pemodelan dan Informasi Bangunan", "Perempuan", "I Gede Sukarja", "081234567803", 5),
            Student("23015", "Muhammad Farhan Syah", "XI TKRO 1", "Teknik Kendaraan Ringan Otomotif", "Laki-laki", "Syarifuddin", "082345678912", 40),
            Student("23016", "Deni Saputra", "XI TKRO 2", "Teknik Kendaraan Ringan Otomotif", "Laki-laki", "Dahlan", "082345678923", 0),
            Student("23080", "Siti Aisah Amelia", "XI ML 1", "Multimedia (DKV)", "Perempuan", "Samsul Hadi", "081907654321", 10),
            Student("22005", "Gede Ariasta Putera", "XII TBSM 1", "Teknik Bisnis Sepeda Motor", "Laki-laki", "I Wayan Sugiarta", "087865432109", 75),
            Student("22044", "Lalu Muhammad Ziad", "XII RPL 2", "Rekayasa Perangkat Lunak", "Laki-laki", "H. Lalu Syukur", "081912345678", 0)
        )
        studentDao.insertStudents(sampleStudents)

        // Seed some sample logs
        val sampleLogs = listOf(
            CounselingLog(
                studentNis = "22005",
                studentName = "Gede Ariasta Putera",
                studentClass = "XII TBSM 1",
                date = System.currentTimeMillis() - 7 * 86400000, // 7 days ago
                counselorName = "Sri Wahyuni, S.Pd",
                issueCategory = "Disiplin",
                counselingType = "Individu",
                description = "Sering datang terlambat ke sekolah, terekam 5 kali terlambat dalam bulan ini karena begadang bermain game online hingga larut malam.",
                solution = "Siswa berjanji untuk mengatur alarm tidur maksimal jam 22.00 WITA. Orang tua dihubungi untuk memantau jam istirahat anak di rumah.",
                status = "Pemantauan"
            ),
            CounselingLog(
                studentNis = "23015",
                studentName = "Muhammad Farhan Syah",
                studentClass = "XI TKRO 1",
                date = System.currentTimeMillis() - 3 * 86400000, // 3 days ago
                counselorName = "H. Supriyadi, S.Pd, M.Pd",
                issueCategory = "Belajar",
                counselingType = "Individu",
                description = "Nilai draf kelayakan PKL menurun drastis, jarang mengerjakan tugas gambar teknik di bengkel.",
                solution = "Membantu mengidentifikasi kesulitan praktik gambar teknik. Disediakan waktu ekstra pendampingan bersama instruktur bengkel TKRO.",
                status = "Selesai"
            ),
            CounselingLog(
                studentNis = "24003",
                studentName = "Ni Putu Ayu Pradnya",
                studentClass = "X DPIB 2",
                date = System.currentTimeMillis() - 10 * 86400000,
                counselorName = "Sri Wahyuni, S.Pd",
                issueCategory = "Sosial",
                counselingType = "Individu",
                description = "Siswa merasa kurang percaya diri berinteraksi dengan teman sekelas karena baru pindah dari Denpasar.",
                solution = "Memotivasi untuk bergabung dalam kepengurusan kelas dan ekstrakurikuler majalah dinding untuk memfasilitasi integrasi sosial.",
                status = "Selesai"
            )
        )
        for (log in sampleLogs) {
            studentDao.insertCounselingLog(log)
        }

        // Seed some sample violations
        val sampleViolations = listOf(
            ViolationRecord(
                studentNis = "22005",
                studentName = "Gede Ariasta Putera",
                studentClass = "XII TBSM 1",
                date = System.currentTimeMillis() - 8 * 86400000,
                violationName = "Sering terlambat masuk sekolah (5x)",
                pointsAdded = 25,
                reporter = "Sri Wahyuni, S.Pd (Guru BK)",
                notes = "Siswa datang terlambat > 15 menit."
            ),
            ViolationRecord(
                studentNis = "22005",
                studentName = "Gede Ariasta Putera",
                studentClass = "XII TBSM 1",
                date = System.currentTimeMillis() - 2 * 86400000,
                violationName = "Membawa & menghisap rokok di lingkungan sekolah",
                pointsAdded = 50,
                reporter = "H. Supriyadi, S.Pd, M.Pd (Guru BK)",
                notes = "Ditemukan merokok di belakang bengkel TBSM saat jam istirahat pertama."
            ),
            ViolationRecord(
                studentNis = "23015",
                studentName = "Muhammad Farhan Syah",
                studentClass = "XI TKRO 1",
                date = System.currentTimeMillis() - 5 * 86400000,
                violationName = "Bolos jam mata pelajaran ke-3 s/d 5",
                pointsAdded = 20,
                reporter = "Indra Gunawan, S.Pd (Wali Kelas/BK)",
                notes = "Meninggalkan area kelas lewat celah pagar timur sekolah."
            ),
            ViolationRecord(
                studentNis = "23015",
                studentName = "Muhammad Farhan Syah",
                studentClass = "XI TKRO 1",
                date = System.currentTimeMillis() - 12 * 86400000,
                violationName = "Atribut seragam tidak lengkap (tidak memakai dasi/sabuk)",
                pointsAdded = 20,
                reporter = "Sri Wahyuni, S.Pd (Guru BK)",
                notes = "Upacara bendera hari Senin."
            ),
            ViolationRecord(
                studentNis = "24001",
                studentName = "Lalu Ahmad Nuruddin",
                studentClass = "X RPL 1",
                date = System.currentTimeMillis() - 1 * 86400000,
                violationName = "Ejekan/bullying lisan verbal ringan",
                pointsAdded = 15,
                reporter = "Sri Wahyuni, S.Pd (Guru BK)",
                notes = "Mengolok-olok marga teman sekelas, diselesaikan damai di ruang BK."
            ),
            ViolationRecord(
                studentNis = "24003",
                studentName = "Ni Putu Ayu Pradnya",
                studentClass = "X DPIB 2",
                date = System.currentTimeMillis() - 4 * 86400000,
                violationName = "Terlambat masuk kelas setelah istirahat",
                pointsAdded = 5,
                reporter = "Sri Wahyuni, S.Pd (Guru BK)",
                notes = "Terlambat 10 menit tanpa keterangan logis."
            )
        )
        for (vr in sampleViolations) {
            studentDao.insertViolationRecord(vr)
        }
    }
}
