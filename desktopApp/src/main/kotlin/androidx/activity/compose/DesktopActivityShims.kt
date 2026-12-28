package androidx.activity.compose

import android.net.Uri
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

@Composable
fun BackHandler(enabled: Boolean = true, onBack: () -> Unit) {
    // Esc key handling can be bound at Window level on Desktop
}

class ManagedActivityResultLauncher<I, O>(private val onLaunch: (I) -> Unit) {
    fun launch(input: I) = onLaunch(input)
}

@Composable
fun <I, O> rememberLauncherForActivityResult(
    contract: ActivityResultContract<I, O>,
    onResult: (O) -> Unit
): ManagedActivityResultLauncher<I, O> {
    return remember(contract, onResult) {
        ManagedActivityResultLauncher { input ->
            @Suppress("UNCHECKED_CAST")
            when (contract) {
                is ActivityResultContracts.OpenDocument,
                is ActivityResultContracts.GetContent -> {
                    val dialog = FileDialog(null as Frame?, "Select File // Shittim Chest", FileDialog.LOAD)
                    dialog.directory = "/etc/ssl/certs"
                    dialog.isVisible = true
                    val selected = if (dialog.directory != null && dialog.file != null) {
                        Uri.fromFile(File(dialog.directory, dialog.file))
                    } else null
                    onResult(selected as O)
                }
                is ActivityResultContracts.CreateDocument -> {
                    val dialog = FileDialog(null as Frame?, "Save File // Shittim Chest", FileDialog.SAVE)
                    dialog.file = input?.toString() ?: "export.pem"
                    dialog.isVisible = true
                    val selected = if (dialog.directory != null && dialog.file != null) {
                        Uri.fromFile(File(dialog.directory, dialog.file))
                    } else null
                    onResult(selected as O)
                }
                is ActivityResultContracts.RequestPermission -> {
                    onResult(true as O)
                }
                else -> onResult(null as O)
            }
        }
    }
}
