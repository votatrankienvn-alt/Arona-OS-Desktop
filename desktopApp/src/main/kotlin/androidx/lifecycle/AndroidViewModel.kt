package androidx.lifecycle

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

open class ViewModel {
    internal val internalScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    protected open fun onCleared() {}
    internal fun `clear$lifecycle_viewmodel`() { onCleared() }
}

val ViewModel.viewModelScope: CoroutineScope
    get() = internalScope

open class AndroidViewModel(private val app: Application) : ViewModel() {
    fun <T : Application> getApplication(): T {
        @Suppress("UNCHECKED_CAST")
        return app as T
    }
}
