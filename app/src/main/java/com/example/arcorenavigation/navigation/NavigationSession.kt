package com.example.arcorenavigation.navigation

import com.example.arcorenavigation.domain.Route
import com.example.arcorenavigation.domain.Waypoint

class NavigationSession(
    private val route: Route
) {

    var currentState: NavigationState = NavigationState.IDLE
        private set

    var currentWaypoint: Waypoint? = null
        private set

    fun start() {
        currentWaypoint = route.waypoints[route.startWaypointId]
        currentState = NavigationState.CALIBRATING
    }

    fun arriveAtCurrentWaypoint() {
        val nextId = currentWaypoint?.neighbors?.firstOrNull()
        currentWaypoint = nextId?.let { route.waypoints[it] }

        currentState = if (currentWaypoint == null) {
            NavigationState.ARRIVED
        } else {
            NavigationState.NAVIGATING
        }
    }
}
