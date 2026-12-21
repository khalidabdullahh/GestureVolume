package com.gesturevolume.app.system.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import com.gesturevolume.app.data.model.EdgeSide
import com.gesturevolume.app.data.model.GestureConfig
import com.gesturevolume.app.data.model.HudPlacement
import com.gesturevolume.app.data.model.VolumeState

class OverlayManager(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var hudView: VolumeHudView? = null
    private var isHudAttached = false
    private var hudRemoveRunnable: Runnable? = null

    private var edgeHandleView: EdgeHandleView? = null
    private var isEdgeHandleAttached = false
    private var blackoutView: View? = null
    private var smartAdaptive = false
    private var backgroundIsLight: Boolean? = null

    // Fades the whole screen to black (like the screen switching off), then calls onFull
    fun fadeToBlack(durationMs: Long, onFull: () -> Unit) {
        mainHandler.post {
            removeBlackoutNow()
            val v = View(context).apply {
                setBackgroundColor(android.graphics.Color.BLACK)
                alpha = 0f
            }
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            )
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                params.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            }
            try {
                windowManager.addView(v, params)
                blackoutView = v
                v.animate().alpha(1f).setDuration(durationMs)
                    .setInterpolator(android.view.animation.DecelerateInterpolator(1.2f))
                    .withEndAction { onFull() }
                    .start()
            } catch (_: Exception) {
                onFull()
            }
        }
    }

    // Removes the black cover (fade = true fades it back out smoothly, e.g. when locking did not happen)
    fun clearBlackout(fade: Boolean) {
        mainHandler.post {
            val v = blackoutView ?: return@post
            if (fade) {
                v.animate().cancel()
                v.animate().alpha(0f).setDuration(200).withEndAction { removeBlackoutNow() }.start()
            } else {
                removeBlackoutNow()
            }
        }
    }

    private fun removeBlackoutNow() {
        val v = blackoutView ?: return
        v.animate().cancel()
        try { windowManager.removeViewImmediate(v) } catch (_: Exception) {}
        blackoutView = null
    }

    fun setAdaptiveSampling(enabled: Boolean) {
        mainHandler.post {
            smartAdaptive = enabled
            edgeHandleView?.setAdaptiveSampling(enabled)
        }
    }

    fun setHandleBackgroundLight(isLight: Boolean) {
        mainHandler.post {
            backgroundIsLight = isLight
            edgeHandleView?.setBackgroundIsLight(isLight)
        }
    }

    fun showHud(volumeState: VolumeState, config: GestureConfig) {
        mainHandler.post {
            // A pending fade-out removal must never kill a HUD that is being shown again
            hudRemoveRunnable?.let { mainHandler.removeCallbacks(it) }
            hudRemoveRunnable = null
            if (isHudAttached && hudView?.isAttachedToWindow != true) {
                isHudAttached = false // stale flag, window is already gone
            }
            if (hudView == null) {
                hudView = VolumeHudView(context)
            }
            hudView?.animate()?.cancel()
            hudView?.setInitial(volumeState)

            if (!isHudAttached && hudView != null) {
                val isRight = config.edgeSide == EdgeSide.RIGHT
                hudView?.setTextSizeSp(config.hudSizeSp)

                val dx = config.hudOffsetXDp
                val dy = config.hudOffsetYDp
                val (hudGravity, hudX, hudY) = when (config.hudPlacement) {
                    HudPlacement.BESIDE_HANDLE -> Triple(
                        (if (isRight) Gravity.END else Gravity.START) or Gravity.CENTER_VERTICAL,
                        dpToPx((44 + dx).coerceAtLeast(0).toFloat()).toInt(),
                        dpToPx((config.edgeYOffsetDp + dy).toFloat()).toInt()
                    )
                    HudPlacement.CENTER -> Triple(
                        Gravity.CENTER,
                        dpToPx(dx.toFloat()).toInt(),
                        dpToPx(dy.toFloat()).toInt()
                    )
                    HudPlacement.TOP -> Triple(
                        Gravity.TOP or Gravity.CENTER_HORIZONTAL,
                        dpToPx(dx.toFloat()).toInt(),
                        dpToPx((60 + dy).coerceAtLeast(0).toFloat()).toInt()
                    )
                }

                val params = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    this.gravity = hudGravity
                    this.x = hudX
                    this.y = hudY
                }

                hudView?.alpha = 0f
                hudView?.translationX = if (isRight) dpToPx(14f) else -dpToPx(14f)
                try {
                    windowManager.addView(hudView, params)
                    isHudAttached = true
                    hudView?.animate()?.alpha(1f)?.translationX(0f)?.setDuration(140)?.start()
                } catch (_: Exception) {}
            } else {
                hudView?.animate()?.alpha(1f)?.translationX(0f)?.setDuration(80)?.start()
            }
        }
    }

    fun updateHud(volumeState: VolumeState, config: GestureConfig) {
        mainHandler.post {
            if (isHudAttached) {
                hudView?.updateVolume(volumeState)
            } else {
                showHud(volumeState, config)
            }
        }
    }

    fun hideHud() {
        mainHandler.post {
            val view = hudView ?: return@post
            if (!isHudAttached) return@post

            view.animate().cancel()
            view.animate().alpha(0f).setDuration(160).start()

            // Remove on a plain timer instead of an animator end action, which is skipped
            // whenever the animation gets cancelled (that left a stuck, invisible HUD window).
            hudRemoveRunnable?.let { mainHandler.removeCallbacks(it) }
            val remove = Runnable { removeHudNow() }
            hudRemoveRunnable = remove
            mainHandler.postDelayed(remove, 200)
        }
    }

    private fun removeHudNow() {
        val view = hudView
        if (isHudAttached && view != null) {
            try {
                windowManager.removeViewImmediate(view)
            } catch (_: Exception) {}
        }
        isHudAttached = false
        hudRemoveRunnable = null
    }

    fun isHandleAttached(): Boolean = isEdgeHandleAttached && edgeHandleView?.isAttachedToWindow == true

    fun attachEdgeHandle(
        config: GestureConfig,
        onVolumeSwipe: (deltaFraction: Float) -> Unit,
        onShowHudRequested: () -> Unit,
        onGestureFinished: () -> Unit,
        onTap: () -> Unit,
        onDoubleTap: () -> Unit,
        onLongPress: () -> Unit
    ) {
        mainHandler.post {
            if (isEdgeHandleAttached && edgeHandleView?.isAttachedToWindow != true) {
                isEdgeHandleAttached = false // window was removed behind our back
                edgeHandleView = null
            }
            if (isEdgeHandleAttached) {
                updateEdgeHandle(config)
                return@post
            }

            val view = EdgeHandleView(
                context = context,
                onVolumeSwipe = onVolumeSwipe,
                onShowHudRequested = onShowHudRequested,
                onGestureFinished = onGestureFinished,
                onTap = onTap,
                onDoubleTap = onDoubleTap,
                onLongPress = onLongPress
            )
            view.updateConfig(config)
            view.setAdaptiveSampling(smartAdaptive)
            backgroundIsLight?.let { view.setBackgroundIsLight(it) }

            val widthPx = dpToPx(32f).toInt()
            val heightPx = dpToPx(config.edgeLengthDp.toFloat()).toInt()

            val gravity = if (config.edgeSide == EdgeSide.RIGHT) {
                Gravity.END or Gravity.CENTER_VERTICAL
            } else {
                Gravity.START or Gravity.CENTER_VERTICAL
            }

            val params = WindowManager.LayoutParams(
                widthPx,
                heightPx,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                this.gravity = gravity
                this.y = dpToPx(config.edgeYOffsetDp.toFloat()).toInt()
            }

            try {
                windowManager.addView(view, params)
                edgeHandleView = view
                isEdgeHandleAttached = true
            } catch (_: Exception) {
                edgeHandleView = null
                isEdgeHandleAttached = false
            }
        }
    }

    fun updateEdgeHandle(config: GestureConfig) {
        mainHandler.post {
            if (isEdgeHandleAttached && edgeHandleView != null) {
                edgeHandleView?.updateConfig(config)

                val widthPx = dpToPx(32f).toInt()
                val heightPx = dpToPx(config.edgeLengthDp.toFloat()).toInt()

                val gravity = if (config.edgeSide == EdgeSide.RIGHT) {
                    Gravity.END or Gravity.CENTER_VERTICAL
                } else {
                    Gravity.START or Gravity.CENTER_VERTICAL
                }

                val params = WindowManager.LayoutParams(
                    widthPx,
                    heightPx,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    this.gravity = gravity
                    this.y = dpToPx(config.edgeYOffsetDp.toFloat()).toInt()
                }

                try {
                    windowManager.updateViewLayout(edgeHandleView, params)
                } catch (_: Exception) {}
            }
        }
    }

    fun setEdgeHandleVisible(visible: Boolean) {
        mainHandler.post {
            if (visible) edgeHandleView?.restoreAfterFade()
            else edgeHandleView?.visibility = View.INVISIBLE
        }
    }

    fun detachEdgeHandle() {
        mainHandler.post {
            if (isEdgeHandleAttached && edgeHandleView != null) {
                try {
                    windowManager.removeViewImmediate(edgeHandleView)
                } catch (_: Exception) {}
                edgeHandleView = null
                isEdgeHandleAttached = false
            }
        }
    }

    fun cleanup() {
        removeBlackoutNow()
        hideHud()
        detachEdgeHandle()
    }

    private fun dpToPx(dp: Float): Float {
        return dp * context.resources.displayMetrics.density
    }
}
