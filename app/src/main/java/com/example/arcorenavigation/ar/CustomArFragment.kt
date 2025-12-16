package com.example.arcorenavigation.ar

import com.google.ar.core.Config
import com.google.ar.core.Session
import com.google.ar.sceneform.ux.ArFragment

class CustomArFragment : ArFragment() {

    override fun getSessionConfiguration(session: Session): Config {
        val config = super.getSessionConfiguration(session)

        // 🔥 HDR CRASH FIX (KESİN)
        config.lightEstimationMode = Config.LightEstimationMode.DISABLED

        return config
    }
}
