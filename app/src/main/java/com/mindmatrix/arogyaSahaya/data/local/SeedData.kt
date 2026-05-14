package com.mindmatrix.arogyaSahaya.data.local

import com.mindmatrix.arogyaSahaya.data.model.HealthCamp
import java.util.Calendar

object SeedData {
    fun getHealthCamps(): List<HealthCamp> {
        val cal = Calendar.getInstance()

        fun daysAhead(days: Int): Long {
            val c = cal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, days)
            c.set(Calendar.HOUR_OF_DAY, 9)
            c.set(Calendar.MINUTE, 0)
            return c.timeInMillis
        }

        return listOf(
            HealthCamp(title = "General Health Checkup Camp",
                description = "Free BP, sugar, and weight checkup for all villagers. ASHA workers will be present.",
                date = daysAhead(3), location = "Gram Panchayat Hall, Ward 4",
                conductedBy = "ASHA Worker Sunita Devi"),
            HealthCamp(title = "Eye Camp",
                description = "Free eye testing and spectacles distribution for senior citizens.",
                date = daysAhead(7), location = "Primary Health Centre, Kolar Road",
                conductedBy = "Dr. Ramesh (PHC)"),
            HealthCamp(title = "Vaccination Drive",
                description = "Flu and pneumonia vaccination for elderly (60+). Bring your health card.",
                date = daysAhead(10), location = "Community Centre, Main Road",
                conductedBy = "ANM Nurse Kavitha"),
            HealthCamp(title = "Diabetes Awareness Camp",
                description = "Free HbA1c testing, diet counseling, and foot care check for diabetic patients.",
                date = daysAhead(14), location = "Sub-Health Centre, Block B",
                conductedBy = "ASHA Worker Meena"),
            HealthCamp(title = "Dental Camp",
                description = "Free dental checkup and cleaning. Senior citizens given priority.",
                date = daysAhead(21), location = "Gram Panchayat Hall, Ward 2",
                conductedBy = "Dr. Priya (Mobile Dental Unit)"),
        )
    }
}
