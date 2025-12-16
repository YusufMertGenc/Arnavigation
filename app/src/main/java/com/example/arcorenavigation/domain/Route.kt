package com.example.arcorenavigation.domain

data class Route(
    val id: String,
    val waypoints: Map<String, Waypoint>,
    val startWaypointId: String
)
