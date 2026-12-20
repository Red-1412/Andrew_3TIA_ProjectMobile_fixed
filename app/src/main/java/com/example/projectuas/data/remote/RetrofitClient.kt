package com.example.projectuas.data.remote

import android.content.Context
import com.example.projectuas.BuildConfig
import com.example.projectuas.core.session.SessionManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    @Volatile
    private var retrofit: Retrofit? = null

    fun getBaseUrl(): String {
        val raw = BuildConfig.SUPABASE_URL.trim()
        val valid = if (raw.startsWith("http://") || raw.startsWith("https://")) {
            raw
        } else {
            "https://placeholder.supabase.co"
        }
        return if (valid.endsWith("/")) valid else "$valid/"
    }

    private fun getRetrofit(context: Context): Retrofit {
        return retrofit ?: synchronized(this) {
            val sessionManager = SessionManager(context.applicationContext)

            val authInterceptor = Interceptor { chain ->
                val token = sessionManager.accessToken?.takeIf { it.isNotBlank() }
                    ?: BuildConfig.SUPABASE_ANON_KEY
                val original = chain.request()
                val request = original.newBuilder()
                    .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    .header("Authorization", "Bearer $token")
                    .build()
                chain.proceed(request)
            }

            val logging = HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BODY
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build()

            val instance = Retrofit.Builder()
                .baseUrl(getBaseUrl())
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            retrofit = instance
            instance
        }
    }

    fun authApi(context: Context): SupabaseAuthApi =
        getRetrofit(context).create(SupabaseAuthApi::class.java)

    fun restApi(context: Context): SupabaseRestApi =
        getRetrofit(context).create(SupabaseRestApi::class.java)

    fun storageApi(context: Context): SupabaseStorageApi =
        getRetrofit(context).create(SupabaseStorageApi::class.java)
}
