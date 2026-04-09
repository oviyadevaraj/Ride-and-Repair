package com.example.rideandrepair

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

@Composable
fun ProfileScreen(onLogout: () -> Unit, onBack: () -> Unit) {

    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var userId by remember { mutableStateOf("") }
    var emergencyContact by remember { mutableStateOf("") }
    var vehicleType by remember { mutableStateOf("") }
    var vehicleNumber by remember { mutableStateOf("") }

    /* ---------- FETCH USER DATA ---------- */

    LaunchedEffect(Unit) {
        val loggedPhone = UserSession.getLoggedInPhone(context)

        if (loggedPhone != null) {
            db.collection("users")
                .document(loggedPhone)
                .get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        name = doc.getString("name") ?: ""
                        phone = doc.getString("phone") ?: ""
                        userId = doc.getString("userId") ?: ""
                        emergencyContact = doc.getString("emergencyContact") ?: ""
                        vehicleType = doc.getString("vehicleType") ?: ""
                        vehicleNumber = doc.getString("vehicleNumber") ?: ""
                    }
                }
        }
    }

    /* ---------- UI ---------- */

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("User Profile", fontSize = 26.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(30.dp))

        ProfileItem("User ID", userId)
        ProfileItem("Name", name)
        ProfileItem("Phone", phone)
        ProfileItem("Emergency Contact", emergencyContact)
        ProfileItem("Vehicle Type", vehicleType)
        ProfileItem("Vehicle Number", vehicleNumber)

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {
                UserSession.logout(context)
                onLogout()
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
    }
}

@Composable
fun ProfileItem(label: String, value: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(label, fontWeight = FontWeight.Bold)
            Text(value.ifEmpty { "-" })
        }
    }
}
