package com.mindmatrix.arogyaSahaya.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindmatrix.arogyaSahaya.data.model.HealthCamp
import com.mindmatrix.arogyaSahaya.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ASHAConnectScreen(
    camps: List<HealthCamp>,
    onMarkCompleted: (Int) -> Unit,
    onBack: () -> Unit
) {
    val sdf = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val upcoming = camps.filter { !it.isCompleted && it.date >= System.currentTimeMillis() }
    val past = camps.filter { it.isCompleted || it.date < System.currentTimeMillis() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ASHA Connect", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = { IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = OrangeAccent,
                    titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(BackgroundMain).padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(Modifier.padding(14.dp)) {
                        Text("📅", fontSize = 20.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "These are local health camps and ASHA worker visits scheduled in your area. Attend them for free checkups!",
                            fontSize = 13.sp, color = Color(0xFF5D4037), lineHeight = 20.sp
                        )
                    }
                }
            }

            if (upcoming.isNotEmpty()) {
                item {
                    Text("📌 Upcoming Camps (${upcoming.size})",
                        fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextPrimary)
                }
                items(upcoming) { camp ->
                    CampCard(camp, sdf, onMarkCompleted)
                }
            }

            if (past.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Text("✅ Past / Completed",
                        fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextSecondary)
                }
                items(past) { camp ->
                    CampCard(camp, sdf, onMarkCompleted, isPast = true)
                }
            }
        }
    }
}

@Composable
private fun CampCard(
    camp: HealthCamp,
    sdf: SimpleDateFormat,
    onMarkCompleted: (Int) -> Unit,
    isPast: Boolean = false
) {
    val daysUntil = remember(camp.date) {
        val diff = camp.date - System.currentTimeMillis()
        (diff / (1000 * 60 * 60 * 24)).toInt()
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPast || camp.isCompleted) Color(0xFFF5F5F5) else SurfaceCard
        ),
        elevation = CardDefaults.cardElevation(if (isPast) 0.dp else 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🏥", fontSize = 24.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(camp.title, fontWeight = FontWeight.Bold,
                        fontSize = 15.sp, color = if (isPast) TextHint else TextPrimary)
                    Text(sdf.format(Date(camp.date)), fontSize = 12.sp, color = TextHint)
                }
                if (!camp.isCompleted && !isPast) {
                    Box(
                        Modifier.background(
                            if (daysUntil <= 3) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                            RoundedCornerShape(8.dp)
                        ).padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            if (daysUntil == 0) "Today!" else "In $daysUntil days",
                            fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            color = if (daysUntil <= 3) Color(0xFFB71C1C) else Color(0xFF2E7D32)
                        )
                    }
                }
                if (camp.isCompleted) {
                    Icon(Icons.Default.Check, null, tint = SuccessGreen)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(camp.description, fontSize = 13.sp, color = TextSecondary, lineHeight = 20.sp)
            Spacer(Modifier.height(6.dp))
            Row {
                Text("📍 ${camp.location}", fontSize = 12.sp, color = TextHint)
            }
            Text("👩‍⚕️ ${camp.conductedBy}", fontSize = 12.sp, color = TextHint)

            if (!camp.isCompleted && !isPast) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onMarkCompleted(camp.id) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Mark as Attended", fontSize = 14.sp)
                }
            }
        }
    }
}
