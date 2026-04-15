package com.pos.onramp.api

import okhttp3.OkHttpClient
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

data class PaymentRequest(
    val amount: Double,
    val currency: String,
    val method: String
)

data class PaymentResponse(
    val id: String,
    val amount: Double,
    val currency: String,
    val method: String,
    val status: String,
    val payment_link: String?,
    val qr_code: String?,
    val created_at: String
)

interface ApiService {
    @POST("api/payments")
    fun createPayment(@Body request: PaymentRequest): Call<PaymentResponse>

    @GET("api/payments/{id}")
    fun getPaymentStatus(@Path("id") id: String): Call<PaymentResponse>
}

object ApiClient {
    private const val BASE_URL = "https://your-backend-url.com/" // Replace with actual URL
    private const val API_KEY = "your_super_secret_pos_api_key"

    val instance: ApiService by lazy {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("x-api-key", API_KEY)
                .build()
            chain.proceed(request)
        }.build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
