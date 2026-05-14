package com.mindmatrix.arogyaSahaya.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindmatrix.arogyaSahaya.data.model.MedicalProfile
import com.mindmatrix.arogyaSahaya.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    existing: MedicalProfile?,
    onSave: (MedicalProfile) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var age by remember { mutableStateOf(existing?.age?.toString() ?: "") }
    var gender by remember { mutableStateOf(existing?.gender ?: "Male") }
    var bloodGroup by remember { mutableStateOf(existing?.bloodGroup ?: "") }
    var conditions by remember { mutableStateOf(existing?.chronicConditions ?: "") }
    var allergies by remember { mutableStateOf(existing?.allergies ?: "") }
    var emergencyName by remember { mutableStateOf(existing?.emergencyName ?: "") }
    var emergencyContact by remember { mutableStateOf(existing?.emergencyContact ?: "") }
    var doctorName by remember { mutableStateOf(existing?.doctorName ?: "") }
    var doctorPhone by remember { mutableStateOf(existing?.doctorPhone ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Medical Profile", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionTitle("👤 Personal Information")

            ProfileField("Full Name", name, { name = it })
            ProfileField("Age", age, { age = it }, isNumber = true)

            Text("Gender", fontWeight = FontWeight.Medium, fontSize = 15.sp, color = TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Male", "Female", "Other").forEach { g ->
                    FilterChip(
                        selected = gender == g, onClick = { gender = g },
                        label = { Text(g, fontSize = 14.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BluePrimary, selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Text("Blood Group", fontWeight = FontWeight.Medium, fontSize = 15.sp, color = TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-").forEach { bg ->
                    FilterChip(
                        selected = bloodGroup == bg, onClick = { bloodGroup = bg },
                        label = { Text(bg, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BluePrimary, selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Divider()
            SectionTitle("🏥 Medical Information")
            ProfileField("Chronic Conditions (e.g. Diabetes, BP)", conditions, { conditions = it })
            ProfileField("Allergies (if any)", allergies, { allergies = it })
            ProfileField("Doctor's Name", doctorName, { doctorName = it })
            ProfileField("Doctor's Phone", doctorPhone, { doctorPhone = it }, isNumber = true)

            Divider()
            SectionTitle("🆘 Emergency Contact")
            ProfileField("Contact Name (Family member)", emergencyName, { emergencyName = it })
            ProfileField("Contact Phone Number", emergencyContact, { emergencyContact = it }, isNumber = true)

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    onSave(MedicalProfile(
                        name = name.trim(), age = age.toIntOrNull() ?: 0,
                        gender = gender, bloodGroup = bloodGroup,
                        chronicConditions = conditions.trim(), allergies = allergies.trim(),
                        emergencyName = emergencyName.trim(), emergencyContact = emergencyContact.trim(),
                        doctorName = doctorName.trim(), doctorPhone = doctorPhone.trim()
                    ))
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
            ) {
                Icon(Icons.Default.Check, null)
                Spacer(Modifier.width(8.dp))
                Text("Save Profile", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BluePrimary)
}

@Composable
private fun ProfileField(label: String, value: String, onValueChange: (String) -> Unit,
    isNumber: Boolean = false) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        label = { Text(label, fontSize = 14.sp) },
        modifier = Modifier.fillMaxWidth(),
        textStyle = LocalTextStyle.current.copy(fontSize = 17.sp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BluePrimary)
    )
}
