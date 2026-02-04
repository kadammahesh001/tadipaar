package com.tadipaar.citizen

import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class CheckinActivity : AppCompatActivity() {

    private var imageCapture: ImageCapture? = null
    private lateinit var cameraExecutor: ExecutorService
    private lateinit var outputDirectory: File
    
    // Liveness State
    private val challenges = listOf("Blink Eyes Twice", "Turn Head Left", "Smile Wide", "Look Up")
    private var currentChallengeIndex = 0
    private lateinit var instructionText: android.widget.TextView
    private lateinit var captureButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkin)

        instructionText = findViewById(R.id.tvInstruction)
        captureButton = findViewById(R.id.btnCapture)
        
        outputDirectory = getOutputDirectory()
        cameraExecutor = Executors.newSingleThreadExecutor()

        startCamera()

        captureButton.setOnClickListener {
            if (captureButton.text == "I am Ready") {
                startChallenge()
            } else {
                takePhoto()
            }
        }
    }
    
    private fun startChallenge() {
        val randomChallenge = challenges.random()
        instructionText.text = randomChallenge
        instructionText.setBackgroundColor(android.graphics.Color.parseColor("#99000000")) // Reset color
        
        captureButton.text = "Completing..."
        captureButton.isEnabled = false
        
        // Simulating ML detection delay (In real app: continuous frame analysis)
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            // Mock Success
            instructionText.text = "Challenge Verified!"
            instructionText.setBackgroundColor(android.graphics.Color.GREEN)
            
            captureButton.text = "CAPTURE PROOF"
            captureButton.isEnabled = true
            captureButton.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.GREEN)
        }, 2000)
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(findViewById<PreviewView>(R.id.viewFinder).surfaceProvider)
                }

            imageCapture = ImageCapture.Builder().build()

            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview, imageCapture
                )
            } catch (exc: Exception) {
                Log.e("CheckinActivity", "Use case binding failed", exc)
            }

        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        val imageCapture = imageCapture ?: return

        val photoFile = File(
            outputDirectory,
            SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS", Locale.US).format(System.currentTimeMillis()) + ".jpg"
        )

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    Log.e("CheckinActivity", "Photo capture failed: ${exc.message}", exc)
                }

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    val savedUri = Uri.fromFile(photoFile)
                    val msg = "Photo capture succeeded: $savedUri"
                    Toast.makeText(baseContext, msg, Toast.LENGTH_SHORT).show()
                    Log.d("CheckinActivity", msg)
                    
                    uploadCheckin(photoFile)
                }
            }
        )
    }

    private fun uploadCheckin(file: File) {
        val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData("image", file.name, requestFile)
        
        val userId = "1".toRequestBody("text/plain".toMediaTypeOrNull()) // TODO: Get from preferences
        val lat = "18.5204".toRequestBody("text/plain".toMediaTypeOrNull()) // TODO: Get from Location
        val lng = "73.8567".toRequestBody("text/plain".toMediaTypeOrNull())

        val apiService = ApiService.create()
        apiService.performCheckIn(userId, lat, lng, body).enqueue(object : retrofit2.Callback<CheckinResponse> {
            override fun onResponse(call: retrofit2.Call<CheckinResponse>, response: retrofit2.Response<CheckinResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(applicationContext, "Check-in Verified!", Toast.LENGTH_LONG).show()
                    finish() // Close activity
                } else {
                     Toast.makeText(applicationContext, "Server Error: ${response.code()}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: retrofit2.Call<CheckinResponse>, t: Throwable) {
                Toast.makeText(applicationContext, "Upload Failed: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun getOutputDirectory(): File {
        val mediaDir = externalMediaDirs.firstOrNull()?.let {
            File(it, resources.getString(R.string.app_name)).apply { mkdirs() }
        }
        return if (mediaDir != null && mediaDir.exists()) mediaDir else filesDir
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}
