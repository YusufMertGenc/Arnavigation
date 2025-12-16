package com.example.arcorenavigation.ar

import com.google.ar.sceneform.math.Vector3
import kotlin.math.sqrt

object ArDistanceCalculator {

    fun distance(a: Vector3, b: Vector3): Float {
        val dx = a.x - b.x

        val dz = a.z - b.z
        return sqrt(dx * dx + dz * dz)
    }
}