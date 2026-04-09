package com.example.rideandrepair

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.model.LatLng

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme {

                val context = this

                var screen by remember {
                    mutableStateOf(
                        when {
                            UserSession.getLoggedInWorkshop(context) != null ->
                                "WORKSHOP_DASHBOARD"
                            UserSession.getLoggedInPhone(context) != null ->
                                "LOCATION"
                            else ->
                                "HOME"
                        }
                    )
                }

                // ✅ FIX: store pickup & drop
                var pickupLocation by remember { mutableStateOf<LatLng?>(null) }
                var dropLocation by remember { mutableStateOf<LatLng?>(null) }

                // 🔥 NEW: STORE SERVICE + ISSUE
                var selectedService by remember { mutableStateOf("") }
                var selectedIssue by remember { mutableStateOf("") }
                var selectedLat by remember { mutableStateOf(0.0) }
                var selectedLng by remember { mutableStateOf(0.0) }

                when (screen) {

                    "HOME" -> HomeScreen(
                        onUserClick = { screen = "LOGIN" },
                        onServiceProviderClick = { screen = "PROVIDER" }
                    )

                    "LOGIN" -> UserLoginScreen {
                        screen = "LOCATION"
                    }

                    "LOCATION" -> LocationScreen(
                        onProfileClick = { screen = "PROFILE" },
                        onOnlineRequest = { service, issue, lat, lng ->

                            selectedService = service
                            selectedIssue = issue
                            selectedLat = lat
                            selectedLng = lng

                            screen = "ONLINE_REQUEST"
                        }
                    )

                    // ✅ FIXED
                    "ONLINE_REQUEST" -> OnlineRequestScreen(
                        serviceType = selectedService,
                        issue = selectedIssue,
                        userLat = selectedLat,
                        userLng = selectedLng,
                        onRequestConfirmed = { pickup, drop ->
                            pickupLocation = pickup
                            dropLocation = drop
                            screen = "REQUEST_CONFIRMATION"
                        }
                    )

                    // ✅ FIXED
                    "REQUEST_CONFIRMATION" -> {
                        if (pickupLocation != null && dropLocation != null) {
                            RequestConfirmationScreen(
                                pickup = pickupLocation!!,
                                drop = dropLocation!!,
                                onBackToHome = {
                                    screen = "LOCATION"
                                }
                            )
                        }
                    }

                    "PROFILE" -> ProfileScreen(
                        onLogout = {
                            UserSession.logoutUser(context)
                            screen = "HOME"
                        },
                        onBack = { screen = "LOCATION" }
                    )

                    "PROVIDER" -> ProviderScreen(
                        onMechanicClick = { screen = "WORKSHOP_LOGIN" }
                    )

                    "WORKSHOP_LOGIN" -> WorkshopLoginScreen {
                        screen = "WORKSHOP_DASHBOARD"
                    }

                    "WORKSHOP_DASHBOARD" -> WorkshopDashboardScreen(
                        onProfileClick = { screen = "WORKSHOP_PROFILE" }
                    )

                    "WORKSHOP_PROFILE" -> WorkshopProfileScreen(
                        onBack = { screen = "WORKSHOP_DASHBOARD" },
                        onWorkshopLogout = {
                            UserSession.logoutWorkshop(context)
                            screen = "HOME"
                        }
                    )
                }
            }
        }
    }
}

/* ---------------- HOME ---------------- */

@Composable
fun HomeScreen(
    onUserClick: () -> Unit,
    onServiceProviderClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        Text("Ride & Repair", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(60.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconCard("Common User", R.drawable.user, onUserClick)
            IconCard("Service Provider", R.drawable.service_provider, onServiceProviderClick)
        }
    }
}

/* ---------------- PROVIDER ---------------- */

@Composable
fun ProviderScreen(
    onMechanicClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(30.dp))
        Text("Select Service Type", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(50.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconCard("Rider", R.drawable.rider) {}
            IconCard("Mechanic", R.drawable.mechanic, onMechanicClick)
        }

        Spacer(modifier = Modifier.height(40.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconCard("Fuel", R.drawable.fuel) {}
            IconCard("EV Charging", R.drawable.ev) {}
        }
    }
}

/* ---------------- ICON CARD ---------------- */

@Composable
fun IconCard(
    label: String,
    imageRes: Int,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(
                    MaterialTheme.colorScheme.surfaceVariant,
                    RoundedCornerShape(40.dp)
                )
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = label,
                modifier = Modifier.size(40.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label)
    }
}