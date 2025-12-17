package com.example.arcorenavigation.location
import com.example.arcorenavigation.navigation.NavigationState

import com.example.arcorenavigation.navigation.NavigationSession

class LocationEvaluator(
    private val navigationSession: NavigationSession,
    private val onFirstWaypointReached: () -> Unit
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

            // 🔴 İLK waypoint geçildi → GPS artık gereksiz
            if (navigationSession.currentState == NavigationState.NAVIGATING) {
                onFirstWaypointReached()
            }
        }

    }
}
