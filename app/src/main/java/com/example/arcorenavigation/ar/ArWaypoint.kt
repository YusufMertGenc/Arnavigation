package com.example.arcorenavigation.ar

import com.google.ar.sceneform.math.Vector3

data class ArWaypoint(
    val position: Vector3,
    val radiusMeters: Float = 1f,
    val label: String = "Hedef"
)
