package com.cloud.paramedics.iotdevices.mircroscope

import android.graphics.Bitmap
import android.util.Log
import com.jiangdg.ausbc.IDermaScopeFrameListener
import com.opentok.android.BaseVideoCapturer
import com.vonage.webrtc.CapturerObserver
import com.vonage.webrtc.JavaI420Buffer
import com.vonage.webrtc.VideoFrame
import java.nio.ByteBuffer

/**
 * Video capturer that streams frames from a DermaScope device to OpenTok.
 *
 * Converts incoming raw video or bitmap data into WebRTC-compatible frames
 * and notifies the capture observer.
 *
 * @constructor Creates the capturer with a frame callback listener.
 * @param ctx Listener interface receiving frame callbacks for DermaScope images.
 */
class CustomVideoCapturer(ctx: IDermaScopeFrameListener) : BaseVideoCapturer() {

    private var isCapturing = false
    private var frameWidth = 1280  // Change as needed
    private var frameHeight = 720  // Change as needed
    private var observer: CapturerObserver? = null

    override fun init() {
        Log.e("init", "init")
        // Initialize the capturer
    }


    override fun startCapture(): Int {
        Log.e("startCapture", "startCapture")
        isCapturing = true

        return 0
    }

    override fun stopCapture(): Int {
        Log.e("stopCapture", "stopCapture")
        isCapturing = false
        return 0
    }

    override fun isCaptureStarted(): Boolean {
        Log.e("isCaptureStarted", "isCaptureStarted" + isCapturing)
        return isCapturing
    }

    override fun getCaptureSettings(): CaptureSettings {
        Log.e("getCaptureSettings", "getCaptureSettings")
        return CaptureSettings().apply {
            width = frameWidth
            height = frameHeight
            fps = 30
            format = ARGB
        }
    }



    override fun onPause() {
        Log.e("onPause", "onPause")
    }

    override fun onResume() {
        Log.e("onResume", "onResume")
    }

    override fun destroy() {
        Log.e("destroy", "destroy")
        stopCapture()
    }


    fun onFrameReceived(byteBuffer: ByteBuffer) {
        Log.e("onFrameReceived", "onFrameReceived")
        Log.e("frame.remaining()", "" + byteBuffer.remaining())
        if (!isCapturing) return
        if (byteBuffer == null || byteBuffer.remaining() == 0) return

        // Convert YUV to I420 if needed (OpenTok supports I420 or ARGB)
      //  val convertedBuffer = convertYUVToI420(byteBuffer, frameWidth, frameHeight)
        val convertedBuffer = convertYUVToI420Buffer(byteBuffer, frameWidth, frameHeight)

        // Create a VideoFrame with the converted buffer
        val videoFrame = VideoFrame(convertedBuffer, 0, System.nanoTime())

        // Send frame to OpenTok
        observer?.onFrameCaptured(videoFrame)

        convertedBuffer.release()
    }

    fun onBitmapReceived(bitmap: Bitmap) {
        Log.e("onBitmapReceived", "onBitmapReceived")
        if (!isCapturing) return

        val buffer = ByteBuffer.allocate(bitmap.byteCount)
        bitmap.copyPixelsToBuffer(buffer)
        buffer.rewind()

        provideByteArrayFrame(
            buffer.array(),  // Byte array of pixel data
            ARGB,            // Color format
            frameWidth,      // Frame width
            frameHeight,     // Frame height
            0,               // Stride (not needed for ARGB)
            false            // Mirroring
        )
        Log.d("CustomVideoCapturer", "Frame Pushed")
    }

    private fun convertYUVToI420(
        buffer: ByteBuffer,
        width: Int,
        height: Int
    ): VideoFrame.I420Buffer {
//        val ySize = width * height
//        val uvSize = ySize / 4

        val ySize = width * height
        val uvSize = width / 2 * height / 2

        val yPlane = ByteBuffer.allocateDirect(ySize)
        val uPlane = ByteBuffer.allocateDirect(uvSize)
        val vPlane = ByteBuffer.allocateDirect(uvSize)

        buffer.position(0)
        yPlane.put(buffer.array(), 0, ySize)

        buffer.position(ySize)
        uPlane.put(buffer.array(), ySize, uvSize)

        buffer.position(ySize + uvSize)
        vPlane.put(buffer.array(), ySize + uvSize, uvSize)

        // Create WebRTC I420Buffer
        val i420Buffer = JavaI420Buffer.allocate(width, height)

        // Copy data into buffer
        i420Buffer.dataY.put(yPlane)
        i420Buffer.dataU.put(uPlane)
        i420Buffer.dataV.put(vPlane)

        return i420Buffer
    }

    fun convertYUVToI420Buffer(yuvData: ByteBuffer, width: Int, height: Int): VideoFrame.Buffer {
        val ySize = width * height
        val uvSize = width / 2 * height / 2

        // Allocate space for Y, U, and V planes
        val yPlane = ByteBuffer.allocateDirect(ySize)
        val uPlane = ByteBuffer.allocateDirect(uvSize)
        val vPlane = ByteBuffer.allocateDirect(uvSize)

        // Extract Y plane data
        yuvData.position(0)
        yuvData.get(yPlane.array(), 0, ySize)

        // Extract UV plane data (assuming interleaved UV in NV21 or YV12 format)
        val uvPlane = yuvData.slice()
        uvPlane.position(ySize)

        // Separate interleaved U and V data
        for (i in 0 until uvSize) {
            uPlane.put(uvPlane.get(ySize + 2 * i)) // U plane
            vPlane.put(uvPlane.get(ySize + 2 * i + 1)) // V plane
        }

        yPlane.position(0)
        uPlane.position(0)
        vPlane.position(0)

        // Implement the I420Buffer interface manually
        return object : VideoFrame.I420Buffer {
            override fun getWidth(): Int = width
            override fun getHeight(): Int = height
            override fun toI420(): VideoFrame.I420Buffer? {
                TODO("Not yet implemented")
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

            override fun getStrideY(): Int = width
            override fun getStrideU(): Int = width / 2
            override fun getStrideV(): Int = width / 2

            override fun getDataY(): ByteBuffer = yPlane
            override fun getDataU(): ByteBuffer = uPlane
            override fun getDataV(): ByteBuffer = vPlane
            override fun retain() {
                TODO("Not yet implemented")
            }

            override fun release() {
                // Implement any resource cleanup here if necessary
            }
        }
    }


}
