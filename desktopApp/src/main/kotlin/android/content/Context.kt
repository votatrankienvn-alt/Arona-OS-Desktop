package android.content

import java.io.Closeable
import java.io.File
import java.io.InputStream
import java.io.OutputStream

open class Context {
    open val applicationContext: Context get() = this
    open val packageName: String get() = "com.kienpapai.aronaos.launcher"
    open val filesDir: File by lazy {
        val osDir = File("/var/lib/arona-os")
        val base = if (osDir.exists() || osDir.mkdirs()) osDir else File(System.getProperty("user.home"), ".arona-os").apply { mkdirs() }
        File(base, "files").apply { mkdirs() }
    }
    open val contentResolver: ContentResolver = ContentResolver()
    open fun startActivity(intent: Intent) {}
}

class SimpleCursor(private val displayName: String, private val size: Long) : Closeable {
    private var moved = false
    fun moveToFirst(): Boolean {
        if (moved) return false
        moved = true
        return true
    }
    fun getColumnIndex(name: String): Int = if (name == "_display_name") 0 else 1
    fun getString(columnIndex: Int): String = if (columnIndex == 0) displayName else size.toString()
    fun getLong(columnIndex: Int): Long = size
    override fun close() {}
}

class ContentResolver {
    fun openInputStream(uri: android.net.Uri): InputStream? = File(uri.path).takeIf { it.exists() }?.inputStream()
    fun openOutputStream(uri: android.net.Uri): OutputStream? = File(uri.path).apply { parentFile?.mkdirs() }?.outputStream()
    fun query(
        uri: android.net.Uri,
        projection: Array<String>? = null,
        selection: String? = null,
        selectionArgs: Array<String>? = null,
        sortOrder: String? = null
    ): SimpleCursor {
        val file = File(uri.path)
        return SimpleCursor(file.name, if (file.exists()) file.length() else 0L)
    }
}

open class Application : Context()
class Intent(val action: String? = null)
