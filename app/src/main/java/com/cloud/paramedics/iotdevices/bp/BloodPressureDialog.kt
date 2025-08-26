package com.cloud.paramedics.iotdevices.bp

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
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.cloud.paramedics.R
import com.cloud.paramedics.databinding.DialogBpBinding
import com.cloud.paramedics.iotdevices.stethoscope.StethoscopeDialog
import com.cloud.paramedics.main.MainActivity
import com.cloud.paramedics.video.VideoCallActivity
import com.mintti.visionsdk.ble.BleManager
import com.mintti.visionsdk.ble.bean.MeasureType
import com.mintti.visionsdk.ble.callback.IBleWriteResponse
import com.mintti.visionsdk.ble.callback.IBpResultListener
import com.mintti.visionsdk.ble.callback.IRawBpDataCallback

/**
 * Singleton dialog for initiating and displaying blood pressure measurements via BLE devices.
 *
 * Handles the BLE measurement workflow by starting/stopping the cuff, collecting raw pressure and decompression data,
 * and updating the UI with final systolic, diastolic, heart rate, and measurement duration values.
 *
 * Implements:
 * - IBpResultListener for receiving processed blood pressure results.
 * - IRawBpDataCallback for streaming raw pressure data points.
 * - Handler.Callback for handling timed events and state updates.
 * - IBleWriteResponse for BLE write confirmation callbacks.
 */
object BloodPressureDialog : IBpResultListener, IRawBpDataCallback, Handler.Callback,
    IBleWriteResponse {

    private const val MSG_BP_RESULT = 1
    private const val MSG_BP_LEAK = 2
    private const val MSG_BP_ERROR = 3
    private const val MSG_BP_ADD_DATA = 4
    private const val MSG_BP_DE_DATA = 5
    private const val MSG_DURATION = 6

    private const val SYSTOLIC = "systolic"
    private const val DIASTOLIC = "diastolic"
    private const val HR = "hr"


    lateinit var alertDialog: AlertDialog
    lateinit var bind: DialogBpBinding
//    lateinit var mContext: VideoCallActivity
    lateinit var mContext: MainActivity

    private val handler = Handler(Looper.getMainLooper(), this)

    private val bpDeDataList = ArrayList<Short>()

    private val bpAddDataList = ArrayList<Short>()
    private var measureDuration = 0


    fun showBPDialog(context: VideoCallActivity) {
        initListener()

        val displayRectangle = Rect()
        val window: Window = context.window
//        mContext = context
        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        bind = DialogBpBinding.inflate(inflater)
        dialogBuilder.setView(bind.root)
        bind.groupPicker.visibility = View.GONE



        alertDialog = dialogBuilder.create()


        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDialog.window!!.setLayout(
            (displayRectangle.width() * 0.9f).toInt(),
            (displayRectangle.height() * 0.7f).toInt()
        )

        //   alertDialog.setCancelable(false)
        bind.btMeasureBp.setOnClickListener {
            if (bind.btMeasureBp.text.equals(mContext.getString(R.string.start_measure))) {
                BleManager.getInstance().startMeasure(MeasureType.TYPE_BP, this)
                bind.btMeasureBp.text = mContext.getString(R.string.end_measure)
                handler.sendEmptyMessageDelayed(MSG_DURATION, 1000)
            } else {
                handler.removeMessages(MSG_DURATION)
                BleManager.getInstance().stopMeasure(MeasureType.TYPE_BP, this)
                bind.btMeasureBp.text = mContext.getString(R.string.start_measure)
            }
        }

        bind.submit.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                alertDialog.dismiss()

                context.callBPApi(bind.tvSystolicValue.text.toString(), bind.tvDiastolicValue.text.toString(),
                    bind.tvHrValue.text.toString(),bind.tvDeDataSize.text.toString(),bind.tvDuration.text.toString())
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
    fun showBPDialog(context: MainActivity) {
        initListener()

        val displayRectangle = Rect()
        val window: Window = context.window
        mContext = context
        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        bind = DialogBpBinding.inflate(inflater)
        dialogBuilder.setView(bind.root)
        bind.groupPicker.visibility = View.GONE



        alertDialog = dialogBuilder.create()


        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDialog.window!!.setLayout(
            (displayRectangle.width() * 0.9f).toInt(),
            (displayRectangle.height() * 0.7f).toInt()
        )

        //   alertDialog.setCancelable(false)
        bind.btMeasureBp.setOnClickListener {
            if (bind.btMeasureBp.text.equals(mContext.getString(R.string.start_measure))) {
                BleManager.getInstance().startMeasure(MeasureType.TYPE_BP, this)
                bind.btMeasureBp.text = mContext.getString(R.string.end_measure)
                handler.sendEmptyMessageDelayed(MSG_DURATION, 1000)
            } else {
                handler.removeMessages(MSG_DURATION)
                BleManager.getInstance().stopMeasure(MeasureType.TYPE_BP, this)
                bind.btMeasureBp.text = mContext.getString(R.string.start_measure)
            }
        }

        bind.submit.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                alertDialog.dismiss()

//                context.callBPApi(bind.tvSystolicValue.text.toString(), bind.tvDiastolicValue.text.toString(),
//                    bind.tvHrValue.text.toString(),bind.tvDeDataSize.text.toString(),bind.tvDuration.text.toString())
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
        BleManager.getInstance().setBpResultListener(this)
        BleManager.getInstance().setRawBpDataCallback(this)
    }

    override fun onBpResult(systolic: Int, diastolic: Int, heartRate: Int) {
        handler.removeMessages(MSG_DURATION)
        val msg: Message =
            handler.obtainMessage(MSG_BP_RESULT)
        val bundle = Bundle()
        bundle.putInt(SYSTOLIC, systolic)
        bundle.putInt(DIASTOLIC, diastolic)
        bundle.putInt(HR, heartRate)
        msg.data = bundle
        handler.sendMessage(msg)
    }

    override fun onLeadError() {
        Log.e("BpFragment", "onLeadError: ")
        handler.removeMessages(MSG_DURATION)
        handler.sendEmptyMessage(MSG_BP_LEAK)
    }

    override fun onBpError() {
        handler.removeMessages(MSG_DURATION)
        handler.sendEmptyMessage(MSG_BP_ERROR)
    }

    override fun onPressurizationData(pressurizationData: Short) {
        bpAddDataList.add(pressurizationData)
        val message =
            handler.obtainMessage(MSG_BP_ADD_DATA)
        message.arg1 = pressurizationData.toInt()
        handler.sendMessage(message)
    }

    override fun onDecompressionData(decompressionData: Short) {
        bpDeDataList.add(decompressionData)
        val message = handler.obtainMessage(MSG_BP_DE_DATA)
        message.arg1 = decompressionData.toInt()
        handler.sendMessage(message)
    }

    override fun onPressure(pressure: Short) {
        Log.e("BP", "onPressure: $pressure");
    }


    override fun handleMessage(msg: Message): Boolean {
        if (bind == null) {
            return false
        }
        when (msg.what) {
            MSG_BP_RESULT -> {
                val bundle: Bundle = msg.getData()
                val hr = bundle.getInt(HR)
                val systolic = bundle.getInt(SYSTOLIC)
                val diastolic = bundle.getInt(DIASTOLIC)
                bind.tvSystolicValue.text = "$systolic / mmHg"
                bind.tvDiastolicValue.text = "$diastolic / mmHg"
                bind.tvHrValue.text = "$hr / BPM"
                bind.tvDeDataSize.text = bpDeDataList.size.toString() + ""
                bpDeDataList.clear()
                bind.btMeasureBp.setText(mContext.getString(R.string.start_measure))

                val json =
                    "{\"systolic_blood_pressure\":\"" + bind.tvSystolicValue.text.toString() + "\"," +
                            "\"diastolic_pressure\":\"" + bind.tvDiastolicValue.text.toString() + "\"," +
                            "\"heart_rate\":\"" + bind.tvHrValue.text.toString() + "\"," +
                            "\"data_points\":\"" + bind.tvDeDataSize.text.toString() + "\"," +
                            "\"measuring_time\":\"" + bind.tvDuration.text.toString() + "\"" +
                            "}"
                Log.e("json", json)
//                mContext.showLayouts(json, null)
                return true
            }

            MSG_BP_LEAK -> {
                showErrorDialog(mContext.getString(R.string.leak))
                bind.btMeasureBp.text = mContext.getString(R.string.start_measure)
                return true
            }

            MSG_BP_ERROR -> {
                showErrorDialog(mContext.getString(R.string.measure_err))
                bind.btMeasureBp.text = mContext.getString(R.string.start_measure)
                return true
            }

            MSG_BP_ADD_DATA -> {
                bind.tvBpAdd.text = msg.arg1.toString()
                return true
            }

            MSG_BP_DE_DATA -> {
                bind.tvBpDe.text = msg.arg1.toString()
                return true
            }

            MSG_DURATION -> {
                measureDuration++
                bind.tvDuration.setText(measureDuration.toString() + " s")
                handler.sendEmptyMessageDelayed(
                    MSG_DURATION,
                    1000
                )
            }
        }
        return false
    }

    private fun showErrorDialog(msg: String) {
        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
    }

    private fun resetValue() {
        bind.tvSystolicValue.text = "-- / mmHg"
        bind.tvDiastolicValue.text = "-- / mmHg"
        bind.tvHrValue.text = "-- / BPM"
        bind.tvBpAdd.text = "0"
        bind.tvBpDe.text = "0"
        bind.tvSampleTime.text = "0"
        bind.tvDeDataSize.text = "0"
        bind.tvSampleRate.visibility = View.GONE
        bpDeDataList.clear()
        bpAddDataList.clear()
        measureDuration = 0
        bind.tvDuration.text = "$measureDuration s"
    }


    override fun onWriteSuccess() {
        Log.e("BpFragment", "onWriteSuccess: BP")
    }

    override fun onWriteFailed() {
        Log.e("BpFragment", "onWriteFailed: BP")
    }
}