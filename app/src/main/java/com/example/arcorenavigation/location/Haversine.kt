package com.example.arcorenavigation.location

import kotlin.math.*

object Haversine {

    // metre cinsinden döner
    fun meters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371000.0 // Earth radius (m)
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return R * c
    }

    // İstersen başka dosyalarda distance diye çağırmak için alias
    fun distance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double =
        meters(lat1, lon1, lat2, lon2)
}
