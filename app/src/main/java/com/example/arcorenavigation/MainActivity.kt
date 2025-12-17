package com.example.arcorenavigation

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.example.arcorenavigation.ar.ArDistanceCalculator
import com.example.arcorenavigation.ar.ArWaypoint
import com.example.arcorenavigation.data.CampusWaypoints
import com.example.arcorenavigation.domain.Route
import com.example.arcorenavigation.location.GpsLocationProvider
import com.example.arcorenavigation.location.LocationData
import com.example.arcorenavigation.location.LocationEvaluator
import com.example.arcorenavigation.navigation.NavigationSession
import com.google.ar.sceneform.AnchorNode
import com.google.ar.sceneform.Node
import com.google.ar.sceneform.math.Vector3
import com.google.ar.sceneform.rendering.ModelRenderable
import com.google.ar.sceneform.ux.ArFragment

class MainActivity : AppCompatActivity() {

    private lateinit var arFragment: ArFragment
    private lateinit var arrowNode: Node
    private lateinit var anchorNode: AnchorNode

    private lateinit var targetLabelText: TextView
    private lateinit var distanceText: TextView

    private lateinit var gps: GpsLocationProvider

    private var arrowPlaced = false
    private var navReady = false

    // GPS Session + Evaluator
    private lateinit var navigationSession: NavigationSession
    private lateinit var locationEvaluator: LocationEvaluator

    // AR waypoint list (world positions)
    private var arWaypoints: List<ArWaypoint> = emptyList()
    private var currentArIndex: Int = 0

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

    override fun onDestroy() {
        super.onDestroy()
        gps.stopLocationUpdates()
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
        val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }

    private fun requestLocationPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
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

    @SuppressLint("MissingPermission")
    private fun startArrowFlow() {
        arFragment.arSceneView.scene.addOnUpdateListener {

            // 1) AR anchor kurulumunu bir kere yap
            if (!arrowPlaced) {
                val frame = arFragment.arSceneView.arFrame ?: return@addOnUpdateListener
                val camera = frame.camera
                if (camera.trackingState != com.google.ar.core.TrackingState.TRACKING) return@addOnUpdateListener

                val anchorPose = camera.pose.compose(
                    com.google.ar.core.Pose.makeTranslation(0f, 0f, -1.5f)
                )
                val anchor = arFragment.arSceneView.session!!.createAnchor(anchorPose)

                anchorNode = AnchorNode(anchor)
                anchorNode.setParent(arFragment.arSceneView.scene)

                arrowNode.setParent(anchorNode)
                arrowNode.localPosition = Vector3.zero()

                arrowPlaced = true
                targetLabelText.text = "AR ready ✓"
            }

            // 2) Navigation hazır değilse GPS ile başlat
            if (!navReady) {
                if (!gps.hasPermission() || !hasLocationPermission()) {
                    // izin yoksa BUS'tan başlat (fallback)
                    setupNavigation(originId = "BUS")
                    navReady = true
                    return@addOnUpdateListener
                }

                gps.getCurrentLocation(
                    onSuccess = { lat, lon ->
                        val nearest = CampusWaypoints.nearestTo(lat, lon)
                        runOnUiThread {
                            setupNavigation(originId = nearest.id)
                            navReady = true
                            startGpsLoop()
                        }
                    },
                    onError = {
                        runOnUiThread {
                            setupNavigation(originId = "BUS")
                            navReady = true
                            startGpsLoop()
                        }
                    }
                )
                return@addOnUpdateListener
            }

            // 3) Her frame AR oku güncelle
            updateArrow()
        }
    }

    private fun setupNavigation(originId: String) {
        // Route = dataset (şimdilik BUS->... linear chain gibi kullanıyorsun)
        val route = Route(
            id = "CAMPUS_ROUTE",
            startWaypointId = originId,
            waypoints = CampusWaypoints.all.associateBy { it.id }
        )



        navigationSession = NavigationSession(route)
        navigationSession.start()
        locationEvaluator = LocationEvaluator(
            navigationSession
        ) {
            gps.stopLocationUpdates()
        }


        // AR world waypoint list (origin AR anchor'a göre konumla)
        val originWorld = anchorNode.worldPosition
        val originWp = CampusWaypoints.byId(originId)
        val originOffset = originWp.arOffset

        // originId'den itibaren zinciri alalım (linear için pratik)
        val ordered = CampusWaypoints.all.dropWhile { it.id != originId }

        arWaypoints = ordered.map { wp ->
            ArWaypoint(
                position = Vector3(
                    originWorld.x + (wp.arOffset.x - originOffset.x),
                    originWorld.y,
                    originWorld.z + (wp.arOffset.z - originOffset.z)
                ),
                radiusMeters = 2.0f, // AR'daki “yakın say” eşiği
                label = wp.id
            )
        }

        currentArIndex = 0

        targetLabelText.text = "Start: $originId"
        distanceText.text = ""
    }

    @SuppressLint("MissingPermission")
    private fun startGpsLoop() {
        if (!gps.hasPermission() || !hasLocationPermission()) return

        gps.startLocationUpdates(
            onUpdate = { lat, lon ->
                // GPS ile “geçti mi?” kontrol et
                locationEvaluator.evaluate(LocationData(lat, lon))

                // Session değiştiyse AR index’i güncelle
                val currentId = navigationSession.currentWaypoint?.id
                if (currentId != null) {
                    val idx = arWaypoints.indexOfFirst { it.label == currentId }
                    if (idx >= 0) currentArIndex = idx
                }
            },
            onError = {
                // GPS hata olsa bile AR test devam etsin
            }
        )
    }

    /* ------------------------------------------------------ */
    /* UPDATE ARROW                                           */
    /* ------------------------------------------------------ */

    private fun updateArrow() {
        if (arWaypoints.isEmpty()) return
        if (currentArIndex >= arWaypoints.size) return

        val cameraPosition = arFragment.arSceneView.scene.camera.worldPosition

        val current = arWaypoints[currentArIndex]
        val next = arWaypoints.getOrNull(currentArIndex + 1)

        // Marker = aktif waypoint üstünde kalsın
        arrowNode.worldPosition = Vector3(
            current.position.x,
            anchorNode.worldPosition.y,
            current.position.z
        )

        // Yön = bir sonraki waypoint'e bak
        if (next != null) {
            val dir = Vector3.subtract(next.position, arrowNode.worldPosition)
            dir.y = 0f
            arrowNode.setLookDirection(dir)
        }

        // HUD = kameradan aktif waypoint'e mesafe
        val distance = ArDistanceCalculator.distance(cameraPosition, current.position)
        targetLabelText.text = current.label
        distanceText.text = String.format("%.2f m", distance)

        // AR tarafında da “yaklaştın mı” diye ilerlet (GPS gelmezse bile demo yürüsün)
        if (distance <= current.radiusMeters) {
            currentArIndex++
        }

        // Bitti
        if (currentArIndex >= arWaypoints.size) {
            targetLabelText.text = "Hedefe ulaşıldı"
            distanceText.text = "✓"
            arrowNode.localScale = Vector3(0.35f, 0.35f, 0.35f)
        }
    }
}
