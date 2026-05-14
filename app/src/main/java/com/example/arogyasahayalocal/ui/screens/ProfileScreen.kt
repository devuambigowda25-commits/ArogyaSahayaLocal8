package com.example.arogyasahayalocal.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.runtime.livedata.observeAsState
import com.example.arogyasahayalocal.ui.viewmodel.ProfileViewModel
import com.example.arogyasahayalocal.data.local.ProfileEntry
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(navController: NavController, profileViewModel: ProfileViewModel = viewModel()) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val currentUser = auth.currentUser
    val primaryColor = Color(0xFF006400) // Theme Green
    
    val scope = rememberCoroutineScope()
    val userProfile by profileViewModel.userProfile.observeAsState()

    // State for input fields
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(currentUser?.email ?: "") }
    var age by remember { mutableStateOf("") }
    var chronicConditions by remember { mutableStateOf("") }
    var emergencyContactName by remember { mutableStateOf("") }
    var emergencyContactPhone by remember { mutableStateOf("") }
    
    var isEditMode by remember { mutableStateOf(false) }

    // Load data from Room when it changes
    LaunchedEffect(userProfile) {
        userProfile?.let {
            name = it.fullName
            age = it.age
            chronicConditions = it.conditions
            emergencyContactName = it.emergencyName
            emergencyContactPhone = it.emergencyPhone
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Profile",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = primaryColor
            )
            Row {
                IconButton(onClick = { isEditMode = !isEditMode }) {
                    Icon(
                        if (isEditMode) Icons.Default.AccountCircle else Icons.Default.Edit, 
                        contentDescription = "Toggle Edit", 
                        tint = primaryColor
                    )
                }
                IconButton(onClick = {
                    auth.signOut()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }) {
                    Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.Red)
                }
            }
        }

        if (!isEditMode) {
            // VIEW MODE
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)) // Light Green
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Namaste,", fontSize = 16.sp, color = Color.Gray)
                    Text(name.ifEmpty { "User" }, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = primaryColor)
                    Text(email, color = Color.Gray, fontSize = 14.sp)
                }
            }

            Text("Health Information", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = primaryColor, modifier = Modifier.padding(bottom = 12.dp))
            
            InfoDisplayField(label = "Full Name", value = name, icon = Icons.Default.Person, primaryColor = primaryColor)
            InfoDisplayField(label = "Age", value = age, icon = Icons.Default.AccountCircle, primaryColor = primaryColor)
            InfoDisplayField(label = "Chronic Conditions", value = chronicConditions, icon = Icons.Default.Edit, primaryColor = primaryColor)

            Spacer(modifier = Modifier.height(16.dp))
            Text("Emergency Contact", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = primaryColor, modifier = Modifier.padding(bottom = 12.dp))
            
            InfoDisplayField(label = "Contact Name", value = emergencyContactName, icon = Icons.Default.Person, primaryColor = primaryColor)
            
            // EMERGENCY CALL CARD (Tap to Call)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clickable {
                        if (emergencyContactPhone.isNotEmpty()) {
                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:$emergencyContactPhone")
                            }
                            context.startActivity(intent)
                        } else {
                            Toast.makeText(context, "No phone number saved", Toast.LENGTH_SHORT).show()
                        }
                    },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Phone, contentDescription = "Call", tint = primaryColor)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Emergency Phone (Tap to Call)", fontSize = 12.sp, color = Color.Gray)
                        Text(
                            text = if (emergencyContactPhone.isEmpty()) "Not Set" else emergencyContactPhone,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (emergencyContactPhone.isEmpty()) Color.Red else Color.Black
                        )
                    }
                }
            }
            
            Button(
                onClick = { isEditMode = true },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
            ) {
                Text("Edit Profile Details")
            }

        } else {
            // EDIT MODE
            Text("Edit Health Profile", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = primaryColor, modifier = Modifier.padding(bottom = 16.dp))
            
            ProfileInput(value = name, onValueChange = { name = it }, label = "Full Name", icon = Icons.Default.Person, primaryColor = primaryColor)
            ProfileInput(value = age, onValueChange = { age = it }, label = "Age", keyboardType = KeyboardType.Number, primaryColor = primaryColor)
            ProfileInput(value = chronicConditions, onValueChange = { chronicConditions = it }, label = "Chronic Conditions", isMultiline = true, primaryColor = primaryColor)

            Spacer(modifier = Modifier.height(16.dp))
            Text("Emergency Contact Info", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = primaryColor, modifier = Modifier.padding(bottom = 12.dp))

            ProfileInput(value = emergencyContactName, onValueChange = { emergencyContactName = it }, label = "Contact Name", icon = Icons.Default.Person, primaryColor = primaryColor)
            ProfileInput(value = emergencyContactPhone, onValueChange = { emergencyContactPhone = it }, label = "Phone Number", keyboardType = KeyboardType.Phone, icon = Icons.Default.Phone, primaryColor = primaryColor)

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { isEditMode = false },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        if (name.isEmpty() || emergencyContactPhone.isEmpty()) {
                            Toast.makeText(context, "Name and Phone are required", Toast.LENGTH_SHORT).show()
                        } else {
                            profileViewModel.saveProfile(
                                name = name,
                                age = age,
                                conditions = chronicConditions,
                                emgName = emergencyContactName,
                                emgPhone = emergencyContactPhone
                            )
                            
                            // Also update Firebase for global consistency
                            currentUser?.uid?.let { uid ->
                                db.collection("users").document(uid).update("name", name)
                            }
                            
                            isEditMode = false
                            Toast.makeText(context, "Whole Profile Saved to Room", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                ) {
                    Text("Save Info", fontWeight = FontWeight.Bold)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun InfoDisplayField(label: String, value: String, icon: ImageVector, primaryColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = primaryColor)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(label, fontSize = 12.sp, color = Color.Gray)
                Text(
                    text = if (value.isEmpty()) "Not Set" else value,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (value.isEmpty()) Color.LightGray else Color.Black
                )
            }
        }
    }
}

@Composable
fun ProfileInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isMultiline: Boolean = false,
    icon: ImageVector? = null,
    primaryColor: Color,
    onIconClick: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = !isMultiline,
        minLines = if (isMultiline) 3 else 1,
        leadingIcon = icon?.let {
            {
                Icon(
                    it,
                    contentDescription = null,
                    tint = primaryColor,
                    modifier = if (onIconClick != null) Modifier.clickable { onIconClick() } else Modifier
                )
            }
        },
        trailingIcon = {
            Icon(
                Icons.Default.Edit,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = Color.LightGray
            )
        }
    )
}
