package com.tadipaar.citizen

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat

class LocationService : Service() {

    private val CHANNEL_ID = "TadipaarServiceChannel"
    private lateinit var fusedLocationClient: com.google.android.gms.location.FusedLocationProviderClient
    private lateinit var locationCallback: com.google.android.gms.location.LocationCallback
    
    private var lastLocation: android.location.Location? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        fusedLocationClient = com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(this)
        
        locationCallback = object : com.google.android.gms.location.LocationCallback() {
            override fun onLocationResult(locationResult: com.google.android.gms.location.LocationResult) {
                locationResult.lastLocation?.let {
                    lastLocation = it
                    Log.d("LocationService", "Location updated: ${it.latitude}, ${it.longitude}")
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = createNotification("Monitoring Active")
        startForeground(1, notification)

        startLocationUpdates()
        startHeartbeatLoop()

        return START_STICKY
    }
    
    private fun startLocationUpdates() {
        val locationRequest = com.google.android.gms.location.LocationRequest.Builder(
            com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, 10000
        ).build()

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                android.os.Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            Log.e("LocationService", "Location permission missing", e)
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
    
    override fun onDestroy() {
        super.onDestroy()
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    private fun createNotification(contentText: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Tadipaar Monitoring")
            .setContentText(contentText)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Tadipaar Monitoring Service",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }

    private fun startHeartbeatLoop() {
        Thread {
            while (true) {
                try {
                    sendHeartbeat()
                    Thread.sleep(60000) // 1 minute
                } catch (e: InterruptedException) {
                    break
                }
            }
        }.start()
    }

    private fun sendHeartbeat() {
        val loc = lastLocation
        
        // Mock detection logic
        val isMock = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            loc?.isMock ?: false
        } else {
            loc?.isFromMockProvider ?: false
        }
        
        // Root detection stub
        val isRooted = false // Implement RootBeer check here

        val request = HeartbeatRequest(
            user_id = 1, // TODO: Get bound user ID
            device_id = android.provider.Settings.Secure.getString(contentResolver, android.provider.Settings.Secure.ANDROID_ID),
            location_lat = loc?.latitude ?: 0.0,
            location_lng = loc?.longitude ?: 0.0,
            battery_level = 100, // TODO: Get battery manager
            is_mock_location = isMock,
            is_rooted = isRooted
        )

        val apiWithLogging = ApiService.create()
        apiWithLogging.sendHeartbeat(request).enqueue(object : retrofit2.Callback<HeartbeatResponse> {
            override fun onResponse(call: retrofit2.Call<HeartbeatResponse>, response: retrofit2.Response<HeartbeatResponse>) {
                Log.d("LocationService", "Heartbeat sent: ${response.body()?.status}")
            }

            override fun onFailure(call: retrofit2.Call<HeartbeatResponse>, t: Throwable) {
                Log.e("LocationService", "Heartbeat failed", t)
            }
        })
    }
}
