package com.example.arcorenavigation.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.RequiresPermission
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*

class GpsLocationProvider(private val context: Context) {

    private val client = LocationServices.getFusedLocationProviderClient(context)
    private var locationCallback: LocationCallback? = null

    fun hasPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        return fine == PackageManager.PERMISSION_GRANTED ||
                coarse == PackageManager.PERMISSION_GRANTED
    }

    /** Tek seferlik konum */
    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    fun getCurrentLocation(
        onSuccess: (lat: Double, lon: Double) -> Unit,
        onError: (Exception) -> Unit
    ) {
        try {
            client.lastLocation
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        onSuccess(loc.latitude, loc.longitude)
                    } else {
                        onError(IllegalStateException("Location is null"))
                    }
                }
                .addOnFailureListener { e ->
                    onError(e)
                }
        } catch (e: Exception) {
            onError(e)
        }
    }

    /** Sürekli GPS takibi */
    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    fun startLocationUpdates(
        onUpdate: (lat: Double, lon: Double) -> Unit,
        onError: (Exception) -> Unit
    ) {
        if (!hasPermission()) {
            onError(SecurityException("Location permission missing"))
            return
        }

        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            1000L // 1 saniye
        )
            .setMinUpdateDistanceMeters(1f)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                onUpdate(loc.latitude, loc.longitude)
            }
        }

        try {
            client.requestLocationUpdates(
                request,
                locationCallback!!,
                context.mainLooper
            )
        } catch (e: Exception) {
            onError(e)
        }
    }

    fun stopLocationUpdates() {
        locationCallback?.let {
            client.removeLocationUpdates(it)
        }
        locationCallback = null
    }
}
