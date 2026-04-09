package com.example.rideandrepair

data class ServiceRequest(
    val id: String = "",
    val userName: String = "",
    val userPhone: String = "",
    val pickupLat: Double = 0.0,
    val pickupLng: Double = 0.0,
    val dropLat: Double = 0.0,
    val dropLng: Double = 0.0,

    // 🔥 NEW FIELDS
    val serviceType: String = "",
    val issue: String = "",

    val status: String = "PENDING",
    val workshopId: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val mode: String = "ONLINE"
)