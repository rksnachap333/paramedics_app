package com.cloud.paramedics.iotdevices.ecg

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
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
import android.widget.AdapterView
import androidx.appcompat.app.AlertDialog
import com.cloud.paramedics.R
import com.cloud.paramedics.databinding.DialogEcgBinding
import com.cloud.paramedics.iotdevices.stethoscope.StethoscopeDialog
import com.cloud.paramedics.main.MainActivity
import com.cloud.paramedics.utils.AppUtils
import com.cloud.paramedics.utils.TimeUtils
import com.cloud.paramedics.video.VideoCallActivity
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.kl.vision_ecg.ISmctAlgoCallback
import com.kl.vision_ecg.SmctConstant
import com.mintti.visionsdk.ble.BleManager
import com.mintti.visionsdk.ble.bean.MeasureType
import com.mintti.visionsdk.ble.callback.IBleWriteResponse
import com.mintti.visionsdk.ble.callback.IEcgResultListener
import okhttp3.RequestBody
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException
import java.util.Date

object ECGDialog : IBleWriteResponse, IEcgResultListener,
    ISmctAlgoCallback {

    lateinit var alertDialog: AlertDialog
    lateinit var bind: DialogEcgBinding
//    lateinit var mContext: VideoCallActivity
    lateinit var mContext: MainActivity
    private var ecgFile: File? = null
    private var fosEcg: FileOutputStream? = null
    private var dataOutputStream: BufferedOutputStream? = null
    private val handler = Handler(Looper.getMainLooper())

    var intArray = arrayListOf<Int>() // Raw integer values
    val samplingRate = 250 // Sampling rate in Hz
    val scalingFactor = 0.01 // Scaling factor for voltage (1 unit = 0.01 mV)
    var time: Pair<List<Double>, List<Double>>? = null
    lateinit var fileRequestBody: RequestBody
    fun showECGDialog(context: VideoCallActivity) {


        val displayRectangle = Rect()
        val window: Window = context.window
//        mContext = context
        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        bind = DialogEcgBinding.inflate(inflater)
        dialogBuilder.setView(bind.root)

        alertDialog = dialogBuilder.create()


        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDialog.window!!.setLayout(
            (displayRectangle.width() * 0.7f).toInt(),
            (displayRectangle.height() * 0.8f).toInt()
        )

        //   alertDialog.setCancelable(false)

        bind.gainSpinner.setOnItemSelectedListener(object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View,
                position: Int,
                id: Long
            ) {
                when (position) {
                    0 -> {
                        bind.ecgView.gain = 1f
                    }

                    1 -> {
                        bind.ecgView.gain = 2f
                    }

                    else -> {
                        bind.ecgView.gain = 5f
                    }
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        })

        when (bind.ecgView.gain) {
            1f -> {
                bind.gainSpinner.setSelection(0)
            }

            2f -> {
                bind.gainSpinner.setSelection(1)
            }

            else -> {
                bind.gainSpinner.setSelection(2)
            }
        }

        if (BleManager.getInstance().isConnected) {
            bind.ecgView.setSampleRate(BleManager.getInstance().sampleRate)
        }


        bind.btMeasureEcg.setOnClickListener(View.OnClickListener {
            if (bind.btMeasureEcg.text.equals(mContext.getString(R.string.start_measure))) {
                startMeasure()
            } else {
                stopMeasure()
            }
        })

        bind.submit.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                alertDialog.dismiss()

                context.callEcgApi(
                    bind.tvAvgHrValue.text.toString(), bind.tvRrMaxValue.text.toString(),
                    bind.tvRrMinValue.text.toString(), bind.tvRespValue.text.toString(),
                    bind.tvHrvValue.text.toString(), ecgFile!!, fileRequestBody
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
    fun showECGDialog(context: MainActivity) {


        val displayRectangle = Rect()
        val window: Window = context.window
        mContext = context
        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        bind = DialogEcgBinding.inflate(inflater)
        dialogBuilder.setView(bind.root)

        alertDialog = dialogBuilder.create()


        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDialog.window!!.setLayout(
            (displayRectangle.width() * 0.7f).toInt(),
            (displayRectangle.height() * 0.8f).toInt()
        )

        //   alertDialog.setCancelable(false)

        bind.gainSpinner.setOnItemSelectedListener(object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View,
                position: Int,
                id: Long
            ) {
                when (position) {
                    0 -> {
                        bind.ecgView.gain = 1f
                    }

                    1 -> {
                        bind.ecgView.gain = 2f
                    }

                    else -> {
                        bind.ecgView.gain = 5f
                    }
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        })

        when (bind.ecgView.gain) {
            1f -> {
                bind.gainSpinner.setSelection(0)
            }

            2f -> {
                bind.gainSpinner.setSelection(1)
            }

            else -> {
                bind.gainSpinner.setSelection(2)
            }
        }

        if (BleManager.getInstance().isConnected) {
            bind.ecgView.setSampleRate(BleManager.getInstance().sampleRate)
        }


        bind.btMeasureEcg.setOnClickListener(View.OnClickListener {
            if (bind.btMeasureEcg.text.equals(mContext.getString(R.string.start_measure))) {
                startMeasure()
            } else {
                stopMeasure()
            }
        })

        bind.submit.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                alertDialog.dismiss()

//                context.callEcgApi(
//                    bind.tvAvgHrValue.text.toString(), bind.tvRrMaxValue.text.toString(),
//                    bind.tvRrMinValue.text.toString(), bind.tvRespValue.text.toString(),
//                    bind.tvHrvValue.text.toString(), ecgFile!!, fileRequestBody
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

    private fun startMeasure() {
        BleManager.getInstance().setEcgResultListener(null)
        BleManager.getInstance().setEcgResultListener(this)
//        ecgFile = createFile(System.currentTimeMillis().toString() + "_ecg_handle.ecg")
        ecgFile = createFile(System.currentTimeMillis().toString() + "_ecg_handle.csv")
        fosEcg = createFos(ecgFile)
        dataOutputStream = BufferedOutputStream(fosEcg)
        resetResult()
        BleManager.getInstance().startMeasure(MeasureType.TYPE_ECG, this)
        bind.btMeasureEcg.text = mContext.getString(R.string.end_measure)
    }

    private fun stopMeasure() {
        BleManager.getInstance().stopMeasure(MeasureType.TYPE_ECG, this)
        bind.tvEcgDuration.text = "00:00"
        bind.btMeasureEcg.text = mContext.getString(R.string.start_measure)
        handler.postDelayed({ bind.ecgView.clearDatas() }, 500)

        time = convertIntArrayToECG(intArray, samplingRate, scalingFactor)
        var bitmap = createEcgGraph()

        fileRequestBody = AppUtils.bitmapToRequestBody(bitmap)

        println("Time (ms): $time")
        // println("Voltage (mV): $voltage")
    }

    override fun onWriteSuccess() {
        Log.e("ECGFragment", "onWriteSuccess: ECG")
    }

    override fun onWriteFailed() {
        Log.e("ECGFragment", "onWriteFailed: ECG")
    }

    override fun onDrawWave(wave: Int) {
        if (bind != null) {
            bind.ecgView.addPoint(wave)
            if (dataOutputStream != null) {
                try {
                    //    dataOutputStream!!.write(ArrayUtils.int2ByteArray(wave))
                    //    dataOutputStream!!.write(wave)
                    intArray.add(wave)
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }
    }

    override fun onHeartRate(heartRate: Int) {
        handler.post(Runnable {
            if (bind == null) {
                return@Runnable
            }
            bind.tvAvgHrValue.text = heartRate.toString() + "BPM"
        })
    }

    override fun onRespiratoryRate(respiratoryRate: Int) {
        handler.post(Runnable {
            if (bind == null) {
                return@Runnable
            }
            bind.tvRespValue.text = respiratoryRate.toString() + "BPM"
        })
    }

    override fun onEcgResult(rrMax: Int, rrMin: Int, hrv: Int) {
        handler.post(Runnable {
            if (bind == null) {
                return@Runnable
            }
            bind.tvRrMaxValue.text = rrMax.toString() + "ms"
            bind.tvRrMinValue.text = rrMin.toString() + "ms"
            bind.tvHrvValue.text = hrv.toString() + "ms"

            val json =
                "{\"average_heart_rate\":\"" + bind.tvAvgHrValue.text.toString() + "\"," +
                        "\"rr_max\":\"" + bind.tvRrMaxValue.text.toString() + "\"," +
                        "\"rr_min\":\"" + bind.tvRrMinValue.text.toString() + "\"," +
                        "\"br\":\"" + bind.tvRespValue.text.toString() + "\"," +
                        "\"hrv\":\"" + bind.tvHrvValue.text.toString() + "\"" +
                        "}"
            Log.e("json", json)
//            mContext.showLayouts(json, ecgFile)
        })
    }

    override fun onEcgDuration(duration: Int, isEnd: Boolean) {
        handler.post(Runnable {
            if (bind == null) {
                return@Runnable
            }
            bind.tvEcgDuration.text = TimeUtils.formatDuration(duration.toLong())
        })
    }

    override fun algoData(key: Int, value: Int) {
        handler.post {
            when (key) {
                SmctConstant.KEY_ALGO_HEART_RATE.toInt() ->
                    bind.tvAvgHrValue.text = "$value bpm"

                SmctConstant.KEY_ALGO_ARRHYTHMIA.toInt() -> Log.e(
                    "ECGFragment",
                    " 心律失常 = $value"
                )

                SmctConstant.KEY_ALGO_RESP_RATE.toInt() ->
                    bind.tvRespValue.text = value.toString() + "bpm"
            }
        }
    }

    override fun algoData(p0: Int, p1: Int, p2: Int) {

    }

    private fun createFile(fileName: String?): File? {
        try {
            val date = Date(System.currentTimeMillis())
            val fileDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    .toURI()
            )
            for (file in fileDir.listFiles()) {
                if (file.name.endsWith(fileName!!)) {
                    file.delete()
                }
            }
            val file = File(fileDir, fileName)
            if (file.exists()) {
                file.delete()
            }
            file.createNewFile()
            return file
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return null
    }

    private fun createFos(file: File?): FileOutputStream? {
        try {
            return FileOutputStream(file)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        }
        return null
    }

    private fun resetResult() {
        bind.tvRrMaxValue.text = "-- ms"
        bind.tvRrMinValue.text = "-- ms"
        bind.tvHrvValue.text = "-- ms"
        bind.tvAvgHrValue.text = "-- ms"
        bind.tvRespValue.text = "-- ms"
    }

    fun convertIntArrayToECG(
        intArray: ArrayList<Int>,
        samplingRate: Int,
        scalingFactor: Double
    ): Pair<List<Double>, List<Double>> {
        val time = mutableListOf<Double>()    // To store time values
        val voltage = mutableListOf<Double>() // To store voltage values

        val timeInterval = 1000.0 / samplingRate // Time interval in milliseconds

        for (i in intArray.indices) {
            time.add(i * timeInterval) // Calculate time point
            voltage.add(intArray[i] * scalingFactor) // Convert integer to voltage
        }

        return Pair(time, voltage) // Return time and voltage as a pair
    }


    fun createEcgGraph(): Bitmap {
        val lineChart = LineChart(mContext)
        var timeDouble: List<Double> = time!!.first
        var voltageDouble: List<Double> = time!!.second

        val entries = ArrayList<Entry>()
        var count = 0
        for (i in timeDouble) {
            entries.add(Entry(i.toFloat(), voltageDouble[count].toFloat()))
            count += 1
        }

        // val entries = ecgValues.mapIndexed { index, value -> Entry(index.toFloat(), value) }
        val dataSet = LineDataSet(entries, "ECG Signal")
        dataSet.setDrawCircles(false) // Disable points
        dataSet.color = Color.RED
        dataSet.lineWidth = 2f

        val lineData = LineData(dataSet)
        lineChart.data = lineData
        lineChart.layout(0, 0, 1000, 500) // Set layout size
        lineChart.invalidate() // Refresh chart

        // Render the chart into a bitmap
        val bitmap = Bitmap.createBitmap(1000, 500, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        lineChart.draw(canvas)
        return bitmap
    }


}