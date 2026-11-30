package com.example.livetracker

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.text.DateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var statusText: TextView
    private lateinit var locationText: TextView
    private var locationListener: LocationListener? = null
    private val locationManager by lazy {
        getSystemService(LOCATION_SERVICE) as LocationManager
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        statusText = TextView(this).apply {
            text = "Location is not being shared."
            textSize = 16f
        }
        locationText = TextView(this).apply {
            text = "Tap Start to show this device's location."
            textSize = 18f
        }

        val startButton = Button(this).apply {
            text = "Start"
            setOnClickListener { requestPermissionAndStart() }
        }
        val stopButton = Button(this).apply {
            text = "Stop"
            setOnClickListener { stopTracking("Tracking stopped.") }
        }
        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(startButton, LinearLayout.LayoutParams(0, -2, 1f))
            addView(stopButton, LinearLayout.LayoutParams(0, -2, 1f))
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(24), dp(24), dp(24), dp(24))
            addView(TextView(this@MainActivity).apply {
                text = "Live location"
                textSize = 28f
            })
            addView(statusText, marginTop(16))
            addView(locationText, marginTop(24))
            addView(buttons, marginTop(24))
        }
        setContentView(content)
    }

    private fun requestPermissionAndStart() {
        val hasFine = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        val hasCoarse = checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            requestPermissions(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                LOCATION_PERMISSION_REQUEST
            )
            return
        }

        startTracking(hasFine)
    }

    @Deprecated("Use the Activity Result API in a larger app")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != LOCATION_PERMISSION_REQUEST) return

        val hasFine = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        val hasCoarse = checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

        if (hasFine || hasCoarse) {
            startTracking(hasFine)
        } else {
            statusText.text = "Location permission was not granted."
        }
    }

    private fun startTracking(hasFinePermission: Boolean) {
        stopTracking("Starting location tracking...")
        val provider = try {
            when {
                hasFinePermission && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ->
                    LocationManager.GPS_PROVIDER
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ->
                    LocationManager.NETWORK_PROVIDER
                else -> null
            }
        } catch (_: SecurityException) {
            null
        }

        if (provider == null) {
            statusText.text = "No location provider is available. Turn on device location and try again."
            return
        }

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                val updatedAt = DateFormat.getTimeInstance(DateFormat.MEDIUM)
                    .format(Date(location.time))
                locationText.text = String.format(
                    Locale.US,
                    "Latitude  %.6f\nLongitude %.6f\nAccuracy   +/- %.0f m\nUpdated    %s",
                    location.latitude,
                    location.longitude,
                    location.accuracy,
                    updatedAt
                )
            }

            override fun onProviderEnabled(provider: String) = Unit

            override fun onProviderDisabled(provider: String) {
                statusText.text = "Location provider disabled. Turn on device location."
            }
        }

        try {
            locationManager.requestLocationUpdates(
                provider,
                LOCATION_UPDATE_INTERVAL_MS,
                0f,
                listener,
                Looper.getMainLooper()
            )
            locationListener = listener
            statusText.text = "Tracking this device while the app is open."
            locationManager.getLastKnownLocation(provider)?.let(listener::onLocationChanged)
        } catch (_: SecurityException) {
            statusText.text = "Location permission is required to track this device."
        }
    }

    private fun stopTracking(message: String) {
        locationListener?.let { listener ->
            try {
                locationManager.removeUpdates(listener)
            } catch (_: SecurityException) {
                // Permission may have been revoked in system settings.
            }
        }
        locationListener = null
        statusText.text = message
    }

    override fun onStop() {
        stopTracking("Tracking paused because the app is no longer visible.")
        super.onStop()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun marginTop(value: Int) = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply {
        topMargin = dp(value)
    }

    companion object {
        private const val LOCATION_PERMISSION_REQUEST = 1001
        private const val LOCATION_UPDATE_INTERVAL_MS = 1000L
    }
}