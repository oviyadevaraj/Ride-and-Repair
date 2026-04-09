package com.example.rideandrepair

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.telephony.SmsManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices

object OfflineSOSManager {

    private const val DEMO_PHONE_NUMBER = "+918344777767"

    // ✅ Demo fallback location (Change if needed)
    private const val DEMO_LAT = 11.7401
    private const val DEMO_LNG = 78.9590

    @SuppressLint("MissingPermission")
    fun sendOfflineSOS(
        context: Context,
        serviceType: String,
        issue: String,
        userPhone: String
    ): Boolean {

        // ✅ Check SMS permission
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.SEND_SMS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.e("SOS", "SMS Permission NOT granted")
            return false
        }

        val fusedClient = LocationServices.getFusedLocationProviderClient(context)

        fusedClient.lastLocation
            .addOnSuccessListener { location ->

                // ✅ Use real location OR fallback
                val userLat = location?.latitude ?: DEMO_LAT
                val userLng = location?.longitude ?: DEMO_LNG

                val userName = UserSession.getLoggedInUserName(context)

                val message = """
🚨 RIDE & REPAIR – OFFLINE SOS 🚨

Name: $userName
Phone: $userPhone
Service: $serviceType
Issue: $issue

Location:
$userLat, $userLng
https://maps.google.com/?q=$userLat,$userLng
""".trimIndent()

                try {
                    val smsManager = context.getSystemService(SmsManager::class.java)

                    val parts = smsManager.divideMessage(message)

                    smsManager.sendMultipartTextMessage(
                        DEMO_PHONE_NUMBER,
                        null,
                        parts,
                        null,
                        null
                    )

                    Log.d("SOS", "SMS Sent Successfully")

                } catch (e: Exception) {
                    Log.e("SOS", "SMS Sending Failed: ${e.message}")
                }
            }
            .addOnFailureListener {
                Log.e("SOS", "Location Fetch Failed")

                // ✅ Even if location fails → still send SMS with demo location
                sendFallbackSMS(context, serviceType, issue, userPhone)
            }

        return true
    }

    // ✅ Fallback SMS if location completely fails
    private fun sendFallbackSMS(
        context: Context,
        serviceType: String,
        issue: String,
        userPhone: String
    ) {
        val userName = UserSession.getLoggedInUserName(context)

        val message = """
🚨 RIDE & REPAIR – OFFLINE SOS 🚨

Name: $userName
Phone: $userPhone
Service: $serviceType
Issue: $issue

Location:
$DEMO_LAT, $DEMO_LNG
https://maps.google.com/?q=$DEMO_LAT,$DEMO_LNG
""".trimIndent()

        try {
            val smsManager = context.getSystemService(SmsManager::class.java)

            val parts = smsManager.divideMessage(message)

            smsManager.sendMultipartTextMessage(
                DEMO_PHONE_NUMBER,
                null,
                parts,
                null,
                null
            )

            Log.d("SOS", "Fallback SMS Sent")

        } catch (e: Exception) {
            Log.e("SOS", "Fallback SMS Failed: ${e.message}")
        }
    }
}