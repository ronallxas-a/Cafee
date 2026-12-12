package com.kopiaiyee.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.kopiaiyee.app.network.ApiClient
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody

private data class CachedMenuImage(val imageBitmap: ImageBitmap, val byteCount: Int)

internal object MenuImageMemoryCache {
    private val maxBytes = (Runtime.getRuntime().maxMemory() / 8).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    private val cache = object : LruCache<String, CachedMenuImage>(maxBytes) {
        override fun sizeOf(key: String, value: CachedMenuImage): Int = value.byteCount
    }

    fun get(url: String): ImageBitmap? = cache.get(url)?.imageBitmap

    fun put(url: String, bitmap: Bitmap): ImageBitmap {
        val img = bitmap.asImageBitmap()
        cache.put(url, CachedMenuImage(img, bitmap.byteCount.coerceAtLeast(1)))
        return img
    }
}

internal fun decodeScaledBytes(bytes: ByteArray): Bitmap? {
    val maxDimension = 540
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sampleSize = 1
    while (bounds.outWidth / sampleSize > maxDimension || bounds.outHeight / sampleSize > maxDimension) {
        sampleSize *= 2
    }
    val options = BitmapFactory.Options().apply {
        inSampleSize = sampleSize
        inPreferredConfig = Bitmap.Config.RGB_565
    }
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
}

internal fun loadOrFetchMenuImage(context: Context, url: String): ImageBitmap? {
    MenuImageMemoryCache.get(url)?.let { return it }
    val diskDir = File(context.cacheDir, "menu_img_cache").apply { if (!exists()) mkdirs() }
    val cacheKey = "${url.hashCode().toUInt().toString(16)}_${url.length}.img"
    val diskFile = File(diskDir, cacheKey)
    if (diskFile.exists() && diskFile.length() > 0L) {
        val diskBytes = runCatching { diskFile.readBytes() }.getOrNull()
        if (diskBytes != null) {
            decodeScaledBytes(diskBytes)?.let { return MenuImageMemoryCache.put(url, it) }
        }
    }
    val request = Request.Builder().url(url).build()
    return try {
        ApiClient.httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val bytes = response.body?.bytes() ?: return null
            runCatching { diskFile.writeBytes(bytes) }
            decodeScaledBytes(bytes)?.let { MenuImageMemoryCache.put(url, it) }
        }
    } catch (_: Exception) {
        null
    }
}

internal fun decodeUriThumbnail(context: Context, uri: Uri): Bitmap? {
    val maxDimension = 720
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sampleSize = 1
    while (bounds.outWidth / sampleSize > maxDimension || bounds.outHeight / sampleSize > maxDimension) {
        sampleSize *= 2
    }
    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    return context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
}

internal suspend fun prepareMenuImagePart(context: Context, uri: Uri): Pair<MultipartBody.Part, File> =
    withContext(Dispatchers.IO) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val boundsInput = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Foto tidak dapat dibuka dari galeri.")
        boundsInput.use { input -> BitmapFactory.decodeStream(input, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw IOException("File foto tidak valid. Pilih foto lain.")
        }

        var sampleSize = 1
        while (bounds.outWidth / sampleSize > 1600 || bounds.outHeight / sampleSize > 1600) {
            sampleSize *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bitmap = context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input, null, options)
        } ?: throw IOException("Foto gagal dibaca. Pilih foto lain.")

        val file = File.createTempFile("menu_upload_", ".jpg", context.cacheDir)
        try {
            FileOutputStream(file).use { output ->
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 82, output)) {
                    throw IOException("Foto gagal diproses.")
                }
            }
        } finally {
            bitmap.recycle()
        }

        val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData("image", file.name, requestBody)
        part to file
    }
