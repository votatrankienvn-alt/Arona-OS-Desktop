package androidx.lifecycle.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.StateFlow

object DesktopLifecycle {
    suspend inline fun <R> withResumed(crossinline block: () -> R): R = block()
}

object DesktopLifecycleOwner {
    val lifecycle: DesktopLifecycle = DesktopLifecycle
}

val LocalLifecycleOwner = staticCompositionLocalOf { DesktopLifecycleOwner }

@Composable
fun <T> StateFlow<T>.collectAsStateWithLifecycle(): State<T> = this.collectAsState()
