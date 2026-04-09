package com.example.rideandrepair

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

// Uses SharedPreferences so data survives screen switches
object OfflineRequestStore {

    private const val PREF = "offline_store"
    private const val KEY  = "requests"
    private val gson = Gson()

    fun add(context: Context, request: ServiceRequest) {
        val list = getAll(context).toMutableList()
        list.removeAll { it.id == request.id }
        list.add(request)
        save(context, list)
    }

    fun remove(context: Context, requestId: String) {
        val list = getAll(context).toMutableList()
        list.removeAll { it.id == requestId }
        save(context, list)
    }

    fun getAll(context: Context): List<ServiceRequest> {
        val prefs = prefs(context)
        val json  = prefs.getString(KEY, null) ?: return emptyList()
        val type  = object : TypeToken<List<ServiceRequest>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    private fun save(context: Context, list: List<ServiceRequest>) {
        prefs(context).edit().putString(KEY, gson.toJson(list)).apply()
    }

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF, Context.MODE_PRIVATE)
}