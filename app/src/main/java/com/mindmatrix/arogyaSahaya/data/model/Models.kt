package com.mindmatrix.arogyaSahaya.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.mindmatrix.arogyaSahaya.data.local.Converters

// ── Medical Profile ──────────────────────────────────────────────────────────

@Entity(tableName = "medical_profile")
data class MedicalProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val age: Int = 0,
    val gender: String = "Not specified",
    val bloodGroup: String = "",
    val emergencyContact: String = "",
    val emergencyName: String = "",
    val chronicConditions: String = "",   // comma-separated
    val allergies: String = "",
    val doctorName: String = "",
    val doctorPhone: String = ""
)

// ── Medication / Pill ─────────────────────────────────────────────────────────

@Entity(tableName = "medications")
@TypeConverters(Converters::class)
data class Medication(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val dosage: String,
    val timings: List<MedicationTiming>,   // Morning / Afternoon / Night
    val beforeAfterFood: String = "After Food",
    val startDate: Long = System.currentTimeMillis(),
    val durationDays: Int = 30,
    val notes: String = "",
    val isActive: Boolean = true,
    val color: Int = 0                     // pill color for UI
)

enum class MedicationTiming(val label: String, val hour: Int) {
    MORNING("Morning", 8),
    AFTERNOON("Afternoon", 13),
    EVENING("Evening", 18),
    NIGHT("Night", 21)
}

// ── Vital Log ─────────────────────────────────────────────────────────────────

@Entity(tableName = "vital_logs")
data class VitalLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val systolic: Int? = null,             // BP systolic
    val diastolic: Int? = null,            // BP diastolic
    val heartRate: Int? = null,
    val glucoseLevel: Float? = null,       // mg/dL
    val weight: Float? = null,             // kg
    val notes: String = ""
)

// ── ASHA Health Camp ─────────────────────────────────────────────────────────

@Entity(tableName = "health_camps")
data class HealthCamp(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val date: Long,
    val location: String,
    val conductedBy: String = "ASHA Worker",
    val isCompleted: Boolean = false
)

// ── Medication Dose Log (for history) ───────────────────────────────────────

@Entity(tableName = "dose_logs")
data class DoseLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val medicationId: Int,
    val medicationName: String,
    val scheduledTime: Long,
    val takenTime: Long? = null,
    val isTaken: Boolean = false,
    val timing: String = ""
)
