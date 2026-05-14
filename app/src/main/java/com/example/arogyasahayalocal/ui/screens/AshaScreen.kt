package com.example.arogyasahayalocal.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.arogyasahayalocal.data.model.AshaWorker
import com.example.arogyasahayalocal.data.model.HealthCamp
import com.example.arogyasahayalocal.ui.viewmodel.HealthViewModel

import androidx.compose.ui.res.stringResource
import com.example.arogyasahayalocal.R

@Composable
fun AshaScreen(viewModel: HealthViewModel = viewModel()) {
    val ashaCamps by viewModel.ashaCamps.collectAsState()
    val ashaWorkers = listOf(
        AshaWorker(1, "Smt. Sunita Devi", "9876543210", "Gopalpur"),
        AshaWorker(2, "Smt. Kavita Bai", "8765432109", "Ramnagar"),
        AshaWorker(3, "Smt. Meena Singh", "7654321098", "Sitapur")
    )
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.health_camps), 
                fontSize = 24.sp, 
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (ashaCamps.isEmpty()) {
                IconButton(onClick = { viewModel.addDummyCamp() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Seed Data", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))

        if (ashaCamps.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.no_camps), fontSize = 14.sp, color = Color.Gray, textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(
                modifier = Modifier.heightIn(max = 300.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(ashaCamps) { camp ->
                    HealthCampCard(camp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(color = Color.LightGray, thickness = 1.dp)
        Spacer(modifier = Modifier.height(24.dp))

        Text(stringResource(R.string.asha_workers), fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(ashaWorkers) { worker ->
                AshaWorkerItem(worker) {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${worker.phone}"))
                    context.startActivity(intent)
                }
            }
        }
    }
}


@Composable
fun HealthCampCard(camp: HealthCamp) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Date Section
            Box(
                modifier = Modifier
                    .size(width = 80.dp, height = 65.dp)
                    .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = camp.date.replace(" ", "\n").uppercase(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF2E7D32),
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Details Section
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = camp.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = camp.location,
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
                Text(
                    text = camp.time,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF2E7D32)
                )
            }
        }
    }
}

@Composable
fun AshaWorkerItem(worker: AshaWorker, onCall: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9))
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(worker.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.area, worker.area), fontSize = 15.sp, color = Color.Gray)
                Text(stringResource(R.string.phone, worker.phone), fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
            }
            FilledIconButton(
                onClick = onCall,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Call, contentDescription = "Call", tint = Color.White)
            }
        }
    }
}
