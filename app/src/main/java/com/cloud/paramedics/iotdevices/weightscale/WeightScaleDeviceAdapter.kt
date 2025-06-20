package com.cloud.paramedics.iotdevices.weightscale

import android.Manifest
import android.bluetooth.BluetoothDevice
import android.content.pm.PackageManager
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.RecyclerView
import com.cloud.paramedics.R

/**
 * RecyclerView Adapter that displays a list of paired or discovered Bluetooth weight scale devices.
 *
 * @constructor Initializes the adapter with a list of BluetoothDevice objects.
 * @param deviceList List of Bluetooth devices to display in the RecyclerView.
 */
class WeightScaleDeviceAdapter(private val deviceList: List<BluetoothDevice>) :
    RecyclerView.Adapter<WeightScaleDeviceAdapter.BluetoothViewHolder>() {

    class BluetoothViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val deviceName: TextView = itemView.findViewById(R.id.device_name)
        val deviceAddress: TextView = itemView.findViewById(R.id.device_address)
        val deviceType: TextView = itemView.findViewById(R.id.device_type)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BluetoothViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_weight_scale_device, parent, false)
        return BluetoothViewHolder(view)
    }

    override fun onBindViewHolder(holder: BluetoothViewHolder, position: Int) {
        val device = deviceList[position]

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(
                    WeightDeviceListDialog.mContext,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        } else {
            if (ActivityCompat.checkSelfPermission(
                    WeightDeviceListDialog.mContext,
                    Manifest.permission.BLUETOOTH
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }

            holder.deviceName.text = device.name
            holder.deviceAddress.text = device.address
            holder.deviceType.text = device.type.toString()

        holder.itemView.setOnClickListener { WeightDeviceListDialog.connectToBLEDevice(device) }
    }

    override fun getItemCount(): Int = deviceList.size
}
