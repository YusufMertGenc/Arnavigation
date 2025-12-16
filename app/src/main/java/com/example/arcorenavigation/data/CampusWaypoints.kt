package com.example.arcorenavigation.data
import com.example.arcorenavigation.location.Haversine
import com.example.arcorenavigation.domain.Waypoint
import com.google.ar.sceneform.math.Vector3

object CampusWaypoints {

    val all = listOf(

        Waypoint(
            id = "BUS",
            latitude = 35.24740,
            longitude = 33.02302,
            arOffset = Vector3(0f, 0f, 0f),
            neighbors = listOf("PATH_1")
        ),

        Waypoint(
            id = "PATH_1",
            latitude = 35.24741,
            longitude = 33.02300,
            arOffset = Vector3(-1.82f, 0f, -1.11f),
            neighbors = listOf("BUS", "PATH_2")
        ),

        Waypoint(
            id = "PATH_2",
            latitude = 35.24741,
            longitude = 33.02293,
            arOffset = Vector3(-8.17f, 0f, -1.11f),
            neighbors = listOf("PATH_1", "PATH_3")
        ),

        Waypoint(
            id = "PATH_3",
            latitude = 35.24740,
            longitude = 33.02288,
            arOffset = Vector3(-12.71f, 0f, 0f),
            neighbors = listOf("PATH_2", "PATH_4")
        ),

        Waypoint(
            id = "PATH_4",
            latitude = 35.24738,
            longitude = 33.02286,
            arOffset = Vector3(-14.53f, 0f, 2.22f),
            neighbors = listOf("PATH_3", "PATH_5")
        ),
        Waypoint(
            id = "PATH_5",
            latitude = 35.24736,
            longitude = 33.02284,
            arOffset = Vector3(-16.35f, 0f, 4.45f),
            neighbors = listOf("PATH_4", "PATH_6")
        ),
        Waypoint(
            id = "PATH_6",
            latitude = 35.24737,
            longitude = 33.02279,
            arOffset = Vector3(-20.89f, 0f, 3.34f),
            neighbors = listOf("PATH_5", "PATH_7")
        ),
        Waypoint(
            id = "PATH_7",
            latitude = 35.24738,
            longitude = 33.02274,
            arOffset = Vector3(-25.43f, 0f, 2.22f),
            neighbors = listOf("PATH_6", "ATATURK")
        ),

        Waypoint(
            id = "ATATURK",
            latitude = 35.24739,
            longitude = 33.02272,
            arOffset = Vector3(-27.25f, 0f, 1.11f),
            neighbors = listOf("PATH_7")
        )
    )

    fun byId(id: String): Waypoint =
        all.first { it.id == id }



    fun nearestTo(lat: Double, lon: Double): Waypoint {
        return all.minBy { wp ->
            Haversine.meters(lat, lon, wp.latitude, wp.longitude)
        }
    }

}
