package com.tadipaar.citizen

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var enrollButton: Button
    private lateinit var checkinButton: Button

    private val requiredPermissions = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        enrollButton = findViewById(R.id.btnEnroll)
        checkinButton = findViewById(R.id.btnCheckIn)

        checkPermissions()

        enrollButton.setOnClickListener {
            val intent = Intent(this, EnrollmentActivity::class.java)
            startActivity(intent)
        }

        checkinButton.setOnClickListener {
            val intent = Intent(this, CheckinActivity::class.java)
            startActivity(intent)
        }
        
        // Auto-bind device on startup (Phase 1 POC)
        bindDevice()

        startLocationService()
    }

    private fun bindDevice() {
        val deviceId = android.provider.Settings.Secure.getString(contentResolver, android.provider.Settings.Secure.ANDROID_ID)
        val request = BindRequest(user_id = 1, device_id = deviceId)
        
        ApiService.create().bindDevice(request).enqueue(object : retrofit2.Callback<BindResponse> {
             override fun onResponse(call: retrofit2.Call<BindResponse>, response: retrofit2.Response<BindResponse>) {
                if (response.isSuccessful) {
                    statusText.text = "Status: Connected & Bound"
                } else {
                    statusText.text = "Status: Binding Failed"
                }
            }

            override fun onFailure(call: retrofit2.Call<BindResponse>, t: Throwable) {
                 statusText.text = "Status: Offline"
            }
        })
    }

    private fun checkPermissions() {
        val missingPermissions = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missingPermissions.toTypedArray(), 101)
        }
    }

    private fun startLocationService() {
        val serviceIntent = Intent(this, LocationService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }
}
