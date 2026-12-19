package ddwu.com.mobile.enco.data.repository

import android.net.Uri
import ddwu.com.mobile.enco.data.datasource.RecordPhotoLocalDataSource

data class CameraPhoto(val fileName: String, val uri: Uri)

class RecordPhotoRepository(private val localDataSource: RecordPhotoLocalDataSource) {
    suspend fun importPhoto(source: Uri): String = localDataSource.importPhoto(source)

    suspend fun createCameraPhoto(): CameraPhoto = localDataSource.createCameraPhoto()

    suspend fun finishCameraPhoto(fileName: String, captured: Boolean): String? =
        localDataSource.finishCameraPhoto(fileName, captured)
}
