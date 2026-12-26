package com.example.safecar.network

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {

    @FormUrlEncoded
    @POST("register.php")
    suspend fun register(
        @Field("email") email: String,
        @Field("password") pass: String
    ): Response<AuthResponse>

    @FormUrlEncoded
    @POST("login.php")
    suspend fun login(
        @Field("email") email: String,
        @Field("password") pass: String
    ): Response<AuthResponse>

    @FormUrlEncoded
    @POST("save_report.php")
    suspend fun saveReport(
        @Field("email") email: String,
        @Field("car_name") carName: String,
        @Field("interior") interior: Int,
        @Field("exterior") exterior: Int,
        @Field("paperwork") paperwork: Int,
        @Field("status") status: String,
        @Field("description") description: String
    ): Response<AuthResponse>

    @Multipart
    @POST("detect.php")
    suspend fun detectDamage(
        @Part image: MultipartBody.Part
    ): Response<DamageResponse>

    @FormUrlEncoded
    @POST("forgot_password.php")
    suspend fun forgotPassword(
        @Field("email") email: String
    ): Response<AuthResponse>

    @FormUrlEncoded
    @POST("verify_otp.php")
    suspend fun verifyOtp(
        @Field("email") email: String,
        @Field("otp") otp: String
    ): Response<AuthResponse>

    @FormUrlEncoded
    @POST("reset_password.php")
    suspend fun resetPassword(
        @Field("email") email: String,
        @Field("otp") otp: String,
        @Field("new_password") newPass: String
    ): Response<AuthResponse>
}
