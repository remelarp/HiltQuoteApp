package com.example.hiltquoteapp.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.SystemClock

/**
 * Simple network utility with basic caching to reduce repeated system calls.
 * Checks validity every 5 seconds to balance freshness and performance.
 */
object NetworkUtil {
    private var lastCheckTime = 0L
    private var cachedNetworkAvailable = false
    private const val CACHE_DURATION_MS = 5000L // 5 seconds

    fun isNetworkAvailable(context: Context): Boolean {
        val currentTime = SystemClock.elapsedRealtime()
        if (currentTime - lastCheckTime < CACHE_DURATION_MS) {
            return cachedNetworkAvailable
        }

        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: run {
            updateCache(false)
            return false
        }
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: run {
            updateCache(false)
            return false
        }
        val available = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        updateCache(available)
        return available
    }

    private fun updateCache(available: Boolean) {
        lastCheckTime = SystemClock.elapsedRealtime()
        cachedNetworkAvailable = available
    }
}
