package com.example.rideandrepair

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

@Composable
fun UserLoginScreen(onLoginSuccess: () -> Unit) {

    val context = LocalContext.current
    val clipboard =
        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    val db = FirebaseFirestore.getInstance()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var emergencyContact by remember { mutableStateOf("") }
    var vehicleType by remember { mutableStateOf("") }
    var vehicleNumber by remember { mutableStateOf("") }
    var consent by remember { mutableStateOf(false) }

    var enteredOtp by remember { mutableStateOf("") }
    var generatedOtp by remember { mutableStateOf("") }

    var otpRequested by remember { mutableStateOf(false) }
    var otpVerified by remember { mutableStateOf(false) }
    var showOtpCard by remember { mutableStateOf(false) }

    var timer by remember { mutableStateOf(10) }
    var message by remember { mutableStateOf("") }

    var isExistingUser by remember { mutableStateOf(false) }

    fun generateOtp() {
        generatedOtp = (100000..999999).random().toString()
        timer = 10
        showOtpCard = true
        message = "OTP Generated"
    }

    fun generateUserId(): String {
        return (100000..999999).random().toString()
    }

    LaunchedEffect(otpRequested) {
        if (otpRequested) {
            delay(2000)
            generateOtp()
            otpRequested = false
        }
    }

    LaunchedEffect(showOtpCard, timer) {
        if (showOtpCard && timer > 0) {
            delay(1000)
            timer--
        }
        if (showOtpCard && timer == 0) {
            generateOtp()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        if (showOtpCard) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("OTP", fontWeight = FontWeight.Bold)
                    Text(generatedOtp, fontSize = 18.sp)
                    Text("Regenerates in $timer sec", fontSize = 10.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.background,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            clipboard.setPrimaryClip(
                                ClipData.newPlainText("OTP", generatedOtp)
                            )
                            message = "OTP Copied"
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("COPY", color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .padding(top = 70.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text("User Login", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                enabled = !otpVerified,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(15.dp))

            if (!otpVerified) {
                Button(
                    onClick = {
                        if (name.isEmpty() || phone.length != 10) {
                            message = "Enter name and valid phone"
                            return@Button
                        }
                        otpRequested = true
                        showOtpCard = false
                        message = "Generating OTP..."
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Get OTP")
                }
            }

            if (showOtpCard && !otpVerified) {

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = enteredOtp,
                    onValueChange = { enteredOtp = it },
                    label = { Text("Enter OTP") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (enteredOtp == generatedOtp) {
                            otpVerified = true
                            showOtpCard = false

                            db.collection("users")
                                .document(phone)
                                .get()
                                .addOnSuccessListener { doc ->
                                    if (doc.exists()) {
                                        isExistingUser = true
                                        UserSession.saveUser(
                                            context,
                                            doc.getString("name") ?: name,
                                            phone
                                        )
                                        onLoginSuccess()
                                    } else {
                                        isExistingUser = false
                                    }
                                }

                            message = "Phone Verified"
                        } else {
                            message = "Invalid OTP"
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Verify OTP")
                }
            }

            if (otpVerified && !isExistingUser) {

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = emergencyContact,
                    onValueChange = { emergencyContact = it },
                    label = { Text("Emergency Contact Number") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = vehicleType,
                    onValueChange = { vehicleType = it },
                    label = { Text("Vehicle Type") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = vehicleNumber,
                    onValueChange = { vehicleNumber = it },
                    label = { Text("Vehicle Number") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = consent,
                        onCheckedChange = { consent = it }
                    )
                    Text("I agree to Terms & Privacy Policy")
                }

                Spacer(modifier = Modifier.height(15.dp))

                Button(
                    onClick = {

                        if (emergencyContact.length != 10 ||
                            vehicleType.isEmpty() ||
                            !consent
                        ) {
                            message = "Fill all required details"
                            return@Button
                        }

                        val userId = generateUserId()

                        val userData = hashMapOf(
                            "userId" to userId,
                            "name" to name,
                            "phone" to phone,
                            "emergencyContact" to emergencyContact,
                            "vehicleType" to vehicleType,
                            "vehicleNumber" to vehicleNumber,
                            "consent" to consent,
                            "createdAt" to System.currentTimeMillis()
                        )

                        db.collection("users")
                            .document(phone)
                            .set(userData)

                        UserSession.saveUser(context, name, phone)
                        onLoginSuccess()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Continue")
                }
            }

            Spacer(modifier = Modifier.height(15.dp))
            Text(message)
        }
    }
}