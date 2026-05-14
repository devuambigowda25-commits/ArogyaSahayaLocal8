package com.example.arogyasahayalocal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.WorkManager
import com.example.arogyasahayalocal.ui.viewmodel.HealthViewModel
import com.example.arogyasahayalocal.ui.viewmodel.HomeViewModel
import com.example.arogyasahayalocal.ui.screens.*
import com.example.arogyasahayalocal.ui.components.HospitalCard
import com.example.arogyasahayalocal.utils.LocationHelper
import coil.compose.AsyncImage
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

import android.net.Uri
import android.content.Intent
import android.widget.Toast
import com.example.arogyasahayalocal.data.local.ProfileEntry
import com.example.arogyasahayalocal.ui.viewmodel.ProfileViewModel
import androidx.compose.runtime.livedata.observeAsState
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.content.Context
import com.example.arogyasahayalocal.utils.LocaleHelper
import androidx.compose.ui.res.stringResource

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val lang = LocaleHelper.getLanguage(newBase)
        super.attachBaseContext(LocaleHelper.setLocale(newBase, lang))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ArogyaTheme {
                ArogyaApp()
            }
        }
    }
}

@Composable
fun ArogyaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = androidx.compose.ui.graphics.Color(0xFF006400), // High contrast green
            secondary = androidx.compose.ui.graphics.Color(0xFFB22222)
        ),
        typography = Typography(
            bodyLarge = androidx.compose.ui.text.TextStyle(fontSize = 20.sp),
            titleLarge = androidx.compose.ui.text.TextStyle(fontSize = 24.sp)
        ),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArogyaApp() {
    val navController = rememberNavController()
    val healthViewModel: HealthViewModel = viewModel()
    val homeViewModel: HomeViewModel = viewModel()
    val context = LocalContext.current
    val workManager = WorkManager.getInstance(context)
    val profileViewModel: ProfileViewModel = viewModel()
    val userProfile by profileViewModel.userProfile.observeAsState()
    val auth = FirebaseAuth.getInstance()

    var userName by remember { mutableStateOf("User") }
    var showLanguageDialog by remember { mutableStateOf(false) }

    LaunchedEffect(userProfile) {
        userProfile?.let {
            userName = it.fullName
        }
    }

    if (showLanguageDialog) {
        LanguageSelectionDialog(
            onDismiss = { showLanguageDialog = false },
            onLanguageSelected = { langCode ->
                LocaleHelper.saveLanguage(context, langCode)
                // Recreate activity to apply changes
                (context as? MainActivity)?.recreate()
            }
        )
    }

    // Get current destination to highlight the correct tab
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        topBar = {
            val isAuthScreen = currentRoute == "splash" || currentRoute == "login" || currentRoute?.startsWith("otp") == true
            if (!isAuthScreen) {
                TopAppBar(
                    title = {
                        Column {
                            Text(stringResource(id = R.string.namaste), fontSize = 16.sp, fontWeight = FontWeight.Normal)
                            Text(userName, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    actions = {
                        IconButton(onClick = { showLanguageDialog = true }) {
                            Icon(Icons.Default.Settings, contentDescription = "Change Language")
                        }
                        IconButton(onClick = {
                            auth.signOut()
                            com.example.arogyasahayalocal.utils.Prefs.logout(context)
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                        }
                        IconButton(onClick = { navController.navigate("profile") }) {
                            Icon(Icons.Default.AccountCircle, contentDescription = "Profile", modifier = Modifier.size(36.dp))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            }
        },
        bottomBar = {
            val isAuthScreen = currentRoute == "splash" || currentRoute == "login" || currentRoute?.startsWith("otp") == true
            if (currentRoute != "sos" && !isAuthScreen) {
                NavigationBar {
                    val items = listOf(
                        Triple("home", "Home", Icons.Default.Home),
                        Triple("pill", "Pills", Icons.Default.DateRange),
                        Triple("tracker", "Tracker", Icons.AutoMirrored.Filled.List),
                        Triple("asha", "ASHA", Icons.Default.Email),
                        Triple("profile", "Profile", Icons.Default.Person)
                    )
                    items.forEach { (route, label, icon) ->
                        NavigationBarItem(
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) },
                            selected = currentRoute == route,
                            onClick = {
                                if (currentRoute != route) {
                                    navController.navigate(route) {
                                        popUpTo(navController.graph.startDestinationId) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("splash") { SplashScreen(navController) }
            composable("login") { LoginScreen(navController) }
            composable("otp/{verificationId}") { backStackEntry ->
                val verificationId = backStackEntry.arguments?.getString("verificationId") ?: ""
                OtpScreen(navController, verificationId)
            }
            composable("home") { HomeScreen(navController, homeViewModel, userName) }
            composable("pill") { PillScreen(healthViewModel, workManager) }
            composable("tracker") { TrackerScreen(healthViewModel) }
            composable("asha") { AshaScreen(healthViewModel) }
            composable("summary") { SummaryScreen(healthViewModel) }
            composable("profile") { ProfileScreen(navController) }
            composable("sos") { SOSScreen() }
        }
    }
}

@Composable
fun LanguageSelectionDialog(onDismiss: () -> Unit, onLanguageSelected: (String) -> Unit) {
    val languages = listOf("English" to "en", "Hindi" to "hi", "Kannada" to "kn")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose Language") },
        text = {
            Column {
                languages.forEach { (name, code) ->
                    Text(
                        text = name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onLanguageSelected(code)
                                onDismiss()
                            }
                            .padding(16.dp),
                        fontSize = 18.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun HomeScreen(navController: NavController, homeViewModel: HomeViewModel, userName: String) {
    val context = LocalContext.current
    val hospitals by homeViewModel.hospitals
    val isLoading by homeViewModel.isLoading
    val locationHelper = remember { LocationHelper(context) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            locationHelper.getLastLocation(
                onSuccess = { location ->
                    location?.let { homeViewModel.fetchNearbyHospitals(it) }
                },
                onFailure = { /* Handle error */ }
            )
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            locationHelper.getLastLocation(
                onSuccess = { location ->
                    location?.let { homeViewModel.fetchNearbyHospitals(it) }
                },
                onFailure = { /* Handle error */ }
            )
        } else {
            permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(stringResource(id = R.string.namaste), fontSize = 20.sp, color = Color.Gray)
                Text(userName, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    FeatureCard(stringResource(id = R.string.medications) + " 💊", Modifier.weight(1f)) { navController.navigate("pill") }
                    FeatureCard(stringResource(id = R.string.vital_logs) + " ❤️", Modifier.weight(1f)) { navController.navigate("tracker") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    FeatureCard(stringResource(id = R.string.asha_connect) + " 🏥", Modifier.weight(1f)) { navController.navigate("asha") }
                    FeatureCard(stringResource(id = R.string.summary) + " 📄", Modifier.weight(1f)) { navController.navigate("summary") }
                }
            }
        }

        item {
            Button(
                onClick = { navController.navigate("sos") },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text(stringResource(id = R.string.emergency_sos), fontSize = 20.sp, color = Color.White)
            }
        }

        item {
            Text(stringResource(id = R.string.nearby_hospitals), fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
        }

        val error by homeViewModel.error
        if (isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Fetching nearby hospitals...", fontSize = 14.sp, color = Color.Gray)
                    }
                }
            }
        } else if (error != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(stringResource(id = R.string.hospital_info), fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                        Text("To see hospitals inside the app, a Google API key is required.", fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                locationHelper.getLastLocation(
                                    onSuccess = { location ->
                                        location?.let {
                                            openNearbyHospitalsInMaps(context, it.latitude, it.longitude)
                                        } ?: Toast.makeText(context, "Please turn on GPS", Toast.LENGTH_SHORT).show()
                                    },
                                    onFailure = { Toast.makeText(context, "Could not get location", Toast.LENGTH_SHORT).show() }
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100))
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(id = R.string.open_maps))
                        }
                    }
                }
            }
        } else if (hospitals.isEmpty()) {
            item {
                Text("No hospitals found nearby.", modifier = Modifier.padding(16.dp))
            }
        } else {
            items(hospitals) { hospital ->
                HospitalCard(hospital)
            }
        }
    }
}

@Composable
fun FeatureCard(title: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.height(100.dp).clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
    }
}

private fun openNearbyHospitalsInMaps(context: android.content.Context, lat: Double, lon: Double) {
    val uri = Uri.parse("geo:$lat,$lon?q=hospitals")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    intent.setPackage("com.google.android.apps.maps")
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        // Fallback if Google Maps is not installed
        val fallbackIntent = Intent(Intent.ACTION_VIEW, uri)
        context.startActivity(fallbackIntent)
    }
}

@Composable
fun SOSScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Button(onClick = {
            val intent = android.content.Intent(android.content.Intent.ACTION_DIAL, android.net.Uri.parse("tel:108"))
            context.startActivity(intent)
        }) {
            Text("Call 108 Now", fontSize = 24.sp)
        }
    }
}
