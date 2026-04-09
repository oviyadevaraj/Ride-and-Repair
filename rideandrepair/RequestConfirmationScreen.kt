package com.example.rideandrepair

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.google.android.gms.maps.model.*
import com.google.maps.android.compose.*
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.*
import kotlin.math.*

data class Workshop(
    val name: String,
    val lat: Double,
    val lng: Double,
    val phone: String
)

@Composable
fun RequestConfirmationScreen(
    pickup: LatLng,
    drop: LatLng,
    onBackToHome: () -> Unit
) {

    val context = LocalContext.current

    val workshop = Workshop(
        name = "deva workshop",
        lat = 11.6781333,
        lng = 78.1244383,
        phone = "9600414303"
    )

    val workshopLocation = LatLng(workshop.lat, workshop.lng)

    var mechanicPosition by remember { mutableStateOf(workshopLocation) }
    var routePoints by remember { mutableStateOf<List<LatLng>>(emptyList()) }

    var distanceText by remember { mutableStateOf("Loading...") }
    var etaText by remember { mutableStateOf("Calculating...") }

    var bearing by remember { mutableStateOf(0f) }
    var arrived by remember { mutableStateOf(false) }
    var handledStatus by remember { mutableStateOf("") }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(pickup, 14f)
    }

    val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.bike)
    val smallBitmap = Bitmap.createScaledBitmap(bitmap, 100, 100, false)

    // 🔥 ROUTE + ANIMATION
    LaunchedEffect(Unit) {

        val simulated = generateFakeRoute(workshopLocation, drop)

        val distance = calculateDistance(workshopLocation, drop)
        distanceText = String.format("%.2f km", distance)
        etaText = calculateETA(distance)

        routePoints = simulated

        animateRealistic(simulated) { pos, brg ->
            mechanicPosition = pos
            bearing = brg

            cameraPositionState.position =
                CameraPosition.fromLatLngZoom(pos, 16f)
        }

        arrived = true
    }

    // 🔥 FIREBASE LISTENER (ONLINE ONLY)
    LaunchedEffect(Unit) {

        FirebaseFirestore.getInstance()
            .collection("requests")
            .whereEqualTo("userPhone", "+919876543210")
            .addSnapshotListener { snapshot, _ ->

                snapshot?.documents?.forEach {

                    val status = it.getString("status") ?: ""

                    if (status == handledStatus) return@forEach

                    when (status) {

                        "ACCEPTED" -> {
                            handledStatus = status
                            showToast(context, "Service Accepted ✅")
                        }

                        "REJECTED" -> {
                            handledStatus = status
                            showToast(context, "Service Rejected ❌")
                        }
                    }
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text("Mechanic is on the way 🚀", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            shape = RoundedCornerShape(14.dp)
        ) {

            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState
            ) {

                Marker(
                    state = MarkerState(pickup),
                    title = "Your Location"
                )

                Marker(
                    state = MarkerState(mechanicPosition),
                    title = "Mechanic",
                    icon = BitmapDescriptorFactory.fromBitmap(smallBitmap),
                    rotation = bearing,
                    flat = true
                )

                Polyline(points = routePoints, width = 8f)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {

            Column(modifier = Modifier.padding(16.dp)) {

                Text("Workshop Details", fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(6.dp))

                Text("Name: ${workshop.name}")
                Text("Contact: ${workshop.phone}")
                Text("Distance: $distanceText")
                Text("ETA: $etaText")
            }
        }

        if (arrived) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "✅ Mechanic Arrived!",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onBackToHome,
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
        ) {
            Text("BACK TO HOME", fontWeight = FontWeight.Bold)
        }
    }
}

// 🔥 ANIMATION
suspend fun animateRealistic(
    points: List<LatLng>,
    onUpdate: (LatLng, Float) -> Unit
) {
    for (i in 0 until points.size - 1) {

        val start = points[i]
        val end = points[i + 1]

        val bearing = getBearing(start, end)

        onUpdate(start, bearing)

        val distance = calculateDistance(start, end)
        val delayTime = (distance * 1000).toLong()

        delay(delayTime.coerceIn(80, 300))
    }

    onUpdate(points.last(), 0f)
}

// 🔥 ROUTE
fun generateFakeRoute(start: LatLng, end: LatLng): List<LatLng> {
    val points = mutableListOf<LatLng>()
    val steps = 50

    for (i in 0..steps) {
        val f = i / steps.toFloat()
        val lat = start.latitude + (end.latitude - start.latitude) * f
        val lng = start.longitude + (end.longitude - start.longitude) * f
        val offset = sin(f * Math.PI) * 0.001
        points.add(LatLng(lat + offset, lng + offset))
    }
    return points
}

// 🔥 DISTANCE
fun calculateDistance(start: LatLng, end: LatLng): Double {
    val R = 6371
    val dLat = Math.toRadians(end.latitude - start.latitude)
    val dLng = Math.toRadians(end.longitude - start.longitude)

    val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(start.latitude)) *
            cos(Math.toRadians(end.latitude)) *
            sin(dLng / 2).pow(2)

    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return R * c
}

// 🔥 ETA
fun calculateETA(distance: Double): String {
    val speed = 40.0
    val minutes = ((distance / speed) * 60).toInt()
    return "$minutes mins"
}

// 🔥 BEARING
fun getBearing(start: LatLng, end: LatLng): Float {
    val lat = abs(start.latitude - end.latitude)
    val lng = abs(start.longitude - end.longitude)

    return if (start.latitude < end.latitude && start.longitude < end.longitude)
        Math.toDegrees(atan(lng / lat)).toFloat()
    else 0f
}

// 🔥 TOAST
fun showToast(context: android.content.Context, msg: String) {
    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
}