package app.sweettuner.ui

import android.os.Build
import android.view.View
import android.view.WindowInsets

/**
 * Pads the view by the system bars / display cutout (required with edge-to-edge on Android 15+).
 * With [ime], also by the on-screen keyboard, so text fields stay visible while typing.
 */
fun View.padForSystemBars(extraTop: Int = 0, extraBottom: Int = 0, ime: Boolean = false) {
    setOnApplyWindowInsetsListener { v, insets ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            var types = WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
            if (ime) types = types or WindowInsets.Type.ime()
            val b = insets.getInsets(types)
            v.setPadding(b.left, b.top + extraTop, b.right, b.bottom + extraBottom)
        } else {
            @Suppress("DEPRECATION")
            v.setPadding(
                insets.systemWindowInsetLeft, insets.systemWindowInsetTop + extraTop,
                insets.systemWindowInsetRight, insets.systemWindowInsetBottom + extraBottom,
            )
        }
        insets
    }
    requestApplyInsets()
}
