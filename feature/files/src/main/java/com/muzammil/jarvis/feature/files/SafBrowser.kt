
package com.muzammil.jarvis.feature.files

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class SafEntry(
    val uri: Uri,
    val name: String,
    val isDirectory: Boolean,
    val size: Long,
    val mimeType: String?,
    val lastModified: Long,
)

@Singleton
class SafBrowser @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun list(treeUri: Uri, query: String = ""): List<SafEntry> {
        val root = DocumentFile.fromTreeUri(context, treeUri) ?: return emptyList()
        val q = query.trim().lowercase()
        return root.listFiles()
            .map { doc ->
                SafEntry(
                    uri = doc.uri,
                    name = doc.name ?: "unnamed",
                    isDirectory = doc.isDirectory,
                    size = doc.length(),
                    mimeType = doc.type,
                    lastModified = doc.lastModified(),
                )
            }
            .filter { q.isBlank() || it.name.lowercase().contains(q) }
            .sortedWith(compareByDescending<SafEntry> { it.isDirectory }.thenBy { it.name.lowercase() })
    }

    fun mkdir(treeUri: Uri, name: String): Boolean {
        val root = DocumentFile.fromTreeUri(context, treeUri) ?: return false
        if (name.isBlank()) return false
        return root.createDirectory(name.trim()) != null
    }

    fun rename(uri: Uri, newName: String): Boolean {
        val doc = DocumentFile.fromSingleUri(context, uri) ?: return false
        return doc.renameTo(newName.trim())
    }

    fun delete(uri: Uri): Boolean {
        val doc = DocumentFile.fromSingleUri(context, uri) ?: return false
        return doc.delete()
    }

    fun open(uri: Uri, mimeType: String?): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType ?: "*/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun share(uri: Uri, mimeType: String?): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType ?: "*/*"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Share").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: Throwable) {
            false
        }
    }

    suspend fun copy(source: Uri, destTree: Uri, newName: String? = null): Result<Uri> =
        withContext(Dispatchers.IO) {
            try {
                val src = DocumentFile.fromSingleUri(context, source)
                    ?: return@withContext Result.failure(IllegalStateException("Missing source"))
                val destRoot = DocumentFile.fromTreeUri(context, destTree)
                    ?: return@withContext Result.failure(IllegalStateException("Missing destination"))
                val name = newName ?: src.name ?: "copy"
                val mime = src.type ?: "application/octet-stream"
                destRoot.findFile(name)?.delete()
                val out = destRoot.createFile(mime, name)
                    ?: return@withContext Result.failure(IllegalStateException("Cannot create file"))
                context.contentResolver.openInputStream(source)?.use { input ->
                    context.contentResolver.openOutputStream(out.uri)?.use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext Result.failure(IllegalStateException("Stream failed"))
                Result.success(out.uri)
            } catch (t: Throwable) {
                Result.failure(t)
            }
        }

    suspend fun sha256(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val digest = MessageDigest.getInstance("SHA-256")
            context.contentResolver.openInputStream(uri)?.use { input ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var read: Int
                while (input.read(buffer).also { read = it } != -1) {
                    digest.update(buffer, 0, read)
                }
            } ?: return@withContext null
            digest.digest().joinToString("") { "%02x".format(it) }
        } catch (_: Throwable) {
            null
        }
    }

    suspend fun findDuplicates(treeUri: Uri): Map<String, List<SafEntry>> = withContext(Dispatchers.IO) {
        val files = list(treeUri).filter { !it.isDirectory && it.size > 0 }
        val grouped = mutableMapOf<String, MutableList<SafEntry>>()
        for (file in files) {
            val hash = sha256(file.uri) ?: continue
            grouped.getOrPut(hash) { mutableListOf() }.add(file)
        }
        grouped.filterValues { it.size > 1 }
    }
}
