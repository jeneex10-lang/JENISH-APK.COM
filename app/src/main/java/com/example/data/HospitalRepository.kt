package com.example.data

import kotlinx.coroutines.flow.Flow

class HospitalRepository(private val dao: HospitalDao) {

    val beds: Flow<List<HospitalBedEntity>> = dao.observeAllBeds()
    val opdTokens: Flow<List<OpdTokenEntity>> = dao.observeAllOpdTokens()
    val bloodInventory: Flow<List<BloodUnitEntity>> = dao.observeBloodInventory()
    val triageRecords: Flow<List<TriageRecordEntity>> = dao.observeRecentTriageRecords()

    suspend fun ensureSeedData() {
        val now = System.currentTimeMillis()
        if (dao.getBedCount() == 0) {
            dao.insertBeds(
                listOf(
                    HospitalBedEntity(1, "ICU-01", "Emergency ICU", "CRITICAL", "Rameshbhai Patel", 64, "Acute Hypoxia & Arrhythmia", 9, 8, now - 7_200_000),
                    HospitalBedEntity(2, "ICU-02", "Emergency ICU", "OCCUPIED", "Meenaben Shah", 52, "Post-Op Cardiac Observation", 5, 4, now - 14_400_000),
                    HospitalBedEntity(3, "ICU-03", "Emergency ICU", "AVAILABLE"),
                    HospitalBedEntity(4, "ICU-04", "Emergency ICU", "AVAILABLE"),
                    HospitalBedEntity(5, "CAR-01", "Cardiology", "OCCUPIED", "Harshadbhai Desai", 58, "Hypertensive Crisis", 4, 2, now - 18_000_000),
                    HospitalBedEntity(6, "CAR-02", "Cardiology", "AVAILABLE"),
                    HospitalBedEntity(7, "CAR-03", "Cardiology", "SANITIZING"),
                    HospitalBedEntity(8, "CAR-04", "Cardiology", "AVAILABLE"),
                    HospitalBedEntity(9, "PED-01", "Pediatrics", "OCCUPIED", "Aarav Mehta", 7, "High Viral Fever", 3, 0, now - 9_600_000),
                    HospitalBedEntity(10, "PED-02", "Pediatrics", "AVAILABLE"),
                    HospitalBedEntity(11, "PED-03", "Pediatrics", "AVAILABLE"),
                    HospitalBedEntity(12, "PED-04", "Pediatrics", "AVAILABLE"),
                    HospitalBedEntity(13, "GEN-01", "General Ward", "OCCUPIED", "Kiranben Joshi", 39, "Dengue Recovery", 2, 0, now - 25_200_000),
                    HospitalBedEntity(14, "GEN-02", "General Ward", "OCCUPIED", "Sureshbhai Solanki", 46, "Orthopedic Fracture", 1, 0, now - 32_000_000),
                    HospitalBedEntity(15, "GEN-03", "General Ward", "AVAILABLE"),
                    HospitalBedEntity(16, "GEN-04", "General Ward", "AVAILABLE")
                )
            )
        }
        if (dao.getOpdTokenCount() == 0) {
            dao.insertOpdTokens(
                listOf(
                    OpdTokenEntity(
                        tokenCode = "E-101",
                        patientName = "Devendra Parmar",
                        age = 61,
                        department = "Cardiology",
                        doctorName = "Dr. Nisha Patel",
                        priority = "EMERGENCY",
                        symptoms = "Chest tightness & dizziness",
                        news2Score = 6,
                        status = "IN_CONSULTATION",
                        createdAt = now - 1_500_000
                    ),
                    OpdTokenEntity(
                        tokenCode = "S-201",
                        patientName = "Savita Ben Trivedi",
                        age = 71,
                        department = "General Medicine",
                        doctorName = "Dr. Rajesh Mehta",
                        priority = "SENIOR",
                        symptoms = "Persistent cough & fatigue",
                        news2Score = 3,
                        status = "WAITING",
                        createdAt = now - 1_200_000
                    ),
                    OpdTokenEntity(
                        tokenCode = "G-301",
                        patientName = "Yash Prajapati",
                        age = 19,
                        department = "Orthopedics",
                        doctorName = "Dr. Vikram Gohil",
                        priority = "STANDARD",
                        symptoms = "Sports ankle sprain",
                        news2Score = 0,
                        status = "WAITING",
                        createdAt = now - 900_000
                    ),
                    OpdTokenEntity(
                        tokenCode = "G-302",
                        patientName = "Diya Chauhan",
                        age = 9,
                        department = "Pediatrics",
                        doctorName = "Dr. Ananya Shah",
                        priority = "STANDARD",
                        symptoms = "Mild fever & earache",
                        news2Score = 2,
                        status = "WAITING",
                        createdAt = now - 600_000
                    )
                )
            )
        }
        if (dao.getBloodInventoryCount() == 0) {
            dao.insertBloodUnits(
                listOf(
                    BloodUnitEntity("O+", 18, 6, now),
                    BloodUnitEntity("O-", 4, 5, now),
                    BloodUnitEntity("A+", 14, 5, now),
                    BloodUnitEntity("A-", 6, 4, now),
                    BloodUnitEntity("B+", 21, 6, now),
                    BloodUnitEntity("B-", 3, 4, now),
                    BloodUnitEntity("AB+", 9, 4, now),
                    BloodUnitEntity("AB-", 2, 3, now)
                )
            )
        }
        if (dao.getTriageCount() == 0) {
            dao.insertTriageRecords(
                listOf(
                    TriageRecordEntity(
                        patientName = "Rameshbhai Patel",
                        age = 64,
                        heartRate = 128,
                        spo2 = 89,
                        temperatureC = 38.6f,
                        systolicBp = 94,
                        respRate = 26,
                        consciousness = "CONFUSION",
                        totalScore = 13,
                        riskLevel = "CRITICAL",
                        recommendedWard = "Emergency ICU",
                        recordedAt = now - 7_200_000
                    ),
                    TriageRecordEntity(
                        patientName = "Aarav Mehta",
                        age = 7,
                        heartRate = 104,
                        spo2 = 96,
                        temperatureC = 38.4f,
                        systolicBp = 112,
                        respRate = 20,
                        consciousness = "ALERT",
                        totalScore = 2,
                        riskLevel = "LOW",
                        recommendedWard = "Pediatrics",
                        recordedAt = now - 9_600_000
                    )
                )
            )
        }
    }

    suspend fun admitPatientToBed(
        bed: HospitalBedEntity,
        patientName: String,
        age: Int,
        condition: String,
        news2Score: Int
    ) {
        val status = if (news2Score >= 7) "CRITICAL" else "OCCUPIED"
        val oxygenLpm = when {
            news2Score >= 7 -> 8
            news2Score >= 5 -> 4
            bed.wardName == "Emergency ICU" -> 4
            else -> 0
        }
        dao.updateBed(
            bed.copy(
                status = status,
                patientName = patientName.trim(),
                patientAge = age,
                conditionSummary = condition.trim(),
                news2Score = news2Score,
                oxygenFlowLpm = oxygenLpm,
                admittedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun admitToRecommendedWard(
        preferredWard: String,
        patientName: String,
        age: Int,
        condition: String,
        news2Score: Int
    ): HospitalBedEntity? {
        val bed = dao.findFirstAvailableBedInWard(preferredWard) ?: dao.findAnyAvailableBed()
        if (bed != null) {
            admitPatientToBed(bed, patientName, age, condition, news2Score)
        }
        return bed
    }

    suspend fun dischargeBed(bed: HospitalBedEntity) {
        dao.updateBed(
            bed.copy(
                status = "SANITIZING",
                patientName = "",
                patientAge = 0,
                conditionSummary = "",
                news2Score = 0,
                oxygenFlowLpm = 0,
                admittedAt = 0L
            )
        )
    }

    suspend fun markBedReady(bed: HospitalBedEntity) {
        dao.updateBed(
            bed.copy(
                status = "AVAILABLE",
                patientName = "",
                patientAge = 0,
                conditionSummary = "",
                news2Score = 0,
                oxygenFlowLpm = 0,
                admittedAt = 0L
            )
        )
    }

    suspend fun issueOpdToken(
        patientName: String,
        age: Int,
        department: String,
        doctorName: String,
        priority: String,
        symptoms: String,
        news2Score: Int = 0
    ): String {
        val count = dao.getOpdTokenCount() + 1
        val prefix = when (priority) {
            "EMERGENCY" -> "E"
            "SENIOR" -> "S"
            else -> "G"
        }
        val code = "$prefix-${100 + count}"
        dao.insertOpdToken(
            OpdTokenEntity(
                tokenCode = code,
                patientName = patientName.trim(),
                age = age,
                department = department,
                doctorName = doctorName,
                priority = priority,
                symptoms = symptoms.trim(),
                news2Score = news2Score,
                status = "WAITING",
                createdAt = System.currentTimeMillis()
            )
        )
        return code
    }

    suspend fun updateOpdTokenStatus(token: OpdTokenEntity, newStatus: String) {
        dao.updateOpdToken(token.copy(status = newStatus))
    }

    suspend fun adjustBloodUnits(unit: BloodUnitEntity, delta: Int) {
        val updated = (unit.unitsAvailable + delta).coerceIn(0, 99)
        dao.updateBloodUnit(
            unit.copy(
                unitsAvailable = updated,
                lastUpdatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveTriageRecord(record: TriageRecordEntity) {
        dao.insertTriageRecord(record)
    }
}
