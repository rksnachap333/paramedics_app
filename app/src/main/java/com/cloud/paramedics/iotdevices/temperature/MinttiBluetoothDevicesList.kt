package com.cloud.paramedics.iotdevices.temperature


import android.content.Context
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.cloud.paramedics.R
import com.cloud.paramedics.iotdevices.stethoscope.StethoscopeDialog
import com.cloud.paramedics.main.MainActivity
import com.cloud.paramedics.utils.AppUtils.showToast
import com.cloud.paramedics.video.VideoCallActivity
import com.mintti.visionsdk.ble.BleDevice
import com.mintti.visionsdk.ble.BleManager
import com.mintti.visionsdk.ble.callback.IBleConnectionListener

import com.mintti.visionsdk.ble.callback.IBleScanCallback

/**
 * Singleton object for scanning and connecting to Mintti BLE temperature devices.
 *
 * Provides methods to display a device list dialog, start/stop BLE scans,
 * and handle connection events via IBleConnectionListener.
 */
object MinttiBluetoothDevicesList : IBleConnectionListener {

    private val deviceList: ArrayList<BleDevice> = ArrayList()
    private var deviceAdapter: MinttiBleDeviceAdapter? = null
//    lateinit var mContext: VideoCallActivity

    fun scanDeviceList(context: VideoCallActivity) {
//        mContext = context
        if (!BleManager.getInstance().isBluetoothEnable) {
            showToast(context, context.getString(R.string.please_turn_on_bluetooth))
            return
        }

        val displayRectangle = Rect()
        val window: Window = context.window

        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        val dialogView: View = inflater.inflate(R.layout.dialog_bluetooth_devices, null)
        dialogBuilder.setView(dialogView)
        val alertDialog: AlertDialog = dialogBuilder.create()
        deviceList.clear()
        deviceAdapter = MinttiBleDeviceAdapter(context, deviceList, alertDialog)
        val bleDeviceList = dialogView.findViewById<RecyclerView>(R.id.bleDeviceList)
        bleDeviceList.adapter = deviceAdapter
        startScan()

        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDialog.window!!.setLayout(
            (displayRectangle.width() * 0.7f).toInt(),
            (displayRectangle.height() * 0.8f).toInt()
        )

        //   alertDialog.setCancelable(false)

        alertDialog.show()
    }

    fun scanDeviceList(context: MainActivity) {
//        mContext = context
        if (!BleManager.getInstance().isBluetoothEnable) {
            showToast(context, context.getString(R.string.please_turn_on_bluetooth))
            return
        }

        val displayRectangle = Rect()
        val window: Window = context.window

        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        val dialogView: View = inflater.inflate(R.layout.dialog_bluetooth_devices, null)
        dialogBuilder.setView(dialogView)
        val alertDialog: AlertDialog = dialogBuilder.create()
        deviceList.clear()
        deviceAdapter = MinttiBleDeviceAdapter(context, deviceList, alertDialog)
        val bleDeviceList = dialogView.findViewById<RecyclerView>(R.id.bleDeviceList)
        bleDeviceList.adapter = deviceAdapter
        startScan()

        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDialog.window!!.setLayout(
            (displayRectangle.width() * 0.7f).toInt(),
            (displayRectangle.height() * 0.8f).toInt()
        )

        //   alertDialog.setCancelable(false)

        alertDialog.show()
    }
    private fun startScan() {

        BleManager.getInstance().startScan(object : IBleScanCallback {
            override fun onScanResult(bleDevice: BleDevice) {
                if (TextUtils.isEmpty(bleDevice.name) || TextUtils.isEmpty(bleDevice.mac)) {
                    return
                }
                var hasDevice = false
                for (device in deviceList) {
                    if (device.mac.equals(bleDevice.mac)) {
                        hasDevice = true
                        device.rssi = bleDevice.rssi
                    }
                }
                if (!hasDevice && bleDevice.name.equals("mintti-vision", ignoreCase = true)) {
                    deviceList.add(bleDevice)
                }
                deviceAdapter!!.notifyDataSetChanged()
            }

            override fun onScanFailed(i: Int) {}
        })

    }

    private fun stopScanBLE() {
        BleManager.getInstance().stopScan()
    }

    fun connect(bleDevice: BleDevice, context: Context) {
//        (context as VideoCallActivity).runOnUiThread {
//            context.binding.layoutRipplepulse.visibility = View.VISIBLE
//            (context as VideoCallActivity).binding.loaderImage.visibility = View.VISIBLE
//            context.binding.layoutRipplepulse.startRippleAnimation()
//        }

        (context as MainActivity).runOnUiThread {
            context.binding.layoutRipplepulse.visibility = View.VISIBLE
            (context as MainActivity).binding.loaderImage.visibility = View.VISIBLE
            context.binding.layoutRipplepulse.startRippleAnimation()
        }
        stopScanBLE()
        BleManager.getInstance().connect(bleDevice)

    }

    override fun onConnectSuccess(p0: String?) {

        //TemperatureDialog.showTemperatureDialog(this)
    }

    override fun onConnectFailed(p0: String?) {
        TODO("Not yet implemented")
    }

    override fun onDisconnected(p0: String?, p1: Boolean) {
        TODO("Not yet implemented")
    }
}