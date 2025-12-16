package com.example.arcorenavigation.ar

import com.google.ar.sceneform.Node
import com.google.ar.sceneform.math.Quaternion
import com.google.ar.sceneform.math.Vector3

class ArrowRenderer(
    private val arrowNode: Node
) {

    fun updateDirection(angleDegrees: Float) {
        val rotation = Quaternion.axisAngle(
            Vector3(0f, 1f, 0f),
            angleDegrees
        )
        arrowNode.localRotation = rotation
    }
}
