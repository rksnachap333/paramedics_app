package com.cloud.paramedics.hospital

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.cloud.connect.hospital.HospitalListResponse
import com.cloud.paramedics.R
import com.cloud.paramedics.databinding.ActivityHospitalListBinding
import com.cloud.paramedics.utils.AppUtils
import com.cloud.paramedics.utils.CustomProgressDialog
import com.cloud.paramedics.webservice.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Activity that displays and filters a list of hospitals for user selection.
 *
 * Fetches hospital list from the API, handles search input, and updates RecyclerView adapter.
 */
class HospitalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHospitalListBinding
    private lateinit var adapter: HospitalListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHospitalListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        uiInit()
    }

    private fun uiInit() {
        adapter = HospitalListAdapter(this,
            intent.extras!!.getString("isFrom").toString())

        binding.hospitalRecycler.adapter = adapter


        binding.ivclose.setOnClickListener {
            binding.search.setText("")
        }

        binding.search.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter.filter(s)
            }
        })

        if (AppUtils.isNetworkAvailable(this)) {
            callHospitalList()
        } else {
            AppUtils.showToast(
                this,
                getString(R.string.no_internet_connection)
            )
        }
    }

    private fun callHospitalList() {
        CustomProgressDialog.showDialog(this)
        val call = RetrofitClient.getApiClient().callHospitalListApi()
        call.enqueue(object : Callback<HospitalListResponse> {
            override fun onResponse(
                call: Call<HospitalListResponse>,
                response: Response<HospitalListResponse>
            ) {
                try {
                    CustomProgressDialog.dismissDialog()
                    if (response.isSuccessful) {
                        if (response.code() == 200) {
                            adapter.addData(response.body()!!.data as ArrayList<HospitalListResponse.Data>)
                        }
                    } else {
                        AppUtils.showToast(
                            this@HospitalActivity,
                            getString(R.string.data_not_found)
                        )
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun onFailure(call: Call<HospitalListResponse>, t: Throwable) {
                Log.e("", "onFailure" + t.message)
                CustomProgressDialog.dismissDialog()
            }
        })
    }
}