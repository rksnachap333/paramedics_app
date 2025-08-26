package com.cloud.paramedics.iotdevices.weightscale

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import com.cloud.paramedics.R
import com.cloud.paramedics.databinding.DialogBluetoothDevicesBinding
import com.cloud.paramedics.databinding.DialogWeightBinding
import com.cloud.paramedics.main.MainActivity
import com.cloud.paramedics.video.VideoCallActivity
import java.util.UUID

/**
 * Dialog utility for displaying and connecting to Bluetooth weight scale devices.
 *
 * Provides methods to scan for paired/discovered devices, show selection UI, and manage GATT connection.
 */
object WeightDeviceListDialog {

    lateinit var alertDialog: AlertDialog
    lateinit var alertDetailsDialog: AlertDialog
    lateinit var bind: DialogBluetoothDevicesBinding
    lateinit var bindDetail: DialogWeightBinding
//    lateinit var mContext: VideoCallActivity
    lateinit var mContext: MainActivity
    lateinit var iWeightScaleListener: IWeightScaleListener

    private lateinit var bluetoothAdapter: BluetoothAdapter
    private lateinit var weightScaleDeviceAdapter: WeightScaleDeviceAdapter
    private val bluetoothDevicesList = mutableListOf<BluetoothDevice>()
    lateinit var receiver: BroadcastReceiver


    val DeviceInformationService: UUID = uuidFromShortString("181d")
    val FirmwareRevisionString: UUID = uuidFromShortString("2a9d")
    val ClientCharacteristicConfiguration: UUID = uuidFromShortString("2902")


    fun uuidFromShortString(uuid: String?): UUID {
        return UUID.fromString(String.format("0000%s-0000-1000-8000-00805f9b34fb", uuid))
    }
//
//    fun showWeightDevicesDialog(context: VideoCallActivity) {
//        bluetoothDevicesList.clear()
//        val displayRectangle = Rect()
//        val window: Window = context.window
//        mContext = context
//        iWeightScaleListener = context
//        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)
//
//        val dialogBuilder: AlertDialog.Builder =
//            AlertDialog.Builder(context, R.style.RoundedCornersDialog)
//
//        val inflater: LayoutInflater = context.layoutInflater
//        bind = DialogBluetoothDevicesBinding.inflate(inflater)
//        dialogBuilder.setView(bind.root)
//
//        alertDialog = dialogBuilder.create()
//
//        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
//        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)
//
//        alertDialog.window!!.setLayout(
//            (displayRectangle.width() * 0.7f).toInt(),
//            (displayRectangle.height() * 0.5f).toInt()
//        )
//
//
//        alertDialog.setOnDismissListener {
//            // mContext.unregisterReceiver(deviceDiscoveryReceiver)
//            // mContext.unregisterReceiver(pairingReceiver)
//            context.binding.menuLayout.visibility = View.GONE
//            context.binding.connectDoctor.visibility = View.VISIBLE
//            context.binding.llConnectDoctor.visibility = View.VISIBLE
//
//            context.binding.layoutRipplepulse.visibility = View.GONE
//            context.binding.layoutRipplepulse.stopRippleAnimation()
//            context.binding.layoutRipplepulse.visibility = View.GONE
//            context.binding.loaderImage.visibility = View.GONE
//            mContext.unregisterReceiver(receiver)
//        }
//
//
//        init()
//
//        try {
//            if (!(context as Activity).isFinishing) {
//                alertDialog.show()
//            }
//        } catch (e: WindowManager.BadTokenException) {
//            e.printStackTrace()
//        }
//    }

    fun showWeightDevicesDialog(context: MainActivity) {
        bluetoothDevicesList.clear()
        val displayRectangle = Rect()
        val window: Window = context.window
        mContext = context
        iWeightScaleListener = context
        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(context, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = context.layoutInflater
        bind = DialogBluetoothDevicesBinding.inflate(inflater)
        dialogBuilder.setView(bind.root)

        alertDialog = dialogBuilder.create()

        alertDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDialog.window!!.setLayout(
            (displayRectangle.width() * 0.7f).toInt(),
            (displayRectangle.height() * 0.5f).toInt()
        )


        alertDialog.setOnDismissListener {
            // mContext.unregisterReceiver(deviceDiscoveryReceiver)
            // mContext.unregisterReceiver(pairingReceiver)
            context.binding.menuLayout.visibility = View.GONE
//            context.binding.connectDoctor.visibility = View.VISIBLE
            context.binding.llConnectDoctor.visibility = View.VISIBLE

            context.binding.layoutRipplepulse.visibility = View.GONE
            context.binding.layoutRipplepulse.stopRippleAnimation()
            context.binding.layoutRipplepulse.visibility = View.GONE
            context.binding.loaderImage.visibility = View.GONE
            mContext.unregisterReceiver(receiver)
        }


        init()

        try {
            if (!(context as Activity).isFinishing) {
                alertDialog.show()
            }
        } catch (e: WindowManager.BadTokenException) {
            e.printStackTrace()
        }
    }

    private fun init() {
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()

        if (bluetoothAdapter == null) {
            Toast.makeText(mContext, "Bluetooth not supported", Toast.LENGTH_SHORT).show()
            return
        }

        weightScaleDeviceAdapter = WeightScaleDeviceAdapter(bluetoothDevicesList)
        bind.bleDeviceList.adapter = weightScaleDeviceAdapter

        getPairedDevices()
        discoverDevices()
    }

    private fun getPairedDevices() {
        if (bluetoothAdapter?.isEnabled == true) {


            val pairedDevices: Set<BluetoothDevice> =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

                    if (ActivityCompat.checkSelfPermission(
                            mContext,
                            Manifest.permission.BLUETOOTH_CONNECT
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        return  // Permission not granted, return null
                    }
                    bluetoothAdapter.bondedDevices
                } else {

                    if (ActivityCompat.checkSelfPermission(
                            mContext,
                            Manifest.permission.BLUETOOTH
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        return
                    }
                    bluetoothAdapter.bondedDevices
                }


            /*
                   val pairedDevices: Set<BluetoothDevice> = if (ActivityCompat.checkSelfPermission(
                           mContext,
                           Manifest.permission.BLUETOOTH_CONNECT
                       ) != PackageManager.PERMISSION_GRANTED
                   ) {
                       return
                   } else
                       bluetoothAdapter.bondedDevices*/

            for (item in pairedDevices) {
                if (item.name.contains("UC-352BLE"))
                    bluetoothDevicesList.add(item)
            }
            // bluetoothDevicesList.addAll(pairedDevices)
        }
        weightScaleDeviceAdapter.notifyDataSetChanged()
    }


    fun discoverDevices() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(
                    mContext,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        } else {
            if (ActivityCompat.checkSelfPermission(
                    mContext,
                    Manifest.permission.BLUETOOTH
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }

        /*  if (ActivityCompat.checkSelfPermission(
                  mContext,
                  Manifest.permission.BLUETOOTH_SCAN
              ) != PackageManager.PERMISSION_GRANTED
          ) {
              return
          }*/
        if (bluetoothAdapter.isDiscovering) {
            bluetoothAdapter.cancelDiscovery()
        }

        bluetoothAdapter.startDiscovery()

        receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    BluetoothDevice.ACTION_FOUND -> {
                        val device: BluetoothDevice? =
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                        if (device != null) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                if (ActivityCompat.checkSelfPermission(
                                        mContext,
                                        Manifest.permission.BLUETOOTH_CONNECT
                                    ) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    return
                                }
                            } else {
                                if (ActivityCompat.checkSelfPermission(
                                        mContext,
                                        Manifest.permission.BLUETOOTH
                                    ) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    return
                                }
                            }
                            if (device.name.contains("UC-352BLE"))
                                bluetoothDevicesList.add(device)


                            weightScaleDeviceAdapter.notifyDataSetChanged()
                        }
                    }

                    BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                        Log.e("Bluetooth", "Discovery finished")
                    }
                }
            }
        }

        val filter = IntentFilter(BluetoothDevice.ACTION_FOUND)
        filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        mContext.registerReceiver(receiver, filter)
    }

    fun connectToBLEDevice(device: BluetoothDevice) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(
                    mContext,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        } else {
            if (ActivityCompat.checkSelfPermission(
                    mContext,
                    Manifest.permission.BLUETOOTH
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }
        device.connectGatt(mContext, false, bluetoothGattCallback)
    }

    private val bluetoothGattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
            when (newState) {
                BluetoothProfile.STATE_CONNECTED -> {
                    alertDialog.dismiss()
                    iWeightScaleListener.loader(true)

                    Log.e("Bluetooth", "Disconnected from GATT server")

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (ActivityCompat.checkSelfPermission(
                                mContext,
                                Manifest.permission.BLUETOOTH_CONNECT
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            return
                        }
                    } else {
                        if (ActivityCompat.checkSelfPermission(
                                mContext,
                                Manifest.permission.BLUETOOTH
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            return
                        }
                    }

                    /* if (ActivityCompat.checkSelfPermission(
                             mContext,
                             Manifest.permission.BLUETOOTH_CONNECT
                         ) != PackageManager.PERMISSION_GRANTED
                     ) {
                         return
                     } else {*/
                    if (gatt?.device?.bondState != BluetoothDevice.BOND_BONDED) {
                        gatt?.device?.createBond()
                    } else {
                        gatt?.discoverServices()
                    }
                    // }

                }

                BluetoothProfile.STATE_DISCONNECTED -> {
                    gatt?.close()
                    Log.e("Bluetooth", "Disconnected from GATT server")
                }
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                val weightService =
                    gatt.getService(UUID.fromString("0000181D-0000-1000-8000-00805F9B34FB"))
                        ?: return

                val weightCharacteristic =
                    weightService.getCharacteristic(UUID.fromString("00002A9D-0000-1000-8000-00805F9B34FB"))
                        ?: return

                val supportsRead =
                    weightCharacteristic.properties and BluetoothGattCharacteristic.PROPERTY_READ != 0
                val supportsNotify =
                    weightCharacteristic.properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY != 0
                val supportsIndicate =
                    weightCharacteristic.properties and BluetoothGattCharacteristic.PROPERTY_INDICATE != 0

                if (!supportsRead && !supportsNotify && !supportsIndicate) {
                    return
                }

                if (supportsRead) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (ActivityCompat.checkSelfPermission(
                                mContext,
                                Manifest.permission.BLUETOOTH_CONNECT
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            return
                        }
                    } else {
                        if (ActivityCompat.checkSelfPermission(
                                mContext,
                                Manifest.permission.BLUETOOTH
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            return
                        }
                    }
                    gatt.readCharacteristic(weightCharacteristic)
                    /* if (ActivityCompat.checkSelfPermission(
                             mContext,
                             Manifest.permission.BLUETOOTH_CONNECT
                         ) != PackageManager.PERMISSION_GRANTED
                     ) {
                         return
                     } else {
                         gatt.readCharacteristic(weightCharacteristic)
                     }*/
                }

                if (supportsNotify || supportsIndicate) {
                    gatt.setCharacteristicNotification(weightCharacteristic, true)

                    val descriptor =
                        weightCharacteristic.getDescriptor(UUID.fromString("00002902-0000-1000-8000-00805F9B34FB"))
                    if (descriptor != null) {
                        descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                        val success = gatt.writeDescriptor(descriptor)
                    } else {
                        Log.e("BLE_ERROR", "Descriptor NOT found!")
                    }
                }
            } else {
                Log.e("BLE_ERROR", "Service Discovery Failed: $status")
            }
        }


        override fun onDescriptorWrite(
            gatt: BluetoothGatt?,
            descriptor: BluetoothGattDescriptor?,
            status: Int
        ) {
            setNotificationSetting(gatt!!, true)
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.e("BLE", "Descriptor written successfully! Notifications enabled.")
            } else {
                Log.e("BLE", "Failed to write descriptor!")
            }
        }

        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic
        ) {
            parseCharcteristicValue(characteristic)
        }


        override fun onCharacteristicRead(
            gatt: BluetoothGatt?,
            characteristic: BluetoothGattCharacteristic?,
            status: Int
        ) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                characteristic?.value?.let {
                    val receivedData = String(it)
                }
            }
        }


        override fun onCharacteristicWrite(
            gatt: BluetoothGatt?,
            characteristic: BluetoothGattCharacteristic?,
            status: Int
        ) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                characteristic?.value?.let {
                    val receivedData = String(it)
                }
            }
        }
    }

    private fun setNotificationSetting(gatt: BluetoothGatt, notificationEnable: Boolean) {
        val gattService: BluetoothGattService = getGattService(gatt)
        if (gattService != null) {
            val characteristic: BluetoothGattCharacteristic =
                getGattMeasuCharacteristic(gattService)!!
            if (characteristic != null) {

                /* if (ActivityCompat.checkSelfPermission(
                         mContext,
                         Manifest.permission.BLUETOOTH_CONNECT
                     ) != PackageManager.PERMISSION_GRANTED
                 ) {

                     return
                 } else*/
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (ActivityCompat.checkSelfPermission(
                            mContext,
                            Manifest.permission.BLUETOOTH_CONNECT
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        return
                    }
                } else {
                    if (ActivityCompat.checkSelfPermission(
                            mContext,
                            Manifest.permission.BLUETOOTH
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        return
                    }
                }

                val registered =
                    gatt.setCharacteristicNotification(characteristic, notificationEnable)!!
                val descriptor =
                    characteristic.getDescriptor(ClientCharacteristicConfiguration)
                if (notificationEnable) {
                    descriptor.value = BluetoothGattDescriptor.ENABLE_INDICATION_VALUE
                } else {
                    descriptor.value = BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE
                }
                gatt.writeDescriptor(descriptor)
                if (registered) {
                } else {
                }
            } else {
                // Error
            }
        } else {
        }
    }

    private fun getGattService(gatt: BluetoothGatt): BluetoothGattService {
        ServicesUUIDs.add(DeviceInformationService)
        MeasuCharacUUIDs.add(FirmwareRevisionString)
        var service: BluetoothGattService? = null
        for (uuid in ServicesUUIDs) {
            service = gatt.getService(uuid)
            if (service != null) break
        }
        return service!!
    }

    private fun getGattMeasuCharacteristic(service: BluetoothGattService): BluetoothGattCharacteristic? {
        var characteristic: BluetoothGattCharacteristic? = null
        for (uuid in MeasuCharacUUIDs) {
            characteristic = service.getCharacteristic(uuid)
            if (characteristic != null) break
        }
        return characteristic
    }

    private var ServicesUUIDs: ArrayList<UUID> = ArrayList()


    private var MeasuCharacUUIDs: ArrayList<UUID> = ArrayList()

    private val AndCustomWeightScaleMeasurement =
        UUID.fromString("23434101-1FE4-1EFF-80CB-00FF78297D8B")


    fun parseCharcteristicValue(characteristic: BluetoothGattCharacteristic) {
        if (AndCustomWeightScaleMeasurement.equals(characteristic.uuid)) {
            val valueBundle: String = readCharacteristicCustom(characteristic)
            Log.e("AndCustomWeightScaleMeasurement", valueBundle)
            iWeightScaleListener.loader(false)
            iWeightScaleListener.weightValue(valueBundle)
        } else if (FirmwareRevisionString.equals(characteristic.uuid)) {
            val valueBundle: String = readCharacteristic(characteristic)
            Log.e("FirmwareRevisionString", valueBundle)
            iWeightScaleListener.loader(false)
            iWeightScaleListener.weightValue(valueBundle)

        }
    }

    private fun readCharacteristicCustom(characteristic: BluetoothGattCharacteristic): String {
        var unit = " kg"
        var value = 0.0
        val flag = characteristic.getIntValue(BluetoothGattCharacteristic.FORMAT_UINT8, 0)
        val flagString = Integer.toBinaryString(flag)
        var offset = 0
        var index = flagString.length
        while (0 < index) {
            val key = flagString.substring(index - 1, index)

            if (index == flagString.length) {
                var convertValue = 0.0
                convertValue = if (key == "0") {
                    unit = " kg"
                    0.1
                } else {
                    unit = " lbs"
                    0.1
                }
                // Unit
                offset += 1

                // Value
                value =
                    characteristic.getIntValue(BluetoothGattCharacteristic.FORMAT_UINT16, offset)
                        .toDouble() * convertValue
                offset += 2
            } else if (index == flagString.length - 1) {
                if (key == "1") {
                    Log.e(
                        "KEY_YEAR", "KEY_YEAR" + characteristic.getIntValue(
                            BluetoothGattCharacteristic.FORMAT_UINT16,
                            offset
                        )
                    )

                    offset += 2
                    Log.e(
                        "KEY_MONTH", "KEY_MONTH" +
                                characteristic.getIntValue(
                                    BluetoothGattCharacteristic.FORMAT_UINT8,
                                    offset
                                )
                    )
                    offset += 1
                    Log.e(
                        "KEY_DAY", "KEY_DAY" +
                                characteristic.getIntValue(
                                    BluetoothGattCharacteristic.FORMAT_UINT8,
                                    offset
                                )
                    )
                    offset += 1
                    Log.e(
                        "KEY_HOURS", "KEY_HOURS" +
                                characteristic.getIntValue(
                                    BluetoothGattCharacteristic.FORMAT_UINT8,
                                    offset
                                )
                    )
                    offset += 1
                    Log.e(
                        "KEY_MINUTES", "KEY_MINUTES" +
                                characteristic.getIntValue(
                                    BluetoothGattCharacteristic.FORMAT_UINT8,
                                    offset
                                )
                    )
                    offset += 1
                    Log.e(
                        "KEY_SECONDS", "KEY_SECONDS" +
                                characteristic.getIntValue(
                                    BluetoothGattCharacteristic.FORMAT_UINT8,
                                    offset
                                )
                    )
                    offset += 1
                } else {
                    Log.e("else", "else")
                }
            } else if (index == flagString.length - 2) {
                if (key == "1") {
                    offset += 1
                }
            } else if (index == flagString.length - 3) {
                if (key == "1") {
                }
            }
            index--
        }
        return "" + String.format("%.2f", value).toDouble() + unit
    }

    private fun readCharacteristic(characteristic: BluetoothGattCharacteristic): String {
        var unit = " kg"
        var value = 0.0
        val flag = characteristic.getIntValue(BluetoothGattCharacteristic.FORMAT_UINT8, 0)
        val flagString = Integer.toBinaryString(flag)
        var offset = 0
        var index = flagString.length
        while (0 < index) {
            val key = flagString.substring(index - 1, index)
            if (index == flagString.length) {
                var convertValue = 0.0
                convertValue = if (key == "0") {
                    unit = " kg"
                    0.005
                } else {
                    unit = " lbs"
                    0.01
                }
                // Unit
                offset += 1

                // Value
                value =
                    characteristic.getIntValue(BluetoothGattCharacteristic.FORMAT_UINT16, offset)
                        .toDouble() * convertValue
                Log.e("value", "value_$value")
                offset += 2
            } else if (index == flagString.length - 1) {
                if (key == "1") {
                    Log.e(
                        "KEY_YEAR", "KEY_YEAR" +
                                characteristic.getIntValue(
                                    BluetoothGattCharacteristic.FORMAT_UINT16,
                                    offset
                                )
                    )
                    offset += 2
                    Log.e(
                        "KEY_MONTH", "KEY_MONTH" +
                                characteristic.getIntValue(
                                    BluetoothGattCharacteristic.FORMAT_UINT8,
                                    offset
                                )
                    )
                    offset += 1
                    Log.e(
                        "KEY_DAY", "KEY_DAY" +
                                characteristic.getIntValue(
                                    BluetoothGattCharacteristic.FORMAT_UINT8,
                                    offset
                                )
                    )
                    offset += 1
                    Log.e(
                        "KEY_HOURS", "KEY_HOURS" +
                                characteristic.getIntValue(
                                    BluetoothGattCharacteristic.FORMAT_UINT8,
                                    offset
                                )
                    )
                    offset += 1
                    Log.e(
                        "KEY_MINUTES", "KEY_MINUTES" +
                                characteristic.getIntValue(
                                    BluetoothGattCharacteristic.FORMAT_UINT8,
                                    offset
                                )
                    )
                    offset += 1
                    Log.e(
                        "KEY_SECONDS", "KEY_SECONDS" +
                                characteristic.getIntValue(
                                    BluetoothGattCharacteristic.FORMAT_UINT8,
                                    offset
                                )
                    )
                    offset += 1
                } else {
                    Log.e("else", "else")
                }
            } else if (index == flagString.length - 2) {
                if (key == "1") {
                    offset += 1
                }
            } else if (index == flagString.length - 3) {
                if (key == "1") {
                    // BMI and Height
                }
            }
            index--
        }
        return "" + String.format("%.2f", value).toDouble() + unit
    }

    fun showWeightDetailsDialog(context: MainActivity, valueBundle: String) {
        mContext = context
        val displayRectangle = Rect()
        val window: Window = mContext.window
        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)

        val dialogBuilder: AlertDialog.Builder =
            AlertDialog.Builder(mContext, R.style.RoundedCornersDialog)

        val inflater: LayoutInflater = mContext.layoutInflater
        bindDetail = DialogWeightBinding.inflate(inflater)
        dialogBuilder.setView(bindDetail.root)

        alertDetailsDialog = dialogBuilder.create()

        alertDetailsDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        alertDetailsDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)

        alertDetailsDialog.window!!.setLayout(
            (displayRectangle.width() * 0.7f).toInt(),
            (displayRectangle.height() * 0.5f).toInt()
        )

        bindDetail.tvWeight.text = valueBundle

        bindDetail.btMeasureBt.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
                bindDetail.tvWeight.text = ""
                init()
            }
        })

        bindDetail.submit.setOnClickListener(object : View.OnClickListener {
            override fun onClick(p0: View?) {
//                mContext.callWeightApi(valueBundle)
                alertDetailsDialog.dismiss()
            }
        })
        try {
            if (!(mContext as Activity).isFinishing) {
                alertDetailsDialog.show()
            }
        } catch (e: WindowManager.BadTokenException) {
            e.printStackTrace()
        }
    }

//    fun showWeightDetailsDialog(context: VideoCallActivity, valueBundle: String) {
//        mContext = context
//        val displayRectangle = Rect()
//        val window: Window = mContext.window
//        window.decorView.getWindowVisibleDisplayFrame(displayRectangle)
//
//        val dialogBuilder: AlertDialog.Builder =
//            AlertDialog.Builder(mContext, R.style.RoundedCornersDialog)
//
//        val inflater: LayoutInflater = mContext.layoutInflater
//        bindDetail = DialogWeightBinding.inflate(inflater)
//        dialogBuilder.setView(bindDetail.root)
//
//        alertDetailsDialog = dialogBuilder.create()
//
//        alertDetailsDialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
//        alertDetailsDialog.window!!.decorView.setBackgroundResource(R.drawable.dialog_bg)
//
//        alertDetailsDialog.window!!.setLayout(
//            (displayRectangle.width() * 0.7f).toInt(),
//            (displayRectangle.height() * 0.5f).toInt()
//        )
//
//        bindDetail.tvWeight.text = valueBundle
//
//        bindDetail.btMeasureBt.setOnClickListener(object : View.OnClickListener {
//            override fun onClick(p0: View?) {
//                bindDetail.tvWeight.text = ""
//                init()
//            }
//        })
//
//        bindDetail.submit.setOnClickListener(object : View.OnClickListener {
//            override fun onClick(p0: View?) {
//                mContext.callWeightApi(valueBundle)
//                alertDetailsDialog.dismiss()
//            }
//        })
//        try {
//            if (!(mContext as Activity).isFinishing) {
//                alertDetailsDialog.show()
//            }
//        } catch (e: WindowManager.BadTokenException) {
//            e.printStackTrace()
//        }
//    }
}

