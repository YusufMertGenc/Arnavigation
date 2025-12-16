package com.example.arcorenavigation.navigation

import com.example.arcorenavigation.domain.Waypoint
import com.example.arcorenavigation.location.Haversine

fun findNearestWaypoint(
    userLat: Double,
    userLon: Double,
    waypoints: List<Waypoint>
): Waypoint? {
    return waypoints.minByOrNull { wp ->
        Haversine.distance(
            userLat, userLon,
            wp.latitude, wp.longitude
        )
    }
}
