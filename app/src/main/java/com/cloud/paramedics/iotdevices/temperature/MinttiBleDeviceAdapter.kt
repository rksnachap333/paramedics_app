package com.cloud.paramedics.iotdevices.temperature

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.cloud.paramedics.databinding.AdapterHospitalListBinding
import com.mintti.visionsdk.ble.BleDevice

/**
 * RecyclerView Adapter for displaying BLE temperature devices in a dialog.
 *
 * @constructor Creates adapter tied to the provided BLE device list and dialog context.
 * @param context Activity used for managing the dialog lifecycle.
 * @param deviceList List of BleDevice instances to display.
 * @param alertDialog Dialog to dismiss upon device selection.
 */
class MinttiBleDeviceAdapter(
    val context: Context,
    var deviceList: ArrayList<BleDevice>,
    val alertDialog: AlertDialog
) :
    RecyclerView.Adapter<MinttiBleDeviceAdapter.ViewHolder>() {

    class ViewHolder(var binding: AdapterHospitalListBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = AdapterHospitalListBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return deviceList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        try {
            holder.binding.hospitalName.text = deviceList[position].name

            holder.itemView.setOnClickListener(object : View.OnClickListener {
                override fun onClick(p0: View?) {
                    alertDialog.dismiss()
                    MinttiBluetoothDevicesList.connect(
                        deviceList[holder.absoluteAdapterPosition],
                        context
                    )
                }

            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}