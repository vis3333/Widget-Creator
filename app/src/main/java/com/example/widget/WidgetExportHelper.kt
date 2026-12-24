package com.example.widget

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import com.example.model.WidgetSpec
import com.example.model.WidgetSpecCodec
import java.io.File
import java.io.FileOutputStream

object WidgetExportHelper {

    fun sharePng(context: Context, spec: WidgetSpec): Boolean {
        return try {
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeName = spec.title.lowercase().replace(Regex("[^a-z0-9]+"), "_").ifBlank { "widget" }
            val file = File(dir, "${safeName}_widget.png")
            val bmp = WidgetBitmapRenderer.render(context, spec)
            FileOutputStream(file).use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "${spec.title} — WidgetForge")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(send, "Export Widget PNG"))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun shareJson(context: Context, spec: WidgetSpec): Boolean {
        return try {
            val json = WidgetSpecCodec.encode(spec, pretty = true)
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "${spec.title}.widgetforge.json")
                putExtra(Intent.EXTRA_TEXT, json)
            }
            context.startActivity(Intent.createChooser(send, "Share Widget JSON"))
            true
        } catch (_: Exception) {
            false
        }
    }
}
