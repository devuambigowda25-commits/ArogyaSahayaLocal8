package com.example.arogyasahayalocal.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.work.*
import com.example.arogyasahayalocal.data.model.Medicine
import com.example.arogyasahayalocal.ui.viewmodel.HealthViewModel
import com.example.arogyasahayalocal.worker.ReminderWorker
import java.util.concurrent.TimeUnit

@Composable
fun PillScreen(viewModel: HealthViewModel, workManager: WorkManager) {
    val medicines by viewModel.allMedicines.collectAsState()
    var name by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var mealTiming by remember { mutableStateOf("After Breakfast") }
    var expanded by remember { mutableStateOf(false) }

    val mealOptions = listOf(
        "Before Breakfast", "After Breakfast",
        "Before Lunch", "After Lunch",
        "Before Dinner", "After Dinner"
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Medicine Reminders", fontSize = 24.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Medicine Name") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = time,
                onValueChange = { time = it },
                label = { Text("Time (e.g. 05:30 PM)") },
                modifier = Modifier.weight(1f)
            )

            Box(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = mealTiming,
                    onValueChange = { },
                    label = { Text("Meal Timing") },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { expanded = !expanded }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    }
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.fillMaxWidth(0.5f)
                ) {
                    mealOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                mealTiming = option
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        Button(
            onClick = {
                if (name.isNotEmpty() && time.isNotEmpty()) {
                    viewModel.addMedicine(name, time, mealTiming)
                    scheduleReminder(workManager)
                    name = ""
                    time = ""
                }
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
        ) {
            Text("Add Reminder")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(medicines) { medicine ->
                MedicineItem(medicine, onDelete = { viewModel.deleteMedicine(medicine) })
            }
        }
    }
}

@Composable
fun MedicineItem(medicine: Medicine, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(medicine.name, fontSize = 20.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                Text("${medicine.mealTiming} - ${medicine.time}", fontSize = 16.sp, color = Color.Gray)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
            }
        }
    }
}

private fun scheduleReminder(workManager: WorkManager) {
    val reminderRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
        .setInitialDelay(10, TimeUnit.SECONDS) // Simple test delay
        .build()
    workManager.enqueue(reminderRequest)
}
