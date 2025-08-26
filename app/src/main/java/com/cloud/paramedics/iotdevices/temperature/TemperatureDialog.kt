package com.cloud.paramedics.iotdevices.temperature

import android.app.Activity
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import androidx.appcompat.app.AlertDialog
import com.cloud.paramedics.R
import com.cloud.paramedics.databinding.DialogTemperatureBinding
import com.cloud.paramedics.iotdevices.stethoscope.StethoscopeDialog
import com.cloud.paramedics.main.MainActivity
import com.cloud.paramedics.video.VideoCallActivity
import com.mintti.visionsdk.ble.BleManager
import com.mintti.visionsdk.ble.bean.MeasureType
import com.mintti.visionsdk.ble.callback.IBleWriteResponse
import com.mintti.visionsdk.ble.callback.IBtResultListener
import com.mintti.visionsdk.ble.callback.IRawBtDataCallback
import kotlin.math.round

/**
 * Dialog for initiating and displaying temperature measurements via Mintti BLE devices.
 *
 * Handles starting/stopping temperature readings, displays results,
 * and invokes callback to send measured value back to the VideoCallActivity.
 */
object TemperatureDialog : IBtResultListener, IBleWriteResponse,
    IRawBtDataCallback {

    lateinit var alertDialog: AlertDialog
    lateinit var bind: DialogTemperatureBinding
//    lateinit var mContext: VideoCallActivity
    lateinit var mContext: MainActivity

    fun showTemperatureDialog(context: VideoCallActivity) {
        initListeners()
        val displayRectangle = Rect()
        val window: Window = context.window
//        mContext = context
        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        bind = DialogTemperatureBinding.inflate(inflater)
        dialogBuilder.setView(bind.root)

        alertDialog = dialogBuilder.create()

        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDialog.window!!.setLayout(
            (displayRectangle.width() * 0.7f).toInt(),
            (displayRectangle.height() * 0.5f).toInt()
        )

        //   alertDialog.setCancelable(false)

        bind.btMeasureBt.setOnClickListener(View.OnClickListener {
            if (bind.btMeasureBt.text.equals(mContext.getString(R.string.start_measure))
                || bind.btMeasureBt.text.equals(mContext.getString(R.string.retake_reading))
            ) {
                BleManager.getInstance().startMeasure(MeasureType.TYPE_BT, this)
                bind.btMeasureBt.text = mContext.getString(R.string.end_measure)
            } else {
                BleManager.getInstance().stopMeasure(MeasureType.TYPE_BT, this)
                bind.btMeasureBt.text = mContext.getString(R.string.retake_reading)
            }
        })

        bind.submit.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                alertDialog.dismiss()

                context.callTempApi(bind.tvBt.text.toString())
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

    fun showTemperatureDialog(context: MainActivity) {
        initListeners()
        val displayRectangle = Rect()
        val window: Window = context.window
        mContext = context
        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        bind = DialogTemperatureBinding.inflate(inflater)
        dialogBuilder.setView(bind.root)

        alertDialog = dialogBuilder.create()

        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDialog.window!!.setLayout(
            (displayRectangle.width() * 0.7f).toInt(),
            (displayRectangle.height() * 0.5f).toInt()
        )

        //   alertDialog.setCancelable(false)

        bind.btMeasureBt.setOnClickListener(View.OnClickListener {
            if (bind.btMeasureBt.text.equals(mContext.getString(R.string.start_measure))
                || bind.btMeasureBt.text.equals(mContext.getString(R.string.retake_reading))
            ) {
                BleManager.getInstance().startMeasure(MeasureType.TYPE_BT, this)
                bind.btMeasureBt.text = mContext.getString(R.string.end_measure)
            } else {
                BleManager.getInstance().stopMeasure(MeasureType.TYPE_BT, this)
                bind.btMeasureBt.text = mContext.getString(R.string.retake_reading)
            }
        })

        bind.submit.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                alertDialog.dismiss()

//                context.callTempApi(bind.tvBt.text.toString())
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

    private fun initListeners() {
        BleManager.getInstance().setRawBtDataCallback(this)
        BleManager.getInstance().setBtResultListener(this)
    }

    override fun onBtRawData(temperature: Int, black: Int, environment: Int, voltage: Int) {
        Log.e("BTFragment", "onBtRawData: $temperature")
        mContext.runOnUiThread {

            bind.tvBt.text =
                "" + String.format("%.2f", (((temperature / 100.0) * 9 / 5) + 32))
                    .toDouble() + " °F, " +
                        (temperature / 100.0).toString() + " ℃"


            /* bind.tvBlack.text = (black / 100.0).toString() + " ℃"
             bind.tvEnvironment.text = (environment / 100.0).toString() + " ℃"
             bind.tvVoltage.text = (voltage * 1.0f / 10000).toString() + " mV"
             Log.d("BTFragment", "run: $voltage")*/
            bind.btMeasureBt.text = mContext.getString(R.string.retake_reading)

            val json = "{\"value\":\"" + bind.tvBt.text.toString() + "\"}"
            Log.e("json", json)
//            mContext.showLayouts(json, null)
        }
    }

    override fun onBtResult(p0: Double) {

    }

    override fun onWriteSuccess() {

    }

    override fun onWriteFailed() {

    }

}