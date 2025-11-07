package com.example.hiltquoteapp.di

import android.content.Context
import com.example.hiltquoteapp.BuildConfig
import com.example.hiltquoteapp.data.remote.QuoteApi
import com.example.hiltquoteapp.util.Constants
import com.example.hiltquoteapp.util.NetworkUtil
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.Cache
import okhttp3.CertificatePinner
import okhttp3.Interceptor
import okhttp3.OkHttpClient

import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ApiModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(
        @ApplicationContext context: Context
    ): OkHttpClient {
        //val cacheSize = 5L * 1024 * 1024 // 5 MB
        val cacheSize = 50L * 1024 * 1024 // 50 MB
        val cache = Cache(context.cacheDir, cacheSize)

        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        // Offline Interceptor (cache when offline)
        val offlineInterceptor = Interceptor { chain ->
            var request = chain.request()
            if (!NetworkUtil.isNetworkAvailable(context)) {
                // Serve cached data up to 7 days old when offline
                val maxStale = 60 * 60 * 24 * 7
                //val maxStale = 60 * 60 * 24 // 1 day
                request = request.newBuilder()
                    .header("Cache-Control", "public, only-if-cached, max-stale=$maxStale")
                    .build()
            }
            chain.proceed(request)
        }

        // Online Interceptor (cache policy when online)
        val networkInterceptor = Interceptor { chain ->
            val response = chain.proceed(chain.request())
            val maxAge = 300 // Cache fresh data for 5 minutes (optimized for infrequent updates like quotes)
            response.newBuilder()
                .header("Cache-Control", "public, max-age=$maxAge")
                .build()
        }

        // Response Validator Interceptor (basic error handling)
        /*val responseValidator = Interceptor { chain ->
            val response = chain.proceed(chain.request())
            if (!response.isSuccessful) {
                // TODO: Integrate with app-wide error handler (e.g., log to Crashlytics or emit event)
                // For now, just propagate; extend as needed for custom exceptions
            }
            response
        }*/

        val responseValidator = Interceptor { chain ->
            val response = chain.proceed(chain.request())
            if (!response.isSuccessful) {
                // Log to Crashlytics
                //FirebaseCrashlytics.getInstance().recordException(HttpException(response))
                // Retry logic or custom throw
            }
            response
        }

        // Optional: Certificate Pinner for added security (customize pins for your domain)
        /*val certificatePinner = CertificatePinner.Builder()
            .add("dummyjson.com", "sha256/eEUM95WXq90kK1pn6sGMy2CtU0DyP1pkCJvYHTDGPK8=")
            .build()*/

        val certificatePinner = if (BuildConfig.DEBUG) {
            CertificatePinner.Builder().build() // Disable in debug
        } else {
            CertificatePinner.Builder()
                //.add("dummyjson.com", "pin-sha256/current-leaf-spki=") // Update with real pins
                .add("dummyjson.com", "pin-sha256/eEUM95WXq90kK1pn6sGMy2CtU0DyP1pkCJvYHTDGPK8=") // Backup
                .build()
        }

        return OkHttpClient.Builder()
            .cache(cache)
            .certificatePinner(certificatePinner) // Enables HTTPS pinning
            .addInterceptor(offlineInterceptor)
            .addNetworkInterceptor(networkInterceptor)
            .addInterceptor(responseValidator)
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideQuoteApi(retrofit: Retrofit): QuoteApi {
        return retrofit.create(QuoteApi::class.java)
    }
}