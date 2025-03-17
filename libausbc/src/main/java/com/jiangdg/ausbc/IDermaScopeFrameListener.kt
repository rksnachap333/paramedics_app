package com.jiangdg.ausbc

import android.graphics.Bitmap
import java.nio.ByteBuffer

interface IDermaScopeFrameListener {
    fun dermaFrame(byteBuffer: ByteBuffer)
    fun dermaFrame(bitmap: Bitmap, width: Int, height: Int)
}