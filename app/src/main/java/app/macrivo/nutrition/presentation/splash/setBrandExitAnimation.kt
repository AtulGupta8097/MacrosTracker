package app.macrivo.nutrition.presentation.splash

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.graphics.Color
import android.graphics.Typeface
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.ColorUtils
import androidx.core.splashscreen.SplashScreen
import androidx.core.splashscreen.SplashScreenViewProvider
import app.macrivo.nutrition.R

fun SplashScreen.setBrandExitAnimation() {
    setOnExitAnimationListener { provider ->
        if (!ValueAnimator.areAnimatorsEnabled()) {
            provider.remove()
            return@setOnExitAnimationListener
        }
        provider.playExit()
    }
}

private fun SplashScreenViewProvider.playExit() {
    val splash = view as ViewGroup
    val icon: View = iconView
    val context = splash.context
    val density = context.resources.displayMetrics.density
    val background = ContextCompat.getColor(context, R.color.splash_background)
    val isLight = ColorUtils.calculateLuminance(background) > 0.5
    val textColor = if (isLight) Color.BLACK else Color.WHITE

    // icon.height includes the transparent padding around the logo, so the visible logo is
    // smaller than the view. Keep the offset small (NAME_GAP_DP) or the text looks far below it.
    val restingY = icon.height / 2f + NAME_GAP_DP * density
    val startY = restingY + 20f * density

    // Poppins Bold (same font as the app) instead of sans-serif-medium, bigger size
    val poppinsBold = ResourcesCompat.getFont(context, R.font.poppins_bold)
        ?: Typeface.create("sans-serif-medium", Typeface.BOLD)

    val name = TextView(context).apply {
        text = context.getString(R.string.app_name)
        setTextColor(textColor)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 34f)
        typeface = poppinsBold
        letterSpacing = 0.02f
        includeFontPadding = false
        gravity = Gravity.CENTER
        alpha = 0f
        translationY = startY
    }
    splash.addView(
        name,
        FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER
        )
    )

    // logo starts slightly smaller and springs up to full size (a visible bounce)
    icon.scaleX = 0.85f
    icon.scaleY = 0.85f
    val pop = AnimatorSet().apply {
        playTogether(
            ObjectAnimator.ofFloat(icon, View.SCALE_X, 0.85f, 1f),
            ObjectAnimator.ofFloat(icon, View.SCALE_Y, 0.85f, 1f),
        )
        duration = POP_MS
        interpolator = OvershootInterpolator(3f)
    }

    val nameIn = AnimatorSet().apply {
        playTogether(
            ObjectAnimator.ofFloat(name, View.ALPHA, 0f, 1f),
            ObjectAnimator.ofFloat(name, View.TRANSLATION_Y, startY, restingY),
        )
        startDelay = NAME_DELAY_MS
        duration = NAME_MS
        interpolator = DecelerateInterpolator(1.8f)
    }

    val intro = AnimatorSet().apply {
        playTogether(pop, nameIn)
    }

    // gentle exit - whole splash fades while the logo grows slightly (no shrink-to-zero)
    val leave = AnimatorSet().apply {
        playTogether(
            ObjectAnimator.ofFloat(icon, View.SCALE_X, 1f, 1.15f),
            ObjectAnimator.ofFloat(icon, View.SCALE_Y, 1f, 1.15f),
            ObjectAnimator.ofFloat(name, View.ALPHA, 1f, 0f),
            ObjectAnimator.ofFloat(splash, View.ALPHA, 1f, 0f),
        )
        startDelay = HOLD_MS
        duration = LEAVE_MS
        interpolator = AccelerateInterpolator(1.2f)
    }

    AnimatorSet().apply {
        playSequentially(intro, leave)
        addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                remove()
            }
        })
        start()
    }
}

private const val NAME_GAP_DP = 4f
private const val POP_MS = 600L
private const val NAME_DELAY_MS = 250L
private const val NAME_MS = 550L
private const val HOLD_MS = 500L
private const val LEAVE_MS = 400L
