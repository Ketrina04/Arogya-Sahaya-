package com.mindmatrix.arogyaSahaya.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindmatrix.arogyaSahaya.data.model.Medication
import com.mindmatrix.arogyaSahaya.data.model.MedicationTiming
import com.mindmatrix.arogyaSahaya.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationsScreen(
    medications: List<Medication>,
    onAdd: () -> Unit,
    onRemove: (Int, String) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Medicines", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = { IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BluePrimary,
                    titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                containerColor = BluePrimary, contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Add Medicine", fontSize = 16.sp) }
            )
        }
    ) { pad ->
        if (medications.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("💊", fontSize = 64.sp)
                    Spacer(Modifier.height(16.dp))
                    Text("No medicines added yet", fontSize = 18.sp, color = TextSecondary)
                    Text("Tap the button below to add your first medicine",
                        fontSize = 14.sp, color = TextHint)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().background(BackgroundMain).padding(pad),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(Modifier.padding(14.dp)) {
                            Text("ℹ️", fontSize = 18.sp)
                            Spacer(Modifier.width(8.dp))
                            Text("Reminders are set automatically when you add a medicine. They work even when the phone screen is off.",
                                fontSize = 13.sp, color = Color(0xFF0D47A1), lineHeight = 20.sp)
                        }
                    }
                }
                items(medications) { med -> MedicationCard(med, onRemove) }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
private fun MedicationCard(med: Medication, onRemove: (Int, String) -> Unit) {
    var showConfirm by remember { mutableStateOf(false) }
    val pillColors = listOf(0xFFE53935, 0xFF1E88E5, 0xFF43A047, 0xFF8E24AA, 0xFFF57C00)
    val dotColor = Color(pillColors[med.id % pillColors.size])

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(12.dp).background(dotColor, RoundedCornerShape(6.dp)))
                Spacer(Modifier.width(10.dp))
                Text(med.name, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                    color = TextPrimary, modifier = Modifier.weight(1f))
                IconButton(onClick = { showConfirm = true }) {
                    Icon(Icons.Default.Delete, null, tint = Color(0xFFE53935))
                }
            }
            Spacer(Modifier.height(8.dp))
            InfoRow("Dosage", med.dosage)
            InfoRow("When", med.timings.joinToString(" · ") { it.label })
            InfoRow("With food", med.beforeAfterFood)
            if (med.notes.isNotEmpty()) InfoRow("Notes", med.notes)

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                med.timings.forEach { t ->
                    AssistChip(
                        onClick = {},
                        label = { Text(t.label, fontSize = 12.sp) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = BluePrimary.copy(0.1f), labelColor = BluePrimary
                        )
                    )
                }
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Remove Medicine?") },
            text = { Text("This will also cancel reminders for ${med.name}.") },
            confirmButton = {
                Button(onClick = { onRemove(med.id, med.name); showConfirm = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))) {
                    Text("Remove")
                }
            },
            dismissButton = { OutlinedButton(onClick = { showConfirm = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.padding(vertical = 2.dp)) {
        Text("$label: ", fontSize = 13.sp, color = TextHint, fontWeight = FontWeight.Medium)
        Text(value, fontSize = 13.sp, color = TextSecondary)
    }
}

// ── Add Medication Screen ─────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMedicationScreen(onSave: (Medication) -> Unit, onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var selectedTimings by remember { mutableStateOf(setOf<MedicationTiming>()) }
    var beforeAfterFood by remember { mutableStateOf("After Food") }
    var durationDays by remember { mutableStateOf("30") }
    var notes by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Medicine", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = { IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BluePrimary,
                    titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier.fillMaxSize().background(BackgroundMain).padding(pad)
                .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name, onValueChange = { name = it; nameError = false },
                label = { Text("Medicine Name *", fontSize = 16.sp) },
                isError = nameError,
                supportingText = { if (nameError) Text("Please enter medicine name") },
                modifier = Modifier.fillMaxWidth(),
                textStyle = LocalTextStyle.current.copy(fontSize = 18.sp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BluePrimary)
            )

            OutlinedTextField(
                value = dosage, onValueChange = { dosage = it },
                label = { Text("Dosage (e.g. 500mg, 1 tablet)", fontSize = 16.sp) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = LocalTextStyle.current.copy(fontSize = 18.sp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BluePrimary)
            )

            // Timing selector
            Text("When to take? *", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MedicationTiming.values().forEach { timing ->
                    val selected = timing in selectedTimings
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedTimings = if (selected) selectedTimings - timing
                            else selectedTimings + timing
                        },
                        label = { Text(timing.label, fontSize = 14.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BluePrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Before/After food
            Text("With Food?", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Before Food", "After Food", "With Food").forEach { option ->
                    FilterChip(
                        selected = beforeAfterFood == option,
                        onClick = { beforeAfterFood = option },
                        label = { Text(option, fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GreenVital,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            OutlinedTextField(
                value = durationDays, onValueChange = { durationDays = it },
                label = { Text("Duration (days)", fontSize = 16.sp) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = LocalTextStyle.current.copy(fontSize = 18.sp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BluePrimary)
            )

            OutlinedTextField(
                value = notes, onValueChange = { notes = it },
                label = { Text("Doctor's Notes (optional)", fontSize = 16.sp) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                textStyle = LocalTextStyle.current.copy(fontSize = 16.sp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BluePrimary)
            )

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    if (name.isBlank()) { nameError = true; return@Button }
                    if (selectedTimings.isEmpty()) return@Button
                    onSave(Medication(
                        name = name.trim(),
                        dosage = dosage.trim().ifEmpty { "As prescribed" },
                        timings = selectedTimings.toList(),
                        beforeAfterFood = beforeAfterFood,
                        durationDays = durationDays.toIntOrNull() ?: 30,
                        notes = notes.trim()
                    ))
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
            ) {
                Icon(Icons.Default.Check, null)
                Spacer(Modifier.width(8.dp))
                Text("Save Medicine & Set Reminder", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
