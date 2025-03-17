package com.cloud.paramedics.devices

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cloud.paramedics.databinding.AdapterDeviceItemBinding
import com.cloud.paramedics.video.VideoCallActivity

class DevicesItemAdapter(val context: Context, var deviceList: ArrayList<DevicesListModel>) :
    RecyclerView.Adapter<DevicesItemAdapter.ViewHolder>() {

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
                    ((context) as VideoCallActivity).openDeviceDialog(holder.absoluteAdapterPosition,
                    deviceList[holder.absoluteAdapterPosition].name)
                }

            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}