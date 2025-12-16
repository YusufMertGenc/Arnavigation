package com.example.arcorenavigation.ar

import com.example.arcorenavigation.domain.Waypoint
import com.google.ar.sceneform.math.Vector3

class ArNavigationController(
    private val cameraPoseProvider: CameraPoseProvider,
    private val arrowRenderer: ArrowRenderer
) {

    fun update(currentWaypoint: Waypoint) {
        val pose = cameraPoseProvider.getCameraPose() ?: return

        val targetPosition = Vector3(
            pose.position.x,
            pose.position.y,
            pose.position.z + 1f // waypoint direction placeholder
        )

        val direction = DirectionCalculator.calculateDirection(
            pose.position,
            targetPosition
        )

        val angle = DirectionCalculator.signedAngleBetween(
            pose.forward,
            direction
        )

        arrowRenderer.updateDirection(angle)
    }
}
