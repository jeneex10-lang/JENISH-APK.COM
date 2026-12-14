package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BloodUnitEntity
import com.example.data.HospitalBedEntity
import com.example.data.HospitalDatabase
import com.example.data.HospitalRepository
import com.example.data.OpdTokenEntity
import com.example.data.TriageRecordEntity
import com.example.domain.ClinicalScienceEngine
import com.example.domain.News2Assessment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HospitalTab {
    COMMAND, TRIAGE, BEDS, OPD, LIFEBANK
}

data class TriageDraft(
    val patientName: String = "Nikhil Vaghela",
    val ageText: String = "42",
    val heartRate: Int = 82,
    val spo2: Int = 98,
    val temperatureC: Float = 36.9f,
    val systolicBp: Int = 122,
    val respRate: Int = 16,
    val consciousness: String = "ALERT"
) {
    val age: Int get() = ageText.toIntOrNull()?.coerceIn(1, 120) ?: 35
    val assessment: News2Assessment
        get() = ClinicalScienceEngine.calculateNews2(
            respRate = respRate,
            spo2 = spo2,
            systolicBp = systolicBp,
            heartRate = heartRate,
            temperatureC = temperatureC,
            consciousness = consciousness,
            age = age
        )
}

data class HospitalUiState(
    val activeTab: HospitalTab = HospitalTab.COMMAND,
    val language: AppLanguage = AppLanguage.EN,
    val isDarkTheme: Boolean = false,
    val isCodeBlueActive: Boolean = false,
    val beds: List<HospitalBedEntity> = emptyList(),
    val opdTokens: List<OpdTokenEntity> = emptyList(),
    val bloodInventory: List<BloodUnitEntity> = emptyList(),
    val triageRecords: List<TriageRecordEntity> = emptyList(),
    val selectedWardFilter: String = "ALL",
    val selectedRecipientBloodGroup: String = "A+",
    val oxygenTankPercent: Int = 82,
    val triageDraft: TriageDraft = TriageDraft(),
    val feedbackBanner: String? = null
) {
    val availableBedCount: Int get() = beds.count { it.status == "AVAILABLE" }
    val totalBedCount: Int get() = beds.size
    val criticalBedCount: Int get() = beds.count { it.status == "CRITICAL" }
    val waitingOpdCount: Int get() = opdTokens.count { it.status == "WAITING" }
    val totalBloodUnits: Int get() = bloodInventory.sumOf { it.unitsAvailable }
    val activeOxygenFlowLpm: Int get() = beds.sumOf { it.oxygenFlowLpm }.coerceAtLeast(6)
    val oxygenReserveLiters: Int get() = (oxygenTankPercent * 300) // 30,000L central tank capacity
    val oxygenHoursRemaining: Float
        get() = ClinicalScienceEngine.calculateOxygenAutonomyHours(
            reserveLiters = oxygenReserveLiters,
            activeFlowLpm = activeOxygenFlowLpm
        )
}

class HospitalViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = HospitalRepository(
        HospitalDatabase.getInstance(application).hospitalDao()
    )

    private val navAndSettings = MutableStateFlow(NavSettingsState())
    private val triageDraftFlow = MutableStateFlow(TriageDraft())
    private val feedbackFlow = MutableStateFlow<String?>(null)

    private data class NavSettingsState(
        val activeTab: HospitalTab = HospitalTab.COMMAND,
        val language: AppLanguage = AppLanguage.EN,
        val isDarkTheme: Boolean = false,
        val isCodeBlueActive: Boolean = false,
        val selectedWardFilter: String = "ALL",
        val selectedRecipientBloodGroup: String = "A+",
        val oxygenTankPercent: Int = 82
    )

    private data class DbSnapshot(
        val beds: List<HospitalBedEntity>,
        val opdTokens: List<OpdTokenEntity>,
        val bloodInventory: List<BloodUnitEntity>,
        val triageRecords: List<TriageRecordEntity>
    )

    private val dbSnapshotFlow = combine(
        repository.beds,
        repository.opdTokens,
        repository.bloodInventory,
        repository.triageRecords
    ) { beds, tokens, blood, triage ->
        DbSnapshot(beds, tokens, blood, triage)
    }

    val uiState: StateFlow<HospitalUiState> = combine(
        navAndSettings,
        triageDraftFlow,
        feedbackFlow,
        dbSnapshotFlow
    ) { settings, draft, feedback, db ->
        HospitalUiState(
            activeTab = settings.activeTab,
            language = settings.language,
            isDarkTheme = settings.isDarkTheme,
            isCodeBlueActive = settings.isCodeBlueActive,
            beds = db.beds,
            opdTokens = db.opdTokens,
            bloodInventory = db.bloodInventory,
            triageRecords = db.triageRecords,
            selectedWardFilter = settings.selectedWardFilter,
            selectedRecipientBloodGroup = settings.selectedRecipientBloodGroup,
            oxygenTankPercent = settings.oxygenTankPercent,
            triageDraft = draft,
            feedbackBanner = feedback
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HospitalUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
        }
    }

    fun selectTab(tab: HospitalTab) {
        navAndSettings.value = navAndSettings.value.copy(activeTab = tab)
    }

    fun toggleLanguage() {
        val next = if (navAndSettings.value.language == AppLanguage.EN) AppLanguage.GU else AppLanguage.EN
        navAndSettings.value = navAndSettings.value.copy(language = next)
    }

    fun toggleDarkTheme() {
        navAndSettings.value = navAndSettings.value.copy(isDarkTheme = !navAndSettings.value.isDarkTheme)
    }

    fun toggleCodeBlue() {
        navAndSettings.value = navAndSettings.value.copy(isCodeBlueActive = !navAndSettings.value.isCodeBlueActive)
    }

    fun selectWardFilter(ward: String) {
        navAndSettings.value = navAndSettings.value.copy(selectedWardFilter = ward)
    }

    fun selectRecipientBloodGroup(group: String) {
        navAndSettings.value = navAndSettings.value.copy(selectedRecipientBloodGroup = group)
    }

    fun refillOxygenTank() {
        navAndSettings.value = navAndSettings.value.copy(oxygenTankPercent = 100)
        emitFeedback(
            if (navAndSettings.value.language == AppLanguage.GU)
                "સેન્ટ્રલ ઓક્સિજન ટેન્ક 100% રિફિલ થઈ ગઈ"
            else
                "Central liquid oxygen tank refilled to 100%"
        )
    }

    fun updateTriageDraft(transform: (TriageDraft) -> TriageDraft) {
        triageDraftFlow.value = transform(triageDraftFlow.value)
    }

    fun applyTriagePreset(preset: String) {
        triageDraftFlow.value = when (preset) {
            "HEALTHY" -> triageDraftFlow.value.copy(
                patientName = "Priya Solanki",
                ageText = "26",
                heartRate = 74,
                spo2 = 99,
                temperatureC = 36.8f,
                systolicBp = 118,
                respRate = 15,
                consciousness = "ALERT"
            )
            "FEVER" -> triageDraftFlow.value.copy(
                patientName = "Ketan Rathod",
                ageText = "54",
                heartRate = 114,
                spo2 = 93,
                temperatureC = 39.2f,
                systolicBp = 106,
                respRate = 22,
                consciousness = "ALERT"
            )
            else -> triageDraftFlow.value.copy(
                patientName = "Maheshbhai Jadeja",
                ageText = "67",
                heartRate = 136,
                spo2 = 88,
                temperatureC = 38.9f,
                systolicBp = 86,
                respRate = 27,
                consciousness = "CONFUSION"
            )
        }
    }

    fun saveTriageOnly() {
        val draft = triageDraftFlow.value
        val result = draft.assessment
        val name = draft.patientName.ifBlank { "Walk-in Patient" }
        viewModelScope.launch {
            repository.saveTriageRecord(
                TriageRecordEntity(
                    patientName = name,
                    age = draft.age,
                    heartRate = draft.heartRate,
                    spo2 = draft.spo2,
                    temperatureC = draft.temperatureC,
                    systolicBp = draft.systolicBp,
                    respRate = draft.respRate,
                    consciousness = draft.consciousness,
                    totalScore = result.totalScore,
                    riskLevel = result.riskLevel,
                    recommendedWard = result.recommendedWard
                )
            )
            emitFeedback(
                if (navAndSettings.value.language == AppLanguage.GU)
                    "$name નો NEWS2 સ્કોર (${result.totalScore}) સેવ થયો"
                else
                    "Saved NEWS2 triage (${result.totalScore} • ${result.riskLevel}) for $name"
            )
        }
    }

    fun admitFromTriage() {
        val draft = triageDraftFlow.value
        val result = draft.assessment
        val name = draft.patientName.ifBlank { "Emergency Patient" }
        viewModelScope.launch {
            repository.saveTriageRecord(
                TriageRecordEntity(
                    patientName = name,
                    age = draft.age,
                    heartRate = draft.heartRate,
                    spo2 = draft.spo2,
                    temperatureC = draft.temperatureC,
                    systolicBp = draft.systolicBp,
                    respRate = draft.respRate,
                    consciousness = draft.consciousness,
                    totalScore = result.totalScore,
                    riskLevel = result.riskLevel,
                    recommendedWard = result.recommendedWard
                )
            )
            val admittedBed = repository.admitToRecommendedWard(
                preferredWard = result.recommendedWard,
                patientName = name,
                age = draft.age,
                condition = "NEWS2 ${result.totalScore} • SpO2 ${draft.spo2}% • HR ${draft.heartRate}",
                news2Score = result.totalScore
            )
            if (admittedBed != null) {
                if (result.riskLevel == "CRITICAL") {
                    navAndSettings.value = navAndSettings.value.copy(isCodeBlueActive = true)
                }
                navAndSettings.value = navAndSettings.value.copy(activeTab = HospitalTab.BEDS)
                emitFeedback(
                    if (navAndSettings.value.language == AppLanguage.GU)
                        "$name ને ${admittedBed.bedCode} (${admittedBed.wardName}) માં દાખલ કરાયા"
                    else
                        "Admitted $name to ${admittedBed.bedCode} (${admittedBed.wardName})"
                )
            } else {
                emitFeedback(
                    if (navAndSettings.value.language == AppLanguage.GU)
                        "હાલમાં કોઈ ખાલી બેડ ઉપલબ્ધ નથી!"
                    else
                        "All beds are full — discharge or sanitize a bed first."
                )
            }
        }
    }

    fun issueTokenFromTriage() {
        val draft = triageDraftFlow.value
        val result = draft.assessment
        val name = draft.patientName.ifBlank { "OPD Patient" }
        val priority = when {
            result.riskLevel == "CRITICAL" || result.riskLevel == "HIGH" -> "EMERGENCY"
            draft.age >= 60 -> "SENIOR"
            else -> "STANDARD"
        }
        val dept = when (result.recommendedWard) {
            "Cardiology" -> "Cardiology"
            "Pediatrics" -> "Pediatrics"
            "Emergency ICU" -> "Emergency ICU"
            else -> "General Medicine"
        }
        val doctor = ClinicalScienceEngine.doctors.firstOrNull { it.department == dept }?.name
            ?: "Dr. Rajesh Mehta"

        viewModelScope.launch {
            repository.saveTriageRecord(
                TriageRecordEntity(
                    patientName = name,
                    age = draft.age,
                    heartRate = draft.heartRate,
                    spo2 = draft.spo2,
                    temperatureC = draft.temperatureC,
                    systolicBp = draft.systolicBp,
                    respRate = draft.respRate,
                    consciousness = draft.consciousness,
                    totalScore = result.totalScore,
                    riskLevel = result.riskLevel,
                    recommendedWard = result.recommendedWard
                )
            )
            val code = repository.issueOpdToken(
                patientName = name,
                age = draft.age,
                department = dept,
                doctorName = doctor,
                priority = priority,
                symptoms = "NEWS2 ${result.totalScore} • SpO2 ${draft.spo2}% • Temp ${String.format("%.1f", draft.temperatureC)}°C",
                news2Score = result.totalScore
            )
            navAndSettings.value = navAndSettings.value.copy(activeTab = HospitalTab.OPD)
            emitFeedback(
                if (navAndSettings.value.language == AppLanguage.GU)
                    "ટોકન $code ($priority) $name માટે જારી થયું"
                else
                    "Issued priority token $code for $name"
            )
        }
    }

    fun admitPatientToSpecificBed(
        bed: HospitalBedEntity,
        patientName: String,
        age: Int,
        condition: String,
        news2Score: Int
    ) {
        viewModelScope.launch {
            repository.admitPatientToBed(bed, patientName, age, condition, news2Score)
            emitFeedback(
                if (navAndSettings.value.language == AppLanguage.GU)
                    "$patientName ને ${bed.bedCode} માં દાખલ કરાયા"
                else
                    "Admitted $patientName to ${bed.bedCode}"
            )
        }
    }

    fun dischargeBed(bed: HospitalBedEntity) {
        viewModelScope.launch {
            repository.dischargeBed(bed)
            emitFeedback(
                if (navAndSettings.value.language == AppLanguage.GU)
                    "${bed.bedCode} ખાલી કરીને સેનિટાઈઝેશન માટે મોકલાયો"
                else
                    "Discharged ${bed.bedCode} -> sent for UV sanitization"
            )
        }
    }

    fun markBedReady(bed: HospitalBedEntity) {
        viewModelScope.launch {
            repository.markBedReady(bed)
            emitFeedback(
                if (navAndSettings.value.language == AppLanguage.GU)
                    "${bed.bedCode} હવે નવા દર્દી માટે તૈયાર છે"
                else
                    "${bed.bedCode} sanitized and ready for admission"
            )
        }
    }

    fun registerOpdToken(
        patientName: String,
        age: Int,
        department: String,
        priority: String,
        symptoms: String
    ) {
        val doctor = ClinicalScienceEngine.doctors.firstOrNull { it.department == department }?.name
            ?: ClinicalScienceEngine.doctors.first().name
        viewModelScope.launch {
            val code = repository.issueOpdToken(
                patientName = patientName,
                age = age,
                department = department,
                doctorName = doctor,
                priority = priority,
                symptoms = symptoms.ifBlank { "General Consultation" }
            )
            emitFeedback(
                if (navAndSettings.value.language == AppLanguage.GU)
                    "OPD ટોકન $code સફળતાપૂર્વક બન્યું"
                else
                    "OPD Token $code created for $patientName"
            )
        }
    }

    fun callNextOpdPatient() {
        val tokens = uiState.value.opdTokens
        val current = tokens.firstOrNull { it.status == "IN_CONSULTATION" }
        val nextWaiting = tokens.firstOrNull { it.status == "WAITING" }
        viewModelScope.launch {
            if (current != null) {
                repository.updateOpdTokenStatus(current, "COMPLETED")
            }
            if (nextWaiting != null) {
                repository.updateOpdTokenStatus(nextWaiting, "IN_CONSULTATION")
                emitFeedback(
                    if (navAndSettings.value.language == AppLanguage.GU)
                        "હવે ટોકન ${nextWaiting.tokenCode} (${nextWaiting.patientName}) તપાસમાં છે"
                    else
                        "Now calling ${nextWaiting.tokenCode} — ${nextWaiting.patientName}"
                )
            } else {
                emitFeedback(
                    if (navAndSettings.value.language == AppLanguage.GU)
                        "હાલમાં કતારમાં કોઈ દર્દી બાકી નથી"
                    else
                        "OPD waiting queue is clear!"
                )
            }
        }
    }

    fun completeOpdToken(token: OpdTokenEntity) {
        viewModelScope.launch {
            repository.updateOpdTokenStatus(token, "COMPLETED")
        }
    }

    fun adjustBloodStock(unit: BloodUnitEntity, delta: Int) {
        viewModelScope.launch {
            repository.adjustBloodUnits(unit, delta)
        }
    }

    fun clearFeedback() {
        feedbackFlow.value = null
    }

    private fun emitFeedback(message: String) {
        feedbackFlow.value = message
    }
}
