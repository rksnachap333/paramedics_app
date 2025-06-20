package com.cloud.paramedics.main

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.cloud.paramedics.databinding.AdapterAppointmentBinding
import com.cloud.paramedics.utils.Constants
import com.cloud.paramedics.utils.SessionHandler

/**
 * Adapter for displaying a list of patient appointments in a RecyclerView.
 *
 * @property context The Activity context used to inflate views and access resources.
 * @property checkPermission A callback interface to handle permission checks before initiating an appointment.
 */
class AppointmentAdapter(
    val context: Activity,
    val checkPermission: CheckPermission
) : RecyclerView.Adapter<AppointmentAdapter.ViewHolder>(), Filterable {

    var itemData: ArrayList<AppointmentListResponse.Data.Patients> = ArrayList()
    var itemDataFiltered: ArrayList<AppointmentListResponse.Data.Patients> = ArrayList()
    var type: String = "scheduled"

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = AdapterAppointmentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        try {
            if (type == "scheduled") {
                holder.binding.start.visibility = View.VISIBLE
                holder.binding.uploadFileLayout.visibility = View.VISIBLE
                holder.binding.completed.visibility = View.GONE
            } else {
                holder.binding.start.visibility = View.GONE
                holder.binding.uploadFileLayout.visibility = View.GONE
                holder.binding.completed.visibility = View.VISIBLE
            }

            holder.binding.start.setOnClickListener {
                val endCallMap = HashMap<String, String>()
                endCallMap["appointment_format_id"] = itemDataFiltered[holder.absoluteAdapterPosition].regId
                endCallMap["patient_id"] = itemDataFiltered[holder.absoluteAdapterPosition].patientId
                endCallMap["doctor_id"] = itemDataFiltered[holder.absoluteAdapterPosition].doctorDetails.id
                endCallMap["kiosk_id"] = itemDataFiltered[holder.absoluteAdapterPosition].kioskDetails.id
                endCallMap["paramedic_id"] = SessionHandler.get(context, Constants.KIOSK_ID)!!

                SessionHandler.save(context, "patientName",
                    itemDataFiltered[holder.absoluteAdapterPosition].fullname)

                Constants.SPIRO_PATIENTID = itemDataFiltered[holder.absoluteAdapterPosition].patientId
                Constants.SPIRO_PHONE = itemDataFiltered[holder.absoluteAdapterPosition].mobile
                Constants.SPIRO_OPERATOR_PHONE = itemDataFiltered[holder.absoluteAdapterPosition].doctorDetails.mobile

                checkPermission.checkPermission(itemDataFiltered[holder.absoluteAdapterPosition].doctorDetails.fullname,
                    itemDataFiltered[holder.absoluteAdapterPosition].appointmentId,endCallMap)
            }
            val sNo = position + 1
            if (sNo < 10)
                holder.binding.sNo.text = "0$sNo"
            else
                holder.binding.sNo.text = "" + sNo

            holder.binding.name.text = itemDataFiltered[position].fullname
            holder.binding.id.text = "#"+itemDataFiltered[position].regId

            holder.binding.uploadFileLayout.setOnClickListener(object : View.OnClickListener {
                override fun onClick(p0: View?) {
                    UploadDocument.dialog(context, itemDataFiltered[holder.absoluteAdapterPosition].appointmentId)
                }
            })

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun getItemCount(): Int {
        return itemDataFiltered.size
    }


    class ViewHolder(var binding: AdapterAppointmentBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun addData(items: ArrayList<AppointmentListResponse.Data.Patients>, i: Int, type: String) {
        val size = itemData.size
        this.itemData.addAll(items)
        val sizeNew = this.itemData.size
        this.type = type
        itemDataFiltered = itemData
        notifyDataSetChanged()
  /*      if (i == 2)
            notifyDataSetChanged()
        else
            notifyItemRangeChanged(size, sizeNew)*/
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val charString = constraint?.toString() ?: ""
                if (charString.isEmpty()) itemDataFiltered = itemData else {
                    val filteredList = ArrayList<AppointmentListResponse.Data.Patients>()
                    itemData
                        .filter {
                            (it.firstname.contains(constraint!!) ||
                                    (it.lastname.contains(constraint) ||
                                            (it.fullname.contains(constraint))))
                        }
                        .forEach { filteredList.add(it) }
                    itemDataFiltered = filteredList

                }
                return FilterResults().apply { values = itemDataFiltered }
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {

                itemDataFiltered = if (results?.values == null)
                    ArrayList()
                else
                    results.values as ArrayList<AppointmentListResponse.Data.Patients>
                notifyDataSetChanged()
            }
        }
    }
    interface CheckPermission{
        fun checkPermission(
            doctorName: String,
            appointmentId: String,
            endCallMap: HashMap<String, String>
        )
    }
}