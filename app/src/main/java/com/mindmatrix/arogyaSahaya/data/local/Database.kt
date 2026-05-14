package com.mindmatrix.arogyaSahaya.data.local

import androidx.room.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mindmatrix.arogyaSahaya.data.model.*
import kotlinx.coroutines.flow.Flow

// ── Type Converters ──────────────────────────────────────────────────────────

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromTimingList(v: List<MedicationTiming>): String = gson.toJson(v.map { it.name })

    @TypeConverter
    fun toTimingList(v: String): List<MedicationTiming> {
        val names: List<String> = gson.fromJson(v, object : TypeToken<List<String>>() {}.type)
        return names.map { MedicationTiming.valueOf(it) }
    }
}

// ── DAOs ─────────────────────────────────────────────────────────────────────

@Dao
interface ProfileDao {
    @Query("SELECT * FROM medical_profile WHERE id = 1")
    fun getProfile(): Flow<MedicalProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: MedicalProfile)
}

@Dao
interface MedicationDao {
    @Query("SELECT * FROM medications WHERE isActive = 1 ORDER BY id DESC")
    fun getActiveMedications(): Flow<List<Medication>>

    @Query("SELECT * FROM medications ORDER BY id DESC")
    fun getAllMedications(): Flow<List<Medication>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication(medication: Medication): Long

    @Update
    suspend fun updateMedication(medication: Medication)

    @Query("UPDATE medications SET isActive = 0 WHERE id = :id")
    suspend fun deactivateMedication(id: Int)

    @Query("SELECT * FROM medications WHERE id = :id")
    suspend fun getMedicationById(id: Int): Medication?
}

@Dao
interface VitalDao {
    @Query("SELECT * FROM vital_logs ORDER BY timestamp DESC LIMIT 50")
    fun getRecentVitals(): Flow<List<VitalLog>>

    @Query("SELECT * FROM vital_logs WHERE timestamp >= :since ORDER BY timestamp ASC")
    fun getVitalsSince(since: Long): Flow<List<VitalLog>>

    @Insert
    suspend fun insertVital(log: VitalLog)

    @Query("SELECT * FROM vital_logs ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestVital(): VitalLog?
}

@Dao
interface HealthCampDao {
    @Query("SELECT * FROM health_camps ORDER BY date ASC")
    fun getAllCamps(): Flow<List<HealthCamp>>

    @Query("SELECT * FROM health_camps WHERE date >= :now ORDER BY date ASC")
    fun getUpcomingCamps(now: Long): Flow<List<HealthCamp>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCamp(camp: HealthCamp)

    @Query("UPDATE health_camps SET isCompleted = 1 WHERE id = :id")
    suspend fun markCompleted(id: Int)

    @Query("SELECT COUNT(*) FROM health_camps")
    suspend fun count(): Int
}

@Dao
interface DoseLogDao {
    @Query("SELECT * FROM dose_logs ORDER BY scheduledTime DESC LIMIT 100")
    fun getRecentDoses(): Flow<List<DoseLog>>

    @Insert
    suspend fun insertDoseLog(log: DoseLog)

    @Query("UPDATE dose_logs SET isTaken = 1, takenTime = :time WHERE id = :id")
    suspend fun markTaken(id: Int, time: Long)
}

// ── Database ─────────────────────────────────────────────────────────────────

@Database(
    entities = [MedicalProfile::class, Medication::class, VitalLog::class, HealthCamp::class, DoseLog::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SahayaDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun medicationDao(): MedicationDao
    abstract fun vitalDao(): VitalDao
    abstract fun healthCampDao(): HealthCampDao
    abstract fun doseLogDao(): DoseLogDao
}
