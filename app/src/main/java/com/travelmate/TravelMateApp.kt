package com.travelmate

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.google.firebase.Firebase
import com.google.firebase.database.database
import com.travelmate.di.AppContainer
import okhttp3.OkHttpClient

class TravelMateApp : Application(), ImageLoaderFactory {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        // Must run before any other Firebase database call: queues writes made offline and sends them later.
        Firebase.database.setPersistenceEnabled(true)
        container = AppContainer(this)
        // Copies the catalog and the signed-in user's data from Firebase into the Room database.
        container.firebaseSync.start()
    }

    /**
     * Image loader used by every RemoteImage. Wikimedia (the source of the catalog photos) answers
     * 403 Forbidden to the default "okhttp" User-Agent, so the app identifies itself, as their policy asks.
     */
    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .okHttpClient {
            OkHttpClient.Builder()
                .addInterceptor { chain ->
                    chain.proceed(chain.request().newBuilder().header("User-Agent", USER_AGENT).build())
                }
                .build()
        }
        .crossfade(true)
        .build()

    private companion object {
        const val USER_AGENT = "TravelMate/1.0 (Android; CSC 402 student project)"
    }
}
