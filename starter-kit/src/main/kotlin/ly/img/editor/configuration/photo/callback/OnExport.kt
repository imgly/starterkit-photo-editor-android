package ly.img.editor.configuration.photo.callback

import kotlinx.coroutines.CancellationException
import ly.img.editor.configuration.photo.PhotoConfigurationBuilder
import ly.img.editor.core.ExportFormat
import java.nio.ByteBuffer

/**
 * The callback that is invoked when the export button is clicked.
 */
suspend fun PhotoConfigurationBuilder.onExport(
    preExport: suspend PhotoConfigurationBuilder.() -> Unit = {
        onPreExport()
    },
    exportByteBuffer: suspend PhotoConfigurationBuilder.() -> ByteBuffer = {
        onExportByteBuffer()
    },
    postExport: suspend PhotoConfigurationBuilder.(ByteBuffer) -> Unit = {
        onPostExport(it)
    },
    error: suspend PhotoConfigurationBuilder.(Exception) -> Unit = {
        onExportError(it)
    },
    finally: suspend PhotoConfigurationBuilder.() -> Unit = {
        onExportFinally()
    },
) {
    try {
        preExport()
        val result = exportByteBuffer()
        postExport(result)
    } catch (exception: Exception) {
        error(exception)
    } finally {
        finally()
    }
}

/**
 * The callback that is invoked before the export is started.
 */
fun PhotoConfigurationBuilder.onPreExport() {
    showLoading = true
}

/**
 * The callback that exports the content of the editor into [ByteBuffer].
 */
suspend fun PhotoConfigurationBuilder.onExportByteBuffer(): ByteBuffer = export(
    block = requireNotNull(editorContext.engine.scene.get()),
    format = exportFormat(default = ExportFormat.PNG),
)

/**
 * The callback that is invoked after [onExportByteBuffer] and handles its output.
 */
suspend fun PhotoConfigurationBuilder.onPostExport(byteBuffer: ByteBuffer) {
    val format = exportFormat(default = ExportFormat.PNG)
    val file = writeToFile(byteBuffer = byteBuffer, format = format)
    shareFile(file = file, format = format)
}

/**
 * The callback that is invoked in case any of the export functions throw an exception.
 */
fun PhotoConfigurationBuilder.onExportError(error: Exception) {
    if (error is CancellationException) {
        throw error
    }
    this.error = error
}

/**
 * The callback that is invoked as the last step of [onExportByteBuffer].
 * It always runs, no matter success or failure on previous steps.
 */
fun PhotoConfigurationBuilder.onExportFinally() {
    showLoading = false
}
