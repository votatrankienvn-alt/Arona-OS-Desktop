package android.net

import java.io.File

data class Uri(val path: String) {
    val lastPathSegment: String? get() = File(path).name
    override fun toString(): String = path
    companion object {
        fun parse(uriString: String): Uri = Uri(uriString.removePrefix("file://"))
        fun fromFile(file: File): Uri = Uri(file.absolutePath)
    }
}
