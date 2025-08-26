package com.cloud.paramedics.main

import android.Manifest
import android.app.Activity
import android.app.PictureInPictureParams
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Point
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.util.Rational
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import com.clj.fastble.BleManager
import com.cloud.paramedics.R
import com.cloud.paramedics.databinding.ActivityMainBinding
import com.cloud.paramedics.devices.DevicesItemAdapter
import com.cloud.paramedics.devices.DevicesListModel
import com.cloud.paramedics.devices.UpdateVitalResponse
import com.cloud.paramedics.iotdevices.bloodglucose.BloodGlucoseDialog
import com.cloud.paramedics.iotdevices.bp.BloodPressureDialog
import com.cloud.paramedics.iotdevices.ecg.ECGDialog
import com.cloud.paramedics.iotdevices.mircroscope.BitmapVideoCapturer
import com.cloud.paramedics.iotdevices.mircroscope.MicroscopeDialog
import com.cloud.paramedics.iotdevices.spo2.SpO2Dialog
import com.cloud.paramedics.iotdevices.stethoscope.BluetoothDevicesList
import com.cloud.paramedics.iotdevices.stethoscope.StethoscopeDialog
import com.cloud.paramedics.iotdevices.temperature.MinttiBluetoothDevicesList
import com.cloud.paramedics.iotdevices.temperature.TemperatureDialog
import com.cloud.paramedics.iotdevices.weightscale.IWeightScaleListener
import com.cloud.paramedics.iotdevices.weightscale.WeightDeviceListDialog
import com.cloud.paramedics.login.LoginActivity
import com.cloud.paramedics.utils.AppUtils
import com.cloud.paramedics.utils.Constants
import com.cloud.paramedics.utils.CustomProgressDialog
import com.cloud.paramedics.utils.CustomTextView
import com.cloud.paramedics.utils.PaginationScrollListener
import com.cloud.paramedics.utils.PermissionHelper
import com.cloud.paramedics.utils.SessionHandler
import com.cloud.paramedics.utils.SocketHandler
import com.cloud.paramedics.utils.SocketHandler.mSocket
import com.cloud.paramedics.video.VideoCallActivity
import com.cloud.paramedics.webservice.RetrofitClient
import com.google.gson.Gson
import com.jiangdg.ausbc.IDermaScopeFrameListener
import com.jiangdg.ausbc.MultiCameraClient.Companion.lis
import com.kl.minttisdk.ble.callback.IBleConnectStatusListener
import com.mintti.visionsdk.ble.callback.IBleConnectionListener
import com.opentok.android.Publisher
import com.sdk.alveoairsdk.PDFReport
import com.sdk.alveoairsdk.StartSpirometryTest
import com.sdk.alveoairsdk.interfaces.SpirometryCallback
import com.sdk.alveoairsdk.models.RequestModel
import com.sdk.alveoairsdk.utils.AppConstants
import io.socket.client.Socket
import io.socket.emitter.Emitter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import pub.devrel.easypermissions.AfterPermissionGranted
import pub.devrel.easypermissions.EasyPermissions
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.nio.ByteBuffer
import java.util.TreeMap
import java.util.UUID

/**
 * MainActivity hosts the appointment list UI, handles search, filtering,
 * pagination, permission checks, file uploads, and invokes video calls and spirometry tests.
 */
class MainActivity : AppCompatActivity(), AppointmentAdapter.CheckPermission, SpirometryCallback,
    IWeightScaleListener, IDermaScopeFrameListener {

    private var endCallMap: HashMap<String, String> = HashMap()
    lateinit var binding: ActivityMainBinding
    private lateinit var adapter: AppointmentAdapter
    var type: String = "scheduled"

    var isLastPage: Boolean = false
    var isLoading: Boolean = false
    var currentPage = 10
    var totalPage = 0
    var page = 1

    private val READ_EXTERNAL_STORAGE_REQUEST_CODE = 123
    val permissionHelper = PermissionHelper(this)
    private lateinit var getContent: ActivityResultLauncher<Intent>
    private lateinit var file: File
    var imageType: Int = 0
    lateinit var fileRequestBody: RequestBody
    var fileNameStr = ""

    private var reqDocName = ""
    private var reqAppId = ""
    lateinit var mSocket: Socket
    var key = ""

    var isStopped = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        uiInit()
        initLauncher()
        com.kl.minttisdk.ble.BleManager.getInstance().addConnectionListener(lis)
        com.mintti.visionsdk.ble.BleManager.getInstance().addConnectionListener(minttiLis)
    }

    fun openDialog() {
        Log.e("onConnectSuccess", "onConnectSuccess")

        runOnUiThread {
            binding.layoutRipplepulse.visibility = View.GONE
            binding.layoutRipplepulse.stopRippleAnimation()
            binding.layoutRipplepulse.visibility = View.GONE
            binding.loaderImage.visibility = View.GONE

            when (position + 1) {
                2 -> {
                    key = Constants.TEMPERATURE
                    TemperatureDialog.showTemperatureDialog(this@MainActivity)
                }

                3 -> {
                    key = Constants.BLOOD_PRESSURE
                    BloodPressureDialog.showBPDialog(this@MainActivity)
                }

                4 -> {

                }

                5 -> {
                    key = Constants.BLOOD_GLUCOSE
                    BloodGlucoseDialog.showBGDialog(this@MainActivity)
                }

                6 -> {
                    key = Constants.BLOOD_OXYGEN
                    SpO2Dialog.showSpO2Dialog(this@MainActivity)
                }

                7 -> {
                    key = Constants.ECG.lowercase()
                    ECGDialog.showECGDialog(this@MainActivity)
                }

                8 -> {

                }
            }
        }
    }

    var minttiLis: IBleConnectionListener = object : IBleConnectionListener {
        override fun onConnectSuccess(s: String) {
            openDialog()
            Log.e("IBleConnectionListener", "onConnectSuccess" +s)
        }

        override fun onConnectFailed(s: String) {
            Log.e("IBleConnectionListener", "onConnectFailed")
        }

        override fun onDisconnected(s: String, b: Boolean) {
            Log.e("IBleConnectionListener", "onDisConnected")
        }
    }

    val lis: IBleConnectStatusListener = object : IBleConnectStatusListener {
        override fun onConnectFail(p0: String?, p1: Int) {
            Log.e("IBleConnectionListener", "fail")
        }

        override fun onConnectSuccess(p0: String?) {
            key = Constants.STETHOSCOPE
            StethoscopeDialog.showStethoscopeDialog(this@MainActivity)
        }

        override fun onUpdateParamsSuccess() {
            Log.e("onUpdateParamsSuccess", "onUpdateParamsSuccess")
        }

        override fun onUpdateParamsFail() {
            Log.e("onUpdateParamsFail", "onUpdateParamsFail")
        }

        override fun onDisConnected(p0: String?, p1: Boolean, p2: Int) {
            Log.e("onDisConnected", "onDisConnected")
        }

    }

    private fun uiInit() {
        val layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        binding.appointmentRecycler.layoutManager = layoutManager

        adapter = AppointmentAdapter(this@MainActivity, this@MainActivity)
        binding.appointmentRecycler.adapter = adapter

        binding.ivSearch.setOnClickListener {
            binding.search.visibility = View.VISIBLE
            binding.ivClose.visibility = View.VISIBLE
            binding.ivSearch.visibility = View.GONE
        }

        binding.ivClose.setOnClickListener {
            binding.search.visibility = View.GONE
            binding.ivClose.visibility = View.GONE
            binding.ivSearch.visibility = View.VISIBLE
        }

        binding.scheduled.setOnClickListener {
            type = "scheduled"
            adapter.itemData.clear()
            adapter.itemDataFiltered.clear()
            setSelectedColor(binding.scheduled, binding.tvScheduled)
            setUnSelectedColor(binding.completed, binding.tvCompleted)
            callAppointmentList(2)
        }

        binding.completed.setOnClickListener {
            type = "completed"
            adapter.itemData.clear()
            adapter.itemDataFiltered.clear()
            setSelectedColor(binding.completed, binding.tvCompleted)
            setUnSelectedColor(binding.scheduled, binding.tvScheduled)

            callAppointmentList(2)
        }

        binding.search.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter.filter(s)
            }
        })

        binding.appointmentRecycler.addOnScrollListener(object :
            PaginationScrollListener(layoutManager) {
            override fun isLastPage(): Boolean {
                return isLastPage
            }

            override fun isLoading(): Boolean {
                return isLoading
            }

            override fun loadMoreItems() {
                isLoading = true
                if (currentPage < totalPage) {
                    currentPage += 10
                    page += 1
                    callAppointmentListApi(1)
                }
            }
        })
        binding.ivMenu.setOnClickListener {
            binding.menuLayout.visibility = View.VISIBLE
        }
        binding.menuLayout.setOnClickListener {
            binding.menuLayout.visibility = View.GONE
        }
        binding.logout.setOnClickListener {
            Constants.TOKEN = null
            val hospitalName = SessionHandler.get(this@MainActivity, Constants.HOSPITAL_NAME)
            SessionHandler.removeAll(this@MainActivity)
            SessionHandler.save(this@MainActivity, Constants.HOSPITAL_NAME, hospitalName)
            startActivity(
                Intent(this@MainActivity, LoginActivity::class.java)
                    .putExtra(Constants.SESSION_DOMAIN, Constants.DOMAIN_NAME)
            )
            finish()
        }

        setupTestingDeviceAdapter()
    }

    private fun setupTestingDeviceAdapter() {
        callAdapter()
    }

    private fun callAdapter() {

        val layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        binding.deviceRecycler.layoutManager = layoutManager

//        adapter = AppointmentAdapter(this@MainActivity, this@MainActivity)
//        binding.appointmentRecycler.adapter = adapter


        binding.menuLayout.visibility = View.VISIBLE
        val adapter = DevicesItemAdapter(this@MainActivity, getDeviceList())
        binding.deviceRecycler.adapter = adapter
    }

    private fun getDeviceList(): ArrayList<DevicesListModel> {
        val list = ArrayList<DevicesListModel>()
        list.add(
            DevicesListModel(
                "1",
                R.drawable.ic_stethoscope_white,
                getString(R.string.stethoscope)
            )
        )
        list.add(
            DevicesListModel(
                "2",
                R.drawable.ic_thermometer_white,
                getString(R.string.temperature)
            )
        )
        list.add(DevicesListModel("3", R.drawable.ic_bp, getString(R.string.bp)))
        // list.add(DevicesListModel("4", R.drawable.ic_height_white, getString(R.string.height)))
        list.add(DevicesListModel("4", R.drawable.ic_weight_white, getString(R.string.weight)))
        list.add(
            DevicesListModel(
                "5",
                R.drawable.ic_sugar_blood_level,
                getString(R.string.blood_sugar)
            )
        )
        //SPO2
        list.add(
            DevicesListModel(
                "6",
                R.drawable.ic_oximeter,
                getString(R.string.blood_oxygen_saturation)
            )
        )
        list.add(
            DevicesListModel(
                "7",
                R.drawable.ic_ecg,
                getString(R.string.ecg)
            )
        )

        list.add(
            DevicesListModel(
                "8",
                R.drawable.ic_spirometer_white,
                getString(R.string.spirometer)
            )
        )

        list.add(
            DevicesListModel(
                "9",
                R.drawable.ic_dermascope,
                getString(R.string.dermascope)
            )
        )

        list.add(
            DevicesListModel(
                "10",
                R.drawable.ic_autoscope,
                getString(R.string.autoscope)
            )
        )

        return list
    }

    var position = 0

    fun openDeviceDialog(position: Int, name: String) {
        this.position = position
        binding.menuLayout.visibility = View.GONE

        binding.deviceLayout.visibility - View.GONE

        var imageId = 0
        when (position + 1) {
            1 -> {
                imageId = R.drawable.ic_stethoscope_white
                binding.loaderImage.setBackgroundResource(R.drawable.ic_stethoscope)

                BluetoothDevicesList.scanDeviceList(this)
            }

            2 -> {
                imageId = R.drawable.ic_thermometer_white
                binding.loaderImage.setBackgroundResource(R.drawable.ic_thermometer)

                MinttiBluetoothDevicesList.scanDeviceList(this)
            }

            3 -> {
                imageId = R.drawable.ic_bp
                binding.loaderImage.setBackgroundResource(R.drawable.ic_hypertension)
                MinttiBluetoothDevicesList.scanDeviceList(this)
            }


            4 -> {
                imageId = R.drawable.ic_weight_white
                binding.loaderImage.setBackgroundResource(R.drawable.ic_weight)

                WeightDeviceListDialog.showWeightDevicesDialog(this)
            }

            5 -> {
                imageId = R.drawable.ic_sugar_blood_level
                binding.loaderImage.setBackgroundResource(R.drawable.ic_blood_sugar)
                MinttiBluetoothDevicesList.scanDeviceList(this)
            }

            6 -> {
                imageId = R.drawable.ic_oximeter
                binding.loaderImage.setBackgroundResource(R.drawable.ic_blood_oxygen)
                MinttiBluetoothDevicesList.scanDeviceList(this)
            }

            7 -> {
                imageId = R.drawable.ic_ecg
                binding.loaderImage.setBackgroundResource(R.drawable.ic_ecg_bg)
                MinttiBluetoothDevicesList.scanDeviceList(this)
            }

            8 -> {

                imageId = R.drawable.ic_spirometer_white
                binding.loaderImage.setBackgroundResource(R.drawable.ic_spirometer)
                callSpirometerClass()

            }

            9 -> {
                key = Constants.DERMASCOPE
                imageId = R.drawable.ic_dermascope
                binding.loaderImage.setBackgroundResource(R.drawable.ic_dermascope_bg)
//                MicroscopeDialog.openMicroscope(this, binding.microScope, mSession)
                MicroscopeDialog.openMicroscope(this, binding.microScope, null)
//                binding.remoteVideo.visibility = View.VISIBLE
                binding.microScope.visibility = View.VISIBLE
                binding.llConnectDoctor.visibility = View.VISIBLE
                isStopped = false

                dummyVideo()

            }

            10 -> {
                key = Constants.AUTOSCOPE
                imageId = R.drawable.ic_autoscope
                binding.loaderImage.setBackgroundResource(R.drawable.ic_autoscope_bg)
                MicroscopeDialog.openAutoScope(this, binding.microScope)

//                binding.remoteVideo.visibility = View.VISIBLE
                binding.microScope.visibility = View.VISIBLE
                binding.llConnectDoctor.visibility = View.VISIBLE
                isStopped = false

               dummyVideo()
            }
        }

        //binding.loaderImage.setImageResource(R.drawable.ic_height)


    }

    var handler: Handler? = null
    var updateTextTask: Runnable? = null


    private fun dummyVideo() {
//        emitDevice()
        customCapturer = BitmapVideoCapturer()
        dermaScopePublisher = Publisher.Builder(this)
            .capturer(customCapturer)
            .audioTrack(false)
            .build()
//        mSession!!.publish(dermaScopePublisher)


        val numbers: IntArray = intArrayOf(
            R.drawable.ic_autoscope, R.drawable.ic_dermascope,
            R.drawable.ic_spirometer, R.drawable.ic_blood_oxygen, R.drawable.ic_video_unmute
        )

        handler = Handler(Looper.getMainLooper())

        updateTextTask = object : Runnable {
            override fun run() {
                val i = (0..4).random()
                Log.e("handler", "handler_$i")
                val myBitmap = BitmapFactory.decodeResource(
                    resources,
                    numbers[i]
                )
                customCapturer!!.onBitmapReceived(myBitmap)
                handler!!.postDelayed(this, 200)
            }
        }

        handler!!.post(updateTextTask!!)
    }

    var isPipMode = false
    private fun callSpirometerClass() {
        Constants.SPIRO = true
        Constants.SPIRO_DOCTORNAME = "DR RKS"
        val d = windowManager
            .defaultDisplay
        val p = Point()
        d.getSize(p)
        val width = p.x
        val height = p.y

        //  val ratio = Rational(width, height)
        val ratio = Rational(60, 60)
        val pip_Builder = PictureInPictureParams.Builder()
        pip_Builder.setAspectRatio(ratio).build()
        isPipMode = true
        enterPictureInPictureMode(pip_Builder.build())
    }

    private fun setSelectedColor(cardView: CardView, textView: CustomTextView) {
        cardView.setCardBackgroundColor(getColor(R.color.colorAccent))
        textView.setTextColor(getColor(R.color.colorWhite))
    }

    private fun setUnSelectedColor(cardView: CardView, textView: CustomTextView) {
        cardView.setCardBackgroundColor(getColor(R.color.colorWhite))
        textView.setTextColor(getColor(R.color.colorGray))
    }

    override fun onResume() {
        super.onResume()
        if (!Constants.SPIRO) {
            adapter.itemDataFiltered.clear()
            adapter.itemData.clear()
            callAppointmentList(1)
        } else {
            callSpirometer()
        }

    }

    private fun callSpirometer() {
        SocketHandler.setSocket()
        SocketHandler.establishConnection()
        mSocket = SocketHandler.getSocket()

        mSocket.on(Socket.EVENT_CONNECT, onConnect)
            .on("CC_appointment_vitals", vitalListener)
            .on(Socket.EVENT_DISCONNECT, onDisconnect)

        StartSpirometryTest.setPlatform(StartSpirometryTest.ALL_OFFLINE)
        StartSpirometryTest.initiateSDK(this@MainActivity)

        StartSpirometryTest().setCallback(this@MainActivity)

        Constants.SPIRO = false

        val requestModel = RequestModel()
        requestModel.basicHeight = "180" //* CM
        requestModel.basicWeight = "88" // * KG
        requestModel.providerName = Constants.SPIRO_DOCTORNAME //doctor name if any

        requestModel.firstName = SessionHandler.get(this@MainActivity, "patientName")
            .toString() //patient name
        requestModel.gender = "MALE"
//                requestModel.setRaceTypeName("AFRICAN_AMERICAN");
        //                requestModel.setRaceTypeName("AFRICAN_AMERICAN");
        requestModel.dob = "1993-11-25"
        requestModel.age = "25" //*
        requestModel.raceTypeName = "CAUCASIAN" //*
        requestModel.operatorPhoneNumber = Constants.SPIRO_OPERATOR_PHONE
        requestModel.initiateTestId = "505"
        requestModel.externalPatientId = Constants.SPIRO_PATIENTID // your System patient ID


        StartSpirometryTest.setAddPatientSDKModelForSanjivani(Gson().toJson(requestModel))

        StartSpirometryTest().startStandard(
            this@MainActivity,  // replace your context
            AppConstants.CLIENT_ID,  //Clinet ID from alveoFit assign to you
            AppConstants.SERVER_KEY,  //Secret Key ID from alveoFit assign to you
            1,  //account ID of you clintID
            UUID.randomUUID().toString(),
            SessionHandler.get(this@MainActivity, "patientName")
                .toString(),  // Display Name
            "MALE",  // Gender
            40,  // Age *
            "SOUTH_INDIAN",  // Race
            156f,  // Height
            67f,  // weight
            UUID.randomUUID().toString(),  // UUID for Report
            "POST"
        ) // Test type pre / Post

        StartSpirometryTest.setLatLon(
            "18.989",
            "71.876",
            this@MainActivity
        ) // Lat Long
    }

    fun callAppointmentList(i: Int) {
        currentPage = 10
        totalPage = 0
        page = 1
        if (AppUtils.isNetworkAvailable(this@MainActivity)) {
            adapter.itemDataFiltered.clear()
            adapter.itemData.clear()
            callAppointmentListApi(i)
        } else {
            AppUtils.showToast(
                this@MainActivity, getString(R.string.no_internet_connection)
            )
        }
    }

    private fun callAppointmentListApi(i: Int) {
//        CustomProgressDialog.showDialog(this)
//
//        val call = RetrofitClient.getApiClient().callAppointmentListApi(
//            SessionHandler.get(this@MainActivity, Constants.KIOSK_ID)!!, type, page.toString(),
//            "10"
//        )
//        call.enqueue(object : Callback<AppointmentListResponse> {
//            override fun onResponse(
//                call: Call<AppointmentListResponse>,
//                response: Response<AppointmentListResponse>
//            ) {
//                try {
//                    CustomProgressDialog.dismissDialog()
//                    if (response.isSuccessful) {
//                        if (response.code() == 200) {
//                            isLoading = false
//                            adapter.addData(response.body()!!.data.patientsList, i, type)
//                            totalPage = response.body()!!.data.totalRecords
//
//                            if (page == 1 && response.body()!!.data.patientsList.isEmpty()) {
//                                binding.appointmentRecycler.visibility = View.GONE
//                                binding.noDataFound.visibility = View.VISIBLE
//                            } else {
//                                binding.appointmentRecycler.visibility = View.VISIBLE
//                                binding.noDataFound.visibility = View.GONE
//                            }
//                        }
//                    } else {
//                        AppUtils.showToast(
//                            this@MainActivity,
//                            response.message()
//                        )
//                    }
//                } catch (e: Exception) {
//                    e.printStackTrace()
//                }
//            }
//
//            override fun onFailure(call: Call<AppointmentListResponse>, t: Throwable) {
//                Log.e("", "onFailure ${t.message}")
//                binding.appointmentRecycler.visibility = View.GONE
//                binding.noDataFound.visibility = View.VISIBLE
//                CustomProgressDialog.dismissDialog()
//            }
//        })

    }

    fun selectFile() {
        imageType = 1
        if (!permissionHelper.checkStoragePermission())
            permissionHelper.requestStoragePermission()
        else
            pickFile(imageType)
    }

    fun openCamera() {
        imageType = 2
        if (!permissionHelper.checkCameraPermission())
            permissionHelper.requestCameraPermission()
        else
            pickFile(imageType)
    }

    private fun pickFile(i: Int) {
        if (i == 1) {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "*/*"
            getContent.launch(intent)
        } else {
            val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            getContent.launch(cameraIntent)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            READ_EXTERNAL_STORAGE_REQUEST_CODE -> {
                if (permissionHelper.onRequestPermissionsResult(
                        requestCode,
                        permissions,
                        grantResults
                    )
                ) {
                    pickFile(imageType)
                }
            }

            RC_VIDEO_APP_PERM -> {
                EasyPermissions.onRequestPermissionsResult(
                    requestCode,
                    permissions,
                    grantResults,
                    this
                )
            }
        }
    }

    private fun initLauncher() {
        getContent = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    val data: Intent? = result.data

                    if (imageType == 1) {
                        val fileUri: Uri? = data?.data

                        try {
                            fileUri?.let { uri ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    val inputStream = contentResolver.openInputStream(uri)

                                    val fileName =
                                        AppUtils.getRealPathFromURI(this@MainActivity, uri)

                                    val lastSegmentPath = fileName.split("/")

                                    file = File(cacheDir, lastSegmentPath[lastSegmentPath.size - 1])
                                    fileNameStr = file.name
                                    inputStream?.use { input ->
                                        file.outputStream().buffered().use { output ->
                                            input.copyTo(output)
                                        }
                                    }
                                    fileRequestBody =
                                        file.asRequestBody("multipart/form-data".toMediaTypeOrNull())
                                    Log.e("TAG", "copied: ")

                                }
                            }

                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    } else {
                        val bitmap = result.data?.extras?.get("data") as Bitmap
                        fileRequestBody = AppUtils.bitmapToRequestBody(bitmap)
                        fileNameStr = "" + System.currentTimeMillis() + ".jpg"
                    }
                }
            }
    }

    fun callUpload(name: String, desc: String, alertDialog: AlertDialog, appointmentId: String) {
        CustomProgressDialog.showDialog(this)
        val title = name.toRequestBody("text/plain".toMediaTypeOrNull())
        val description = desc.toRequestBody("text/plain".toMediaTypeOrNull())
        val id = appointmentId.toRequestBody("text/plain".toMediaTypeOrNull())

        val filePart =
            MultipartBody.Part.createFormData("upload_image", fileNameStr, fileRequestBody)

        val call = RetrofitClient.getApiClient()
            .callAttachmentUploadApi(
                appointmentId, title, description, id, filePart
            )
        call.enqueue(object : Callback<UploadFileAttachmentResponse> {
            override fun onResponse(
                call: Call<UploadFileAttachmentResponse>,
                response: Response<UploadFileAttachmentResponse>
            ) {
                try {
                    CustomProgressDialog.dismissDialog()
                    alertDialog.dismiss()
                    if (response.isSuccessful) {
                        if (response.code() == 200) {
                            AppUtils.showToast(
                                this@MainActivity,
                                response.body()!!.message,
                            )
                        }
                    } else {
                        AppUtils.showToast(
                            this@MainActivity,
                            response.message()
                        )


                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun onFailure(call: Call<UploadFileAttachmentResponse>, t: Throwable) {
                Log.e("", "onFailure")
                alertDialog.dismiss()
                CustomProgressDialog.dismissDialog()
            }
        })
    }

    override fun checkPermission(
        doctorName: String,
        appointmentId: String,
        endCallMap: HashMap<String, String>
    ) {
        reqDocName = doctorName
        reqAppId = appointmentId
//        reqAppId = "6752cd5127be6c4cf90feff6"
        this.endCallMap = endCallMap

        /*startActivity(
            Intent(this@MainActivity, ViewPrescriptionActivity::class.java)
                .putExtra(Constants.APPOINTMENT_ID, appointmentId)
                .putExtra(Constants.DOCTOR_NAME, doctorName))*/

        requestPermissions()
        /*startActivity(
            Intent(this@MainActivity, VideoCallActivity::class.java)
                .putExtra(Constants.DOCTOR_NAME, reqDocName)
                .putExtra(Constants.APPOINTMENT_ID, reqAppId)
                .putExtra("endCallMap", Gson().toJson(endCallMap))
        )*/


    }

    @AfterPermissionGranted(RC_VIDEO_APP_PERM)
    private fun requestPermissions() {
        val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.INTERNET,
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN,
            )
        } else {
            arrayOf(
                Manifest.permission.INTERNET,
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
            )
        }
        Log.e(
            "MainActivity",
            "requestPermissions: " + EasyPermissions.hasPermissions(this, *perms).toString()
        )
        if (EasyPermissions.hasPermissions(this, *perms)) {
            startActivity(
                Intent(this@MainActivity, VideoCallActivity::class.java)
                    .putExtra(Constants.DOCTOR_NAME, reqDocName)
                    .putExtra(Constants.APPOINTMENT_ID, reqAppId)
                    .putExtra("endCallMap", Gson().toJson(endCallMap))
            )

            /* Handler(Looper.getMainLooper()).postDelayed({
                 Intent(this, MicroscopeActivity::class.java).apply {
                     startActivity(this)
                 }
             }, 800)*/

        } else {
            EasyPermissions.requestPermissions(
                this,
                "This app needs access to your camera and mic to make calls",
                RC_VIDEO_APP_PERM,
                *perms
            )
        }
    }

    companion object {
        private const val RC_VIDEO_APP_PERM = 124
    }

    override fun testCompleted(p0: String?, p1: String?) {
        Log.e("testCompleted", p0!!)
    }

    override fun testCompleted(p0: String?, p1: String?, p2: String?) {
        Log.e("testCompleted -3 ", p0!!)
        // DownloadFolderListener.listener()
        generateSpiroPDF(p0)
    }

    private fun generateSpiroPDF(p0: String) {
        val jsonObject = JSONObject(p0)

        val requestModel = RequestModel()
        requestModel.basicHeight = "180" //* CM
        requestModel.basicWeight = "88" // * KG
        requestModel.dob = "1993-11-25"
        requestModel.externalPatientId = Constants.SPIRO_PATIENTID // your System patient ID
        requestModel.firstName = SessionHandler.get(this@MainActivity, "patientName")
            .toString() //patient name
        requestModel.gender = "MALE"
        requestModel.age = "25" //*
        requestModel.initiateTestId = "505"
        requestModel.metaInfoData = jsonObject.get("metaInfoData").toString()
        requestModel.metaInfoItrData = jsonObject.get("metaInfoItrData").toString()
        requestModel.operatorPhoneNumber = Constants.SPIRO_OPERATOR_PHONE
        requestModel.phoneNumber = Constants.SPIRO_PHONE
        requestModel.providerName = Constants.SPIRO_DOCTORNAME //doctor name if any
        requestModel.raceTypeName = "CAUCASIAN" //*

        parseJSON(jsonObject.get("metaInfoData").toString())
        PDFReport().standardOrFullLoopTest(
            requestModel,
            this@MainActivity
        )
    }

    private fun parseJSON(metaInfoData: String) {
        val jsonObject = JSONObject(metaInfoData)
        val socketRequest = JSONObject()
        val request = LinkedHashMap<String, String>()
        
        request[Constants. FEV1_P] = jsonObject.get(Constants.FEV1_P).toString()
        request[Constants.FEV1LLN] = jsonObject.get(Constants.FEV1LLN).toString()
        request[Constants.FEV1] = jsonObject.get(Constants.FEV1).toString()
        request[Constants.FEV1_P_PER] = jsonObject.get(Constants.FEV1_P_PER).toString()
        request[Constants.FEV1_Z]= jsonObject.get(Constants.FEV1_Z).toString()

        socketRequest.put(Constants.FEV1_Lt, JSONObject(request as Map<String, Any>))
        request.clear()
        
        request[Constants.FVC_P] = jsonObject.get(Constants.FVC_P).toString()
        request[Constants.FVCLLN] = jsonObject.get(Constants.FVCLLN).toString()
        request[Constants.FVC] = jsonObject.get(Constants.FVC).toString()
        request[Constants.FVC_P_PER] = jsonObject.get(Constants.FVC_P_PER).toString()
        request[Constants.FVC_Z] = jsonObject.get(Constants.FVC_Z).toString()
        socketRequest.put(Constants.FVC_Lt, JSONObject(request as Map<String, Any>))
        request.clear()

        
        request[Constants.ratio_P] = jsonObject.get(Constants.ratio_P).toString()
        request[Constants.FEF75] = (jsonObject.get(Constants.FEF75).toString().toDouble() * 100).toString()
        request[Constants.ratio] = jsonObject.get(Constants.ratio).toString()
        request[Constants.ratio_P_PER] = jsonObject.get(Constants.ratio_P_PER).toString()
        request[Constants.ratio_Z] = jsonObject.get(Constants.ratio_Z).toString()
        socketRequest.put(Constants.FEV1_FVC_ratio, JSONObject(request as Map<String, Any>))
        request.clear()

        
        request[Constants.PEF] = jsonObject.get(Constants.PEF).toString()
        socketRequest.put(Constants.PEF_Lt_sec, JSONObject(request as Map<String, Any>))
        request.clear()

        /*{"FEV1_Lt":{"FEV1_P":"20","FEV1LLN":"20","FEV1":"20","FEV1_P_PER":"20","FEV1_Z":"20"},
"FVC_Lt":{"FVC_P":"20","FVCLLN":"20","FVC":"20","FVC_P_PER":"20","FVC_Z":"20"},
"FEV1_FVC_ratio":{"ratio_P":"20","FEF75":"20","ratio":"20","ratio_P_PER":"20","ratio_Z":"20"},
"PEF_Lt_sec":{"PEF":"20"},
"MEF75_25":{"FEF2575_P":"20","FEF2575LLN":"20","FEF2575":"20","FEF2575_P_PER":"20","FEF2575_Z":"20"},
"Duration_Exhale":{"duration_exhl":"20"}}*/
        
        request[Constants.FEF2575_P] = jsonObject.get(Constants.FEF2575_P).toString()
        request[Constants.FEF2575LLN] = jsonObject.get(Constants.FEF2575LLN).toString()
        request[Constants.FEF2575] = jsonObject.get(Constants.FEF2575).toString()
        request[Constants.FEF2575_P_PER] = jsonObject.get(Constants.FEF2575_P_PER).toString()
        request[Constants.FEF2575_Z] = jsonObject.get(Constants.FEF2575_Z).toString()
        socketRequest.put(Constants.MEF75_25, JSONObject(request as Map<String, Any>))
        request.clear()


        request[Constants.duration_exhl] = jsonObject.get(Constants.duration_exhl).toString()
        socketRequest.put(Constants.Duration_Exhale, JSONObject(request as Map<String, Any>))
        request.clear()

        val statusRequest = HashMap<String, String>()
        statusRequest["slug"] = "spirometer"
        statusRequest["label"] = "spirometer"
        statusRequest["value"] = socketRequest.toString()

        val statusJsonObject = JSONObject(statusRequest as Map<String, Any>)

        // Create the outer JSONObject
        val docketRequest = JSONObject()
        docketRequest.put("appointment_id", Constants.SPIRO_APPOINTMENTID)
        docketRequest.put("doctor_id", Constants.SPIRO_DOCTORID)
        docketRequest.put("vitals", statusJsonObject)

        if (mSocket.connected()) {
            mSocket.emit("CC_appointment_vitals", docketRequest)
        } else {
            println("Socket not connected!")
        }

        callSpirometerApi(statusJsonObject.toString())
        Log.e("","")
    }

    private val onConnect =
        Emitter.Listener {
            Log.e("SPIROMETER", "CONNECTION SUCCESSFULL")
        }


    private val vitalListener = Emitter.Listener { args ->
        Log.e("SPIROMETER", "vitalListener")
    }


    private val onDisconnect =
        Emitter.Listener { Log.e("SPIROMETER", "DISCONNECTION SUCCESSFULL") }



    override fun deviceDetails(p0: String?) {
        Log.e("deviceDetails", p0!!)
    }

    private fun callSpirometerApi(value: String) {
        val sugarValueBody = value.toRequestBody("text/plain".toMediaTypeOrNull())

        val call = RetrofitClient.getApiClient().callUpdateSpirometerApi(
            Constants.SPIRO_APPOINTMENTID, sugarValueBody
        )

        call.enqueue(object : Callback<UpdateVitalResponse> {
            override fun onResponse(
                call: Call<UpdateVitalResponse>,
                response: Response<UpdateVitalResponse>
            ) {
                try {
                    if (response.isSuccessful) {
                        if (response.code() == 200) {

                            AppUtils.showToast(
                                this@MainActivity,
                                response.body()!!.message.toString()
                            )
                        }
                    } else {
                        AppUtils.showToast(this@MainActivity, response.message())
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun onFailure(call: Call<UpdateVitalResponse>, t: Throwable) {
                Log.e("", "onFailure")
                CustomProgressDialog.dismissDialog()
            }
        })
    }

    override fun loader(isLoading: Boolean) {
        runOnUiThread {
            if (isLoading)
                CustomProgressDialog.showDialog(this@MainActivity)
            else
                CustomProgressDialog.dismissDialog()
        }
    }

    override fun weightValue(weight: String) {
        runOnUiThread {

            val json = "\"" + weight + "\""

            Log.e("WEIGHT == json", json)
//            showLayouts(json, null)
            WeightDeviceListDialog.showWeightDetailsDialog(this@MainActivity, weight)
        }
    }

    private var dermaScopePublisher: Publisher? = null
    var customCapturer: BitmapVideoCapturer? = null


    override fun dermaFrame(byteBuffer: ByteBuffer) {
        //ToastUtils.show("dermaFrame")
        //customCapturer.onFrameReceived(byteBuffer)
    }

    override fun dermaFrame(bitmap: Bitmap, width: Int, height: Int) {
        /*    if(dermaScopePublisher == null) {
                Log.e("dermaScopePublisher","Created")
                dermaScopePublisher = Publisher.Builder(this@VideoCallActivity)
                    .capturer(customCapturer)
                    .build()

                mSession!!.publish(dermaScopePublisher)
                customCapturer.onBitmapReceived(bitmap)
            }
            customCapturer.onBitmapReceived(bitmap)*/
        if (!isStopped) {
            runOnUiThread {
                if (dermaScopePublisher == null) {
//                    emitDevice()
                    customCapturer = BitmapVideoCapturer()
                    dermaScopePublisher = Publisher.Builder(this)
                        .capturer(customCapturer)
                        .audioTrack(false)
                        .build()
//                    mSession!!.publish(dermaScopePublisher)
                    customCapturer!!.onBitmapReceived(bitmap, width, height)

                } else {
                    customCapturer!!.onBitmapReceived(bitmap, width, height)
                }
            }
        }
    }

}