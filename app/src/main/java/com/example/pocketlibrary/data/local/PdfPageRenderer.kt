package com.example.pocketlibrary.data.local

import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.core.graphics.createBitmap
import coil3.Bitmap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt
import kotlin.math.sqrt

class PdfPageRenderer(file : File, heapShare : Int = 8) {
    private val descriptor = ParcelFileDescriptor.open(file , ParcelFileDescriptor.MODE_READ_ONLY)
    private val renderer = try {
        PdfRenderer(descriptor)
    } catch (e : Exception) {
        descriptor.close()
        throw e
    }

    private val mutex = Mutex()
    private var closed = false

    val pageCount : Int = renderer.pageCount

    // Сколько пикселей можно отдать одной странице (ARGB_8888 = 4 байта на пиксель).
    private val maxPagePixels : Long = Runtime.getRuntime().maxMemory() / heapShare / 4

    private val firstPageRatio : Float = try {
        if (pageCount > 0) renderer.openPage(0).use { it.height.toFloat() / it.width } else 1f
    } catch (e : Exception) {
        renderer.close()
        descriptor.close()
        throw e
    }

    /** Самая большая ширина, при которой страница ещё помещается в лимит памяти. */
    val maxSharpWidthPx : Int =
        sqrt(maxPagePixels / firstPageRatio.toDouble()).toInt().coerceAtLeast(1)


    suspend fun renderPage(index : Int, targetWidthPx : Int) : Bitmap? =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (closed) return@withLock null
                try {
                    renderer.openPage(index).use { page ->
                        val ratio = page.height.toFloat() / page.width
                        val widthByMemory = sqrt(maxPagePixels / ratio.toDouble()).toInt()
                        val width = minOf(targetWidthPx, widthByMemory).coerceAtLeast(1)
                        val height = (width * ratio).roundToInt().coerceAtLeast(1)


                        val bitmap = createBitmap(targetWidthPx, height)
                        bitmap.eraseColor(android.graphics.Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmap
                    }
                } catch (e: OutOfMemoryError) {
                    null
                }
            }
        }

    fun close() {
        CoroutineScope(Dispatchers.IO).launch {
            mutex.withLock {
                if (! closed) {
                    closed = true
                    renderer.close()
                    descriptor.close()
                }
            }
        }
    }
}