package com.example.rideandrepair

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.*
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import com.google.firebase.firestore.FirebaseFirestore
import java.util.UUID

@Composable
fun LocationScreen(
    onProfileClick: () -> Unit,
    onOnlineRequest: (String, String, Double, Double) -> Unit
) {

    val context = LocalContext.current

    var isOnline by remember { mutableStateOf(false) }
    var manualMode by remember { mutableStateOf<Boolean?>(null) }
    val effectiveOnline = manualMode ?: isOnline

    var latitude by remember { mutableStateOf(0.0) }
    var longitude by remember { mutableStateOf(0.0) }
    var locationText by remember { mutableStateOf("Waiting for GPS...") }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(5000)
        latitude = 11.6771714
        longitude = 78.1224555
        locationText = "Lat: $latitude, Long: $longitude"
    }

    var statusMessage by remember { mutableStateOf("") }

    var expanded by remember { mutableStateOf(false) }
    var selectedService by remember { mutableStateOf("Select Service") }
    var problemText by remember { mutableStateOf("") }

    val serviceList = listOf("Breakdown", "Fuel", "EV", "Towing", "Accident")

    val fusedClient = LocationServices.getFusedLocationProviderClient(context)
    val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (!granted) locationText = "Location permission denied"
        }

    val locationCallback = remember {
        object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let {
                    latitude = it.latitude
                    longitude = it.longitude
                    locationText = "Lat: $latitude, Long: $longitude"
                }
            }
        }
    }

    DisposableEffect(Unit) {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { isOnline = true }
            override fun onLost(network: Network) { isOnline = false }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(request, callback)

        onDispose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }

    LaunchedEffect(Unit) {
        val permission = Manifest.permission.ACCESS_FINE_LOCATION
        if (ContextCompat.checkSelfPermission(context, permission)
            != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(permission)
        } else {
            val request = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                2000
            ).build()

            fusedClient.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper()
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose { fusedClient.removeLocationUpdates(locationCallback) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 40.dp)
    ) {

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ride & Repair", fontSize = 22.sp, fontWeight = FontWeight.Bold)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (isOnline) "🟢 Online" else "🔴 Offline",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isOnline) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        "👤",
                        fontSize = 22.sp,
                        modifier = Modifier.clickable { onProfileClick() }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Location", fontWeight = FontWeight.Bold)
                    Text(locationText, fontSize = 13.sp)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        if (effectiveOnline) "Online" else "Offline",
                        fontWeight = FontWeight.Bold,
                        color = if (effectiveOnline) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )

                    Switch(
                        checked = effectiveOnline,
                        onCheckedChange = { manualMode = it }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        Text("Select Service", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        Box {
            OutlinedTextField(
                value = selectedService,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Service Type") }
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { expanded = true }
            )

            DropdownMenu(expanded, { expanded = false }) {
                serviceList.forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = {
                            selectedService = it
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Describe Your Problem", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = problemText,
            onValueChange = { problemText = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            placeholder = { Text("Bike not starting / Fuel empty") }
        )

        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = {
                if (effectiveOnline) {
                    // ✅ ONLINE — completely untouched
                    onOnlineRequest(
                        selectedService,
                        problemText,
                        latitude,
                        longitude
                    )
                } else {
                    // ✅ OFFLINE — save to Firebase + send SMS
                    val userPhone = UserSession.getLoggedInPhone(context)
                    val userName  = UserSession.getLoggedInUserName(context)
                    val requestId = UUID.randomUUID().toString()

                    // STEP 1: Save to Firebase with mode = "OFFLINE"
                    val map = hashMapOf(
                        "id"          to requestId,
                        "userName"    to userName,
                        "userPhone"   to userPhone,
                        "pickupLat"   to latitude,
                        "pickupLng"   to longitude,
                        "dropLat"     to 0.0,
                        "dropLng"     to 0.0,
                        "serviceType" to selectedService,
                        "issue"       to problemText,
                        "status"      to "PENDING",
                        "workshopId"  to "workshop_1",
                        "mode"        to "OFFLINE"  // 🔥 keeps separate from online
                    )

                    FirebaseFirestore.getInstance()
                        .collection("requests")
                        .document(requestId)
                        .set(map)

                    // STEP 2: Send SMS to workshop
                    val sent = OfflineSOSManager.sendOfflineSOS(
                        context     = context,
                        serviceType = selectedService,
                        issue       = problemText,
                        userPhone   = userPhone
                    )

                    statusMessage = if (sent)
                        "Emergency SMS sent! 🚀"
                    else
                        "Request saved to dashboard!"
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
        ) {
            Text(
                if (effectiveOnline) "REQUEST HELP" else "REQUEST EMERGENCY HELP",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(15.dp))
        if (statusMessage.isNotEmpty()) {
            Text(statusMessage, fontWeight = FontWeight.Bold)
        }
    }
}