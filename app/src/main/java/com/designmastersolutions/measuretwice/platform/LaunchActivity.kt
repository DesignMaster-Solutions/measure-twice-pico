package com.designmastersolutions.measuretwice.platform

import android.content.pm.PackageManager
import android.os.Bundle
import com.pico.spatial.ui.platform.stub.SpatialLaunchActivity

private const val SPATIAL_DATA = "com.picovr.permission.SPATIAL_DATA"

class LaunchActivity : SpatialLaunchActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Plane data for the 1:1 Stage; without it the slab stays on the fixed 86 cm spot.
        if (checkSelfPermission(SPATIAL_DATA) != PackageManager.PERMISSION_GRANTED) requestPermissions(arrayOf(SPATIAL_DATA), 1)
    }
}
