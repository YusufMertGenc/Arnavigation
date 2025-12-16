package com.example.arcorenavigation.location

import com.example.arcorenavigation.navigation.NavigationSession

class LocationEvaluator(
    private val navigationSession: NavigationSession
) {

    fun evaluate(location: LocationData) {
        val waypoint = navigationSession.currentWaypoint ?: return

        val distance = DistanceCalculator.distanceInMeters(
            location,
            LocationData(
                waypoint.latitude,
                waypoint.longitude
            )
        )

        if (distance <= waypoint.radiusMeters) {
            navigationSession.arriveAtCurrentWaypoint()
        }
    }
}
