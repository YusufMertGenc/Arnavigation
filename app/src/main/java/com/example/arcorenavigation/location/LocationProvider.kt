package com.example.arcorenavigation.location

interface LocationProvider {
    fun getCurrentLocation(onResult: (LocationData?) -> Unit)
}
