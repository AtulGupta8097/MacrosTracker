package app.macrivo.nutrition.core.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.util.concurrent.atomic.AtomicBoolean

// Google UMP consent (GDPR/EEA/UK). Ads are initialised and requested only
// after consent allows it. Call gatherConsentAndInitAds() once from MainActivity.onCreate.
object ConsentManager {

    private val adsInitialized = AtomicBoolean(false)

    fun gatherConsentAndInitAds(activity: Activity) {
        val info = UserMessagingPlatform.getConsentInformation(activity)

        // Returning users: consent was stored earlier, ads can start right away.
        if (info.canRequestAds()) initAds(activity)

        info.requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    if (info.canRequestAds()) initAds(activity)
                }
            },
            {
                // could not reach the consent service: fall back to the stored state
                if (info.canRequestAds()) initAds(activity)
            },
        )
    }

    fun canRequestAds(context: Context): Boolean =
        UserMessagingPlatform.getConsentInformation(context).canRequestAds()

    fun isPrivacyOptionsRequired(context: Context): Boolean =
        UserMessagingPlatform.getConsentInformation(context).privacyOptionsRequirementStatus ==
                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { /* error is non-fatal */ }
    }

    private fun initAds(activity: Activity) {
        if (adsInitialized.compareAndSet(false, true)) {
            MobileAds.initialize(activity.applicationContext)
        }
    }
}

fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
