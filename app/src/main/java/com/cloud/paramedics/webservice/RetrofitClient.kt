package com.cloud.paramedics.webservice

import com.google.gson.GsonBuilder
import com.cloud.paramedics.utils.AppUtils.BASE_URL
import com.cloud.paramedics.utils.Constants
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton object that configures and provides a Retrofit client instance.
 *
 * Sets up HTTP interceptors for logging, authentication headers, and session domain management,
 * along with connection, read, and write timeout settings.
 *
 * Usage:
 * ```kotlin
 * val api = RetrofitClient.getApiClient()
 * ```
 */
object RetrofitClient {

    private fun getRetrofitInstance(): Retrofit {
        val logging = HttpLoggingInterceptor()
        logging.level = HttpLoggingInterceptor.Level.BODY

        val httpClient = OkHttpClient.Builder()

        if (Constants.DOMAIN_NAME == null) {
            httpClient.addInterceptor { chain ->
                val original = chain.request()
                val requestBuilder = original.newBuilder()
                    .addHeader(Constants.SESSION_DOMAIN, "")
                val request = requestBuilder.build()
                chain.proceed(request)
            }
        } else {
            httpClient.addInterceptor { chain ->
                val original = chain.request()
                val token: String = if (Constants.TOKEN == null) "" else Constants.TOKEN!!

                val requestBuilder = original.newBuilder()
                    .addHeader(Constants.SESSION_DOMAIN, Constants.DOMAIN_NAME!!)
                    .addHeader("Authorization", "Bearer $token")
                // .header(Constants.USER_TOKEN, token)

                val request = requestBuilder.build()
                chain.proceed(request)
            }
        }


        httpClient.connectTimeout(60, TimeUnit.SECONDS)
        httpClient.readTimeout(60, TimeUnit.SECONDS)
        httpClient.writeTimeout(60, TimeUnit.SECONDS)
        httpClient.addNetworkInterceptor(logging)

        val okHttpClient = httpClient.build()

        return Retrofit.Builder().baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(GsonBuilder().create())).build()
    }

    fun getApiClient(): ApiInterface {
        return getRetrofitInstance().create(ApiInterface::class.java)
    }

}