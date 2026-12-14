package com.easystudy.app.data

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class ImageStore(private val context: Context) {
    private val imagesDir: File
        get() = File(context.filesDir, "question_images").also { if (!it.exists()) it.mkdirs() }

    fun cameraCacheFile(): File {
        val dir = File(context.cacheDir, "camera").also { if (!it.exists()) it.mkdirs() }
        return File(dir, "capture_${System.currentTimeMillis()}.jpg")
    }

    fun persistFromUri(uri: Uri): String {
        val dest = File(imagesDir, "${UUID.randomUUID()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(dest).use { output -> input.copyTo(output) }
        } ?: throw IllegalStateException("无法读取图片")
        return dest.absolutePath
    }

    fun persistFromFile(file: File): String {
        val dest = File(imagesDir, "${UUID.randomUUID()}.jpg")
        file.copyTo(dest, overwrite = true)
        return dest.absolutePath
    }
}
