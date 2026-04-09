package com.example.rideandrepair

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun WorkshopProfileScreen(
    onBack: () -> Unit,
    onWorkshopLogout: () -> Unit
) {

    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()

    var workshopId by remember { mutableStateOf("") }
    var workshopName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf("") }
    var longitude by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val loggedWorkshopId = UserSession.getLoggedInWorkshop(context)

        if (loggedWorkshopId != null) {
            db.collection("workshops")
                .document(loggedWorkshopId)
                .get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        workshopId = doc.getString("workshopId") ?: ""
                        workshopName = doc.getString("workshopName") ?: ""
                        ownerName = doc.getString("ownerName") ?: ""
                        phone = doc.getString("phone") ?: ""
                        email = doc.getString("email") ?: ""
                        latitude = doc.getDouble("latitude")?.toString() ?: ""
                        longitude = doc.getDouble("longitude")?.toString() ?: ""
                    }
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())   // ✅ FIX
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Workshop Profile", fontSize = 26.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(30.dp))

        ProfileItem("Workshop ID", workshopId)
        ProfileItem("Workshop Name", workshopName)
        ProfileItem("Owner Name", ownerName)
        ProfileItem("Phone", phone)
        ProfileItem("Email", email)
        ProfileItem("Latitude", latitude)
        ProfileItem("Longitude", longitude)

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {
                UserSession.logoutWorkshop(context)
                onWorkshopLogout()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Logout")
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = { onBack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back")
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}