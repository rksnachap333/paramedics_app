package com.cloud.paramedics.iotdevices.spo2

import android.app.Activity
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import androidx.appcompat.app.AlertDialog
import com.cloud.paramedics.R
import com.cloud.paramedics.databinding.DialogSpoBinding
import com.cloud.paramedics.iotdevices.stethoscope.StethoscopeDialog
import com.cloud.paramedics.main.MainActivity
import com.cloud.paramedics.video.VideoCallActivity
import com.kl.vision_ecg.ble.HandleBleData.reset
import com.mintti.visionsdk.ble.BleManager
import com.mintti.visionsdk.ble.bean.MeasureType
import com.mintti.visionsdk.ble.callback.IBleWriteResponse
import com.mintti.visionsdk.ble.callback.IRawSpo2DataCallback
import com.mintti.visionsdk.ble.callback.ISpo2ResultListener
import com.mintti.visionsdk.common.LogUtils
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

object SpO2Dialog : IBleWriteResponse, ISpo2ResultListener,
    Handler.Callback, IRawSpo2DataCallback {

    lateinit var alertDialog: AlertDialog
    lateinit var bind: DialogSpoBinding
//    lateinit var mContext: VideoCallActivity
    lateinit var mContext: MainActivity

    private const val MSG_SPO = 0
    private const val MSG_HR = 1

    private lateinit var oxWave: PPGDrawWave
    private var mHandler: Handler? = null
    private var isMeasureEnd = false

    private val boGlowFile: File? = null
    private val boInfraredFile: File? = null
    private val fosBoGlow: FileOutputStream? = null
    private val fosBoInfrared: FileOutputStream? = null
    private var mPrevHr = 0

    fun showSpO2Dialog(context: VideoCallActivity) {
        initListener()
        val displayRectangle = Rect()
        val window: Window = context.window
//        mContext = context
        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        bind = DialogSpoBinding.inflate(inflater)
        dialogBuilder.setView(bind.root)

        alertDialog = dialogBuilder.create()


        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDialog.window!!.setLayout(
            (displayRectangle.width() * 0.7f).toInt(),
            (displayRectangle.height() * 0.8f).toInt()
        )

        //   alertDialog.setCancelable(false)

        bind.boWaveView.setDrawWave(oxWave)
        mHandler = Handler(Looper.getMainLooper(), this)

        bind.btMeasureBo.setOnClickListener(View.OnClickListener {
            if (bind.btMeasureBo.text.equals(mContext.getString(R.string.start_measure))) {
                reset()
                BleManager.getInstance().startMeasure(MeasureType.TYPE_SPO2, this)
                bind.btMeasureBo.text = mContext.getString(R.string.end_measure)
            } else {
                BleManager.getInstance().stopMeasure(MeasureType.TYPE_SPO2, this)
                bind.btMeasureBo.text = mContext.getString(R.string.start_measure)
                isMeasureEnd = true
                mHandler!!.postDelayed({ oxWave.clear() }, 500)
                val json =
                    "{\"heart_rate\":\"" + bind.tvHr.text.toString() + "\"," +
                            "\"blood_oxygen\":\"" + bind.tvSpo2.text.toString() + "\"" + "}"
                Log.e("json", json)
//                mContext.showLayouts(json, null)
            }
        })

        bind.submit.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                alertDialog.dismiss()

                context.callBloodOxygenApi(
                    bind.tvSpo2.text.toString() + " " + bind.tvHr.text.toString(),
                    bind.tvHr.text.toString()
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

    }
    fun showSpO2Dialog(context: MainActivity) {
        initListener()
        val displayRectangle = Rect()
        val window: Window = context.window
        mContext = context
        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        bind = DialogSpoBinding.inflate(inflater)
        dialogBuilder.setView(bind.root)

        alertDialog = dialogBuilder.create()


        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDialog.window!!.setLayout(
            (displayRectangle.width() * 0.7f).toInt(),
            (displayRectangle.height() * 0.8f).toInt()
        )

        //   alertDialog.setCancelable(false)

        bind.boWaveView.setDrawWave(oxWave)
        mHandler = Handler(Looper.getMainLooper(), this)

        bind.btMeasureBo.setOnClickListener(View.OnClickListener {
            if (bind.btMeasureBo.text.equals(mContext.getString(R.string.start_measure))) {
                reset()
                BleManager.getInstance().startMeasure(MeasureType.TYPE_SPO2, this)
                bind.btMeasureBo.text = mContext.getString(R.string.end_measure)
            } else {
                BleManager.getInstance().stopMeasure(MeasureType.TYPE_SPO2, this)
                bind.btMeasureBo.text = mContext.getString(R.string.start_measure)
                isMeasureEnd = true
                mHandler!!.postDelayed({ oxWave.clear() }, 500)
                val json =
                    "{\"heart_rate\":\"" + bind.tvHr.text.toString() + "\"," +
                            "\"blood_oxygen\":\"" + bind.tvSpo2.text.toString() + "\"" + "}"
                Log.e("json", json)
//                mContext.showLayouts(json, null)
            }
        })

        bind.submit.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                alertDialog.dismiss()

//                context.callBloodOxygenApi(
//                    bind.tvSpo2.text.toString() + " " + bind.tvHr.text.toString(),
//                    bind.tvHr.text.toString()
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

    }

    private fun initListener() {
        BleManager.getInstance().setSpo2ResultListener(this)
        BleManager.getInstance().setRawSpo2DataCallback(this)
        oxWave = PPGDrawWave()
    }

    override fun onWriteSuccess() {
        Log.e("BOFragment", "onWriteSuccess: BO")
    }

    override fun onWriteFailed() {
        Log.e("BOFragment", "onWriteFailed: BO")
    }

    override fun onWaveData(waveData: Int) {
        if (!isMeasureEnd) {
            oxWave.addData(waveData)
        }
    }

    override fun onSpo2ResultData(heartRate: Int, spo2: Double) {
        val message = mHandler!!.obtainMessage()
        message.what = MSG_SPO
        val bundle = Bundle()
        bundle.putDouble("spo", spo2)
        bundle.putInt("hr", heartRate)
        message.data = bundle
        mHandler!!.sendMessage(message)
    }

    override fun onSpo2End() {
        LogUtils.e("Spo2Fragment", "onSpo2End")

        isMeasureEnd = true
        mHandler!!.postDelayed({
            if (bind != null) {
                bind.btMeasureBo.text = mContext.getString(R.string.start_measure)
                oxWave.clear()
            }
        }, 500)
    }

    override fun handleMessage(msg: Message): Boolean {
        return when (msg.what) {
            MSG_SPO -> {
                val bundle: Bundle = msg.getData()
                val spo = bundle.getDouble("spo")
                if (spo > 0 && spo < 100) {
                    bind.tvSpo2.text = "$spo %"
                }
                val heartRate = bundle.getInt("hr")
                if (heartRate in 31..199) {
                    bind.tvHr.text = "$heartRate bpm"
                }
                mPrevHr = heartRate

                true
            }

            MSG_HR -> true
            else -> false
        }
    }

    override fun onSpo2RawData(redDatum: ByteArray?, irDatum: ByteArray?) {
        try {
            fosBoGlow?.write(redDatum)
            fosBoInfrared?.write(irDatum)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}