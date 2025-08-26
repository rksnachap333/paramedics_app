package com.cloud.paramedics.devices

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cloud.paramedics.databinding.AdapterDeviceItemBinding
import com.cloud.paramedics.main.MainActivity
import com.cloud.paramedics.video.VideoCallActivity

/**
 * RecyclerView Adapter for presenting a list of medical devices.
 *
 * @constructor Initializes the adapter with the provided context and device list.
 * @param context Activity context used to inflate item views and handle clicks.
 * @param deviceList Mutable list of DevicesListModel entries to display.
 */
class DevicesItemAdapter(val context: Context, var deviceList: ArrayList<DevicesListModel>) :
    RecyclerView.Adapter<DevicesItemAdapter.ViewHolder>() {

    /**
     * ViewHolder for device items, binding each item's views.
     *
     * @property binding AdapterDeviceItemBinding instance for accessing item views.
     */
    class ViewHolder(var binding: AdapterDeviceItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = AdapterDeviceItemBinding.inflate(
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
            holder.binding.title.text = deviceList[position].name
            holder.binding.image.setImageResource(deviceList[position].image)

            holder.itemView.setOnClickListener(object :View.OnClickListener{
                override fun onClick(p0: View?) {
//                    ((context) as VideoCallActivity).openDeviceDialog(holder.absoluteAdapterPosition,
//                    deviceList[holder.absoluteAdapterPosition].name)

                    ((context) as MainActivity).openDeviceDialog(holder.absoluteAdapterPosition,
                        deviceList[holder.absoluteAdapterPosition].name)
                }

            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}