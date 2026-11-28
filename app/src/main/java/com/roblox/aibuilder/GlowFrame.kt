package com.roblox.aibuilder

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout

class GlowFrame(context: Context) : FrameLayout(context) {

    private val auraView = AuraView(context, false)

    private var auraEnabled = true
    private var auraStrength = 0.55f

    init {
        clipChildren = false
        clipToPadding = false

        auraView.alpha = auraStrength

        addView(
            auraView,
            LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }

    fun setAuraEnabled(enabled: Boolean) {
        auraEnabled = enabled
        auraView.visibility =
            if (enabled) View.VISIBLE else View.GONE
    }

    fun setAuraStrength(strength: Float) {
        auraStrength = strength.coerceIn(0f, 1f)
        auraView.alpha = auraStrength
    }

    fun getAuraStrength(): Float {
        return auraStrength
    }

    fun isAuraEnabled(): Boolean {
        return auraEnabled
    }

    fun clearContent() {
        for (i in childCount - 1 downTo 1) {
            removeViewAt(i)
        }
    }
}
