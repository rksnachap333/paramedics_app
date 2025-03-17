package com.cloud.paramedics.hospital

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.cloud.connect.hospital.HospitalListResponse
import com.cloud.paramedics.databinding.AdapterHospitalListBinding
import com.cloud.paramedics.login.LoginActivity
import com.cloud.paramedics.login.LoginWithOtpActivity
import com.cloud.paramedics.utils.Constants
import com.cloud.paramedics.utils.SessionHandler

class HospitalListAdapter(
    val context: Activity,
    var isFrom: String
) : RecyclerView.Adapter<HospitalListAdapter.ViewHolder>(), Filterable {

    var itemData: ArrayList<HospitalListResponse.Data> = ArrayList()
    var itemDataFiltered: ArrayList<HospitalListResponse.Data> = ArrayList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = AdapterHospitalListBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        try {

            holder.binding.hospitalName.text = itemDataFiltered[position].hospitalName

            holder.itemView.setOnClickListener {
                SessionHandler.save(
                    context,
                    Constants.SESSION_DOMAIN,
                    itemDataFiltered[position].tenantId.toString()
                )

                SessionHandler.save(
                    context,
                    Constants.HOSPITAL_NAME,
                    itemDataFiltered[position].hospitalName
                )

                Constants.DOMAIN_NAME =
                    SessionHandler.get(
                        context, Constants.SESSION_DOMAIN
                    ).toString()

                if (isFrom == "login") {
                    context.startActivity(
                        Intent(context, LoginActivity::class.java)
                            .putExtra(
                                Constants.SESSION_DOMAIN,
                                itemDataFiltered[position].tenantId.toString()
                            )
                    )
                    context.finish()

                } else {
                    context.startActivity(
                        Intent(context, LoginWithOtpActivity::class.java)
                            .putExtra(
                                Constants.SESSION_DOMAIN,
                                itemDataFiltered[position].tenantId.toString()
                            )
                    )
                    context.finish()
                }

            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun getItemCount(): Int {
        return itemDataFiltered.size
    }

    fun addData(body: ArrayList<HospitalListResponse.Data>) {
        itemData = body
        itemDataFiltered = itemData
        notifyDataSetChanged()
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val charString = constraint?.toString() ?: ""
                itemDataFiltered = if (charString.isEmpty()) itemData else {
                    val filteredList = ArrayList<HospitalListResponse.Data>()
                    itemData
                        .filter {
                            (it.hospitalName.lowercase()
                                .contains(constraint.toString().lowercase()))
                        }
                        .forEach { filteredList.add(it) }
                    filteredList

                }
                return FilterResults().apply { values = itemDataFiltered }
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {

                itemDataFiltered = if (results?.values == null)
                    ArrayList()
                else
                    results.values as ArrayList<HospitalListResponse.Data>
                notifyDataSetChanged()
            }
        }
    }

    class ViewHolder(var binding: AdapterHospitalListBinding) :
        RecyclerView.ViewHolder(binding.root)

}