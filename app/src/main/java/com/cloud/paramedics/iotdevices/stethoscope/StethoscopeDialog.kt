package com.cloud.paramedics.iotdevices.stethoscope

import android.app.Activity
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.cloud.paramedics.R
import com.cloud.paramedics.databinding.DialogStethoscopeBinding
import com.cloud.paramedics.main.MainActivity
import com.cloud.paramedics.video.VideoCallActivity
import com.kl.minttisdk.bean.EchoMode
import com.kl.minttisdk.ble.BleManager
import com.kl.minttisdk.ble.callback.IAudioDataCallback
import com.kl.minttisdk.ble.callback.IAudioPacketLossListener
import com.kl.minttisdk.ble.callback.IBleConnectStatusListener
import com.kl.minttisdk.ble.callback.IDeviceBatteryListener
import com.kl.minttisdk.ble.callback.IDevicePressListener
import com.kl.minttisdk.ble.callback.IModeSwitchListener
import com.kl.minttisdk.utils.ArrayUtils
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.Executors


object StethoscopeDialog {

    private lateinit var rootFile: File
    private lateinit var pcmFile: File
    private lateinit var wavFile: File
    private var fos: FileOutputStream? = null
    private lateinit var audioTrackPlayer: AudioTrackPlayer
    private val mMainHandler = Handler(Looper.getMainLooper())
    private val executorService = Executors.newSingleThreadExecutor()
    const val RECORDER_SAMPLERATE = 8000
    lateinit var alertDialog: AlertDialog
    lateinit var bind: DialogStethoscopeBinding
//    lateinit var mContext: VideoCallActivity
    lateinit var mContext: MainActivity

    fun showStethoscopeDialog(context: VideoCallActivity) {
        initListeners()
        val displayRectangle = Rect()
        val window: Window = context.window
//        mContext = context
        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        bind = DialogStethoscopeBinding.inflate(inflater)
        dialogBuilder.setView(bind.root)


        bind.tvPower.text = "0%"
        bind.tvHeartRate.text = "0 BPM"
        bind.tvEchoMode.text = "bell"

        alertDialog = dialogBuilder.create()


        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDialog.window!!.setLayout(
            (displayRectangle.width() * 0.7f).toInt(),
            (displayRectangle.height() * 0.85f).toInt()
        )

        //   alertDialog.setCancelable(false)

        bind.submit.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                alertDialog.dismiss()

                context.callStethoscopeApi(
                    bind.tvHeartRate.text.toString(),
                    wavFile, bind.tvEchoMode.text.toString()
                )
            }
        })

        alertDialog.setOnDismissListener {
            BleManager.getInstance().disconnect()
            context.binding.menuLayout.visibility = View.GONE
            context.binding.connectDoctor.visibility = View.VISIBLE
            context.binding.llConnectDoctor.visibility = View.VISIBLE

            context.binding.layoutRipplepulse.visibility = View.GONE
            context.binding.layoutRipplepulse.stopRippleAnimation()
            context.binding.layoutRipplepulse.visibility = View.GONE
            context.binding.loaderImage.visibility = View.GONE
        }


        try {
            if (!(context as Activity).isFinishing) {
                alertDialog.show()
            }
        }
        catch (e: WindowManager.BadTokenException) {
            e.printStackTrace()
        }



        bind.btnReceiveData.setOnClickListener {
            if (!BleManager.getInstance().isConnected) {
                Toast.makeText(context, "ble_device_not_connect", Toast.LENGTH_SHORT)
                    .show()
            } else {
                if (!bind.btnReceiveData.isSelected()) {
                    bind.btnReceiveData.isSelected = true
                    bind.btnReceiveData.text = "Stop measuring"
                    createFile()
                    audioTrackPlayer.play()
                    BleManager.getInstance().notifyAudioData()
                } else {
                    bind.btnReceiveData.isSelected = false
                    bind.btnReceiveData.text = context.getString(R.string.start_measure)
                    audioTrackPlayer.stop()
                    closeFile()
                    BleManager.getInstance().unNotifyAudioData()
                    bind.waveView.clearDatas()

                    /*val json = "{\"value\":\"" + bind.tvHeartRate.text.toString() + "\"," +
                            "\"mode\":\"" + bind.tvEchoMode.text.toString() + "\"}"
                    Log.e("json", json)
                       mContext.showLayouts(json, wavFile)*/
                }
            }
        }

        bind.btnEchoMode.setOnClickListener(View.OnClickListener {
            if (!BleManager.getInstance().isConnected) {
                Toast.makeText(context, "ble_device_not_connect", Toast.LENGTH_SHORT)
                    .show()
                return@OnClickListener
            }
            if (!bind.btnEchoMode.isSelected) {
                bind.btnEchoMode.isSelected = true
                BleManager.getInstance().setEchoModeSwitch(EchoMode.MODE_DIAPHRAGM_ECHO)
            } else {
                bind.btnEchoMode.isSelected = false
                BleManager.getInstance().setEchoModeSwitch(EchoMode.MODE_BELL_ECHO)
            }
        })
    }
    fun showStethoscopeDialog(context: MainActivity) {
        initListeners()
        val displayRectangle = Rect()
        val window: Window = context.window
        mContext = context
        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        bind = DialogStethoscopeBinding.inflate(inflater)
        dialogBuilder.setView(bind.root)


        bind.tvPower.text = "0%"
        bind.tvHeartRate.text = "0 BPM"
        bind.tvEchoMode.text = "bell"

        alertDialog = dialogBuilder.create()


        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDialog.window!!.setLayout(
            (displayRectangle.width() * 0.7f).toInt(),
            (displayRectangle.height() * 0.85f).toInt()
        )

        //   alertDialog.setCancelable(false)

        bind.submit.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                alertDialog.dismiss()

//                context.callStethoscopeApi(
//                    bind.tvHeartRate.text.toString(),
//                    wavFile, bind.tvEchoMode.text.toString()
//                )
            }
        })

        alertDialog.setOnDismissListener {
            BleManager.getInstance().disconnect()
            context.binding.menuLayout.visibility = View.GONE
//            context.binding.connectDoctor.visibility = View.VISIBLE
            context.binding.llConnectDoctor.visibility = View.VISIBLE

            context.binding.layoutRipplepulse.visibility = View.GONE
            context.binding.layoutRipplepulse.stopRippleAnimation()
            context.binding.layoutRipplepulse.visibility = View.GONE
            context.binding.loaderImage.visibility = View.GONE
        }


        try {
            if (!(context as Activity).isFinishing) {
                alertDialog.show()
            }
        }
        catch (e: WindowManager.BadTokenException) {
            e.printStackTrace()
        }



        bind.btnReceiveData.setOnClickListener {
            if (!BleManager.getInstance().isConnected) {
                Toast.makeText(context, "ble_device_not_connect", Toast.LENGTH_SHORT)
                    .show()
            } else {
                if (!bind.btnReceiveData.isSelected()) {
                    bind.btnReceiveData.isSelected = true
                    bind.btnReceiveData.text = "Stop measuring"
                    createFile()
                    audioTrackPlayer.play()
                    BleManager.getInstance().notifyAudioData()
                } else {
                    bind.btnReceiveData.isSelected = false
                    bind.btnReceiveData.text = context.getString(R.string.start_measure)
                    audioTrackPlayer.stop()
                    closeFile()
                    BleManager.getInstance().unNotifyAudioData()
                    bind.waveView.clearDatas()

                    /*val json = "{\"value\":\"" + bind.tvHeartRate.text.toString() + "\"," +
                            "\"mode\":\"" + bind.tvEchoMode.text.toString() + "\"}"
                    Log.e("json", json)
                       mContext.showLayouts(json, wavFile)*/
                }
            }
        }

        bind.btnEchoMode.setOnClickListener(View.OnClickListener {
            if (!BleManager.getInstance().isConnected) {
                Toast.makeText(context, "ble_device_not_connect", Toast.LENGTH_SHORT)
                    .show()
                return@OnClickListener
            }
            if (!bind.btnEchoMode.isSelected) {
                bind.btnEchoMode.isSelected = true
                BleManager.getInstance().setEchoModeSwitch(EchoMode.MODE_DIAPHRAGM_ECHO)
            } else {
                bind.btnEchoMode.isSelected = false
                BleManager.getInstance().setEchoModeSwitch(EchoMode.MODE_BELL_ECHO)
            }
        })
    }

    private fun initListeners() {
        BleManager.getInstance().addConnectionListener(bleConnectStatusListener)
        BleManager.getInstance().setAudioDataCallback(audioDataCallback)
        BleManager.getInstance().notifyBattery(deviceBatteryListener)
        BleManager.getInstance().readBattery(deviceBatteryListener)
        BleManager.getInstance().notifyModeSwitch(modeSwitchListener)
        BleManager.getInstance().setPacketLossListener(packetLossListener)
        BleManager.getInstance().setDevicePressListener(iDevicePressListener)
        rootFile = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).toURI()
        )
        if (!rootFile.exists()) {
            rootFile.mkdirs()
        }
        audioTrackPlayer = AudioTrackPlayer()
    }

    private val bleConnectStatusListener: IBleConnectStatusListener =
        object : IBleConnectStatusListener {
            override fun onConnectFail(s: String, i: Int) {}
            override fun onConnectSuccess(s: String) {}
            override fun onUpdateParamsSuccess() {}
            override fun onUpdateParamsFail() {}
            override fun onDisConnected(s: String, isActive: Boolean, i: Int) {
                if (!isActive) { //是否主动断开连接
                    BleManager.getInstance().disconnect()
                    alertDialog.dismiss()
                }
            }
        }

    private val audioDataCallback: IAudioDataCallback = object : IAudioDataCallback {
        override fun onSpkData(shorts: ShortArray) {}
        override fun onMicData(shorts: ShortArray) {}
        override fun onProcessData(processData: ShortArray) {
            mContext.key = "aaa"
            if (audioTrackPlayer != null) {
                //Log.e("ShortArray", "Array: " + Arrays.toString(processData));
             //   Log.e("", ""+processData)
                val json = "{\"value\":\"" + processData.contentToString()+ "\"}"
                Log.e("json", json)
//                mContext.emitAudio(json)
                audioTrackPlayer.writeData(processData)
                bind.waveView.addWaveData(processData)
            }
            executorService.execute {
                try {
                    val f = fos
                    if (f != null) {
                        val data =
                            ArrayUtils.short2ByteArray(processData)
                        f.write(data, 0, data.size)
                    }
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }

        override fun onHeartRate(heartRate: Int) {
            mMainHandler.post { bind.tvHeartRate.text = "$heartRate BPM" }
        }
    }

    private val deviceBatteryListener =
        IDeviceBatteryListener { battery -> mMainHandler.post { bind.tvPower.text = "$battery%" } }

    private val modeSwitchListener =
        IModeSwitchListener { echoMode ->
            Log.d("TAG", "onModeSwitch = " + echoMode.name)
            mMainHandler.post {
                if (echoMode == EchoMode.MODE_BELL_ECHO) {
                    bind.tvEchoMode.text = "bell"
                } else {
                    bind.tvEchoMode.text = "diaphragm"
                }
            }
        }

    private val packetLossListener = IAudioPacketLossListener {
        mMainHandler.post {
            Toast.makeText(mContext, "Packet loss", Toast.LENGTH_SHORT).show()
        }
    }

    private val iDevicePressListener = IDevicePressListener {
        /*mMainHandler.post {
            Toast.makeText(mContext, "Pressing too hard", Toast.LENGTH_SHORT).show()
        }*/
    }

    private fun createFile() {
        try {
            pcmFile = File(rootFile, System.currentTimeMillis().toString() + ".pcm")
            wavFile = File(rootFile, System.currentTimeMillis().toString() + "__" + ".wav")
            fos = FileOutputStream(pcmFile)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        }
    }

    private fun closeFile() {
        try {
            if (fos != null) {
                fos!!.close()
                fos = null
            }
            rawToWave(pcmFile, wavFile)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    @Throws(IOException::class)
    private fun rawToWave(rawFile: File, waveFile: File) {
        val rawData = ByteArray(rawFile.length().toInt())
        var input: DataInputStream? = null
        try {
            input = DataInputStream(FileInputStream(rawFile))
            input.read(rawData)
        } finally {
            input?.close()
        }
        var output: DataOutputStream? = null
        try {
            output = DataOutputStream(FileOutputStream(waveFile))
            writeString(output, "RIFF") // chunk id
            writeInt(output, 36 + rawData.size) // chunk size
            writeString(output, "WAVE") // format
            writeString(output, "fmt ") // subchunk 1 id
            writeInt(output, 16) // subchunk 1 size
            writeShort(output, 1.toShort()) // audio format (1 = PCM)
            writeShort(output, 1.toShort()) // number of channels
            writeInt(output, RECORDER_SAMPLERATE) // sample rate
            writeInt(output, RECORDER_SAMPLERATE * 2) // byte rate
            writeShort(output, 2.toShort()) // block align
            writeShort(output, 16.toShort()) // bits per sample
            writeString(output, "data") // subchunk 2 id
            writeInt(output, rawData.size) // subchunk 2 size
            // Audio data (conversion big endian -> little endian)
            val shorts = ShortArray(rawData.size / 2)
            ByteBuffer.wrap(rawData).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()[shorts]
            val bytes = ByteBuffer.allocate(shorts.size * 2)
            for (s in shorts) {
                bytes.putShort(s)
            }
            output.write(fullyReadFileToBytes(rawFile))
        } finally {
            output?.close()
        }
    }


    @Throws(IOException::class)
    private fun writeInt(output: DataOutputStream, value: Int) {
        output.write(value shr 0)
        output.write(value shr 8)
        output.write(value shr 16)
        output.write(value shr 24)
    }

    @Throws(IOException::class)
    private fun writeShort(output: DataOutputStream, value: Short) {
        output.write(value.toInt() shr 0)
        output.write(value.toInt() shr 8)
    }

    @Throws(IOException::class)
    private fun writeString(output: DataOutputStream, value: String) {
        for (i in 0 until value.length) {
            output.write(value[i].code)
        }
    }

    @Throws(IOException::class)
    fun fullyReadFileToBytes(f: File): ByteArray? {
        val size = f.length().toInt()
        val bytes = ByteArray(size)
        val tmpBuff = ByteArray(size)
        val fis = FileInputStream(f)
        try {
            var read = fis.read(bytes, 0, size)
            if (read < size) {
                var remain = size - read
                while (remain > 0) {
                    read = fis.read(tmpBuff, 0, remain)
                    System.arraycopy(tmpBuff, 0, bytes, size - remain, read)
                    remain -= read
                }
            }
        } catch (e: IOException) {
            throw e
        } finally {
            fis.close()
        }
        return bytes
    }
}