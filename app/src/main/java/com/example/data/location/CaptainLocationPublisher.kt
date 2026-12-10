package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Publishes the captain's position to the order he is delivering, so the customer's tracking
 * map moves with him. One trip at a time: [start] replaces whatever was running.
 */
class CaptainLocationPublisher(
    private val context: Context,
    private val onFix: suspend (orderId: String, latitude: Double, longitude: Double) -> Unit,
    /** Called with every fix on the device too, so the app can measure the trip locally. */
    private val onLocalFix: (latitude: Double, longitude: Double) -> Unit = { _, _ -> }
) {
    private val client: FusedLocationProviderClient? =
        runCatching { LocationServices.getFusedLocationProviderClient(context) }.getOrNull()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var orderId: String? = null
    private var callback: LocationCallback? = null
    private var lastSentAtMillis = 0L

    val isPublishing: Boolean get() = callback != null

    @SuppressLint("MissingPermission")
    fun start(orderId: String) {
        if (this.orderId == orderId && callback != null) return
        stop()
        this.orderId = orderId
        val locationClient = client ?: return
        if (!hasPermission()) return

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, INTERVAL_MILLIS)
            .setMinUpdateIntervalMillis(INTERVAL_MILLIS)
            .setMinUpdateDistanceMeters(MIN_DISTANCE_METERS)
            .build()

        val newCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { publish(it) }
            }
        }
        callback = newCallback
        runCatching { locationClient.requestLocationUpdates(request, newCallback, Looper.getMainLooper()) }
        // The last known fix gives the customer a position straight away instead of after 15 s.
        runCatching {
            locationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) publish(location)
            }
        }
    }

    fun stop() {
        val locationClient = client
        val running = callback
        callback = null
        orderId = null
        if (locationClient != null && running != null) {
            runCatching { locationClient.removeLocationUpdates(running) }
        }
    }

    private fun publish(location: Location) {
        val currentOrderId = orderId ?: return
        val latitude = location.latitude
        val longitude = location.longitude
        // The local callback runs on every fix, before the publish throttle: the card's twenty-metre
        // rule must not wait for the fifteen-second upload window.
        runCatching { onLocalFix(latitude, longitude) }
        val now = System.currentTimeMillis()
        if (now - lastSentAtMillis < INTERVAL_MILLIS) return
        lastSentAtMillis = now
        scope.launch {
            runCatching { onFix(currentOrderId, latitude, longitude) }
        }
    }

    private fun hasPermission(): Boolean {
        val fine = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }

    companion object {
        private const val INTERVAL_MILLIS = 15_000L
        private const val MIN_DISTANCE_METERS = 20f
    }
}
