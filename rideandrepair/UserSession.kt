package com.example.rideandrepair

import android.content.Context

object UserSession {

    private const val PREF_NAME = "ride_and_repair_session"

    // ---------- USER SESSION ----------
    private const val KEY_USER_PHONE = "user_phone"
    private const val KEY_USER_NAME = "user_name"

    // ✅ OLD METHOD (for existing code – DO NOT REMOVE)
    // 🔒 FIX: DO NOT TOUCH NAME AT ALL
    fun saveLogin(context: Context, phone: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USER_PHONE, phone)
            .apply()
    }

    // ✅ OLD METHOD (phone only – still supported)
    // 🔒 FIX: DO NOT TOUCH NAME
    fun saveUserLogin(context: Context, phone: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USER_PHONE, phone)
            .apply()
    }

    // ✅ ONLY METHOD THAT SAVES NAME (THIS IS CORRECT)
    fun saveUser(context: Context, name: String, phone: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USER_NAME, name)
            .putString(KEY_USER_PHONE, phone)
            .apply()
    }

    fun getLoggedInPhone(context: Context): String {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_USER_PHONE, "Unknown") ?: "Unknown"
    }

    fun getLoggedInUserName(context: Context): String {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_USER_NAME, "Unknown User") ?: "Unknown User"
    }

    // ✅ OLD METHOD (for existing code – DO NOT REMOVE)
    fun logout(context: Context) {
        logoutUser(context)
    }

    // ---------- LOGOUT ----------
    fun logoutUser(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }

    // ---------- WORKSHOP SESSION ----------
    private const val KEY_WORKSHOP_ID = "workshop_id"

    fun saveWorkshopLogin(context: Context, workshopId: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_WORKSHOP_ID, workshopId)
            .apply()
    }

    fun getLoggedInWorkshop(context: Context): String? {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_WORKSHOP_ID, null)
    }

    fun logoutWorkshop(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_WORKSHOP_ID)
            .apply()
    }

    // ---------- FULL LOGOUT ----------
    fun clearAll(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}