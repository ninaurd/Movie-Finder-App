package com.example.movieslookupmanual.utils

import android.view.View
import android.view.ViewAnimationUtils
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.core.view.doOnPreDraw
import kotlin.math.hypot
import kotlin.math.roundToInt

object AnimationHelper {
    private const val MENU_ITEMS = 4
    var shouldAnimate = false

    fun performFragmentCircularRevealAnimation(
        rootView: View,
        position: Int
    ) {
        if (!shouldAnimate) {
            rootView.visibility = View.VISIBLE
            return
        }
        shouldAnimate = false
        // instead of a separate Thread and an endless while
        rootView.doOnPreDraw {
            val itemWidth = rootView.width.toFloat() / MENU_ITEMS
            val x = (itemWidth * (position - 0.5f)).roundToInt()
            val y = rootView.height

            val startRadius = 0f
            val endRadius = hypot(
                rootView.width.toFloat(),
                rootView.height.toFloat()
            )
            val animator = ViewAnimationUtils.createCircularReveal(
                rootView,
                x,
                y,
                startRadius,
                endRadius
            )

            animator.duration = 500L
            animator.interpolator = AccelerateDecelerateInterpolator()

            rootView.visibility = View.VISIBLE
            animator.start()
        }

    }
}