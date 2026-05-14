package com.mindmatrix.arogyaSahaya.ui.screens

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.mindmatrix.arogyaSahaya.data.model.VitalLog
import com.mindmatrix.arogyaSahaya.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VitalChartScreen(vitals: List<VitalLog>, onBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Blood Pressure", "Heart Rate", "Glucose")
    val sdf = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("7-Day Trend", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = { IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF6A1B9A),
                    titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(BackgroundMain).padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                // Tab Row
                TabRow(selectedTabIndex = selectedTab,
                    containerColor = SurfaceCard,
                    contentColor = BluePrimary
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title, fontSize = 13.sp) }
                        )
                    }
                }
            }

            item {
                if (vitals.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard)
                    ) {
                        Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("📊", fontSize = 48.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("No data yet", color = TextSecondary)
                                Text("Log your vitals to see the trend graph",
                                    color = TextHint, fontSize = 12.sp)
                            }
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                when (selectedTab) {
                                    0 -> "Blood Pressure (mmHg)"
                                    1 -> "Heart Rate (bpm)"
                                    else -> "Blood Glucose (mg/dL)"
                                },
                                fontWeight = FontWeight.Bold, color = TextPrimary,
                                fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp)
                            )

                            AndroidView(
                                factory = { ctx ->
                                    LineChart(ctx).apply {
                                        description.isEnabled = false
                                        legend.isEnabled = true
                                        setTouchEnabled(true)
                                        isDragEnabled = true
                                        setScaleEnabled(false)
                                        xAxis.position = XAxis.XAxisPosition.BOTTOM
                                        xAxis.granularity = 1f
                                        xAxis.textColor = AndroidColor.GRAY
                                        xAxis.textSize = 10f
                                        axisRight.isEnabled = false
                                        axisLeft.textColor = AndroidColor.GRAY
                                        axisLeft.textSize = 11f
                                    }
                                },
                                update = { chart ->
                                    val labels = vitals.map { sdf.format(Date(it.timestamp)) }
                                    chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)

                                    val dataSets = mutableListOf<ILineDataSet>()

                                    when (selectedTab) {
                                        0 -> {
                                            val sys = vitals.mapIndexedNotNull { i, v ->
                                                v.systolic?.let { Entry(i.toFloat(), it.toFloat()) }
                                            }
                                            val dia = vitals.mapIndexedNotNull { i, v ->
                                                v.diastolic?.let { Entry(i.toFloat(), it.toFloat()) }
                                            }
                                            if (sys.isNotEmpty()) dataSets.add(
                                                LineDataSet(sys, "Systolic").apply {
                                                    color = AndroidColor.RED
                                                    setCircleColor(AndroidColor.RED)
                                                    lineWidth = 2.5f; circleRadius = 4f
                                                    valueTextSize = 10f
                                                })
                                            if (dia.isNotEmpty()) dataSets.add(
                                                LineDataSet(dia, "Diastolic").apply {
                                                    color = AndroidColor.BLUE
                                                    setCircleColor(AndroidColor.BLUE)
                                                    lineWidth = 2.5f; circleRadius = 4f
                                                    valueTextSize = 10f
                                                })
                                        }
                                        1 -> {
                                            val hr = vitals.mapIndexedNotNull { i, v ->
                                                v.heartRate?.let { Entry(i.toFloat(), it.toFloat()) }
                                            }
                                            if (hr.isNotEmpty()) dataSets.add(
                                                LineDataSet(hr, "Heart Rate").apply {
                                                    color = AndroidColor.parseColor("#E91E63")
                                                    setCircleColor(AndroidColor.parseColor("#E91E63"))
                                                    lineWidth = 2.5f; circleRadius = 4f
                                                    valueTextSize = 10f
                                                })
                                        }
                                        else -> {
                                            val gl = vitals.mapIndexedNotNull { i, v ->
                                                v.glucoseLevel?.let { Entry(i.toFloat(), it) }
                                            }
                                            if (gl.isNotEmpty()) dataSets.add(
                                                LineDataSet(gl, "Glucose").apply {
                                                    color = AndroidColor.parseColor("#FF6D00")
                                                    setCircleColor(AndroidColor.parseColor("#FF6D00"))
                                                    lineWidth = 2.5f; circleRadius = 4f
                                                    valueTextSize = 10f
                                                })
                                        }
                                    }

                                    if (dataSets.isNotEmpty()) {
                                        chart.data = LineData(dataSets)
                                        chart.invalidate()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(220.dp)
                            )
                        }
                    }
                }
            }

            // Recent vitals list
            item {
                Text("Recent Readings", fontWeight = FontWeight.Bold,
                    fontSize = 16.sp, color = TextPrimary)
            }

            if (vitals.isEmpty()) {
                item {
                    Text("No readings yet. Log your vitals to see them here.",
                        color = TextHint, fontSize = 13.sp, modifier = Modifier.padding(4.dp))
                }
            } else {
                items(vitals.take(10)) { vital ->
                    VitalHistoryRow(vital, sdf)
                }
            }
        }
    }
}

@Composable
private fun VitalHistoryRow(vital: VitalLog, sdf: SimpleDateFormat) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(sdf.format(Date(vital.timestamp)),
                fontSize = 12.sp, color = TextHint, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (vital.systolic != null)
                    VitalBadge("❤️ ${vital.systolic}/${vital.diastolic}", "BP")
                if (vital.heartRate != null)
                    VitalBadge("💓 ${vital.heartRate}", "bpm")
                if (vital.glucoseLevel != null)
                    VitalBadge("🩸 ${vital.glucoseLevel.toInt()}", "mg/dL")
                if (vital.weight != null)
                    VitalBadge("⚖️ ${vital.weight}", "kg")
            }
            if (vital.notes.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(vital.notes, fontSize = 12.sp, color = TextHint)
            }
        }
    }
}

@Composable
private fun VitalBadge(value: String, unit: String) {
    Column {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
        Text(unit, fontSize = 10.sp, color = TextHint)
    }
}
