package com.example.myapplication.manager

import android.util.Log
import com.example.myapplication.model.VersionInfo
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

object UpdateManager {
    private const val TAG = "UpdateManager"
    private const val UPDATE_CHECK_URL = "http://107.174.183.38/version.json" // Server IP
    private val client = OkHttpClient()
    private val gson = Gson()

    suspend fun checkUpdate(currentVersionCode: Int): VersionInfo? = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Checking update from $UPDATE_CHECK_URL")
            val request = Request.Builder().url(UPDATE_CHECK_URL).build()
            val response = client.newCall(request).execute()
            
            if (!response.isSuccessful) {
                Log.e(TAG, "Check update failed: ${response.code}")
                return@withContext null
            }
            
            val json = response.body?.string()
            if (json == null) return@withContext null
            
            Log.d(TAG, "Update response: $json")
            val info = gson.fromJson(json, VersionInfo::class.java)
            
            if (info.versionCode > currentVersionCode) {
                return@withContext info
            }
            return@withContext null
        } catch (e: Exception) {
            Log.e(TAG, "Check update error", e)
            return@withContext null
        }
    }

    /**
     * Downloads file with resume support.
     * Returns true if download is successful.
     */
    suspend fun downloadUpdate(
        url: String, 
        destFile: File, 
        onProgress: (Int) -> Unit
    ): Boolean = withContext(Dispatchers.IO) {
        var downloadedSize = 0L
        if (destFile.exists()) {
            downloadedSize = destFile.length()
        }

        val requestBuilder = Request.Builder().url(url)
        if (downloadedSize > 0) {
            // Resume download
            requestBuilder.header("Range", "bytes=$downloadedSize-")
        }
        val request = requestBuilder.build()

        try {
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                Log.e(TAG, "Download failed: ${response.code}")
                return@withContext false
            }

            val body = response.body ?: return@withContext false
            // Content-Length is the *remaining* size in case of partial content
            val contentLength = body.contentLength()
            val totalSize = if (response.code == 206) {
                downloadedSize + contentLength
            } else {
                // If server doesn't support range, it sends full file (200 OK)
                // In this case we should overwrite the file, not append
                if (destFile.exists()) destFile.delete()
                contentLength
            }
            
            val inputStream = body.byteStream()
            val append = response.code == 206
            val outputStream = FileOutputStream(destFile, append)

            val buffer = ByteArray(8192)
            var bytesRead: Int
            var totalBytesRead = if (append) downloadedSize else 0L

            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                outputStream.write(buffer, 0, bytesRead)
                totalBytesRead += bytesRead
                
                if (totalSize > 0) {
                    val progress = ((totalBytesRead * 100) / totalSize).toInt()
                    withContext(Dispatchers.Main) {
                        onProgress(progress)
                    }
                }
            }
            
            outputStream.flush()
            outputStream.close()
            inputStream.close()
            return@withContext true
        } catch (e: Exception) {
            Log.e(TAG, "Download error", e)
            return@withContext false
        }
    }

    fun verifyFile(file: File, expectedMd5: String): Boolean {
        if (!file.exists()) return false
        val calculatedMd5 = calculateMD5(file)
        Log.d(TAG, "MD5 Check: calculated=$calculatedMd5, expected=$expectedMd5")
        return calculatedMd5.equals(expectedMd5, ignoreCase = true)
    }

    private fun calculateMD5(file: File): String {
        val digest = MessageDigest.getInstance("MD5")
        val inputStream = file.inputStream()
        val buffer = ByteArray(8192)
        var bytesRead: Int
        while (inputStream.read(buffer).also { bytesRead = it } != -1) {
            digest.update(buffer, 0, bytesRead)
        }
        inputStream.close()
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
