package com.mindmatrix.arogyaSahaya.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindmatrix.arogyaSahaya.data.model.MedicalProfile
import com.mindmatrix.arogyaSahaya.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SOSScreen(profile: MedicalProfile?, onBack: () -> Unit) {
    var sosSent by remember { mutableStateOf(false) }
    var countdown by remember { mutableIntStateOf(5) }

    // Pulsing animation
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "scale"
    )

    LaunchedEffect(sosSent) {
        if (sosSent) {
            repeat(5) {
                delay(1000)
                countdown--
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Emergency SOS", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RedSOS,
                    titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier.fillMaxSize().background(BackgroundMain).padding(pad)
                .verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))

            // Big SOS Button
            Box(contentAlignment = Alignment.Center) {
                // Outer pulse ring
                Box(
                    modifier = Modifier.size(220.dp)
                        .scale(scale)
                        .background(RedSOS.copy(alpha = 0.12f), CircleShape)
                )
                // Inner button
                Button(
                    onClick = { sosSent = true; countdown = 5 },
                    modifier = Modifier.size(180.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = RedSOS),
                    elevation = ButtonDefaults.buttonElevation(8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Warning, null,
                            modifier = Modifier.size(48.dp), tint = Color.White)
                        Spacer(Modifier.height(6.dp))
                        Text("SOS", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("EMERGENCY", fontSize = 12.sp, color = Color.White.copy(0.9f))
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            if (sosSent) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🚨 SOS Alert Sent!", fontWeight = FontWeight.Bold,
                            fontSize = 18.sp, color = RedSOS)
                        if (countdown > 0) {
                            Text("Notifying emergency contact in $countdown seconds...",
                                fontSize = 14.sp, color = TextSecondary, textAlign = TextAlign.Center)
                        } else {
                            Text("✅ Emergency contact notified!",
                                color = SuccessGreen, fontWeight = FontWeight.Bold)
                            Text("Simulated message sent to: ${profile?.emergencyName ?: "Emergency Contact"}",
                                fontSize = 12.sp, color = TextHint, textAlign = TextAlign.Center)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // Emergency contacts
            Text("Emergency Numbers", fontWeight = FontWeight.Bold,
                fontSize = 17.sp, color = TextPrimary)
            Spacer(Modifier.height(10.dp))

            listOf(
                Triple("🚑 Ambulance", "108", Color(0xFFB71C1C)),
                Triple("👮 Police", "100", Color(0xFF0D47A1)),
                Triple("🔥 Fire", "101", Color(0xFFE65100)),
                Triple("📞 Women Helpline", "1091", Color(0xFF880E4F)),
            ).forEach { (label, number, color) ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard)
                ) {
                    Row(
                        Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, fontSize = 16.sp, color = TextPrimary, modifier = Modifier.weight(1f))
                        Button(
                            onClick = { },
                            colors = ButtonDefaults.buttonColors(containerColor = color),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Call, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(number, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }

            // Personal emergency contact
            if (profile?.emergencyContact?.isNotEmpty() == true) {
                Spacer(Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("👨‍👩‍👦 ${profile.emergencyName}", fontWeight = FontWeight.Bold,
                                fontSize = 15.sp, color = GreenVital)
                            Text(profile.emergencyContact, color = TextSecondary, fontSize = 14.sp)
                        }
                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(containerColor = GreenVital),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Call, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Call", fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}
