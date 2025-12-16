package com.example.arcorenavigation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri

import com.google.ar.sceneform.AnchorNode
import com.google.ar.sceneform.Node
import com.google.ar.sceneform.math.Vector3
import com.google.ar.sceneform.rendering.ModelRenderable
import com.google.ar.sceneform.ux.ArFragment

import com.example.arcorenavigation.ar.*
import com.example.arcorenavigation.navigation.WaypointNavigator
import com.example.arcorenavigation.data.CampusWaypoints
import com.example.arcorenavigation.location.GpsLocationProvider

class MainActivity : AppCompatActivity() {

    private lateinit var arFragment: ArFragment
    private lateinit var arrowNode: Node
    private lateinit var anchorNode: AnchorNode
    private lateinit var navigator: WaypointNavigator

    private lateinit var targetLabelText: TextView
    private lateinit var distanceText: TextView

    private lateinit var gps: GpsLocationProvider

    private var arrowPlaced = false

    private val REQ_CAMERA = 1001
    private val REQ_LOCATION = 2001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        targetLabelText = findViewById(R.id.targetLabel)
        distanceText = findViewById(R.id.distanceText)

        gps = GpsLocationProvider(this)

        if (!hasCameraPermission()) requestCameraPermission()
        if (!hasLocationPermission()) requestLocationPermission()

        arFragment = supportFragmentManager
            .findFragmentById(R.id.arFragment) as ArFragment

        loadArrowModel()
    }

    /* ------------------------------------------------------ */
    /* PERMISSIONS                                            */
    /* ------------------------------------------------------ */

    private fun hasCameraPermission() =
        ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED

    private fun requestCameraPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.CAMERA),
            REQ_CAMERA
        )
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        )
        val coarse = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        )
        return fine == PackageManager.PERMISSION_GRANTED ||
                coarse == PackageManager.PERMISSION_GRANTED
    }

    private fun requestLocationPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ),
            REQ_LOCATION
        )
    }

    /* ------------------------------------------------------ */
    /* LOAD AR MODEL                                          */
    /* ------------------------------------------------------ */

    private fun loadArrowModel() {
        arrowNode = Node()

        ModelRenderable.builder()
            .setSource(this, "models/direction_arrow.glb".toUri())
            .setIsFilamentGltf(true)
            .build()
            .thenAccept { renderable ->
                arrowNode.renderable = renderable
                arrowNode.localScale = Vector3(0.2f, 0.2f, 0.2f)
                arFragment.arSceneView.scene.addChild(arrowNode)
                startArrowFlow()
            }
    }

    /* ------------------------------------------------------ */
    /* MAIN AR + GPS FLOW                                     */
    /* ------------------------------------------------------ */

    private fun startArrowFlow() {
        arFragment.arSceneView.scene.addOnUpdateListener {

            if (arrowPlaced) {
                updateArrow()
                return@addOnUpdateListener
            }

            val frame = arFragment.arSceneView.arFrame ?: return@addOnUpdateListener
            val camera = frame.camera

            if (camera.trackingState != com.google.ar.core.TrackingState.TRACKING) return@addOnUpdateListener

            // Anchor = AR origin
            val anchorPose = camera.pose.compose(
                com.google.ar.core.Pose.makeTranslation(0f, 0f, -1.5f)
            )
            val anchor = arFragment.arSceneView.session!!.createAnchor(anchorPose)

            anchorNode = AnchorNode(anchor)
            anchorNode.setParent(arFragment.arSceneView.scene)

            arrowNode.setParent(anchorNode)
            arrowNode.localPosition = Vector3.zero()

            arrowPlaced = true

            // ---- GPS → NEAREST WAYPOINT ----
            if (!gps.hasPermission()) {
                buildNavigator("BUS")
                return@addOnUpdateListener
            }

            gps.getCurrentLocation(
                onSuccess = { lat, lon ->
                    val nearest = CampusWaypoints.nearestTo(lat, lon)
                    runOnUiThread {
                        buildNavigator(nearest.id)
                    }
                },
                onError = {
                    runOnUiThread {
                        buildNavigator("BUS")
                    }
                }
            )
        }
    }

    /* ------------------------------------------------------ */
    /* BUILD WAYPOINTS FROM DATASET                            */
    /* ------------------------------------------------------ */

    private fun buildNavigator(originId: String) {

        val originWorld = anchorNode.worldPosition

        val arWaypoints = CampusWaypoints.all.map { wp ->
            ArWaypoint(
                position = Vector3.add(originWorld, wp.arOffset),
                radiusMeters = 2.0f,
                label = wp.id
            )
        }

        navigator = WaypointNavigator(arWaypoints)

        targetLabelText.text = "Start: $originId"
    }

    /* ------------------------------------------------------ */
    /* UPDATE ARROW                                           */
    /* ------------------------------------------------------ */

    private fun updateArrow() {

        val cameraPosition = arFragment.arSceneView.scene.camera.worldPosition

        val current = navigator.currentWaypoint() ?: return
        val next = navigator.nextWaypoint()

        // Marker = active waypoint
        arrowNode.worldPosition = Vector3(
            current.position.x,
            anchorNode.worldPosition.y,
            current.position.z
        )

        // Look next waypoint
        if (next != null) {
            val dir = Vector3.subtract(next.position, arrowNode.worldPosition)
            dir.y = 0f
            arrowNode.setLookDirection(dir)
        }

        // Distance HUD
        val distance = ArDistanceCalculator.distance(cameraPosition, current.position)
        targetLabelText.text = current.label
        distanceText.text = String.format("%.2f m", distance)

        // Waypoint transition
        val reached = navigator.update(cameraPosition)
        if (reached) {
            android.util.Log.d("NAV", "Reached ${current.label}")
        }

        if (navigator.isFinished()) {
            targetLabelText.text = "Hedefe ulaşıldı"
            distanceText.text = "✓"
            arrowNode.localScale = Vector3(0.35f, 0.35f, 0.35f)
        }
    }
}
