package com.example.domain

data class News2Assessment(
    val respScore: Int,
    val spo2Score: Int,
    val bpScore: Int,
    val pulseScore: Int,
    val tempScore: Int,
    val consciousnessScore: Int,
    val totalScore: Int,
    val riskLevel: String, // LOW, MEDIUM, HIGH, CRITICAL
    val recommendedWard: String,
    val responseEn: String,
    val responseGu: String
)

data class DoctorProfile(
    val id: String,
    val name: String,
    val department: String,
    val qualification: String,
    val room: String,
    val experienceYears: Int,
    val isAvailable: Boolean
)

data class FirstAidProtocol(
    val id: String,
    val titleEn: String,
    val titleGu: String,
    val summaryEn: String,
    val summaryGu: String,
    val stepsEn: List<String>,
    val stepsGu: List<String>,
    val goldenWindowEn: String,
    val goldenWindowGu: String,
    val isCpr: Boolean = false
)

object ClinicalScienceEngine {

    /**
     * Royal College of Physicians NEWS2 (National Early Warning Score 2)
     * Real clinical triage algorithm used in smart hospitals worldwide.
     */
    fun calculateNews2(
        respRate: Int,
        spo2: Int,
        systolicBp: Int,
        heartRate: Int,
        temperatureC: Float,
        consciousness: String,
        age: Int
    ): News2Assessment {
        val respScore = when {
            respRate <= 8 || respRate >= 25 -> 3
            respRate in 21..24 -> 2
            respRate in 9..11 -> 1
            else -> 0
        }

        val spo2Score = when {
            spo2 <= 91 -> 3
            spo2 in 92..93 -> 2
            spo2 in 94..95 -> 1
            else -> 0
        }

        val bpScore = when {
            systolicBp <= 90 || systolicBp >= 220 -> 3
            systolicBp in 91..100 -> 2
            systolicBp in 101..110 -> 1
            else -> 0
        }

        val pulseScore = when {
            heartRate <= 40 || heartRate >= 131 -> 3
            heartRate in 111..130 -> 2
            heartRate in 41..50 || heartRate in 91..110 -> 1
            else -> 0
        }

        val tempScore = when {
            temperatureC <= 35.0f -> 3
            temperatureC >= 39.1f -> 2
            temperatureC in 35.1f..36.0f || temperatureC in 38.1f..39.0f -> 1
            else -> 0
        }

        val consciousnessScore = if (consciousness == "ALERT") 0 else 3

        val total = respScore + spo2Score + bpScore + pulseScore + tempScore + consciousnessScore
        val hasExtremeSingleScore = listOf(
            respScore, spo2Score, bpScore, pulseScore, tempScore, consciousnessScore
        ).any { it == 3 }

        val riskLevel = when {
            total >= 7 -> "CRITICAL"
            total in 5..6 -> "HIGH"
            hasExtremeSingleScore || total in 3..4 -> "MEDIUM"
            else -> "LOW"
        }

        val recommendedWard = when {
            riskLevel == "CRITICAL" -> "Emergency ICU"
            riskLevel == "HIGH" && (heartRate >= 115 || systolicBp >= 165 || systolicBp <= 95) -> "Cardiology"
            riskLevel == "HIGH" -> "Emergency ICU"
            age <= 14 -> "Pediatrics"
            else -> "General Ward"
        }

        val (responseEn, responseGu) = when (riskLevel) {
            "CRITICAL" -> Pair(
                "CODE RED: Immediate ICU transfer, continuous ECG & O2 therapy required.",
                "કોડ રેડ: તાત્કાલિક ICU દાખલ કરો, સતત ECG અને ઓક્સિજન સારવાર જરૂરી."
            )
            "HIGH" -> Pair(
                "URGENT: Emergency clinician review within 15 mins & hourly vital tracking.",
                "તાત્કાલિક: 15 મિનિટમાં ડોક્ટર તપાસ અને દર કલાકે વાઈટલ મોનિટરિંગ."
            )
            "MEDIUM" -> Pair(
                "PRIORITY: Priority OPD consultation & nurse reassessment every 2 hours.",
                "પ્રાથમિકતા: પ્રાયોરિટી OPD તપાસ અને દર 2 કલાકે નર્સ તપાસ."
            )
            else -> Pair(
                "STABLE: Standard OPD queue or routine ward observation every 6 hours.",
                "સ્થિર: સામાન્ય OPD ટોકન અથવા દર 6 કલાકે નિયમિત તપાસ."
            )
        }

        return News2Assessment(
            respScore = respScore,
            spo2Score = spo2Score,
            bpScore = bpScore,
            pulseScore = pulseScore,
            tempScore = tempScore,
            consciousnessScore = consciousnessScore,
            totalScore = total,
            riskLevel = riskLevel,
            recommendedWard = recommendedWard,
            responseEn = responseEn,
            responseGu = responseGu
        )
    }

    /**
     * Scientifically accurate RBC donor compatibility lookup for a recipient blood group.
     */
    fun compatibleDonorsFor(recipient: String): List<String> = when (recipient) {
        "O-" -> listOf("O-")
        "O+" -> listOf("O-", "O+")
        "A-" -> listOf("O-", "A-")
        "A+" -> listOf("O-", "O+", "A-", "A+")
        "B-" -> listOf("O-", "B-")
        "B+" -> listOf("O-", "O+", "B-", "B+")
        "AB-" -> listOf("O-", "A-", "B-", "AB-")
        "AB+" -> listOf("O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+")
        else -> emptyList()
    }

    fun compatibleRecipientsFor(donor: String): List<String> = when (donor) {
        "O-" -> listOf("O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+")
        "O+" -> listOf("O+", "A+", "B+", "AB+")
        "A-" -> listOf("A-", "A+", "AB-", "AB+")
        "A+" -> listOf("A+", "AB+")
        "B-" -> listOf("B-", "B+", "AB-", "AB+")
        "B+" -> listOf("B+", "AB+")
        "AB-" -> listOf("AB-", "AB+")
        "AB+" -> listOf("AB+")
        else -> emptyList()
    }

    /**
     * Calculates liquid + cylinder oxygen autonomy in hours based on live ICU demand.
     */
    fun calculateOxygenAutonomyHours(reserveLiters: Int, activeFlowLpm: Int): Float {
        val safeFlow = activeFlowLpm.coerceAtLeast(1)
        return reserveLiters.toFloat() / (safeFlow * 60f)
    }

    val doctors: List<DoctorProfile> = listOf(
        DoctorProfile("doc1", "Dr. Nisha Patel", "Cardiology", "MD, DM Cardiology", "Room 104", 12, true),
        DoctorProfile("doc2", "Dr. Rajesh Mehta", "General Medicine", "MBBS, MD Medicine", "Room 101", 15, true),
        DoctorProfile("doc3", "Dr. Ananya Shah", "Pediatrics", "MD Pediatrics", "Room 202", 9, true),
        DoctorProfile("doc4", "Dr. Vikram Gohil", "Orthopedics", "MS Orthopedics", "Room 108", 11, true),
        DoctorProfile("doc5", "Dr. Mehul Dave", "Emergency ICU", "MD Critical Care", "ICU Bay 1", 14, true)
    )

    val firstAidProtocols: List<FirstAidProtocol> = listOf(
        FirstAidProtocol(
            id = "cpr",
            titleEn = "Cardiac Arrest & Hands-Only CPR",
            titleGu = "હાર્ટ એટેક અને CPR પ્રાથમિક સારવાર",
            summaryEn = "Keep blood flowing to the brain using 100-120 compressions per minute.",
            summaryGu = "મગજમાં લોહીનો પ્રવાહ ચાલુ રાખવા દર મિનિટે 100-120 વખત છાતી દબાવો.",
            stepsEn = listOf(
                "Check responsiveness & call 108 Ambulance immediately.",
                "Place heel of hand on center of chest (lower half of sternum).",
                "Push hard (5-6 cm deep) and fast at 110 BPM using the live rhythm beat.",
                "Allow full chest recoil after each compression; minimize interruptions."
            ),
            stepsGu = listOf(
                "દર્દી ભાનમાં છે કે નહીં તપાસો અને તરત જ 108 એમ્બ્યુલન્સને કોલ કરો.",
                "છાતીની વચ્ચોવચ (સ્ટર્નમ પર) હથેળીનો નીચેનો ભાગ મૂકો.",
                "લાઈવ રિધમ મુજબ દર મિનિટે 110 વાર 5-6 સેમી ઊંડે મજબૂત દબાણ આપો.",
                "દરેક દબાણ પછી છાતીને પૂરી ઉપર આવવા દો અને સતત ચાલુ રાખો."
            ),
            goldenWindowEn = "Golden Window: Start within 3 minutes",
            goldenWindowGu = "ગોલ્ડન વિન્ડો: 3 મિનિટમાં શરૂ કરો",
            isCpr = true
        ),
        FirstAidProtocol(
            id = "stroke",
            titleEn = "Brain Stroke — F.A.S.T. Check",
            titleGu = "બ્રેઈન સ્ટ્રોક — F.A.S.T. તપાસ",
            summaryEn = "Spot stroke symptoms early to prevent permanent brain injury.",
            summaryGu = "કાયમી નુકસાન અટકાવવા સ્ટ્રોકના લક્ષણો ઝડપથી ઓળખો.",
            stepsEn = listOf(
                "F (Face): Ask the person to smile — check if one side droops.",
                "A (Arms): Ask to raise both arms — check if one drifts downward.",
                "S (Speech): Ask to repeat a simple sentence — listen for slurring.",
                "T (Time): Note exact symptom time & rush to Stroke-Ready Hospital."
            ),
            stepsGu = listOf(
                "F (ચહેરો): હસવા કહો — જુઓ કે ચહેરાની એક બાજુ નમી ગઈ છે કે નહીં.",
                "A (હાથ): બંને હાથ ઊંચા કરવા કહો — જુઓ કોઈ એક હાથ નીચે પડે છે?",
                "S (બોલી): સાદું વાક્ય બોલાવો — જીભ થોથવાય છે કે નહીં સાંભળો.",
                "T (સમય): લક્ષણોનો સમય નોંધો અને તાત્કાલિક હોસ્પિટલ પહોંચાડો."
            ),
            goldenWindowEn = "Golden Window: Under 4.5 hours",
            goldenWindowGu = "ગોલ્ડન વિન્ડો: 4.5 કલાકની અંદર"
        ),
        FirstAidProtocol(
            id = "burns",
            titleEn = "Thermal Burns First Aid",
            titleGu = "દાઝી જવાની પ્રાથમિક સારવાર",
            summaryEn = "Cool tissue safely without ice or home ointments.",
            summaryGu = "બરફ કે ઘરેલુ લેપ વગર સુરક્ષિત રીતે ઠંડક આપો.",
            stepsEn = listOf(
                "Hold burned area under cool running tap water for 15-20 minutes.",
                "Remove rings, watches, or tight clothing near the burn gently.",
                "NEVER apply ice, toothpaste, butter, or pop blisters.",
                "Cover loosely with sterile non-stick gauze & seek medical care."
            ),
            stepsGu = listOf(
                "દાઝેલા ભાગ પર 15-20 મિનિટ સુધી સાદું ઠંડું પાણી વહેવા દો.",
                "દાઝેલા ભાગ પાસેની વીંટી, ઘડિયાળ કે ટાઈટ કપડાં હળવેથી ઉતારો.",
                "ક્યારેય બરફ, ટૂથપેસ્ટ કે માખણ ન લગાવો અને ફોલ્લા ન ફોડો.",
                "સ્વચ્છ સ્ટરાઈલ પટ્ટી ઢીલી બાંધો અને ડોક્ટરની સલાહ લો."
            ),
            goldenWindowEn = "Cool immediately for 20 mins",
            goldenWindowGu = "તાત્કાલિક 20 મિનિટ પાણીથી ઠંડું કરો"
        ),
        FirstAidProtocol(
            id = "snakebite",
            titleEn = "Snakebite Emergency Protocol",
            titleGu = "સર્પદંશ (સાપ કરડવા) પર સારવાર",
            summaryEn = "Slow venom spread scientifically until anti-venom is given.",
            summaryGu = "એન્ટી-વેનમ મળે ત્યાં સુધી ઝેર ફેલાતું અટકાવો.",
            stepsEn = listOf(
                "Keep the patient calm and completely still to lower heart rate.",
                "Immobilize the bitten limb with a splint at or slightly below heart level.",
                "NEVER cut the wound, suck venom, or tie a tight tourniquet.",
                "Transport urgently to nearest hospital with Anti-Snake Venom (ASV)."
            ),
            stepsGu = listOf(
                "દર્દીને શાંત રાખો અને હલનચલન ન કરવા દો જેથી ધબકારા ધીમા રહે.",
                "ડંખ લાગેલા અંગને સ્પ્લિન્ટથી સ્થિર રાખો અને હૃદયના સ્તરથી નીચે રાખો.",
                "ક્યારેય ઘા કાપશો નહીં, ઝેર ચૂસશો નહીં કે ખૂબ ટાઈટ પટ્ટી ન બાંધો.",
                "તાત્કાલિક એન્ટી-સ્નેક વેનમ (ASV) ધરાવતી હોસ્પિટલે લઈ જાઓ."
            ),
            goldenWindowEn = "Urgent Anti-Venom transfer",
            goldenWindowGu = "તાત્કાલિક એન્ટી-વેનમ સારવાર"
        )
    )
}
