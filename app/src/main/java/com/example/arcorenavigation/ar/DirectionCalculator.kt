package com.example.arcorenavigation.ar

import com.google.ar.sceneform.math.Vector3

object DirectionCalculator {

    fun calculateDirection(
        cameraPosition: Vector3,
        targetPosition: Vector3
    ): Vector3 {
        return Vector3.subtract(targetPosition, cameraPosition).normalized()
    }

    fun signedAngleBetween(
        forward: Vector3,
        targetDirection: Vector3
    ): Float {
        val cross = Vector3.cross(forward, targetDirection)
        val dot = Vector3.dot(forward, targetDirection)

        return Math.toDegrees(
            Math.atan2(cross.y.toDouble(), dot.toDouble())
        ).toFloat()
    }
}
