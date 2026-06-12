package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "violation_records")
data class ViolationRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentNis: String,
    val studentName: String,
    val studentClass: String,
    val date: Long = System.currentTimeMillis(),
    val violationName: String,
    val pointsAdded: Int,
    val reporter: String,
    val notes: String = ""
)
