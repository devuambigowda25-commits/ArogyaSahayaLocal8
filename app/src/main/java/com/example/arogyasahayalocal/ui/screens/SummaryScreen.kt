package com.example.arogyasahayalocal.ui.screens

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.arogyasahayalocal.ui.viewmodel.ProfileViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.livedata.observeAsState
import com.example.arogyasahayalocal.ui.viewmodel.HealthViewModel
import java.text.SimpleDateFormat
import java.util.*

import androidx.compose.ui.res.stringResource
import com.example.arogyasahayalocal.R

@Composable
fun SummaryScreen(viewModel: HealthViewModel, profileViewModel: ProfileViewModel = viewModel()) {
    val context = LocalContext.current
    val medicines by viewModel.allMedicines.collectAsState()
    val vitals by viewModel.latestVitals.collectAsState()
    
    val userProfile by profileViewModel.userProfile.observeAsState()
    val userName = userProfile?.fullName ?: "User"

    val latestVital = vitals.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.health_summary),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = stringResource(R.string.name_label, userName), fontSize = 18.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(text = stringResource(R.string.medicines_label), fontWeight = FontWeight.Bold)
                if (medicines.isEmpty()) {
                    Text(text = stringResource(R.string.no_medicines))
                } else {
                    medicines.forEach { med ->
                        Text(text = "• ${med.name} (${med.mealTiming} - ${med.time})")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(text = stringResource(R.string.latest_vitals_label), fontWeight = FontWeight.Bold)
                if (latestVital == null) {
                    Text(text = stringResource(R.string.no_vitals))
                } else {
                    Text(text = stringResource(R.string.bp_label, latestVital.bloodPressure))
                    Text(text = stringResource(R.string.heart_rate_label, latestVital.heartRate.toString()))
                    Text(text = stringResource(R.string.temp_label, latestVital.temperature.toString()))
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val summaryText = buildSummaryText(context, userName, medicines, latestVital)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, summaryText)
                }
                context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_via)))
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF25D366)) // WhatsApp Green
        ) {
            Text(stringResource(R.string.share_summary), color = androidx.compose.ui.graphics.Color.White)
        }
    }
}

private fun buildSummaryText(
    context: Context,
    name: String,
    medicines: List<com.example.arogyasahayalocal.data.model.Medicine>,
    latestVital: com.example.arogyasahayalocal.data.model.VitalLog?
): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val currentDate = sdf.format(Date())

    val sb = StringBuilder()
    sb.append("--------------------------------\n")
    sb.append(context.getString(R.string.health_summary)).append("\n\n")
    sb.append(context.getString(R.string.name_label, name)).append("\n\n")
    
    sb.append(context.getString(R.string.medicines_label)).append("\n")
    if (medicines.isEmpty()) {
        sb.append(context.getString(R.string.no_medicines)).append("\n")
    } else {
        medicines.forEach { med ->
            sb.append("- ${med.name} (${med.mealTiming} - ${med.time})\n")
        }
    }

    sb.append("\n").append(context.getString(R.string.latest_vitals_label)).append("\n")
    if (latestVital != null) {
        sb.append(context.getString(R.string.bp_label, latestVital.bloodPressure)).append("\n")
        sb.append(context.getString(R.string.heart_rate_label, latestVital.heartRate.toString())).append("\n")
        sb.append(context.getString(R.string.temp_label, latestVital.temperature.toString())).append("\n")
    } else {
        sb.append(context.getString(R.string.no_vitals)).append("\n")
    }

    sb.append(context.getString(R.string.generated_on, currentDate))
    sb.append("--------------------------------")
    
    return sb.toString()
}
