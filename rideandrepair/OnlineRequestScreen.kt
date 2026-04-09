package com.example.rideandrepair

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.google.firebase.firestore.FirebaseFirestore
import java.util.UUID

@Composable
fun OnlineRequestScreen(
    serviceType: String,
    issue: String,
    userLat: Double,
    userLng: Double,
    onRequestConfirmed: (LatLng, LatLng) -> Unit
) {

    val context = LocalContext.current

    var pickupText by remember { mutableStateOf("") }
    var dropText by remember { mutableStateOf("") }

    var pickupLatLng by remember { mutableStateOf<LatLng?>(null) }
    var dropLatLng by remember { mutableStateOf<LatLng?>(null) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(userLat, userLng),
            14f
        )
    }

    // ✅ USE PASSED LOCATION (NO GPS CALL)
    LaunchedEffect(Unit) {
        val latLng = LatLng(userLat, userLng)
        pickupLatLng = latLng
        pickupText = "Lat: ${latLng.latitude}, Lng: ${latLng.longitude}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Text(
            "Select Service Destination",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            shape = RoundedCornerShape(14.dp)
        ) {

            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,

                onMapClick = { latLng ->
                    dropLatLng = latLng
                    dropText = "Lat: ${latLng.latitude}, Lng: ${latLng.longitude}"
                }
            ) {

                pickupLatLng?.let {
                    Marker(state = MarkerState(it), title = "Pickup Location")
                }

                dropLatLng?.let {
                    Marker(state = MarkerState(it), title = "Service Destination")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🔥 SHOW DATA FROM LOCATION SCREEN
        Text("Service: $serviceType", fontWeight = FontWeight.Bold)
        Text("Issue: $issue")

        Spacer(modifier = Modifier.height(16.dp))

        Text("Pickup Location", fontWeight = FontWeight.Bold)

        OutlinedTextField(
            value = pickupText,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            enabled = false
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Destination Location", fontWeight = FontWeight.Bold)

        OutlinedTextField(
            value = dropText,
            onValueChange = { dropText = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Tap on map") }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {

                if (pickupLatLng != null && dropLatLng != null) {

                    val requestId = UUID.randomUUID().toString()

                    val userName =
                        UserSession.getLoggedInUserName(context) ?: "Unknown"

                    val userPhone =
                        UserSession.getLoggedInPhone(context) ?: "Unknown"

                    // 🔥 FINAL FIX: INCLUDE SERVICE + ISSUE
                    val request = ServiceRequest(
                        id = requestId,
                        userName = userName,
                        userPhone = userPhone,
                        pickupLat = userLat,
                        pickupLng = userLng,
                        dropLat = dropLatLng!!.latitude,
                        dropLng = dropLatLng!!.longitude,
                        serviceType = serviceType,
                        issue = issue,
                        status = "PENDING",
                        workshopId = "workshop_1"
                    )

                    FirebaseFirestore.getInstance()
                        .collection("requests")
                        .document(requestId)
                        .set(request)

                    onRequestConfirmed(pickupLatLng!!, dropLatLng!!)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
        ) {
            Text("CONFIRM REQUEST", fontWeight = FontWeight.Bold)
        }
    }
}