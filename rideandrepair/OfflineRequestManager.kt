package com.example.rideandrepair

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object OfflineRequestManager {

    private const val PREF_NAME = "offline_requests"

    fun saveRequest(context: Context, request: ServiceRequest) {

        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val gson = Gson()

        val existing = getRequests(context).toMutableList()
        existing.add(request)

        val json = gson.toJson(existing)

        prefs.edit().putString("data", json).apply()
    }

    fun getRequests(context: Context): List<ServiceRequest> {

        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString("data", null) ?: return emptyList()

        val type = object : TypeToken<List<ServiceRequest>>() {}.type
        return Gson().fromJson(json, type)
    }

    // 🔥 NEW (IMPORTANT)
    fun removeRequest(context: Context, requestId: String) {

        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val gson = Gson()

        val updated = getRequests(context).filterNot { it.id == requestId }

        val json = gson.toJson(updated)

        prefs.edit().putString("data", json).apply()
    }
}