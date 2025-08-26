package com.cloud.paramedics.iotdevices.stethoscope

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
import com.cloud.paramedics.main.MainActivity
import com.cloud.paramedics.utils.AppUtils.showToast
import com.cloud.paramedics.video.VideoCallActivity
import com.kl.minttisdk.ble.BleDevice
import com.kl.minttisdk.ble.BleManager
import com.kl.minttisdk.ble.callback.IBleScanCallback

object BluetoothDevicesList {

    private val deviceList: ArrayList<BleDevice> = ArrayList()
    private var deviceAdapter: BleDeviceAdapter? = null

    fun scanDeviceList(context: VideoCallActivity) {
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
        deviceAdapter = BleDeviceAdapter(context, deviceList, alertDialog)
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
        deviceAdapter = BleDeviceAdapter(context, deviceList, alertDialog)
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
        println("BLUETOOTH : Starting BLE scan")

        // Optional: Clear old devices
        deviceList.clear()
        deviceAdapter?.notifyDataSetChanged()

        BleManager.getInstance().startScan(object : IBleScanCallback {
            override fun onScanResult(bleDevice: BleDevice) {
                val deviceName = bleDevice.name
                val deviceMac = bleDevice.mac

                if (deviceName.isNullOrEmpty() || deviceMac.isNullOrEmpty()) return

                println("BLUETOOTH : Found device - Name: $deviceName, MAC: $deviceMac")

                val alreadyExists = deviceList.any { it.mac == deviceMac }

                if (!alreadyExists && deviceName.contains("mintti", ignoreCase = true)) {
                    deviceList.add(bleDevice)
                    deviceAdapter?.notifyDataSetChanged()
                    println("BLUETOOTH : Mintti device added")
                }
            }

            override fun onScanFailed(code: Int) {
                println("BLUETOOTH : Scan failed with code $code")
            }
        })
    }


//    private fun startScan() {
//        println("BLUETOOTH : Inside Start scan")
//        BleManager.getInstance().startScan(object : IBleScanCallback {
//            override fun onScanResult(bleDevice: BleDevice) {
//
//                println("BLUETOOTH : Inside Scan RESULT")
//                if (TextUtils.isEmpty(bleDevice.name) || TextUtils.isEmpty(bleDevice.mac)) {
//                    println("BLUETOOTH : Inside Scan RESULT 0000")
//                    return
//                }
//
//                println("BLUETOOTH : Inside Scan RESULT 111")
//                var hasDevice = false
//                for (device in deviceList) {
//
//                    println("BLUETOOTH : Inside Scan RESULT 2222")
//                    if (device.mac.equals(bleDevice.mac)) {
//                        hasDevice = true
//                        device.setRssi(bleDevice.getRssi())
//                    }
//                }
//                if (!hasDevice && bleDevice.name.equals("mintti", ignoreCase = true)) {
//                    deviceList.add(bleDevice)
//                }
//                deviceAdapter!!.notifyDataSetChanged()
//
//
//            }
//
//
//            override fun onScanFailed(i: Int) {
//                println("BLUETOOTH : Inside Scan failed")
//            }
//        })
//
//    }


    private fun stopScanBLE() {
        if (BleManager.getInstance().isScanning) {
            BleManager.getInstance().stopScan()
        }
    }

    fun connect(bleDevice: BleDevice, context: Context) {
//        (context as VideoCallActivity).binding.layoutRipplepulse.visibility = View.VISIBLE
//        (context as VideoCallActivity).binding.loaderImage.visibility = View.VISIBLE
//        (context as VideoCallActivity).binding.layoutRipplepulse.startRippleAnimation()

        (context as MainActivity).binding.layoutRipplepulse.visibility = View.VISIBLE
        (context as MainActivity).binding.loaderImage.visibility = View.VISIBLE
        (context as MainActivity).binding.layoutRipplepulse.startRippleAnimation()


        stopScanBLE()
        BleManager.getInstance().connect(bleDevice)



    }
}