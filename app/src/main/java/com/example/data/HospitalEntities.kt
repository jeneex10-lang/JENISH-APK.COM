package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hospital_beds")
data class HospitalBedEntity(
    @PrimaryKey val id: Int,
    val bedCode: String,
    val wardName: String,
    val status: String, // AVAILABLE, OCCUPIED, CRITICAL, SANITIZING
    val patientName: String = "",
    val patientAge: Int = 0,
    val conditionSummary: String = "",
    val news2Score: Int = 0,
    val oxygenFlowLpm: Int = 0,
    val admittedAt: Long = 0L
)

@Entity(tableName = "opd_tokens")
data class OpdTokenEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tokenCode: String,
    val patientName: String,
    val age: Int,
    val department: String,
    val doctorName: String,
    val priority: String, // EMERGENCY, SENIOR, STANDARD
    val symptoms: String,
    val news2Score: Int = 0,
    val status: String = "WAITING", // WAITING, IN_CONSULTATION, COMPLETED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "blood_inventory")
data class BloodUnitEntity(
    @PrimaryKey val bloodGroup: String,
    val unitsAvailable: Int,
    val minThreshold: Int = 5,
    val lastUpdatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "triage_records")
data class TriageRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientName: String,
    val age: Int,
    val heartRate: Int,
    val spo2: Int,
    val temperatureC: Float,
    val systolicBp: Int,
    val respRate: Int,
    val consciousness: String,
    val totalScore: Int,
    val riskLevel: String,
    val recommendedWard: String,
    val recordedAt: Long = System.currentTimeMillis()
)
