package com.muzammil.jarvis.feature.voice

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipInputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

enum class VoskModelState {
    Missing,
    Downloading,
    Ready,
    Failed,
}

data class VoskDownloadProgress(
    val state: VoskModelState = VoskModelState.Missing,
    val bytesDownloaded: Long = 0,
    val totalBytes: Long = 0,
    val message: String = "",
)

/**
 * Optional offline English Vosk model (~40 MB zip). Not bundled in the base APK.
 * License: Apache-2.0 (alphacephei vosk-model-small-en-us-0.15).
 */
@Singleton
class VoskModelManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val client = OkHttpClient.Builder().build()

    private val _progress = MutableStateFlow(VoskDownloadProgress())
    val progress: StateFlow<VoskDownloadProgress> = _progress.asStateFlow()

    val modelDir: File
        get() = File(context.filesDir, "vosk-model-en")

    fun isModelReady(): Boolean {
        val am = File(modelDir, "am")
        val conf = File(modelDir, "conf")
        return am.isDirectory && conf.isDirectory
    }

    fun refreshState() {
        _progress.value = if (isModelReady()) {
            VoskDownloadProgress(
                state = VoskModelState.Ready,
                message = "English Vosk model ready (~40 MB). Apache-2.0.",
            )
        } else {
            VoskDownloadProgress(
                state = VoskModelState.Missing,
                message = "Model not installed. Offline STT requires a one-time download.",
            )
        }
    }

    suspend fun downloadModel(cancelFlag: () -> Boolean = { false }): Boolean = withContext(Dispatchers.IO) {
        if (isModelReady()) {
            refreshState()
            return@withContext true
        }
        _progress.value = VoskDownloadProgress(
            state = VoskModelState.Downloading,
            message = "Downloading vosk-model-small-en-us-0.15…",
        )
        val zipFile = File(context.cacheDir, "vosk-en.zip")
        try {
            val request = Request.Builder().url(MODEL_URL).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    _progress.value = VoskDownloadProgress(
                        state = VoskModelState.Failed,
                        message = "Download failed: HTTP ${response.code}",
                    )
                    return@withContext false
                }
                val body = response.body ?: return@withContext false
                val total = body.contentLength()
                body.byteStream().use { input ->
                    FileOutputStream(zipFile).use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        var read: Int
                        var downloaded = 0L
                        while (input.read(buffer).also { read = it } != -1) {
                            if (cancelFlag()) {
                                _progress.value = VoskDownloadProgress(
                                    state = VoskModelState.Failed,
                                    message = "Download cancelled.",
                                )
                                return@withContext false
                            }
                            output.write(buffer, 0, read)
                            downloaded += read
                            _progress.value = VoskDownloadProgress(
                                state = VoskModelState.Downloading,
                                bytesDownloaded = downloaded,
                                totalBytes = total,
                                message = "Downloading… ${(downloaded / (1024 * 1024))} MB",
                            )
                        }
                    }
                }
            }
            unzip(zipFile, context.filesDir)
            // alphacephei zip extracts to vosk-model-small-en-us-0.15
            val extracted = File(context.filesDir, EXTRACTED_FOLDER)
            if (extracted.exists()) {
                if (modelDir.exists()) modelDir.deleteRecursively()
                extracted.renameTo(modelDir)
            }
            val ok = isModelReady()
            _progress.value = if (ok) {
                VoskDownloadProgress(
                    state = VoskModelState.Ready,
                    message = "Model installed. Offline English STT available.",
                )
            } else {
                VoskDownloadProgress(
                    state = VoskModelState.Failed,
                    message = "Extracted archive missing expected model files.",
                )
            }
            ok
        } catch (t: Throwable) {
            _progress.value = VoskDownloadProgress(
                state = VoskModelState.Failed,
                message = t.message ?: "Download failed.",
            )
            false
        } finally {
            zipFile.delete()
        }
    }

    suspend fun deleteModel() = withContext(Dispatchers.IO) {
        modelDir.deleteRecursively()
        refreshState()
    }

    private fun unzip(zipFile: File, targetDir: File) {
        ZipInputStream(zipFile.inputStream().buffered()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val outFile = File(targetDir, entry.name)
                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    FileOutputStream(outFile).use { fos -> zis.copyTo(fos) }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
    }

    companion object {
        const val MODEL_URL =
            "https://alphacephei.com/vosk/models/vosk-model-small-en-us-0.15.zip"
        const val EXTRACTED_FOLDER = "vosk-model-small-en-us-0.15"
        const val MODEL_LICENSE = "Apache-2.0"
        const val APPROX_SIZE_MB = 40
    }
}
