package com.mindmatrix.arogyaSahaya.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindmatrix.arogyaSahaya.data.model.MedicalProfile
import com.mindmatrix.arogyaSahaya.data.model.VitalLog
import com.mindmatrix.arogyaSahaya.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    profile: MedicalProfile?,
    medications: List<com.mindmatrix.arogyaSahaya.data.model.Medication>,
    latestVital: VitalLog?,
    aiInsight: String,
    upcomingCampCount: Int,
    onNavigate: (String) -> Unit
) {
    val timeOfDay = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when { hour < 12 -> "Good Morning" ; hour < 17 -> "Good Afternoon" ; else -> "Good Evening" }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(BackgroundMain),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            // Header
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(BluePrimary, BlueLight)))
                    .padding(horizontal = 24.dp, vertical = 28.dp)
            ) {
                Column {
                    Text(timeOfDay, color = Color.White.copy(0.8f), fontSize = 14.sp)
                    Text(
                        if (profile?.name?.isNotEmpty() == true) profile.name else "Welcome",
                        color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold
                    )
                    if (profile?.chronicConditions?.isNotEmpty() == true) {
                        Spacer(Modifier.height(4.dp))
                        Text(profile.chronicConditions, color = Color.White.copy(0.7f), fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(16.dp))

                    // Quick vitals strip
                    if (latestVital != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (latestVital.systolic != null) {
                                VitalChip("❤️ ${latestVital.systolic}/${latestVital.diastolic}", "mmHg")
                            }
                            if (latestVital.heartRate != null) {
                                VitalChip("💓 ${latestVital.heartRate}", "bpm")
                            }
                            if (latestVital.glucoseLevel != null) {
                                VitalChip("🩸 ${latestVital.glucoseLevel.toInt()}", "mg/dL")
                            }
                        }
                    }
                }
            }
        }

        // SOS Button — big and prominent
        item {
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { onNavigate(com.mindmatrix.arogyaSahaya.ui.Screen.SOS.route) },
                modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth().height(64.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RedSOS),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Warning, contentDescription = null,
                    modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(12.dp))
                Text("🆘  SOS EMERGENCY", fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp)
            }
            Spacer(Modifier.height(16.dp))
        }

        // AI Health Tip
        item {
            Card(
                modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                    Text("🤖", fontSize = 24.sp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("AI Health Tip", fontWeight = FontWeight.Bold,
                            color = GreenVital, fontSize = 14.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(aiInsight, color = TextSecondary, fontSize = 14.sp, lineHeight = 22.sp)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        // Today's Medicines
        item {
            SectionHeader("💊 Today's Medicines", "${medications.size} active")
            if (medications.isEmpty()) {
                EmptyCard("No medicines added yet", "Tap 'Medicines' below to add")
            } else {
                medications.take(3).forEach { med ->
                    MedRow(med.name, med.dosage, med.timings.joinToString(", ") { it.label })
                }
                if (medications.size > 3) {
                    TextButton(
                        onClick = { onNavigate(com.mindmatrix.arogyaSahaya.ui.Screen.Medications.route) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    ) { Text("View all ${medications.size} medicines →", color = BluePrimary) }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // Quick Action Grid
        item {
            SectionHeader("Quick Actions", "")
            Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickCard("💊", "Medicines", "Add / View", BluePrimary, Modifier.weight(1f)) {
                    onNavigate(com.mindmatrix.arogyaSahaya.ui.Screen.Medications.route) }
                QuickCard("📊", "Log Vitals", "BP / Sugar", GreenVital, Modifier.weight(1f)) {
                    onNavigate(com.mindmatrix.arogyaSahaya.ui.Screen.VitalLog.route) }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickCard("📅", "ASHA Camps", "$upcomingCampCount upcoming", OrangeAccent, Modifier.weight(1f)) {
                    onNavigate(com.mindmatrix.arogyaSahaya.ui.Screen.ASHAConnect.route) }
                QuickCard("📈", "Trend Chart", "7-day graph", Color(0xFF6A1B9A), Modifier.weight(1f)) {
                    onNavigate(com.mindmatrix.arogyaSahaya.ui.Screen.VitalChart.route) }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.padding(horizontal = 20.dp)) {
                QuickCard("👤", "My Profile", "Health info", TextSecondary, Modifier.weight(1f)) {
                    onNavigate(com.mindmatrix.arogyaSahaya.ui.Screen.Profile.route) }
                Spacer(Modifier.width(10.dp))
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun VitalChip(value: String, unit: String) {
    Row(
        modifier = Modifier.background(Color.White.copy(0.15f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(3.dp))
        Text(unit, color = Color.White.copy(0.7f), fontSize = 10.sp)
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Row(
        Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextPrimary, modifier = Modifier.weight(1f))
        if (subtitle.isNotEmpty()) Text(subtitle, color = TextHint, fontSize = 12.sp)
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun MedRow(name: String, dosage: String, timings: String) {
    Card(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 3.dp).fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("💊", fontSize = 20.sp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 15.sp)
                Text("$dosage · $timings", color = TextSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun EmptyCard(title: String, sub: String) {
    Card(
        modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard)
    ) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, color = TextSecondary, fontSize = 14.sp)
            Text(sub, color = TextHint, fontSize = 12.sp)
        }
    }
}

@Composable
private fun QuickCard(emoji: String, title: String, sub: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(emoji, fontSize = 26.sp)
            Spacer(Modifier.height(6.dp))
            Text(title, fontWeight = FontWeight.Bold, color = color, fontSize = 14.sp)
            Text(sub, color = TextHint, fontSize = 11.sp)
        }
    }
}
