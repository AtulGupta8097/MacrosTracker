package app.macrivo.nutrition

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.appcheck.AppCheckProviderFactory
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class App : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        //  MobileAds.initialize() moved to ConsentManager (runs only after ad consent).
        installAppCheck()
    }

    //  Firebase App Check - Firestore/Auth only accept calls from the genuine app.
    // Release builds use Play Integrity; debug builds use the debug provider (reflection, so the
    // debug dependency can be debugImplementation only). Turn on enforcement in the Firebase console
    // AFTER this version is live for users.
    private fun installAppCheck() {
        FirebaseApp.initializeApp(this)
        val factory: AppCheckProviderFactory = if (BuildConfig.DEBUG) {
            try {
                Class.forName("com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory")
                    .getMethod("getInstance")
                    .invoke(null) as AppCheckProviderFactory
            } catch (_: Exception) {
                PlayIntegrityAppCheckProviderFactory.getInstance()
            }
        } else {
            PlayIntegrityAppCheckProviderFactory.getInstance()
        }
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(factory)
    }
}
