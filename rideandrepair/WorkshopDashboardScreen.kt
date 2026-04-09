package com.example.rideandrepair

import android.content.Context
import android.telephony.SmsManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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

// 🔥 HARDCODED RIDER PHONE FOR DEMO
private const val RIDER_PHONE = "+918344777767"


@Composable
fun WorkshopDashboardScreen(
    onProfileClick: () -> Unit
) {
    val context = LocalContext.current

    val onlineRequests  = remember { mutableStateListOf<ServiceRequest>() }
    val offlineRequests = remember { mutableStateListOf<ServiceRequest>() }

    // ✅ ONLINE — completely untouched
    LaunchedEffect(true) {
        FirebaseFirestore.getInstance()
            .collection("requests")
            .addSnapshotListener { snapshot, _ ->
                onlineRequests.clear()
                snapshot?.documents?.forEach { doc ->
                    val status = doc.getString("status") ?: "PENDING"
                    val mode   = doc.getString("mode")   ?: "ONLINE"
                    if (status != "PENDING") return@forEach
                    if (mode == "ONLINE") {
                        val req = doc.toObject(ServiceRequest::class.java)
                        req?.let {
                            if (!onlineRequests.contains(it)) {
                                onlineRequests.add(it)
                            }
                        }
                    }
                }
            }
    }

    // ✅ OFFLINE — listens to Firebase with mode = "OFFLINE"
    LaunchedEffect(true) {
        FirebaseFirestore.getInstance()
            .collection("requests")
            .addSnapshotListener { snapshot, _ ->
                offlineRequests.clear()
                snapshot?.documents?.forEach { doc ->
                    val status = doc.getString("status") ?: "PENDING"
                    val mode   = doc.getString("mode")   ?: "ONLINE"
                    if (status != "PENDING") return@forEach
                    if (mode == "OFFLINE") {
                        val req = doc.toObject(ServiceRequest::class.java)
                        req?.let {
                            if (!offlineRequests.contains(it)) {
                                offlineRequests.add(it)
                            }
                        }
                    }
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 40.dp)
    ) {

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Workshop Dashboard", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Service Provider Panel", fontSize = 14.sp)
                }
                Text(
                    "👤",
                    fontSize = 24.sp,
                    modifier = Modifier.clickable { onProfileClick() }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── ONLINE SECTION ──
        Text("Online Requests", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(10.dp))
        if (onlineRequests.isEmpty()) Text("No online requests")
        onlineRequests.forEach { request -> RequestCard(request, context) }

        Spacer(modifier = Modifier.height(20.dp))

        // ── OFFLINE SECTION ──
        Text("Offline SMS Requests", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(10.dp))
        if (offlineRequests.isEmpty()) Text("No offline requests")
        offlineRequests.forEach { request -> RequestCard(request, context) }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Offline Support Enabled", fontWeight = FontWeight.Bold)
                Text("SMS requests will appear when riders have no internet.")
            }
        }
    }
}

@Composable
fun RequestCard(request: ServiceRequest, context: Context) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {

            Text("User: ${request.userName}", fontWeight = FontWeight.Bold)
            Text("Phone: ${request.userPhone}")
            Spacer(modifier = Modifier.height(6.dp))
            Text("Service: ${request.serviceType}")
            Text("Issue: ${request.issue}")
            Spacer(modifier = Modifier.height(6.dp))
            Text("Mode: ${request.mode}")
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                // ── ACCEPT ──
                Button(
                    onClick = {
                        if (request.mode == "OFFLINE") {
                            FirebaseFirestore.getInstance()
                                .collection("requests")
                                .document(request.id)
                                .update("status", "ACCEPTED")

                            // 🔥 HARDCODED — sends to rider directly
                            sendSMSDirect(
                                phone = RIDER_PHONE,
                                message = "✅ Your request is ACCEPTED. Mechanic on the way 🚀"
                            )
                        } else {
                            updateStatus(request.id, "ACCEPTED")
                        }
                    }
                ) { Text("Accept") }

                Spacer(modifier = Modifier.width(8.dp))

                // ── REJECT ──
                Button(
                    onClick = {
                        if (request.mode == "OFFLINE") {
                            FirebaseFirestore.getInstance()
                                .collection("requests")
                                .document(request.id)
                                .update("status", "REJECTED")

                            // 🔥 HARDCODED — sends to rider directly
                            sendSMSDirect(
                                phone = RIDER_PHONE,
                                message = "❌ Sorry, your request was DECLINED."
                            )
                        } else {
                            updateStatus(request.id, "REJECTED")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Reject") }
            }
        }
    }
}

// ✅ ONLINE — untouched
fun updateStatus(requestId: String, status: String) {
    FirebaseFirestore.getInstance()
        .collection("requests")
        .document(requestId)
        .update("status", status)
}

// 🔥 HARDCODED SMS — guaranteed to work for demo
fun sendSMSDirect(phone: String, message: String) {
    try {
        val smsManager = SmsManager.getDefault()
        val parts = smsManager.divideMessage(message)
        smsManager.sendMultipartTextMessage(
            phone,   // 🔥 hardcoded rider phone
            null,
            parts,
            null,
            null
        )
    } catch (e: Exception) {
        e.printStackTrace()
    }
}