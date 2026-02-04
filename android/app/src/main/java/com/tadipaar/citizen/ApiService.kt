package com.tadipaar.citizen

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {

    @Multipart
    @POST("/api/v1/checkin/")
    fun performCheckIn(
        @Part("user_id") userId: RequestBody,
        @Part("location_lat") lat: RequestBody,
        @Part("location_lng") lng: RequestBody,
        @Part image: MultipartBody.Part
    ): Call<CheckinResponse>

    @POST("/api/v1/heartbeat")
    fun sendHeartbeat(@retrofit2.http.Body heartbeat: HeartbeatRequest): Call<HeartbeatResponse>

    @POST("/api/v1/auth/bind")
    fun bindDevice(@retrofit2.http.Body bindRequest: BindRequest): Call<BindResponse>

    companion object {
        private const val BASE_URL = "http://10.0.2.2:8000" // Localhost for Android Emulator

        fun create(): ApiService {
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            return retrofit.create(ApiService::class.java)
        }
    }
}

data class CheckinResponse(
    val id: Int,
    val is_verified: Boolean,
    val liveness_score: Float?,
    val face_match_score: Float?
)

data class HeartbeatRequest(
    val user_id: Int,
    val device_id: String,
    val location_lat: Double,
    val location_lng: Double,
    val battery_level: Int?,
    val is_mock_location: Boolean,
    val is_rooted: Boolean
)

data class HeartbeatResponse(
    val status: String,
    val server_timestamp: String
)

data class BindRequest(
    val user_id: Int,
    val device_id: String
)

data class BindResponse(
    val status: String,
    val device_id: String
)
