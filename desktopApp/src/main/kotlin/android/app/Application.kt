package android.app

import android.content.Context

open class Application : Context()
open class Activity : Context() {
    fun runOnUiThread(action: Runnable) {
        javax.swing.SwingUtilities.invokeLater(action)
    }
}
