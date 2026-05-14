package com.mindmatrix.arogyaSahaya.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.arogyaSahaya.data.model.*
import com.mindmatrix.arogyaSahaya.data.repository.SahayaRepository
import com.mindmatrix.arogyaSahaya.worker.PillReminderWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SahayaViewModel @Inject constructor(
    private val repository: SahayaRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val profile: StateFlow<MedicalProfile?> = repository.getProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val medications: StateFlow<List<Medication>> = repository.getActiveMedications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentVitals: StateFlow<List<VitalLog>> = repository.getRecentVitals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val upcomingCamps: StateFlow<List<HealthCamp>> = repository.getUpcomingCamps()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCamps: StateFlow<List<HealthCamp>> = repository.getAllCamps()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sevenDayVitals: StateFlow<List<VitalLog>> = repository.getVitalsSince(
        System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000L
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _aiInsight = MutableStateFlow("Loading health tip...")
    val aiInsight: StateFlow<String> = _aiInsight.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun saveProfile(profile: MedicalProfile) = viewModelScope.launch {
        repository.saveProfile(profile)
        _toastMessage.value = "Profile saved successfully!"
        loadAIInsight()
    }

    fun addMedication(medication: Medication) = viewModelScope.launch {
        repository.addMedication(medication)
        // Schedule WorkManager reminders for each timing
        medication.timings.forEach { timing ->
            PillReminderWorker.schedulePeriodic(
                context, medication.name, medication.dosage, timing.label
            )
        }
        _toastMessage.value = "Medicine added! Reminders set for ${medication.timings.joinToString(", ") { it.label }}"
    }

    fun deactivateMedication(id: Int, name: String) = viewModelScope.launch {
        repository.deactivateMedication(id)
        PillReminderWorker.cancelForMedication(context, name)
        _toastMessage.value = "Medicine removed"
    }

    fun logVital(log: VitalLog) = viewModelScope.launch {
        repository.logVital(log)
        _toastMessage.value = "Vital signs saved!"
        loadAIInsight()
    }

    fun markCampCompleted(id: Int) = viewModelScope.launch {
        repository.markCampCompleted(id)
        _toastMessage.value = "Camp marked as attended"
    }

    fun clearToast() { _toastMessage.value = null }

    fun loadAIInsight() = viewModelScope.launch {
        val latestVital = repository.getLatestVital()
        _aiInsight.value = repository.getHealthInsight(profile.value, latestVital)
    }

    // Vital analysis helpers
    fun getBPStatus(systolic: Int?, diastolic: Int?): Pair<String, Long> {
        if (systolic == null || diastolic == null) return "Unknown" to 0xFF78909C
        return when {
            systolic < 90 || diastolic < 60 -> "Low BP" to 0xFF1565C0
            systolic <= 120 && diastolic <= 80 -> "Normal" to 0xFF2E7D32
            systolic <= 130 && diastolic <= 80 -> "Elevated" to 0xFFF57F17
            systolic <= 140 || diastolic <= 90 -> "High Stage 1" to 0xFFE65100
            else -> "High Stage 2" to 0xFFB71C1C
        }
    }

    fun getGlucoseStatus(glucose: Float?): Pair<String, Long> {
        if (glucose == null) return "Unknown" to 0xFF78909C
        return when {
            glucose < 70 -> "Low" to 0xFF1565C0
            glucose <= 100 -> "Normal" to 0xFF2E7D32
            glucose <= 125 -> "Pre-diabetic" to 0xFFF57F17
            else -> "High" to 0xFFB71C1C
        }
    }
}
