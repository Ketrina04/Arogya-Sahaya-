package com.mindmatrix.arogyaSahaya.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindmatrix.arogyaSahaya.data.model.VitalLog
import com.mindmatrix.arogyaSahaya.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VitalLogScreen(onSave: (VitalLog) -> Unit, onBack: () -> Unit) {
    var systolic by remember { mutableStateOf("") }
    var diastolic by remember { mutableStateOf("") }
    var heartRate by remember { mutableStateOf("") }
    var glucose by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log Vitals", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = { IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenVital,
                    titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier.fillMaxSize().background(BackgroundMain).padding(pad)
                .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // BP Section
            SectionCard("❤️ Blood Pressure") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = systolic, onValueChange = { systolic = it },
                        label = { Text("Systolic (upper)", fontSize = 14.sp) },
                        suffix = { Text("mmHg") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GreenVital),
                        textStyle = LocalTextStyle.current.copy(fontSize = 18.sp)
                    )
                    OutlinedTextField(
                        value = diastolic, onValueChange = { diastolic = it },
                        label = { Text("Diastolic (lower)", fontSize = 14.sp) },
                        suffix = { Text("mmHg") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GreenVital),
                        textStyle = LocalTextStyle.current.copy(fontSize = 18.sp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text("Normal: 90/60 – 120/80 mmHg", fontSize = 12.sp, color = TextHint)
            }

            // Heart Rate
            SectionCard("💓 Heart Rate") {
                OutlinedTextField(
                    value = heartRate, onValueChange = { heartRate = it },
                    label = { Text("Heart Rate", fontSize = 14.sp) },
                    suffix = { Text("bpm") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GreenVital),
                    textStyle = LocalTextStyle.current.copy(fontSize = 18.sp)
                )
                Text("Normal: 60 – 100 bpm", fontSize = 12.sp, color = TextHint)
            }

            // Glucose
            SectionCard("🩸 Blood Glucose") {
                OutlinedTextField(
                    value = glucose, onValueChange = { glucose = it },
                    label = { Text("Glucose Level", fontSize = 14.sp) },
                    suffix = { Text("mg/dL") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GreenVital),
                    textStyle = LocalTextStyle.current.copy(fontSize = 18.sp)
                )
                Text("Fasting normal: 70 – 100 mg/dL", fontSize = 12.sp, color = TextHint)
            }

            // Weight
            SectionCard("⚖️ Weight") {
                OutlinedTextField(
                    value = weight, onValueChange = { weight = it },
                    label = { Text("Weight", fontSize = 14.sp) },
                    suffix = { Text("kg") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GreenVital),
                    textStyle = LocalTextStyle.current.copy(fontSize = 18.sp)
                )
            }

            OutlinedTextField(
                value = notes, onValueChange = { notes = it },
                label = { Text("Notes / How are you feeling?", fontSize = 14.sp) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GreenVital),
                textStyle = LocalTextStyle.current.copy(fontSize = 16.sp)
            )

            Button(
                onClick = {
                    val log = VitalLog(
                        systolic = systolic.toIntOrNull(),
                        diastolic = diastolic.toIntOrNull(),
                        heartRate = heartRate.toIntOrNull(),
                        glucoseLevel = glucose.toFloatOrNull(),
                        weight = weight.toFloatOrNull(),
                        notes = notes.trim()
                    )
                    onSave(log)
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenVital)
            ) {
                Icon(Icons.Default.Check, null)
                Spacer(Modifier.width(8.dp))
                Text("Save Vital Signs", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}
