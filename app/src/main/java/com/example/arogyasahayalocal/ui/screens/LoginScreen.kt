package com.example.arogyasahayalocal.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

// Helper function to find Activity from Context
fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun LoginScreen(navController: NavController) {
    var phoneNumber by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val primaryColor = Color(0xFF006400)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Arogya Sahaya",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = primaryColor
        )
        Text(text = "Your Healthcare Companion", color = Color.Gray, modifier = Modifier.padding(bottom = 32.dp))

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { if (it.all { char -> char.isDigit() } && it.length <= 10) phoneNumber = it },
            label = { Text("Phone Number") },
            prefix = { Text("+91 ") },
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = primaryColor) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {
            CircularProgressIndicator(color = primaryColor)
        } else {
            Button(
                onClick = {
                    val activity = context.findActivity()
                    if (activity == null) {
                        Toast.makeText(context, "Internal Error: Activity not found", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    if (phoneNumber.length == 10) {
                        isLoading = true
                        val options = PhoneAuthOptions.newBuilder(auth)
                            .setPhoneNumber("+91$phoneNumber")
                            .setTimeout(60L, TimeUnit.SECONDS)
                            .setActivity(activity)
                            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                                    isLoading = false
                                    // Auto-verification handled if possible
                                }

                                override fun onVerificationFailed(e: FirebaseException) {
                                    isLoading = false
                                    Log.e("FirebaseAuth", "Verification failed", e)
                                    
                                    val message = when (e) {
                                        is FirebaseAuthException -> {
                                            when (e.errorCode) {
                                                "ERROR_CONFIGURATION_NOT_FOUND" -> "Firebase configuration missing. Check SHA-1/Phone Auth."
                                                "ERROR_INVALID_PHONE_NUMBER" -> "The phone number is invalid."
                                                else -> e.localizedMessage
                                            }
                                        }
                                        else -> e.localizedMessage
                                    }
                                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                }

                                override fun onCodeSent(
                                    verificationId: String,
                                    token: PhoneAuthProvider.ForceResendingToken
                                ) {
                                    isLoading = false
                                    navController.navigate("otp/$verificationId")
                                }
                            })
                            .build()
                        PhoneAuthProvider.verifyPhoneNumber(options)
                    } else {
                        Toast.makeText(context, "Enter valid 10-digit number", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
            ) {
                Text("Send OTP", fontSize = 18.sp, color = Color.White)
            }
        }
    }
}
