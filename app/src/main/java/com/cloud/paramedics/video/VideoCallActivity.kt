package com.cloud.paramedics.video

import android.Manifest
import android.app.PictureInPictureParams
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Point
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.util.Rational
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat.startActivity
import com.cloud.paramedics.BaseResponse
import com.cloud.paramedics.R
import com.cloud.paramedics.databinding.ActivityVideoCallNewBinding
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
import com.cloud.paramedics.prescription.ViewPrescriptionActivity
import com.cloud.paramedics.utils.AppUtils
import com.cloud.paramedics.utils.Constants
import com.cloud.paramedics.utils.CustomProgressDialog
import com.cloud.paramedics.utils.OnDragTouchListener
import com.cloud.paramedics.utils.RipplePulseLayout
import com.cloud.paramedics.utils.SessionHandler
import com.cloud.paramedics.utils.SocketHandler
import com.cloud.paramedics.webservice.RetrofitClient
import com.google.gson.Gson
import com.jiangdg.ausbc.IBitmapListener
import com.jiangdg.ausbc.IDermaScopeFrameListener
import com.kl.minttisdk.ble.BleManager
import com.kl.minttisdk.ble.callback.IBleConnectStatusListener
import com.mintti.visionsdk.ble.callback.IBleConnectionListener
import com.opentok.android.AudioDeviceManager
import com.opentok.android.BaseAudioDevice
import com.opentok.android.BaseVideoRenderer
import com.opentok.android.OpentokError
import com.opentok.android.Publisher
import com.opentok.android.PublisherKit
import com.opentok.android.Session
import com.opentok.android.Stream
import com.opentok.android.Subscriber
import com.opentok.android.SubscriberKit
import com.sdk.alveoairsdk.PDFReport
import com.sdk.alveoairsdk.models.RequestModel
import io.socket.client.Socket
import io.socket.emitter.Emitter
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

/**
 * Activity for conducting live video calls between healthcare providers and patients.
 *
 * Manages OpenTok session lifecycle, audio/video streams, permission checks,
 * peripheral device integrations (ECG, BP, weight scale, etc.), PIP mode,
 * and real-time vitals data transmission over socket.
 */
class VideoCallActivity : AppCompatActivity(), Session.SessionListener,
    PublisherKit.PublisherListener, SubscriberKit.SubscriberListener,
    SubscriberKit.VideoListener, IBitmapListener, IDermaScopeFrameListener, IWeightScaleListener {

    lateinit var binding: ActivityVideoCallNewBinding
    private val TAG = "VideoCallActivity"


    private var mSession: Session? = null
    private val mPublisherViewContainer: FrameLayout? = null
    private var mPublisher: Publisher? = null
    private var dermaScopePublisher: Publisher? = null
    private var mSubscriber: Subscriber? = null
    private var isSessionConnected = false
    private var isVideoMuted = false
    private var isAudioMuted = false
    private var toUsername = ""
    var intentFilter: IntentFilter? = null

    private var mAudioPlayer: AudioPlayer? = null
    var animRotate: Animation? = null
    var isDeclineCall = false
    var handler: Handler? = null
    var updateTextTask: Runnable? = null

    private var appointmentId = ""
    private var doctorId = ""
    private var isDoctorJoined = false
    lateinit var mSocket: Socket
    var isStopped = false

    //    lateinit var customCapturer :CustomVideoCapturer
    var customCapturer: BitmapVideoCapturer? = null

    private val REQUEST_ENABLE_BT = 1
    var permissions = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    var permissionList: ArrayList<String> = ArrayList()
    var ripplePulseLayout: RipplePulseLayout? = null
    var position = 0
    var key = ""

    var isPipMode = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVideoCallNewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        BleManager.getInstance().addConnectionListener(lis)
        com.mintti.visionsdk.ble.BleManager.getInstance().addConnectionListener(minttiLis)
        binding.hangupButton.setOnClickListener {
            if (isDoctorJoined) {
                endSession()
                postEndCall()
            } else {
                postDeclineCall()
            }
        }

        uiInit()
    }

    private fun uiInit() {
        initSpiroMeter()


        val oWindow: Window = window
        oWindow.addFlags(
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON + WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD + WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED + WindowManager.LayoutParams.FLAG_FULLSCREEN + WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )
        mAudioPlayer = AudioPlayer(this)
        intentFilter = IntentFilter()
        intentFilter!!.addAction(ACTION_DECLINE)

        animRotate = AnimationUtils.loadAnimation(this, com.cloud.paramedics.R.anim.rotate)

        if (intent.getStringExtra(Constants.APPOINTMENT_ID) != null) {
            appointmentId = intent.getStringExtra(Constants.APPOINTMENT_ID)!!
            Constants.SPIRO_APPOINTMENTID = appointmentId
        }
        binding.connectDoctor.text = "Connecting to the doctor"

        binding.imgMute.setOnClickListener {
            if (mPublisher != null) {
                if (!isAudioMuted) {
                    mPublisher!!.publishAudio = false
                    isAudioMuted = true
                    binding.imgMute.setImageDrawable(resources.getDrawable(R.drawable.ic_mute))
                } else {
                    mPublisher!!.publishAudio = true
                    isAudioMuted = false
                    binding.imgMute.setImageDrawable(resources.getDrawable(R.drawable.ic_audio_unmute))
                }
            }
        }



        binding.imgCameraChange.setOnClickListener {
            if (mPublisher != null) {
                binding.imgCameraChange.startAnimation(animRotate)
                mPublisher!!.cycleCamera()
            }
        }

        binding.imgVideo.setOnClickListener {
            if (mPublisher != null) {
                if (!isVideoMuted) {
                    mPublisher!!.publishVideo = false
                    isVideoMuted = true
                    binding.localVideo1.visibility = View.GONE
                    binding.llCalling.visibility = View.VISIBLE
                    binding.imgVideo.setImageDrawable(resources.getDrawable(R.drawable.ic_video_mute))
                } else {
                    mPublisher!!.publishVideo = true
                    isVideoMuted = false
                    binding.localVideo1.visibility = View.VISIBLE
                    binding.llCalling.visibility = View.GONE
                    binding.imgVideo.setImageDrawable(resources.getDrawable(R.drawable.ic_video_unmute))
                }
            }

        }


        toUsername = intent.getStringExtra(Constants.DOCTOR_NAME)!!

        //TODO
        mAudioPlayer!!.playProgressTone()
        callSocket()
        postMakeCall()

        requestPermissions()
        requestBluetooth()
        //   callmanually()


        binding.deviceLayout.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                checkBluetoothEnable()
            }
        })

    }

    private fun initSpiroMeter() {
//        StartSpirometryTest.setPlatform(StartSpirometryTest.ALL_OFFLINE)
//        StartSpirometryTest.initiateSDK(this@VideoCallActivity)
    }


    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            1 -> {
                var i = 0
                while (i < permissions.size) {
                    if (grantResults[i] == PackageManager.PERMISSION_GRANTED) {
                    } else {
                        Toast.makeText(this@VideoCallActivity, permissions[i], Toast.LENGTH_SHORT)
                            .show()
                        finish()
                    }
                    i++
                }
            }

            RC_BLUETOOTH_PERM -> {
                EasyPermissions.onRequestPermissionsResult(
                    requestCode,
                    permissions,
                    grantResults,
                    this
                )
            }
        }
    }

    private fun checkBluetoothEnable() {
        if (!BleManager.getInstance().isSupportBle) {
            Toast.makeText(this, "Ble is not supported", Toast.LENGTH_SHORT).show()
            return
        }
        if (!BleManager.getInstance().isBluetoothEnable) {
            val intent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            startActivityForResult(intent, REQUEST_ENABLE_BT)
            return
        }

        callAdapter()
    }

    private fun callmanually() {

        mSession = Session.Builder(
            this@VideoCallActivity,
            "98203cbd-9b7b-4116-8f4c-0f4c591b45ae",
            "1_MX45ODIwM2NiZC05YjdiLTQxMTYtOGY0Yy0wZjRjNTkxYjQ1YWV-fjE3MjQ0MjA1OTM2MDl-NElYcnZpcjZPYkQ1Z1N4UUx2VG96ZWxrfn5-"
        ).build()
        mSession!!.setSessionListener(this@VideoCallActivity)


        binding.llConnectDoctor.visibility = View.VISIBLE
        try {
            mSession!!.connect("eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.eyJzY29wZSI6InNlc3Npb24uY29ubmVjdCIsInNlc3Npb25faWQiOiIxX01YNDVPREl3TTJOaVpDMDVZamRpTFRReE1UWXRPR1kwWXkwd1pqUmpOVGt4WWpRMVlXVi1makUzTWpRME1qQTFPVE0yTURsLU5FbFljblpwY2paUFlrUTFaMU40VVV4MlZHOTZaV3hyZm41LSIsInJvbGUiOiJtb2RlcmF0b3IiLCJpbml0aWFsX2xheW91dF9jbGFzc19saXN0IjoiZm9jdXMiLCJleHAiOjE3MjUwMjUzOTMuNjYsInN1YiI6InZpZGVvIiwiYWNsIjp7InBhdGhzIjp7Ii9zZXNzaW9uLyoqIjp7fX19LCJjb25uZWN0aW9uX2RhdGEiOiJzZW5kZXJfaWQ9dW5kZWZpbmVkLHJlY2VpdmVyX2lkPXVuZGVmaW5lZCIsImp0aSI6ImQ2YTQ1ZTUzLWExNjktNDI2ZS1iNDg0LTJmMDNhZjhjOGRkMyIsImlhdCI6MTcyNDQyMDU5MywiYXBwbGljYXRpb25faWQiOiI5ODIwM2NiZC05YjdiLTQxMTYtOGY0Yy0wZjRjNTkxYjQ1YWUifQ.J_37uyK9ICptPWolSboOnqd5erlPCYst3QzUNFd2a6Yzc2UyzEelJtowX5A85ExD09Gtk1pzSJCI8FkCuVyU1iGwPJaNL6RvsXWCe9JmCz736bnr1FK3etEDGL6LNYAdE9gE9xiyn9Ra71Jp16cz51_PgUEG5k23ezt6RSP2mlIHXQkIeGg7lDFRys-QQvvgobCtYWslU45h4cV-d8rtHISIRw7HebyWjSLkOG-iZ02B99va4606qrJ0e8FDwiNGIuyR_C2DIR8e2bpUf9yeGomYmxXwetQ4fpb3VDVpZZ79ssApAQFIL63-Ct-4xxI92BY79Do2HgL4h9tBbQ9DHQ")
        } catch (exception: Exception) {
            exception.printStackTrace()
        }

    }

    override fun onConnected(session: Session) {
        Log.e(LOG_TAG, "Session Connected")
        isSessionConnected = true
        callUser()
    }

    override fun onDisconnected(session: Session) {
        Log.e(LOG_TAG, "Session Disconnected")
        isSessionConnected = false
    }

    override fun onStreamReceived(session: Session, stream: Stream) {
        try {
            Log.e(LOG_TAG, "Stream Received")
            mAudioPlayer!!.stopProgressTone()
            isDeclineCall = true
            if (mSubscriber == null) {
                callUser()
                mSubscriber = Subscriber.Builder(this, stream).build()
                mSubscriber!!.setSubscriberListener(this)
                mSubscriber!!.renderer.setStyle(
                    BaseVideoRenderer.STYLE_VIDEO_SCALE, BaseVideoRenderer.STYLE_VIDEO_FILL
                )
                mSubscriber!!.subscribeToAudio = true
//                binding.llCalling.visibility = View.GONE
                binding.remoteVideo.visibility = View.VISIBLE
                binding.remoteUser.text = toUsername
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    binding.remoteVideo.addView(mSubscriber!!.view)
                    binding.localVideo1.addView(mPublisher!!.view)
                } else {
                    binding.localVideo1.addView(mPublisher!!.view)
                    binding.remoteVideo.addView(mSubscriber!!.view)
                }
                binding.localVideo1.setOnTouchListener(
                    OnDragTouchListener(
                        this, binding.localVideo1, binding.rlVideo
                    )
                )
                mSubscriber!!.setVideoListener(this)
                mSession!!.subscribe(mSubscriber)

            }
        } catch (exception: Exception) {
            Toast.makeText(this, exception.localizedMessage, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onStreamDropped(session: Session, stream: Stream) {
        Log.e(LOG_TAG, "Stream Dropped")
        if (mSession != null && mSubscriber != null) {
            binding.remoteVideo.removeAllViews()
            mSubscriber!!.destroy()
            mSubscriber = null
            postDeclineCall()
        }
        startActivity(
            Intent(this@VideoCallActivity, ViewPrescriptionActivity::class.java)
                .putExtra(Constants.APPOINTMENT_ID, appointmentId)
                .putExtra(Constants.DOCTOR_NAME, toUsername)
        )

        finish()
    }

    override fun onError(session: Session, opentokError: OpentokError) {
        Log.e(LOG_TAG, "Session error: " + opentokError.message)
    }

    override fun onStreamCreated(publisherKit: PublisherKit, stream: Stream) {
        Log.e(LOG_TAG, "Publisher onStreamCreated")
        AudioDeviceManager.getAudioDevice().outputMode = BaseAudioDevice.OutputMode.SpeakerPhone
        if (stream.hasVideo()) {
            binding.llCalling.visibility = View.GONE
            binding.localVideo1.visibility = View.VISIBLE
        } else {
            binding.llCalling.visibility = View.VISIBLE
            binding.localVideo1.visibility = View.GONE
        }

    }

    override fun onStreamDestroyed(publisherKit: PublisherKit, stream: Stream) {
        Log.e(LOG_TAG, "Publisher onStreamDestroyed")
    }

    override fun onError(publisherKit: PublisherKit, opentokError: OpentokError) {
        Log.e(LOG_TAG, "Publisher error: " + opentokError.message)
    }

    private fun callUser() {
        try {
            if (mPublisher == null) {
                mPublisher =
                    Publisher.Builder(this@VideoCallActivity).videoTrack(true).audioTrack(true)
                        .build()
                mPublisher!!.setPublisherListener(this@VideoCallActivity)
                mPublisher!!.renderer.setStyle(
                    BaseVideoRenderer.STYLE_VIDEO_SCALE,
                    BaseVideoRenderer.STYLE_VIDEO_FILL
                )
                mPublisher!!.publishAudio = true
                mPublisher!!.publishVideo = true
                binding.localVideo1.visibility = View.VISIBLE
                binding.localVideo1.removeView(mPublisher!!.view)

                mSession!!.publish(mPublisher)
            }
        } catch (e: Exception) {
            Toast.makeText(this, e.localizedMessage, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onConnected(subscriberKit: SubscriberKit) {
        binding.connectDoctor.text = "Doctor Joined"
        isDoctorJoined = true
        Log.e(LOG_TAG, "Subscriber Connected : ")
    }

    override fun onDisconnected(subscriberKit: SubscriberKit) {
        Log.e(LOG_TAG, "Subscriber Dis Connected : ")
    }

    override fun onError(subscriberKit: SubscriberKit, opentokError: OpentokError) {
        Log.e(LOG_TAG, "Subscriber Error : " + opentokError.message)
    }

    fun endSession() {
        if (mSession == null) {
            return
        }
        if (mSubscriber != null) {
            binding.remoteVideo.removeView(mSubscriber!!.view)
            mSession!!.unsubscribe(mSubscriber)
            mSubscriber!!.destroy()
            mSubscriber = null
        }
        if (mPublisher != null) {
            // mPublisherViewContainer!!.removeView(mPublisher!!.view)
            mSession!!.unpublish(mPublisher)
            mPublisher!!.destroy()
            mPublisher = null
        }
        mSession!!.disconnect()
    }


    fun postDeclineCall() {

        CustomProgressDialog.showDialog(this)

        val call = RetrofitClient.getApiClient().endVideoCallApi(
            appointmentId,
            "call not attend",
            doctorId,
            SessionHandler.get(this@VideoCallActivity, Constants.KIOSK_ID).toString()
        )
        call.enqueue(object : Callback<BaseResponse> {
            override fun onResponse(
                call: Call<BaseResponse>,
                response: Response<BaseResponse>
            ) {
                try {
                    CustomProgressDialog.dismissDialog()
                    if (response.isSuccessful) {
                        if (response.code() == 200) {
                            AppUtils.showToast(
                                this@VideoCallActivity,
                                "Doctor is unavailable at the moment"
                            )
                            finish()

                        }
                    } else {
                        AppUtils.showToast(
                            this@VideoCallActivity,
                            response.message()
                        )
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun onFailure(call: Call<BaseResponse>, t: Throwable) {
                Log.e("", "onFailure ${t.message}")
                CustomProgressDialog.dismissDialog()
            }
        })
    }

    fun postEndCall() {

        CustomProgressDialog.showDialog(this)
        var request = HashMap<String, String>()
        request = Gson().fromJson(intent.extras!!.getString("endCallMap"), request.javaClass)

        val call = RetrofitClient.getApiClient().completeVideoCallApi(
            appointmentId, request
        )
        call.enqueue(object : Callback<BaseResponse> {
            override fun onResponse(
                call: Call<BaseResponse>, response: Response<BaseResponse>
            ) {
                try {
                    CustomProgressDialog.dismissDialog()
                    if (response.isSuccessful) {
                        if (response.code() == 200) {
                            startActivity(
                                Intent(
                                    this@VideoCallActivity,
                                    ViewPrescriptionActivity::class.java
                                ).putExtra(Constants.APPOINTMENT_ID, appointmentId)
                                    .putExtra(Constants.DOCTOR_NAME, toUsername)
                            )

                            finish()

                        }
                    } else {
                        AppUtils.showToast(
                            this@VideoCallActivity, response.message()
                        )
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun onFailure(call: Call<BaseResponse>, t: Throwable) {
                Log.e("", "onFailure ${t.message}")
                CustomProgressDialog.dismissDialog()
            }
        })


    }

    override fun onVideoDataReceived(subscriberKit: SubscriberKit) {}
    override fun onVideoDisabled(subscriberKit: SubscriberKit, s: String) {
        binding.llCalling.visibility = View.VISIBLE
        binding.callState.text = "Video Muted"
    }

    override fun onVideoEnabled(subscriberKit: SubscriberKit, s: String) {
        binding.llCalling.visibility = View.GONE
        binding.callState.text = "Connected"
    }

    override fun onVideoDisableWarning(subscriberKit: SubscriberKit) {}
    override fun onVideoDisableWarningLifted(subscriberKit: SubscriberKit) {}

    fun postMakeCall() {
//        CustomProgressDialog.showDialog(this)

        val call = RetrofitClient.getApiClient().callVideoCallApi(
            appointmentId, SessionHandler.get(this@VideoCallActivity, Constants.KIOSK_ID)!!
        )
        call.enqueue(object : Callback<VideoCallResponse> {
            override fun onResponse(
                call: Call<VideoCallResponse>, response: Response<VideoCallResponse>
            ) {
                try {
//                    CustomProgressDialog.dismissDialog()
                    if (response.isSuccessful) {
                        if (response.code() == 200) {

                            if (response.body()?.data?.doctorStatus.equals(
                                    Constants.ONLINE, ignoreCase = true
                                )
                            ) {
                                TOKEN = response.body()?.data?.vonageToken.toString()
                                API_KEY = response.body()?.data?.vonageApiKey.toString()
                                SESSION_ID = response.body()?.data?.sessionId.toString()
                                doctorId = response.body()?.data?.doctorId.toString()
                                Constants.SPIRO_DOCTORID = doctorId
                                Log.e("TokboxKeys", " API_KEY " + API_KEY)
                                Log.e("TokboxKeys ", " SESSION_ID " + SESSION_ID)
                                Log.e("TokboxKeys", " TOKEN " + TOKEN)
                                mSession =
                                    Session.Builder(this@VideoCallActivity, API_KEY, SESSION_ID)
                                        .build()

                                mSession!!.setSessionListener(this@VideoCallActivity)


                                binding.llConnectDoctor.visibility = View.VISIBLE
                                try {
                                    mSession!!.connect(TOKEN)

                                } catch (exception: Exception) {
                                    exception.printStackTrace()
                                }
                            } else {
                                mAudioPlayer!!.stopProgressTone()
                                AppUtils.showToast(this@VideoCallActivity, "Doctor is offline")
                                finish()
                            }
                        }
                    } else {

                        mAudioPlayer!!.stopProgressTone()
                        AppUtils.showToast(
                            this@VideoCallActivity, response.message()
                        )
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    mAudioPlayer!!.stopProgressTone()
                }
            }

            override fun onFailure(call: Call<VideoCallResponse>, t: Throwable) {
                Log.e("", "onFailure ${t.message}")
//                CustomProgressDialog.dismissDialog()
            }
        })

    }

    override fun onDestroy() {
        super.onDestroy()
        SocketHandler.closeConnection()
        mAudioPlayer?.stopProgressTone()
        disconnectSession()
    }

    private fun disconnectSession() {
        if (mSession == null) {
            return
        }
        if (mSubscriber != null) {
            binding.remoteVideo.removeView(mSubscriber!!.view)
            mSession!!.unsubscribe(mSubscriber)
            mSubscriber!!.destroy()
            mSubscriber = null
        }
        if (mPublisher != null) {
            binding.localVideo1.removeView(mPublisher!!.view)
            mSession!!.unpublish(mPublisher)
            mPublisher!!.destroy()
            mPublisher = null
        }
        mSession!!.disconnect()
    }

    private fun checkCallStatus() {
        handler = Handler()
        handler!!.postDelayed({
            if (!isDeclineCall) {
                binding.hangupButton.performClick()
            }
            Log.e("checkCallStatus", "hi $isDeclineCall")
        }, 25000)
    }

    private fun callSocket() {
        SocketHandler.setSocket()
        SocketHandler.establishConnection()
        mSocket = SocketHandler.getSocket()


        //  CC_APPOINTMENT_+ appointmentId
        SocketHandler.mSocket.on(Socket.EVENT_CONNECT, onConnect).on(
            SessionHandler.get(this@VideoCallActivity, Constants.KIOSK_ID)!! + "_notification",
            onObjectEvent
        ).on("cc_appointment_" + appointmentId, onAppointmentListener)
            .on("CC_appointment_vitals", vitalListener)
            .on("CC_device_screenshots", deviceListener)
            .on("CC_screen_" + appointmentId, deviceSuccessListener)
            .on(Socket.EVENT_DISCONNECT, onDisconnect)
    }

    companion object {
        private var API_KEY = ""
        private var SESSION_ID = ""
        private var TOKEN = ""
        private val LOG_TAG = "VideoCallActivity"
        const val ACTION_DECLINE = "com.dreamguys.mentoring.DECLINE"
        private const val RC_BLUETOOTH_PERM = 134
    }

    private val onConnect =
        Emitter.Listener {
            Log.e("SOCKET_TEST", "CONNECTION SUCCESSFULL")
        }

    private val onObjectEvent = Emitter.Listener { args ->
        Log.e("Socket", (args[0] as JSONObject).toString())
        finish()
    }

    private val onAppointmentListener = Emitter.Listener { args ->
        Log.e("onAppointmentListener", "onAppointmentListener")
    }

    private val vitalListener = Emitter.Listener { args ->
        Log.e("vitalListener", "vitalListener")
    }

    private val deviceListener = Emitter.Listener { args ->
        Log.e("deviceListener", "deviceListener")
    }

    private val deviceSuccessListener = Emitter.Listener { args ->
        if (args.isNotEmpty()) {
            val data = args[0]
            Log.e("deviceSuccessListener", data.toString())

            if (data is JSONObject) {
                val message = data.getString("message")
                if (message.equals("Success", ignoreCase = true))
                    endDermaScope()
            }
        }

    }


    private val onDisconnect =
        Emitter.Listener { Log.e("SOCKET_TEST", "DISCONNECTION SUCCESSFULL") }


    private fun callAdapter() {
        binding.devices.setBackgroundResource(R.drawable.background_curved_white_radius)
        binding.devices.setTextColor(getColor(R.color.colorBlack))
        binding.devices.compoundDrawables[0].setTint(getColor(R.color.colorBlack))
        binding.menuLayout.visibility = View.VISIBLE
        binding.connectDoctor.visibility = View.VISIBLE
        binding.llConnectDoctor.visibility = View.INVISIBLE
        val adapter = DevicesItemAdapter(this@VideoCallActivity, getDeviceList())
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

//                WeightDeviceListDialog.showWeightDevicesDialog(this)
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
                MicroscopeDialog.openMicroscope(this, binding.microScope, mSession)
                binding.remoteVideo.visibility = View.VISIBLE
                binding.microScope.visibility = View.VISIBLE
                binding.llConnectDoctor.visibility = View.VISIBLE
                isStopped = false

//                dummyVideo()

            }

            10 -> {
                key = Constants.AUTOSCOPE
                imageId = R.drawable.ic_autoscope
                binding.loaderImage.setBackgroundResource(R.drawable.ic_autoscope_bg)
                MicroscopeDialog.openAutoScope(this, binding.microScope)

                binding.remoteVideo.visibility = View.VISIBLE
                binding.microScope.visibility = View.VISIBLE
                binding.llConnectDoctor.visibility = View.VISIBLE
                isStopped = false

//               dummyVideo()
            }
        }

        //binding.loaderImage.setImageResource(R.drawable.ic_height)


    }

    private fun dummyVideo() {
        emitDevice()
        customCapturer = BitmapVideoCapturer()
        dermaScopePublisher = Publisher.Builder(this)
            .capturer(customCapturer)
            .audioTrack(false)
            .build()
        mSession!!.publish(dermaScopePublisher)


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

    private fun callSpirometerClass() {
        Constants.SPIRO = true
        Constants.SPIRO_DOCTORNAME = toUsername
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

    fun callStethoscopeApi(value: String, file: File, type: String) {

        var typeBody: RequestBody? = null
        var typeBody1: RequestBody? = null
        var valueBody: RequestBody? = null
        var valueBody1: RequestBody? = null
        val filePart = MultipartBody.Part.createFormData(
            "stethoscope",
            file.name, file.asRequestBody("audio/*".toMediaTypeOrNull())
        )

        if (type == "bell") {
            typeBody = type.toRequestBody("text/plain".toMediaTypeOrNull())
            valueBody = value.toRequestBody("text/plain".toMediaTypeOrNull())
            typeBody1 = "".toRequestBody("text/pxlain".toMediaTypeOrNull())
            valueBody1 = "".toRequestBody("text/plain".toMediaTypeOrNull())
        } else {
            typeBody = "".toRequestBody("text/plain".toMediaTypeOrNull())
            valueBody = "".toRequestBody("text/plain".toMediaTypeOrNull())
            typeBody1 = type.toRequestBody("text/plain".toMediaTypeOrNull())
            valueBody1 = value.toRequestBody("text/plain".toMediaTypeOrNull())
        }

        val call = RetrofitClient.getApiClient().callUpdateStethoscopeApi(
            appointmentId, typeBody, valueBody, typeBody1, valueBody1, filePart
        )
        key = Constants.STETHOSCOPE

        callApi(call)
    }

    fun callTempApi(value: String) {
        val valueBody = value.toRequestBody("text/plain".toMediaTypeOrNull())

        val call = RetrofitClient.getApiClient().callUpdateTemperatureApi(
            appointmentId, valueBody
        )
        key = Constants.TEMPERATURE

        callApi(call)
    }

    fun callWeightApi(value: String) {
        val valueBody = value.toRequestBody("text/plain".toMediaTypeOrNull())

        val call = RetrofitClient.getApiClient().callUpdateWeightApi(
            appointmentId, valueBody
        )
        key = Constants.WEIGHT

        callApi(call)
    }

    fun callBPApi(
        bp: String, systolic: String, diastolic: String, data_points: String,
        measuring_time: String
    ) {
        val bpBody = bp.toRequestBody("text/plain".toMediaTypeOrNull())
        val systolicBody = systolic.toRequestBody("text/plain".toMediaTypeOrNull())
        val diastolicBody = diastolic.toRequestBody("text/plain".toMediaTypeOrNull())
        val dataPointsBody = data_points.toRequestBody("text/plain".toMediaTypeOrNull())
        val measuringTimeBody = measuring_time.toRequestBody("text/plain".toMediaTypeOrNull())

        val call = RetrofitClient.getApiClient().callUpdateBloodPressureApi(
            appointmentId, bpBody, systolicBody, diastolicBody, dataPointsBody, measuringTimeBody
        )
        key = Constants.BLOOD_PRESSURE

        callApi(call)
    }

    fun callBloodSugarApi(sugarVale: String, glucoseSum: String, bgCount: String) {
        val sugarValeBody = sugarVale.toRequestBody("text/plain".toMediaTypeOrNull())
        val glucoseSumBody = glucoseSum.toRequestBody("text/plain".toMediaTypeOrNull())
        val bgCountBody = bgCount.toRequestBody("text/plain".toMediaTypeOrNull())

        val call = RetrofitClient.getApiClient().callUpdateBloodGlucoseApi(
            appointmentId, sugarValeBody, sugarValeBody, glucoseSumBody, bgCountBody
        )
        key = Constants.BLOOD_GLUCOSE

        callApi(call)
    }

    fun callBloodOxygenApi(spo2: String, hr: String) {
        val spo2ValeBody = spo2.toRequestBody("text/plain".toMediaTypeOrNull())
        val hrBody = hr.toRequestBody("text/plain".toMediaTypeOrNull())


        val call = RetrofitClient.getApiClient().callUpdateBloodOxygenApi(
            appointmentId, spo2ValeBody, hrBody, spo2ValeBody
        )
        key = Constants.BLOOD_OXYGEN

        callApi(call)
    }

    fun callEcgApi(
        averageHeartRate: String, rrMax: String, rrMin: String,
        br: String, hrv: String, file: File, fileRequestBody: RequestBody
    ) {
        val averageHeartRateBody = averageHeartRate.toRequestBody("text/plain".toMediaTypeOrNull())
        val rrMaxBody = rrMax.toRequestBody("text/plain".toMediaTypeOrNull())
        val rrMinBody = rrMin.toRequestBody("text/plain".toMediaTypeOrNull())
        val brBody = br.toRequestBody("text/plain".toMediaTypeOrNull())
        val hrvBody = hrv.toRequestBody("text/plain".toMediaTypeOrNull())


//        val filePart = MultipartBody.Part.createFormData(
//            "ecg",
//            file.name, file.asRequestBody("ecg/*".toMediaTypeOrNull())
//        )

        val filePart =
            MultipartBody.Part.createFormData(
                "ecggraph",
                "" + System.currentTimeMillis() + ".jpg", fileRequestBody
            )
        val call = RetrofitClient.getApiClient().callUpdateEcgApi(
            appointmentId/*, averageHeartRateBody*/, averageHeartRateBody, rrMaxBody, rrMinBody,
            brBody, hrvBody, filePart
        )
        key = Constants.ECG.lowercase()

        callApi(call)
    }


    fun callDermaApi(bitmap: Bitmap) {
        val fileRequestBody = AppUtils.bitmapToRequestBody(bitmap)

        val name = if (key.equals("DERMASCOPE")) {
            "dermoscope"
        } else {
            "autoscope"
        }

        val filePart =
            MultipartBody.Part.createFormData(
                name,
                "" + System.currentTimeMillis() + ".jpg", fileRequestBody
            )
        val call = RetrofitClient.getApiClient()
            .callUpdateDermaScopeApi(appointmentId, filePart)


        callApi(call)
    }

    private fun callApi(call: Call<UpdateVitalResponse>) {
        call.enqueue(object : Callback<UpdateVitalResponse> {
            override fun onResponse(
                call: Call<UpdateVitalResponse>,
                response: Response<UpdateVitalResponse>
            ) {
                try {
                    if (response.isSuccessful) {
                        if (response.code() == 200) {
                            if (key.equals("ecg", true)) {
                                if (response.body()!!.data.vitals != null &&
                                    response.body()!!.data.vitals.isNotEmpty()
                                ) {
                                    emitAudio(
                                        "{\"value\":\"" +
                                                response.body()!!.data.vitals[0].ecg
                                                + "\"}"
                                    )
                                }

                            } else if (key.equals("stethoscope", true)) {
                                if (response.body()!!.data.vitals != null &&
                                    response.body()!!.data.vitals.isNotEmpty()
                                ) {
                                    emitAudio(
                                        "{\"value\":\"" +
                                                response.body()!!.data.vitals[0].stethoscope
                                                + "\"}"
                                    )
                                }

                            } else if (key.equals("DERMASCOPE", true)) {
                                if (response.body()!!.data.vitals != null &&
                                    response.body()!!.data.vitals.isNotEmpty()
                                ) {
                                    emitAudio(
                                        "{\"value\":\"" +
                                                response.body()!!.data.vitals[0].dermoscope
                                                + "\"}"
                                    )
                                }

                            } else if (key.equals("AUTOSCOPE", true)) {
                                if (response.body()!!.data.vitals != null &&
                                    response.body()!!.data.vitals.isNotEmpty()
                                ) {
                                    emitAudio(
                                        "{\"value\":\"" +
                                                response.body()!!.data.vitals[0].autoscope
                                                + "\"}"
                                    )
                                }

                            }
                            AppUtils.showToast(
                                this@VideoCallActivity,
                                response.body()!!.message.toString()
                            )
                        }
                    } else {
                        AppUtils.showToast(this@VideoCallActivity, response.message())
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

    fun showLayouts(value: String, file: File?) {
        /*binding.deviceLayout.visibility - View.VISIBLE
        binding.connectDoctor.visibility = View.VISIBLE
        binding.llConnectDoctor.visibility = View.VISIBLE
        binding.loaderImage.setBackgroundResource(0)*/

        binding.devices.setBackgroundResource(R.drawable.background_curved_blue_radius)
        binding.devices.setTextColor(getColor(R.color.colorWhite))
        binding.devices.compoundDrawables[0].setTint(getColor(R.color.colorWhite))
        var key = ""


        when (position + 1) {
            1 -> {
                key = Constants.STETHOSCOPE
            }

            2 -> {
                key = Constants.TEMPERATURE
            }

            3 -> {
                key = Constants.BLOOD_PRESSURE
            }

            /* 4 -> {
                 call = RetrofitClient.getApiClient().callUpdateHeightApi(
                     appointmentId, title
                 )
                 key = Constants.HEIGHT
             }*/

            4 -> {
                key = "weighing_scale"
            }

            5 -> {
                key = Constants.BLOOD_GLUCOSE
            }

            6 -> {
                key = Constants.BLOOD_OXYGEN
            }

            7 -> {
                key = Constants.ECG.lowercase()
            }

            8 -> {
                key = Constants.SPIROMETER
            }
        }

        val statusRequest = HashMap<String, String>()
        statusRequest["slug"] = key
        statusRequest["label"] = key
        statusRequest["value"] = value

        val statusJsonObject = JSONObject(statusRequest as Map<String, Any>)

        // Create the outer JSONObject
        val docketRequest = JSONObject()
        docketRequest.put("appointment_id", appointmentId)
        docketRequest.put("doctor_id", doctorId)
        docketRequest.put("vitals", statusJsonObject)

        sendDataToSocket(docketRequest)

    }


    private fun sendDataToSocket(data: JSONObject) {
        // Emit the event with the specified name and data
        Log.e(TAG, "sendDataToSocket: $data")
//        mSocket.emit(doctorId+"_notification", data)

        //  mSocket.emit("cc_appointment_" + appointmentId, data)
        mSocket.emit("CC_appointment_vitals", data)

    }

    var minttiLis: IBleConnectionListener = object : IBleConnectionListener {
        override fun onConnectSuccess(s: String) {
            openDialog()
        }

        override fun onConnectFailed(s: String) {
            Log.e("fail", "fail")
        }

        override fun onDisconnected(s: String, b: Boolean) {
            Log.e("onDisConnected", "onDisConnected")
        }
    }

    val lis: IBleConnectStatusListener = object : IBleConnectStatusListener {
        override fun onConnectFail(p0: String?, p1: Int) {
            Log.e("fail", "fail")
        }

        override fun onConnectSuccess(p0: String?) {
            key = Constants.STETHOSCOPE
            StethoscopeDialog.showStethoscopeDialog(this@VideoCallActivity)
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
                    TemperatureDialog.showTemperatureDialog(this@VideoCallActivity)
                }

                3 -> {
                    key = Constants.BLOOD_PRESSURE
                    BloodPressureDialog.showBPDialog(this@VideoCallActivity)
                }

                4 -> {

                }

                5 -> {
                    key = Constants.BLOOD_GLUCOSE
                    BloodGlucoseDialog.showBGDialog(this@VideoCallActivity)
                }

                6 -> {
                    key = Constants.BLOOD_OXYGEN
                    SpO2Dialog.showSpO2Dialog(this@VideoCallActivity)
                }

                7 -> {
                    key = Constants.ECG.lowercase()
                    ECGDialog.showECGDialog(this@VideoCallActivity)
                }

                8 -> {

                }
            }
        }
    }

    fun requestBluetooth() {
        // check android 12+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            requestMultiplePermissions.launch(
                arrayOf(
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT,
                )
            )
        } else {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            requestEnableBluetooth.launch(enableBtIntent)
        }
    }

    private val requestEnableBluetooth =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                Log.e("MainActivity", "granted")
            } else {
                Log.e("MainActivity", "denied")
            }
        }

    private val requestMultiplePermissions =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            permissions.entries.forEach {
                Log.d("MyTag", "${it.key} = ${it.value}")
            }
        }

    @AfterPermissionGranted(RC_BLUETOOTH_PERM)
    private fun requestPermissions() {


        val perms =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                arrayOf(
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.BLUETOOTH_SCAN,
                    //if you want your device to be discoverable you also need this permission ->
                    //Manifest.permission.BLUETOOTH_ADVERTISE
                )
            } else {
                arrayOf(
                    Manifest.permission.BLUETOOTH,
                    Manifest.permission.BLUETOOTH_ADMIN,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            }

        /* val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
             arrayOf(
                 Manifest.permission.ACCESS_COARSE_LOCATION,
                 Manifest.permission.ACCESS_FINE_LOCATION,
                 Manifest.permission.BLUETOOTH_SCAN,
                 Manifest.permission.BLUETOOTH_CONNECT
             )
         } else {
             arrayOf(

                 Manifest.permission.BLUETOOTH,
                 Manifest.permission.BLUETOOTH_ADMIN
             )
         }*/
        Log.e(
            "MainActivity",
            "requestPermissions: " + EasyPermissions.hasPermissions(this, *perms).toString()
        )
        if (EasyPermissions.hasPermissions(this, *perms)) {


        } else {
            EasyPermissions.requestPermissions(
                this,
                "This app needs access to your bluetooth to get data from device",
                RC_BLUETOOTH_PERM,
                *perms
            )
        }
    }

    private fun callPrePostReport(preModel: RequestModel, postModel: RequestModel) {
        PDFReport().startPrePostReport(
            preModel,  //send request model of pre test
            postModel,  //send request model of post test
            this@VideoCallActivity
        ) // context


    }

    fun emitAudio(data: String) {
        val statusRequest = HashMap<String, String>()
        if (key.equals("ecg", true)) {
            statusRequest["slug"] = "ecg_image"
            statusRequest["label"] = "ecg"
        } else if (key.equals("stethoscope", true)) {
            statusRequest["slug"] = "stethoscope_audio_file"
            statusRequest["label"] = "stethoscope"
        } else if (key.equals("DERMASCOPE", true)) {
            statusRequest["slug"] = "derma_scope"
            statusRequest["label"] = "derma_scope"
        } else if (key.equals("AUTOSCOPE", true)) {
            statusRequest["slug"] = "auto_scope"
            statusRequest["label"] = "auto_scope"
        } else if (key.equals("WEIGHT", true)) {
            statusRequest["slug"] = "weight"
            statusRequest["label"] = "weight"
        } else {
            statusRequest["slug"] = "stethoscope_audio"
            statusRequest["label"] = "stethoscope"
        }
        statusRequest["value"] = data

        val statusJsonObject = JSONObject(statusRequest as Map<String, Any>)

        // Create the outer JSONObject
        val docketRequest = JSONObject()
        docketRequest.put("appointment_id", appointmentId)
        docketRequest.put("doctor_id", doctorId)
        docketRequest.put("vitals", statusJsonObject)

        if (mSocket.connected()) {
            mSocket.emit("CC_appointment_vitals", docketRequest)
        } else {
            println("Socket not connected!")
        }
    }

    override fun bitmapListener(bitmap: Bitmap) {
        Log.e("bitmap", "bitmap")
        //  callDermaApi(bitmap)
        endDermaScope()
        //MicroscopeDialog.dismissDialog()
    }


    /*override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration?
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        if (lifecycle.currentState == Lifecycle.State.CREATED) {
            finishAndRemoveTask()
        }
        else if (lifecycle.currentState == Lifecycle.State.STARTED){
            if (isInPictureInPictureMode) {
                Log.e(TAG, "onPictureInPictureModeChanged: pip mode" )
            } else {
                // user clicked on maximize button of PiP window
                Log.e(TAG, "onPictureInPictureModeChanged: expand mode")
            }
        }
    }*/

    override fun onResume() {
        super.onResume()
        Log.e(TAG, "onResume: ")
        if (isPipMode) {
            isPipMode = false
            // if (!isPipMode) {
            binding.localVideo1.visibility = View.VISIBLE
            binding.connectDoctor.visibility = View.VISIBLE
            binding.devices.visibility = View.VISIBLE
            // }
        }
    }

    override fun onPause() {
        super.onPause()
        if (isPipMode) {
            binding.localVideo1.visibility = View.GONE
            binding.connectDoctor.visibility = View.GONE
            binding.devices.visibility = View.GONE
        }
        Log.e(TAG, "onPause: ")
    }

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
                    emitDevice()
                    customCapturer = BitmapVideoCapturer()
                    dermaScopePublisher = Publisher.Builder(this)
                        .capturer(customCapturer)
                        .audioTrack(false)
                        .build()
                    mSession!!.publish(dermaScopePublisher)
                    customCapturer!!.onBitmapReceived(bitmap, width, height)

                } else {
                    customCapturer!!.onBitmapReceived(bitmap, width, height)
                }
            }
        }
    }

    fun endDermaScope() {
        runOnUiThread {
            isStopped = true
            binding.microScope.visibility = View.GONE
//              handler!!.removeCallbacks(updateTextTask!!)
            if (dermaScopePublisher != null) {
                customCapturer?.stopCapture()
                customCapturer = null
                mSession!!.unpublish(dermaScopePublisher) // Unpublish from session
                dermaScopePublisher = null
            }
        }
    }

    private fun emitDevice() {
        val statusRequest = HashMap<String, String>()
        statusRequest["slug"] = key
        statusRequest["label"] = key

        val statusJsonObject = JSONObject(statusRequest as Map<String, Any>)

        // Create the outer JSONObject
        val docketRequest = JSONObject()
        docketRequest.put("appointment_id", appointmentId)
        docketRequest.put("doctor_id", doctorId)
        docketRequest.put("device_name", statusJsonObject)

        Log.e(TAG, "sendDataToSocket: $docketRequest")
        Log.e(TAG, "doctorId: $doctorId")

        mSocket.emit("CC_device_screenshots", docketRequest)
    }

    override fun loader(isLoading: Boolean) {
        runOnUiThread {
            if (isLoading)
                CustomProgressDialog.showDialog(this@VideoCallActivity)
            else
                CustomProgressDialog.dismissDialog()
        }
    }

    override fun weightValue(weight: String) {
        runOnUiThread {

            val json = "\"" + weight + "\""

            Log.e("json", json)
            showLayouts(json, null)
//            WeightDeviceListDialog.showWeightDetailsDialog(this@VideoCallActivity, weight)
        }
    }
}