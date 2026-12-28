package android.security

import android.app.Activity
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

object KeyChain {
    fun choosePrivateKeyAlias(
        activity: Activity,
        response: (String?) -> Unit,
        keyTypes: Array<String>?,
        issuers: Array<java.security.Principal>?,
        host: String?,
        port: Int,
        alias: String?
    ) {
        val dialog = FileDialog(null as Frame?, "Select Client Certificate (.pem / .crt)", FileDialog.LOAD)
        dialog.directory = "/etc/ssl/certs"
        dialog.isVisible = true
        val selected = if (dialog.directory != null && dialog.file != null) {
            File(dialog.directory, dialog.file).absolutePath
        } else null
        response(selected)
    }

    fun createInstallIntent(): android.content.Intent = android.content.Intent()
}
