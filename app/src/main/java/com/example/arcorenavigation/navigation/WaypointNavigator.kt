package com.example.arcorenavigation.navigation
import com.example.arcorenavigation.ar.ArWaypoint
import com.example.arcorenavigation.ar.ArDistanceCalculator
import com.google.ar.sceneform.math.Vector3

class WaypointNavigator(
    private val waypoints: List<ArWaypoint>
) {
    private var currentIndex = 0

    fun currentWaypoint(): ArWaypoint? =
        waypoints.getOrNull(currentIndex)

    fun nextWaypoint(): ArWaypoint? =
        waypoints.getOrNull(currentIndex + 1)

    fun update(userPosition: Vector3): Boolean {
        val target = currentWaypoint() ?: return false

        val distance = ArDistanceCalculator.distance(
            userPosition,
            target.position
        )

        if (distance <= target.radiusMeters) {
            currentIndex++
            return true
        }

        return false
    }

    fun isFinished(): Boolean =
        currentIndex >= waypoints.size
}
