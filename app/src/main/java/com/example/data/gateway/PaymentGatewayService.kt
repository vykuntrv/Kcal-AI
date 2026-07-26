package com.example.data.gateway

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Credentials
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

// Razorpay Moshi Models
@JsonClass(generateAdapter = true)
data class RazorpayOrderRequest(
    val amount: Int, // in paise
    val currency: String,
    val receipt: String
)

@JsonClass(generateAdapter = true)
data class RazorpayOrderResponse(
    val id: String?,
    val entity: String?,
    val amount: Int?,
    val currency: String?,
    val receipt: String?,
    val status: String?
)

// Stripe Moshi Models
@JsonClass(generateAdapter = true)
data class StripePaymentIntentResponse(
    val id: String?,
    val objectType: String? = "payment_intent",
    val amount: Int?,
    val currency: String?,
    val status: String?,
    @Json(name = "client_secret") val clientSecret: String?
)

// Retrofit Interfaces
interface RazorpayApi {
    @POST("v1/orders")
    suspend fun createOrder(
        @Header("Authorization") basicAuthHeader: String,
        @retrofit2.http.Body request: RazorpayOrderRequest
    ): RazorpayOrderResponse
}

interface StripeApi {
    @POST("v1/payment_intents")
    @FormUrlEncoded
    suspend fun createPaymentIntent(
        @Header("Authorization") bearerTokenHeader: String,
        @Field("amount") amount: Int, // in cents
        @Field("currency") currency: String,
        @Field("description") description: String,
        @Field("statement_descriptor") statementDescriptor: String? = "KCAL PREMIUM"
    ): StripePaymentIntentResponse
}

object PaymentGatewayService {
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val razorpayRetrofit = Retrofit.Builder()
        .baseUrl("https://api.razorpay.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val stripeRetrofit = Retrofit.Builder()
        .baseUrl("https://api.stripe.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val razorpayApi: RazorpayApi = razorpayRetrofit.create(RazorpayApi::class.java)
    val stripeApi: StripeApi = stripeRetrofit.create(StripeApi::class.java)

    /**
     * Executes custom Razorpay order creation on the actual server.
     */
    suspend fun createRazorpayOrderOnServer(
        keyId: String,
        keySecret: String,
        amountInPaise: Int,
        currency: String,
        receiptId: String
    ): RazorpayOrderResponse {
        val authHeader = Credentials.basic(keyId, keySecret)
        val request = RazorpayOrderRequest(amountInPaise, currency, receiptId)
        return razorpayApi.createOrder(authHeader, request)
    }

    /**
     * Executes custom Stripe PaymentIntent session configuration on Stripe's live API servers.
     */
    suspend fun createStripePaymentIntentOnServer(
        secretKey: String,
        amountInCents: Int,
        billingCurrency: String,
        planDescription: String
    ): StripePaymentIntentResponse {
        val authHeader = "Bearer $secretKey"
        return stripeApi.createPaymentIntent(
            bearerTokenHeader = authHeader,
            amount = amountInCents,
            currency = billingCurrency.lowercase(),
            description = planDescription
        )
    }
}
