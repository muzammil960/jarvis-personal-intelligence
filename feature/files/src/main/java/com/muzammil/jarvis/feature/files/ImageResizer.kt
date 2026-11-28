
package com.muzammil.jarvis.feature.files

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.BufferedInputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class ImageResizePreset(val label: String, val width: Int, val height: Int) {
    Square2000("2000×2000", 2000, 2000),
    Portrait1000x1500("1000×1500", 1000, 1500),
}

@Singleton
class ImageResizer @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun resize(
        source: Uri,
        parentTree: Uri,
        preset: ImageResizePreset,
        outputName: String? = null,
    ): Result<Uri> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(source)?.use {
                BitmapFactory.decodeStream(BufferedInputStream(it), null, options)
            } ?: return@withContext Result.failure(IllegalStateException("Cannot read image"))

            var sample = 1
            while (options.outWidth / sample > preset.width * 2 ||
                options.outHeight / sample > preset.height * 2
            ) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val bitmap = resolver.openInputStream(source)?.use {
                BitmapFactory.decodeStream(BufferedInputStream(it), null, decodeOpts)
            } ?: return@withContext Result.failure(IllegalStateException("Decode failed"))

            val scaled = Bitmap.createScaledBitmap(bitmap, preset.width, preset.height, true)
            if (scaled !== bitmap) bitmap.recycle()

            val parent = DocumentFile.fromTreeUri(context, parentTree)
                ?: return@withContext Result.failure(IllegalStateException("Invalid folder"))
            val name = outputName ?: "resized_${preset.width}x${preset.height}_${System.currentTimeMillis()}.jpg"
            val existing = parent.findFile(name)
            existing?.delete()
            val outFile = parent.createFile("image/jpeg", name)
                ?: return@withContext Result.failure(IllegalStateException("Cannot create output"))
            resolver.openOutputStream(outFile.uri)?.use { os ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 92, os)
            } ?: return@withContext Result.failure(IllegalStateException("Cannot write output"))
            scaled.recycle()
            Result.success(outFile.uri)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }
}
