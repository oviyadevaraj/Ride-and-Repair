package com.example.rideandrepair

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

@Composable
fun WorkshopLoginScreen(onLoginSuccess: () -> Unit) {

    val context = LocalContext.current
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    val db = FirebaseFirestore.getInstance()
    val locationClient = LocationServices.getFusedLocationProviderClient(context)

    var workshopName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    var latitude by remember { mutableStateOf(0.0) }
    var longitude by remember { mutableStateOf(0.0) }

    var generatedOtp by remember { mutableStateOf("") }
    var enteredOtp by remember { mutableStateOf("") }

    var otpRequested by remember { mutableStateOf(false) }
    var otpVerified by remember { mutableStateOf(false) }
    var showOtpCard by remember { mutableStateOf(false) }

    var timer by remember { mutableStateOf(10) }
    var message by remember { mutableStateOf("") }

    fun fetchLocation() {
        locationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    latitude = location.latitude
                    longitude = location.longitude
                    message = "Location detected"
                } else {
                    message = "Location unavailable"
                }
            }
    }

    fun generateOtp() {
        generatedOtp = (100000..999999).random().toString()
        timer = 10
        showOtpCard = true
        message = "OTP Generated"
    }

    fun generateWorkshopId() = (100000..999999).random().toString()

    fun registerNewWorkshop() {
        val id = generateWorkshopId()
        val data = hashMapOf(
            "workshopId" to id,
            "workshopName" to workshopName,
            "ownerName" to ownerName,
            "email" to email,
            "phone" to phone,
            "latitude" to latitude,
            "longitude" to longitude,
            "isActive" to true,
            "createdAt" to System.currentTimeMillis()
        )

        db.collection("workshops").document(id).set(data).addOnSuccessListener {
            UserSession.saveWorkshopLogin(context, id)
            onLoginSuccess()
        }
    }

    fun checkWorkshopAndLogin() {
        db.collection("workshops")
            .whereEqualTo("phone", phone)
            .limit(1)
            .get()
            .addOnSuccessListener {
                if (!it.isEmpty) {
                    val doc = it.documents[0]
                    val id = doc.getString("workshopId") ?: doc.id
                    UserSession.saveWorkshopLogin(context, id)
                    onLoginSuccess()
                } else {
                    registerNewWorkshop()
                }
            }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        if (it) fetchLocation()
        else message = "Location permission denied"
    }

    LaunchedEffect(Unit) {
        if (
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            fetchLocation()
        }
    }

    LaunchedEffect(otpRequested) {
        if (otpRequested) {
            delay(1500)
            generateOtp()
            otpRequested = false
        }
    }

    LaunchedEffect(showOtpCard, timer) {
        if (showOtpCard && timer > 0) {
            delay(1000)
            timer--
        }
        if (showOtpCard && timer == 0) generateOtp()
    }

    Box(modifier = Modifier.fillMaxSize()) {

        if (showOtpCard) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Text("OTP", fontWeight = FontWeight.Bold)
                    Text(generatedOtp, fontSize = 18.sp)
                    Text("Regenerates in $timer sec", fontSize = 10.sp)
                }

                Spacer(Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                        .clickable {
                            clipboard.setPrimaryClip(
                                ClipData.newPlainText("OTP", generatedOtp)
                            )
                            message = "OTP Copied"
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("COPY")
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(50.dp))
            Text("Workshop Login", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(20.dp))

            OutlinedTextField(workshopName, { workshopName = it }, label = { Text("Workshop Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(ownerName, { ownerName = it }, label = { Text("Owner Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(phone, { phone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(20.dp))

            if (!otpVerified) {
                Button(
                    onClick = {
                        if (phone.length != 10) message = "Enter valid phone number"
                        else otpRequested = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Get OTP") }
            }

            if (showOtpCard && !otpVerified) {
                OutlinedTextField(enteredOtp, { enteredOtp = it }, label = { Text("Enter OTP") }, modifier = Modifier.fillMaxWidth())

                Button(
                    onClick = {
                        if (enteredOtp == generatedOtp) {
                            otpVerified = true
                            showOtpCard = false
                            message = "Verified"
                        } else message = "Invalid OTP"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Verify OTP") }
            }

            if (otpVerified) {
                Button(
                    onClick = { checkWorkshopAndLogin() },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Continue") }
            }

            Spacer(Modifier.height(15.dp))
            Text(message)
        }
    }
}