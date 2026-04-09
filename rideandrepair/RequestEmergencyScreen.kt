package com.example.rideandrepair

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.UUID

@Composable
fun RequestEmergencyScreen() {

    val context = LocalContext.current

    var serviceType by remember { mutableStateOf("Towing") }
    var issue by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("") }
    var canSendSms by remember { mutableStateOf(false) }

    val smsPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            canSendSms = granted
        }

    LaunchedEffect(Unit) {
        if (
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.SEND_SMS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            canSendSms = true
        } else {
            smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Select Service", fontSize = 16.sp)
        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = serviceType,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            readOnly = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text("Describe Your Problem", fontSize = 16.sp)
        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = issue,
            onValueChange = { issue = it },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            enabled = canSendSms,
            onClick = {
                statusMessage = "Sending SOS..."

                val userName = UserSession.getLoggedInUserName(context)
                val userPhone = UserSession.getLoggedInPhone(context)
                val requestId = UUID.randomUUID().toString()

                // ✅ STEP 1: Save FIRST before anything else
                val request = ServiceRequest(
                    id = requestId,
                    userName = userName,
                    userPhone = userPhone,
                    pickupLat = 0.0,
                    pickupLng = 0.0,
                    dropLat = 0.0,
                    dropLng = 0.0,
                    serviceType = serviceType,
                    issue = issue,
                    status = "PENDING",
                    workshopId = "workshop_1",
                    mode = "OFFLINE"
                )

                // ✅ Save to store first
                OfflineRequestStore.add(context, request)

                // ✅ Check immediately how many are saved
                val saved = OfflineRequestStore.getAll(context)
                android.util.Log.d("OFFLINE_DEBUG", "Saved count: ${saved.size}")
                android.util.Log.d("OFFLINE_DEBUG", "Saved items: $saved")

                // ✅ STEP 2: Send SMS after saving
                OfflineSOSManager.sendOfflineSOS(
                    context = context,
                    serviceType = serviceType,
                    issue = issue,
                    userPhone = userPhone
                )

                // ✅ Show count in status so we know it worked
                statusMessage = "Emergency request sent! 🚀 (${saved.size} requests saved)"
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("REQUEST EMERGENCY HELP")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(statusMessage)
    }
}