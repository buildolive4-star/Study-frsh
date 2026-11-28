package com.example.cloud

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okio.BufferedSink
import okio.source
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

enum class CloudMediaType(
    val endpointSegment: String,
    val label: String,
    val folder: String
) {
    VIDEO("video", "Video Class", "shikshapath/videos"),
    PDF("raw", "PDF E-Note", "shikshapath/pdfs"),
    IMAGE("image", "Study Image", "shikshapath/images")
}

data class CloudinaryUploadResult(
    val secureUrl: String,
    val publicId: String,
    val format: String,
    val bytes: Long,
    val resourceType: String
)

object CloudinaryConfig {
    const val DEFAULT_CLOUD_NAME = "ik32chia"
    const val DEFAULT_UPLOAD_PRESET = "ml_default"
}

class CloudinaryService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(180, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()
) {
    suspend fun uploadUri(
        context: Context,
        uri: Uri,
        mediaType: CloudMediaType,
        cloudName: String,
        uploadPreset: String,
        onProgress: (Float) -> Unit = {}
    ): Result<CloudinaryUploadResult> = withContext(Dispatchers.IO) {
        var tempFile: File? = null
        try {
            val cleanCloud = cloudName.trim().ifBlank { CloudinaryConfig.DEFAULT_CLOUD_NAME }
            val cleanPreset = uploadPreset.trim().ifBlank { CloudinaryConfig.DEFAULT_UPLOAD_PRESET }

            val resolver = context.contentResolver
            val originalName = queryDisplayName(context, uri)
                ?: when (mediaType) {
                    CloudMediaType.VIDEO -> "lecture_${System.currentTimeMillis()}.mp4"
                    CloudMediaType.PDF -> "notes_${System.currentTimeMillis()}.pdf"
                    CloudMediaType.IMAGE -> "study_${System.currentTimeMillis()}.jpg"
                }

            val detectedMime = resolver.getType(uri) ?: when (mediaType) {
                CloudMediaType.VIDEO -> "video/mp4"
                CloudMediaType.PDF -> "application/pdf"
                CloudMediaType.IMAGE -> "image/jpeg"
            }

            // Copy content URI to a temporary file so OkHttp knows exact contentLength for progress
            tempFile = File(context.cacheDir, "cld_upload_${System.currentTimeMillis()}_${originalName.replace(Regex("[^a-zA-Z0-9._-]"), "_")}")
            resolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext Result.failure(IOException("Unable to read selected file."))

            if (tempFile.length() == 0L) {
                return@withContext Result.failure(IOException("Selected file is empty."))
            }

            val fileRequestBody = ProgressFileRequestBody(
                file = tempFile,
                contentType = detectedMime.toMediaTypeOrNull(),
                onProgress = onProgress
            )

            val multipart = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("upload_preset", cleanPreset)
                .addFormDataPart("folder", mediaType.folder)
                .addFormDataPart("file", originalName, fileRequestBody)
                .build()

            val endpoint = "https://api.cloudinary.com/v1_1/$cleanCloud/${mediaType.endpointSegment}/upload"
            val request = Request.Builder()
                .url(endpoint)
                .post(multipart)
                .build()

            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val errorMsg = try {
                        JSONObject(rawBody).optJSONObject("error")?.optString("message")
                            ?.takeIf { it.isNotBlank() }
                    } catch (_: Exception) {
                        null
                    } ?: "Cloudinary upload failed (HTTP ${response.code})"
                    return@withContext Result.failure(IOException(errorMsg))
                }

                val json = JSONObject(rawBody)
                val secureUrl = json.optString("secure_url")
                if (secureUrl.isBlank()) {
                    return@withContext Result.failure(IOException("Cloudinary did not return a file URL."))
                }

                onProgress(1f)
                Result.success(
                    CloudinaryUploadResult(
                        secureUrl = secureUrl,
                        publicId = json.optString("public_id"),
                        format = json.optString("format").ifBlank {
                            originalName.substringAfterLast('.', "")
                        },
                        bytes = json.optLong("bytes", tempFile.length()),
                        resourceType = json.optString("resource_type", mediaType.endpointSegment)
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            tempFile?.delete()
        }
    }

    suspend fun downloadFileToCache(
        context: Context,
        url: String,
        cacheFileName: String
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val safeName = cacheFileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val target = File(context.cacheDir, "pdf_cache_$safeName")
            if (target.exists() && target.length() > 0L) {
                return@withContext Result.success(target)
            }

            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IOException("Could not download PDF (HTTP ${response.code})")
                    )
                }
                val body = response.body ?: return@withContext Result.failure(IOException("Empty response body"))
                body.byteStream().use { input ->
                    target.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }
            Result.success(target)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        } catch (_: Exception) {
            null
        }
    }
}

private class ProgressFileRequestBody(
    private val file: File,
    private val contentType: MediaType?,
    private val onProgress: (Float) -> Unit
) : RequestBody() {

    override fun contentType(): MediaType? = contentType

    override fun contentLength(): Long = file.length()

    override fun writeTo(sink: BufferedSink) {
        val total = contentLength().coerceAtLeast(1L)
        var uploaded = 0L
        file.source().use { source ->
            val buffer = okio.Buffer()
            var read: Long
            while (source.read(buffer, 8192L).also { read = it } != -1L) {
                sink.write(buffer, read)
                uploaded += read
                onProgress((uploaded.toFloat() / total.toFloat()).coerceIn(0f, 0.96f))
            }
        }
    }
}
