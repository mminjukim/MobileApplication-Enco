package ddwu.com.mobile.enco.data.datasource

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

import ddwu.com.mobile.enco.data.repository.CameraPhoto

class RecordPhotoLocalDataSource(context: Context) {

    private val appContext = context.applicationContext

    suspend fun importPhoto(source: Uri): String = withContext(Dispatchers.IO) {
        val file = File.createTempFile("gallery_", ".jpg", photoDirectory())
        var copied = false
        try {
            appContext.contentResolver.openInputStream(source)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            } ?: throw IOException("사진 파일을 열 수 없습니다.")
            if (file.length() == 0L) throw IOException("사진 파일이 비어 있습니다.")
            copied = true
            Uri.fromFile(file).toString()
        } finally {
            if (!copied) file.delete()
        }
    }

    suspend fun createCameraPhoto(): CameraPhoto = withContext(Dispatchers.IO) {
        val file = File.createTempFile("camera_", ".jpg", photoDirectory())
        try {
            val uri = FileProvider.getUriForFile(
                appContext, "${appContext.packageName}.record-photos", file
            )
            CameraPhoto(file.name, uri)
        } catch (error: IllegalArgumentException) {
            file.delete()
            throw IOException("카메라 앱에 촬영 파일을 전달할 수 없습니다.", error)
        }
    }

    suspend fun finishCameraPhoto(fileName: String, captured: Boolean): String? =
        withContext(Dispatchers.IO) {
            if (!fileName.startsWith("camera_") || fileName != File(fileName).name) {
                return@withContext null
            }
            val file = File(appContext.filesDir, "record_photos/$fileName")
            if (captured && file.length() > 0L) Uri.fromFile(file).toString()
            else {
                file.delete()
                null
            }
        }

    private fun photoDirectory() = File(appContext.filesDir, "record_photos").apply { mkdirs() }
}
