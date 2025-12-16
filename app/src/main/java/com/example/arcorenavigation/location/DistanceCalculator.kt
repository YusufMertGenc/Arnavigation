package com.example.arcorenavigation.location

import kotlin.math.*

object DistanceCalculator {

    private const val EARTH_RADIUS_METERS = 6371000.0

    fun distanceInMeters(
        a: LocationData,
        b: LocationData
    ): Double {

        val lat1 = Math.toRadians(a.latitude)
        val lon1 = Math.toRadians(a.longitude)
        val lat2 = Math.toRadians(b.latitude)
        val lon2 = Math.toRadians(b.longitude)

        val dLat = lat2 - lat1
        val dLon = lon2 - lon1

        val h = sin(dLat / 2).pow(2.0) +
                cos(lat1) * cos(lat2) *
                sin(dLon / 2).pow(2.0)

        val c = 2 * asin(sqrt(h))
        return EARTH_RADIUS_METERS * c
    }
}
