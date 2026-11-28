
package com.muzammil.jarvis.feature.overlay

import android.view.MotionEvent
import android.view.View
import android.view.WindowManager

internal class OverlayDragTouchListener(
    private val params: WindowManager.LayoutParams,
    private val windowManager: WindowManager,
    private val onClick: (() -> Unit)? = null,
) : View.OnTouchListener {
    private var initialX = 0
    private var initialY = 0
    private var touchX = 0f
    private var touchY = 0f
    private var moved = false

    override fun onTouch(v: View, event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                initialX = params.x
                initialY = params.y
                touchX = event.rawX
                touchY = event.rawY
                moved = false
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = (event.rawX - touchX).toInt()
                val dy = (event.rawY - touchY).toInt()
                if (kotlin.math.abs(dx) > 4 || kotlin.math.abs(dy) > 4) moved = true
                params.x = initialX + dx
                params.y = initialY + dy
                windowManager.updateViewLayout(v, params)
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (!moved) {
                    onClick?.invoke()
                    v.performClick()
                }
                return true
            }
        }
        return false
    }
}
