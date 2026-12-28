package androidx.datastore.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toOkioPath
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

private val storeCache = ConcurrentHashMap<String, DataStore<Preferences>>()

fun preferencesDataStore(name: String): ReadOnlyProperty<Context, DataStore<Preferences>> {
    return ReadOnlyProperty { context, _ ->
        storeCache.computeIfAbsent(name) {
            val file = File(context.filesDir, "$name.preferences_pb")
            PreferenceDataStoreFactory.createWithPath(produceFile = { file.toOkioPath() })
        }
    }
}
