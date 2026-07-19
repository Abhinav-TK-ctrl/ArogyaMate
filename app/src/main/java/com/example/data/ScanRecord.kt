package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_records")
data class ScanRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val symptoms: String,
    val severity: String, // "GREEN" | "YELLOW" | "RED"
    val analysisResult: String,
    val imagePath: String? = null // Local file path to the stored image in private filesDir
)
