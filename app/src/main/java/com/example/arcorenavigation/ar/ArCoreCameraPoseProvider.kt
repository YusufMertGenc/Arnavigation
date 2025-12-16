package com.example.arcorenavigation.ar

import com.google.ar.sceneform.ArSceneView
import com.google.ar.sceneform.math.Vector3

class ArCoreCameraPoseProvider(
    private val sceneView: ArSceneView
) : CameraPoseProvider {

    override fun getCameraPose(): CameraPose? {
        val camera = sceneView.scene.camera ?: return null

        return CameraPose(
            position = camera.worldPosition,
            forward = camera.forward
        )
    }
}
