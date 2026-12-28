package androidx.lifecycle

import androidx.lifecycle.compose.DesktopLifecycleOwner

suspend inline fun <R> DesktopLifecycleOwner.withResumed(crossinline block: () -> R): R = block()
