package com.cloud.paramedics.iotdevices.bloodglucose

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
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import com.cloud.paramedics.R
import com.cloud.paramedics.databinding.DialogBgBinding
import com.cloud.paramedics.iotdevices.bp.BloodPressureDialog
import com.cloud.paramedics.iotdevices.stethoscope.StethoscopeDialog
import com.cloud.paramedics.main.MainActivity
import com.cloud.paramedics.utils.AppUtils.showToast
import com.cloud.paramedics.video.VideoCallActivity
import com.linktop.constant.TestPaper
import com.mintti.visionsdk.ble.BleManager
import com.mintti.visionsdk.ble.DeviceType
import com.mintti.visionsdk.ble.bean.BgEvent
import com.mintti.visionsdk.ble.bean.MeasureType
import com.mintti.visionsdk.ble.callback.IBgResultListener
import com.mintti.visionsdk.ble.callback.IBleWriteResponse
import com.mintti.visionsdk.ble.callback.IRawBgDataCallback

/**
 * Dialog for initiating and displaying blood glucose measurements via BLE devices.
 *
 * Manages BLE scan and connection using Mintti SDK, displays real-time readings,
 * and passes the final glucose value back to the calling VideoCallActivity.
 */
object BloodGlucoseDialog : IBgResultListener, Handler.Callback, IBleWriteResponse,
    IRawBgDataCallback {

    lateinit var alertDialog: AlertDialog
    lateinit var bind: DialogBgBinding
//    lateinit var mContext: VideoCallActivity
    lateinit var mContext: MainActivity

    private const val MSG_ADJUST_FAILED = 2
    private const val MSG_WAIT_INSERT = 3
    private const val MSG_WAIT_DRIP = 4
    private const val MSG_DRIP_BLOOD = 5
    private const val MSG_BG_MEASURE_OVER = 6
    private const val MSG_PAPER_USED = 7
    private const val MSG_PAPER_OUT = 8
    private const val MSG_ADJUST_TIMEOUT = 9
    private const val BUNDLE_BG_RESULT = "bg_result"
    private const val BUNDLE_GLUCOSE_SUM = "glucose_sum"
    private const val BUNDLE_BG_COUNT = "bg_count"
    private val handler = Handler(Looper.getMainLooper(), this)
    lateinit var mTestPaperCodes: Array<String>
    var mManufacturer: String? = null

    private var adjustCount = 0


    fun showBGDialog(context: VideoCallActivity) {

        val displayRectangle = Rect()
        val window: Window = context.window
//        mContext = context
        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        bind = DialogBgBinding.inflate(inflater)
        dialogBuilder.setView(bind.root)


        alertDialog = dialogBuilder.create()


        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDialog.window!!.setLayout(
            (displayRectangle.width() * 0.8f).toInt(),
            (displayRectangle.height() * 0.7f).toInt()
        )

        //   alertDialog.setCancelable(false)

        initListener()

        bind.submit.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                alertDialog.dismiss()
               /* val json =
                    "{\"sugar_value\":\"" + "0.0mmol/L"+ "\"," +
                            "\"glucose_sum\":\"" + "786" + "\"," +
                            "\"bg_count\":\"" + "3000" + "\"" + "}"
                Log.e("json", json)
                mContext.showLayouts(json, null)*/
                context.callBloodSugarApi(bind.tvBgResult.text.toString(),
                    bind.tvGlucoseSum.text.toString(),
                    bind.tvBgCount.text.toString())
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
    fun showBGDialog(context: MainActivity) {

        val displayRectangle = Rect()
        val window: Window = context.window
        mContext = context
        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        bind = DialogBgBinding.inflate(inflater)
        dialogBuilder.setView(bind.root)


        alertDialog = dialogBuilder.create()


        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDialog.window!!.setLayout(
            (displayRectangle.width() * 0.8f).toInt(),
            (displayRectangle.height() * 0.7f).toInt()
        )

        //   alertDialog.setCancelable(false)

        initListener()

        bind.submit.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                alertDialog.dismiss()
               /* val json =
                    "{\"sugar_value\":\"" + "0.0mmol/L"+ "\"," +
                            "\"glucose_sum\":\"" + "786" + "\"," +
                            "\"bg_count\":\"" + "3000" + "\"" + "}"
                Log.e("json", json)
                mContext.showLayouts(json, null)*/
//                context.callBloodSugarApi(bind.tvBgResult.text.toString(),
//                    bind.tvGlucoseSum.text.toString(),
//                    bind.tvBgCount.text.toString())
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
        BleManager.getInstance().setBgResultListener(this)
        BleManager.getInstance().setRawBgDataCallback(this)

        if (BleManager.getInstance().deviceType == DeviceType.TYPE_VISION) {
            initTestPaper()
        } else {
            bind.llSelectPaperCodeContainer.setVisibility(View.GONE)
        }

        bind.btMeasureBg.setOnClickListener(View.OnClickListener {
            if (bind.btMeasureBg.getText().equals(mContext.getString(R.string.start_measure))) {
                resetValue()
                //先校准   校准成功再写入指令开始血糖采集
                adjustCount = 0
                BleManager.getInstance().startMeasure(MeasureType.TYPE_BG, this)
                bind.btMeasureBg.setEnabled(false)
                handler.sendEmptyMessageDelayed(
                    MSG_ADJUST_TIMEOUT,
                    (1000 * 10).toLong()
                )
            } else {
                bind.btMeasureBg.setText(mContext.getString(R.string.start_measure))
                resetValue()
                BleManager.getInstance().stopMeasure(MeasureType.TYPE_BG, this)
            }
        })
    }

    private fun initTestPaper() {
        val manufacturers = BleManager.getInstance().testPaperManufacturer
        val adapterManufacturer = ArrayAdapter(
            mContext,
            android.R.layout.simple_spinner_dropdown_item,
            getManufacturerList(manufacturers)
        )
        bind.spinTestPaperManufacturer.adapter = adapterManufacturer
        bind.spinTestPaperManufacturer.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View,
                position: Int,
                id: Long
            ) {
                mManufacturer = manufacturers[position]
                mTestPaperCodes =
                    BleManager.getInstance().getTestPaperCodesByManufacturer(mManufacturer)
                val adapterTestPaper: ArrayAdapter<String> = ArrayAdapter<String>(
                    mContext,
                    android.R.layout.simple_spinner_dropdown_item,
                    listOf(*mTestPaperCodes)
                )
                bind.spinTestPaperCode.adapter = adapterTestPaper
                if (TestPaper.Manufacturer.YI_CHENG == mManufacturer) {
                    //Default value select TestPaperCode.C20.
                    bind.spinTestPaperCode.setSelection(
                        TestPaper.Code.indexOf(
                            mTestPaperCodes, TestPaper.Code.C20
                        )
                    )
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        bind.spinTestPaperCode.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View,
                position: Int,
                id: Long
            ) {
                BleManager.getInstance().setTestPaper(
                    mManufacturer,
                    mTestPaperCodes[position]
                )
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        bind.spinTestPaperManufacturer.setSelection(TestPaper.Manufacturer.indexOf(TestPaper.Manufacturer.YI_CHENG))
    }

    private fun getManufacturerList(array: Array<String>): List<String> {
        val list: MutableList<String> = ArrayList()
        for (name in array) {
            when (name) {
                TestPaper.Manufacturer.HMD -> list.add(mContext.getString(R.string.manufacturer_hmd))
                TestPaper.Manufacturer.BENE_CHECK -> list.add(mContext.getString(R.string.manufacturer_bene_check))
                TestPaper.Manufacturer.YI_CHENG -> list.add(mContext.getString(R.string.manufacturer_yi_cheng))
            }
        }
        return list
    }

    private fun resetValue() {
        bind.tvBgResult.text = "--"
        bind.tvGlucoseSum.text = "--"
        bind.tvBgCount.text = "--"
        bind.tvBgStatus.text = mContext.getString(R.string.waiting_for_calibration)
    }

    override fun onBgEvent(bgEvent: BgEvent?) {
        handler.removeMessages(MSG_ADJUST_TIMEOUT)
        when (bgEvent) {
            BgEvent.BG_EVENT_CALIBRATION_FAILED -> handler.sendEmptyMessage(MSG_ADJUST_FAILED)
            BgEvent.BG_EVENT_WAIT_PAGER_INSERT ->                 //等待插入试纸
                handler.sendEmptyMessage(MSG_WAIT_INSERT)

            BgEvent.BG_EVENT_WAIT_DRIP_BLOOD ->                 //等待滴入血液
                handler.sendEmptyMessage(MSG_WAIT_DRIP)

            BgEvent.BG_EVENT_BLOOD_SAMPLE_DETECTING ->                 //已采集到血液
                handler.sendEmptyMessage(MSG_DRIP_BLOOD)

            BgEvent.BG_EVENT_MEASURE_END -> {}
            BgEvent.BG_EVENT_PAPER_USED -> handler.sendEmptyMessage(MSG_PAPER_USED)
            else -> {

            }
        }
    }

    override fun onBgResult(bg: Double) {

        //已获取血糖结果
        val message =
            handler.obtainMessage(MSG_BG_MEASURE_OVER)
        val bundle = Bundle()
        bundle.putDouble(BUNDLE_BG_RESULT, bg)
        message.data = bundle
        handler.sendMessage(message)
    }

    override fun handleMessage(msg: Message): Boolean {
        if (bind == null) {
            return false
        }
        bind.btMeasureBg.isEnabled = true
        bind.btMeasureBg.text = mContext.getString(R.string.end_measure)
        when (msg.what) {
            MSG_ADJUST_FAILED -> {
                bind.tvBgResult.text = mContext.getString(R.string.calibration_failed)
                bind.btMeasureBg.text = mContext.getString(R.string.start_measure)
                bind.tvBgStatus.text = mContext.getString(R.string.calibration_failed)
                return true
            }

            MSG_WAIT_INSERT -> {
                bind.tvBgStatus.text = mContext.getString(R.string.wait_insert_strip)
                bind.btMeasureBg.text = mContext.getString(R.string.start_measure)
                return true
            }

            MSG_WAIT_DRIP -> {
                bind.tvBgStatus.text = mContext.getString(R.string.waiting_blood)
                return true
            }

            MSG_DRIP_BLOOD -> {
                bind.tvBgStatus.text = mContext.getString(R.string.wait_calculation)
                return true
            }

            MSG_BG_MEASURE_OVER -> {
                val bundle: Bundle = msg.data
                bind.tvBgStatus.text = mContext.getString(R.string.blood_sugar_test_over)
                bind.tvBgResult.text =
                    bundle.getDouble(BUNDLE_BG_RESULT).toString() + "mmol/L"


                bind.btMeasureBg.text = mContext.getString(R.string.start_measure)
                return true
            }

            MSG_PAPER_USED -> {
                bind.tvBgStatus.text = mContext.getString(R.string.test_strip_used)
                return true
            }

            MSG_PAPER_OUT -> {
                bind.tvBgStatus.text = mContext.getString(R.string.test_strip_is_pulled)
                bind.btMeasureBg.text = mContext.getString(R.string.start_measure)
                return true
            }

            MSG_ADJUST_TIMEOUT -> {
                bind.btMeasureBg.text = mContext.getString(R.string.start_measure)
                return true
            }
        }

        return false
    }

    override fun onWriteSuccess() {
        Log.e("BGFragment", "onWriteSuccess: ")
    }

    override fun onWriteFailed() {
        Log.e("BGFragment", "onWriteFailed: ")
    }

    override fun onBgRawData(glucoseSum: Int, bgCount: Int, result: Double) {
        handler.post {
            if (bind != null) {
                bind.tvGlucoseSum.text = "$glucoseSum"
                bind.tvBgCount.text = "$bgCount"

                val json =
                    "{\"sugar_value\":\"" + bind.tvBgResult.text.toString() + "\"," +
                            "\"glucose_sum\":\"" + bind.tvGlucoseSum.text.toString() + "\"," +
                            "\"bg_count\":\"" + bind.tvBgCount.text.toString() + "\"" + "}"
                Log.e("json", json)
//                mContext.showLayouts(json, null)
            }
        }
    }
}