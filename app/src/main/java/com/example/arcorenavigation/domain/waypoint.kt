package com.example.arcorenavigation.domain
import com.google.ar.sceneform.math.Vector3
data class Waypoint(
    val id: String,
    val latitude: Double,
    val longitude: Double,

    // AR tarafı için
    val arOffset: Vector3, // origin'e göre (x,z)

    val neighbors: List<String>,
    val radiusMeters: Double = 2.0
)
