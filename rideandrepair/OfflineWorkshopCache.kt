package com.example.rideandrepair

import android.content.Context

object OfflineWorkshopCache {

    fun saveNearbyWorkshops(
        context: Context,
        phones: List<String>
    ) {
        val prefs =
            context.getSharedPreferences("offline_data", Context.MODE_PRIVATE)

        prefs.edit()
            .putStringSet("nearby_workshops", phones.toSet())
            .apply()
    }
}