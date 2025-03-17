package com.cloud.paramedics.iotdevices.mircroscope

import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.Log
import android.view.View
import com.opentok.android.BaseVideoCapturer
import com.vonage.webrtc.VideoFrame
import java.nio.ByteBuffer

class CustomVideoCapturerrr(private val view: View) : BaseVideoCapturer() {

    private var isCapturing = false
    private val frameWidth = 640
    private val frameHeight = 480
    private lateinit var frameBuffer: ByteBuffer

    override fun init() {
        Log.e("init","init")
        frameBuffer = ByteBuffer.allocateDirect(frameWidth * frameHeight * 4)
    }

    override fun startCapture(): Int {
        Log.e("startCapture","startCapture")
        isCapturing = true
        captureFrame()
        return 0
    }

    override fun stopCapture(): Int {
        Log.e("stopCapture","stopCapture")
        isCapturing = false
        return 0
    }

    override fun destroy() {

    }

    override fun isCaptureStarted(): Boolean {
        Log.e("isCaptureStarted","isCaptureStarted"+isCapturing)
        return isCapturing
    }

    override fun getCaptureSettings(): CaptureSettings {
        Log.e("getCaptureSettings","getCaptureSettings")
        return CaptureSettings().apply {
            width = frameWidth
            height = frameHeight
            fps = 15
            format = BaseVideoCapturer.ARGB // ✅ Correct format
        }
    }

    override fun onPause() {

    }

    override fun onResume() {

    }

    private fun captureFrame() {
        Log.e("captureFrame","captureFrame")
        if (!isCapturing) return
        Log.e("captureFrame 2","captureFrame 2")
        // Capture View as Bitmap
        val bitmap = Bitmap.createBitmap(frameWidth, frameHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        view.draw(canvas)

        // Convert Bitmap to ByteBuffer
        bitmap.copyPixelsToBuffer(frameBuffer)
        frameBuffer.rewind()

        val buffer = CustomBuffer(frameBuffer, frameWidth, frameHeight)
        // ✅ Create OpenTok VideoFrame with required parameters
        val videoFrame = VideoFrame(
            buffer, // ✅ Buffer containing pixel data
            0, // ✅ Rotation (0, 90, 180, or 270 degrees)
            System.nanoTime() // ✅ Timestamp in nanoseconds
        )


       // provideFrame(videoFrame, null)
    }

    // ✅ Custom Buffer class to hold pixel data
    class CustomBuffer(
        private val buffer: ByteBuffer,
        private val width: Int,
        private val height: Int
    ) : VideoFrame.Buffer  {
        override fun getWidth(): Int {
            return width
        }

        override fun getHeight(): Int {
            return height
        }

        override fun toI420(): VideoFrame.I420Buffer? {
            val yBuffer = ByteBuffer.allocateDirect(width * height)
            val uBuffer = ByteBuffer.allocateDirect(width * height / 4)
            val vBuffer = ByteBuffer.allocateDirect(width * height / 4)

            // Loop through ARGB data and convert to YUV
            for (i in 0 until height) {
                for (j in 0 until width) {
                    val pixel = buffer.getInt(i * width + j) // ARGB

                    // Extract ARGB components
                    val a = (pixel shr 24) and 0xFF
                    val r = (pixel shr 16) and 0xFF
                    val g = (pixel shr 8) and 0xFF
                    val b = pixel and 0xFF

                    // Convert RGB to YUV (BT.601 formula)
                    val y = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
                    val u = (-0.169 * r - 0.331 * g + 0.5 * b + 128).toInt()
                    val v = (0.5 * r - 0.419 * g - 0.081 * b + 128).toInt()

                    // Store the Y, U, and V values in the corresponding planes
                    yBuffer.put(y.toByte())
                    if (i % 2 == 0 && j % 2 == 0) {
                        uBuffer.put(u.toByte())
                        vBuffer.put(v.toByte())
                    }
                }
            }

            // Rewind the ByteBuffers to make them ready for reading
            yBuffer.rewind()
            uBuffer.rewind()
            vBuffer.rewind()

            // Return an I420 buffer
            return I420Buffer(width, height, yBuffer, uBuffer, vBuffer)
        }

        override fun cropAndScale(
            p0: Int,
            p1: Int,
            p2: Int,
            p3: Int,
            p4: Int,
            p5: Int
        ): VideoFrame.Buffer {
            TODO("Not yet implemented")
        }

        override fun retain() {
            // Not needed for static buffers
        }

        override fun release() {
            // Not needed for static buffers
        }
    }

    class I420Buffer(
        private val width: Int,
        private val height: Int,
        private val yBuffer: ByteBuffer,
        private val uBuffer: ByteBuffer,
        private val vBuffer: ByteBuffer
    ) : VideoFrame.I420Buffer {

        override fun getWidth(): Int = width
        override fun getHeight(): Int = height
        override fun toI420(): VideoFrame.I420Buffer? {
            return this
        }

        override fun cropAndScale(
            p0: Int,
            p1: Int,
            p2: Int,
            p3: Int,
            p4: Int,
            p5: Int
        ): VideoFrame.Buffer {
            TODO("Not yet implemented")
        }

        override fun getDataY(): ByteBuffer = yBuffer
        override fun getDataU(): ByteBuffer = uBuffer
        override fun getDataV(): ByteBuffer = vBuffer
        override fun getStrideY(): Int = width
        override fun getStrideU(): Int = width / 2
        override fun getStrideV(): Int = width / 2

        override fun retain() {
            // Not needed for static buffers
        }

        override fun release() {
            // Not needed for static buffers
        }
    }
}