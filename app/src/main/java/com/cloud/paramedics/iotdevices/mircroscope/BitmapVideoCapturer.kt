package com.cloud.paramedics.iotdevices.mircroscope

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import com.opentok.android.BaseVideoCapturer
import java.nio.ByteBuffer

/**
 * Video capturer that provides frames from a Bitmap source for OpenTok streaming.
 *
 * Converts bitmap images into YUV420P byte arrays and streams them at a specified frame rate.
 */
class BitmapVideoCapturer : BaseVideoCapturer() {

    private var isCapturing = false
    private val frameRate = 30 // 30 FPS
//    private var frameWidth = 320
//    private var frameHeight = 240
    private var frameWidth = 640
    private var frameHeight = 480
    private var frameBuffer: ByteBuffer? = null
    private val handler = Handler(Looper.getMainLooper())

    override fun init() {}

    override fun startCapture(): Int {
        isCapturing = true
        //  handler.post(frameRunnable)
        return 0
    }

    override fun stopCapture(): Int {
        isCapturing = false
        //  handler.removeCallbacks(frameRunnable)
        return 0
    }

    override fun isCaptureStarted(): Boolean {
        return isCapturing
    }

    override fun getCaptureSettings(): CaptureSettings {
        return CaptureSettings().apply {
            width = frameWidth
            height = frameHeight
            fps = frameRate
            //   format = PixelFormat.RGBA_8888
            format = YUV420P
        }
    }

    override fun onPause() {

    }

    override fun onResume() {

    }

    override fun destroy() {}

    fun onBitmapReceived(bitmap: Bitmap, width: Int, height: Int) {
        if(isCapturing) {
            frameWidth = width
            frameHeight = height

            val scaledBitmap = Bitmap.createScaledBitmap(bitmap, frameWidth, frameHeight, false)
            val yuvData = convertBitmapToYUV420(scaledBitmap, frameWidth, frameHeight)
//
            provideByteArrayFrame(yuvData, YUV420P, frameWidth, frameHeight, 0, false)
        }
        /*var frameBuffer: ByteBuffer? = null
        if (frameBuffer == null || frameBuffer!!.capacity() != frameWidth * frameHeight * 4) {
            Log.e("inside","buffer")
            frameBuffer = ByteBuffer.allocateDirect(frameWidth * frameHeight * 4)
        }

        frameBuffer?.let { buffer ->
            buffer.clear()
            scaledBitmap.copyPixelsToBuffer(buffer)
            buffer.rewind()
        }

        if (frameBuffer != null) {
            Log.e("provideBufferFrame","provideBufferFrame")
            provideBufferFrame(frameBuffer, YUV420P, frameWidth, frameHeight, 0, false)
        }*/
    }

    fun onBitmapReceived(bitmap: Bitmap) {

        val scaledBitmap = Bitmap.createScaledBitmap(bitmap, frameWidth, frameHeight, false)
        val yuvData = convertBitmapToYUV420(scaledBitmap, frameWidth, frameHeight)
//
        provideByteArrayFrame(yuvData, YUV420P, frameWidth, frameHeight, 0, false)

    }

    private fun convertBitmapToYUV420(bitmap: Bitmap, width: Int, height: Int): ByteArray {
        val argb = IntArray(width * height)
        bitmap.getPixels(argb, 0, width, 0, 0, width, height)

        val yuv = ByteArray((width * height * 3) / 2)
        val ySize = width * height
        val uvSize = ySize / 4
        var yIndex = 0
        var uIndex = ySize
        var vIndex = ySize + uvSize

        for (j in 0 until height) {
            for (i in 0 until width) {
                val index = j * width + i
                val color = argb[index]

                val r = (color shr 16) and 0xFF
                val g = (color shr 8) and 0xFF
                val b = color and 0xFF

                // Convert RGB to YUV420P
                val y = ((0.299 * r + 0.587 * g + 0.114 * b).toInt()).coerceIn(0, 255)
                val u = (((-0.169 * r - 0.331 * g + 0.499 * b) + 128).toInt()).coerceIn(0, 255)
                val v = (((0.499 * r - 0.418 * g - 0.0813 * b) + 128).toInt()).coerceIn(0, 255)

                yuv[yIndex++] = y.toByte()

                // Store U and V every 2x2 pixel block (Chroma subsampling)
                if (j % 2 == 0 && i % 2 == 0) {
                    yuv[uIndex++] = u.toByte()
                    yuv[vIndex++] = v.toByte()
                }
            }
        }
        return yuv
    }


    private val frameRunnable = object : Runnable {
        override fun run() {
            if (isCapturing) {
                val buffer = frameBuffer // Ensure a local reference to avoid smart cast issues
                if (buffer != null) {
                    provideBufferFrame(buffer, ARGB, frameWidth, frameHeight, 0, false)
                }
            }
            handler.postDelayed(this, (1000 / frameRate).toLong())
        }

    }
}