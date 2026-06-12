package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey val nis: String,
    val name: String,
    val className: String,
    val major: String,
    val gender: String,
    val parentName: String,
    val parentPhone: String,
    val behaviorPoints: Int = 0
)
