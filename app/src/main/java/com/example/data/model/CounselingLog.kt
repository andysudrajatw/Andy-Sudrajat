package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "counseling_logs")
data class CounselingLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentNis: String,
    val studentName: String,
    val studentClass: String,
    val date: Long = System.currentTimeMillis(),
    val counselorName: String,
    val issueCategory: String, // "Pribadi", "Sosial", "Belajar", "Karir", "Disiplin"
    val counselingType: String, // "Individu", "Kelompok", "Klasikal", "Home Visit"
    val description: String,
    val solution: String,
    val status: String // "Selesai", "Pemantauan", "Rujukan Kasus"
)
