package com.dupecleaner.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.InputStream
import java.security.MessageDigest

object HashUtils {

    /** MD5 hash of file bytes — exact duplicate detection */
    fun md5Hash(file: File): String {
        return try {
            val digest = MessageDigest.getInstance("MD5")
            file.inputStream().use { stream ->
                val buffer = ByteArray(8192)
                var read: Int
                while (stream.read(buffer).also { read = it } != -1) {
                    digest.update(buffer, 0, read)
                }
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            ""
        }
    }

    fun md5HashFromUri(context: Context, uri: Uri): String {
        return try {
            val digest = MessageDigest.getInstance("MD5")
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val buffer = ByteArray(8192)
                var read: Int
                while (stream.read(buffer).also { read = it } != -1) {
                    digest.update(buffer, 0, read)
                }
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * Perceptual hash (pHash) — detects visually similar images
     * Downscales to 8x8 DCT-like grid and computes average.
     */
    fun perceptualHash(context: Context, uri: Uri): String {
        return try {
            val options = BitmapFactory.Options().apply {
                inSampleSize = 8
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream, null, options) ?: return ""
            inputStream?.close()

            val scaled = Bitmap.createScaledBitmap(bitmap, 8, 8, false)
            bitmap.recycle()

            val pixels = IntArray(64)
            scaled.getPixels(pixels, 0, 8, 0, 0, 8, 8)
            scaled.recycle()

            val grays = pixels.map { pixel ->
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF
                (0.299 * r + 0.587 * g + 0.114 * b).toInt()
            }
            val avg = grays.average()
            grays.joinToString("") { if (it >= avg) "1" else "0" }
        } catch (e: Exception) {
            ""
        }
    }

    /** Hamming distance between two binary hash strings */
    fun hammingDistance(hash1: String, hash2: String): Int {
        if (hash1.isEmpty() || hash2.isEmpty() || hash1.length != hash2.length) return Int.MAX_VALUE
        return hash1.zip(hash2).count { (a, b) -> a != b }
    }

    /** Returns true if two images are visually similar (threshold: 10 out of 64 bits) */
    fun areSimilar(hash1: String, hash2: String, threshold: Int = 10): Boolean {
        return hammingDistance(hash1, hash2) <= threshold
    }
}
