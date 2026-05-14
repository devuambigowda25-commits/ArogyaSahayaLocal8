package com.example.arogyasahayalocal.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.arogyasahayalocal.data.model.VitalLog
import com.example.arogyasahayalocal.ui.viewmodel.HealthViewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun TrackerScreen(viewModel: HealthViewModel) {
    val vitals by viewModel.latestVitals.collectAsState()
    var heartRate by remember { mutableStateOf("") }
    var bp by remember { mutableStateOf("") }
    var temp by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Vital Logs", fontSize = 24.sp, modifier = Modifier.padding(bottom = 16.dp))

        OutlinedTextField(
            value = heartRate,
            onValueChange = { if (it.all { char -> char.isDigit() }) heartRate = it },
            label = { Text("Heart Rate (bpm)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        OutlinedTextField(
            value = bp,
            onValueChange = { bp = it },
            label = { Text("BP (e.g. 120/80)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = temp,
            onValueChange = { if (it.isEmpty() || it.toDoubleOrNull() != null || it == ".") temp = it },
            label = { Text("Temperature (°C)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )

        Button(
            onClick = {
                val hrInt = heartRate.toIntOrNull()
                val tempFloat = temp.toFloatOrNull()
                if (hrInt != null && tempFloat != null) {
                    viewModel.addVital(hrInt, bp, tempFloat)
                    heartRate = ""; bp = ""; temp = ""
                }
            },
            enabled = heartRate.isNotEmpty() && bp.isNotEmpty() && temp.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Text("Log Vitals")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Heart Rate Trend (Last 7 Logs)", fontSize = 18.sp)
        
        HeartRateChart(vitals)
    }
}

@Composable
fun HeartRateChart(vitals: List<VitalLog>) {
    AndroidView(
        factory = { context ->
            LineChart(context).apply {
                description.isEnabled = false
                setTouchEnabled(true)
                setPinchZoom(true)
            }
        },
        update = { chart: LineChart ->
            val entries = vitals.reversed().mapIndexed { index, vitalLog ->
                Entry(index.toFloat(), vitalLog.heartRate.toFloat())
            }
            val dataSet = LineDataSet(entries, "Heart Rate").apply {
                color = android.graphics.Color.RED
                setCircleColor(android.graphics.Color.RED)
                lineWidth = 2f
                circleRadius = 4f
                setDrawValues(false)
            }
            chart.data = LineData(dataSet)
            chart.invalidate()
        },
        modifier = Modifier.fillMaxWidth().height(200.dp)
    )
}
