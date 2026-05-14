package com.mindmatrix.arogyaSahaya.data.repository

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.mindmatrix.arogyaSahaya.data.local.*
import com.mindmatrix.arogyaSahaya.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SahayaRepository @Inject constructor(
    private val profileDao: ProfileDao,
    private val medicationDao: MedicationDao,
    private val vitalDao: VitalDao,
    private val campDao: HealthCampDao,
    private val doseLogDao: DoseLogDao,
    private val geminiModel: GenerativeModel
) {
    // ── Init ──────────────────────────────────────────────────────────────────

    suspend fun initializeData() {
        if (campDao.count() == 0) {
            SeedData.getHealthCamps().forEach { campDao.insertCamp(it) }
        }
    }

    // ── Profile ───────────────────────────────────────────────────────────────

    fun getProfile(): Flow<MedicalProfile?> = profileDao.getProfile()
    suspend fun saveProfile(profile: MedicalProfile) = profileDao.saveProfile(profile)

    // ── Medications ───────────────────────────────────────────────────────────

    fun getActiveMedications(): Flow<List<Medication>> = medicationDao.getActiveMedications()
    fun getAllMedications(): Flow<List<Medication>> = medicationDao.getAllMedications()
    suspend fun addMedication(medication: Medication): Long = medicationDao.insertMedication(medication)
    suspend fun updateMedication(medication: Medication) = medicationDao.updateMedication(medication)
    suspend fun deactivateMedication(id: Int) = medicationDao.deactivateMedication(id)
    suspend fun getMedicationById(id: Int): Medication? = medicationDao.getMedicationById(id)

    // ── Vitals ────────────────────────────────────────────────────────────────

    fun getRecentVitals(): Flow<List<VitalLog>> = vitalDao.getRecentVitals()
    fun getVitalsSince(since: Long): Flow<List<VitalLog>> = vitalDao.getVitalsSince(since)
    suspend fun logVital(log: VitalLog) = vitalDao.insertVital(log)
    suspend fun getLatestVital(): VitalLog? = vitalDao.getLatestVital()

    // ── Health Camps ──────────────────────────────────────────────────────────

    fun getAllCamps(): Flow<List<HealthCamp>> = campDao.getAllCamps()
    fun getUpcomingCamps(): Flow<List<HealthCamp>> = campDao.getUpcomingCamps(System.currentTimeMillis())
    suspend fun addCamp(camp: HealthCamp) = campDao.insertCamp(camp)
    suspend fun markCampCompleted(id: Int) = campDao.markCompleted(id)

    // ── Dose Logs ─────────────────────────────────────────────────────────────

    fun getRecentDoses(): Flow<List<DoseLog>> = doseLogDao.getRecentDoses()
    suspend fun logDose(log: DoseLog) = doseLogDao.insertDoseLog(log)
    suspend fun markDoseTaken(id: Int) = doseLogDao.markTaken(id, System.currentTimeMillis())

    // ── Gemini AI Health Insight ──────────────────────────────────────────────

    suspend fun getHealthInsight(profile: MedicalProfile?, latestVital: VitalLog?): String {
        return try {
            val profileInfo = if (profile != null)
                "Patient: ${profile.name}, Age: ${profile.age}, Conditions: ${profile.chronicConditions}"
            else "No profile set up yet"

            val vitalInfo = if (latestVital != null)
                "Latest vitals - BP: ${latestVital.systolic}/${latestVital.diastolic}, HR: ${latestVital.heartRate}, Glucose: ${latestVital.glucoseLevel}"
            else "No vitals recorded yet"

            val prompt = """
                You are a gentle, caring health assistant for elderly rural patients in India.
                $profileInfo
                $vitalInfo
                
                Give a warm, encouraging 2-3 sentence health tip in very simple English (like talking to a grandparent).
                Focus on one actionable tip relevant to their conditions or vitals.
                Keep it under 60 words. Be reassuring and positive.
            """.trimIndent()

            val response = geminiModel.generateContent(content { text(prompt) })
            response.text ?: defaultHealthTip()
        } catch (e: Exception) {
            defaultHealthTip()
        }
    }

    private fun defaultHealthTip(): String =
        "Remember to drink 8 glasses of water today and take your medicines on time. A short 10-minute walk after meals is very good for your health. Stay well and take care!"
}
