package com.example.arcorenavigation.location

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices

class AndroidLocationProvider(
    context: Context
) : LocationProvider {

    private val fusedClient =
        LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    override fun getCurrentLocation(onResult: (LocationData?) -> Unit) {
        fusedClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    onResult(
                        LocationData(
                            latitude = location.latitude,
                            longitude = location.longitude
                        )
                    )
                } else {
                    onResult(null)
                }
            }
            .addOnFailureListener {
                onResult(null)
            }
    }
}
