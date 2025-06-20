package com.cloud.paramedics.prescription

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.cloud.paramedics.databinding.ActivityViewPrescriptionBinding
import com.cloud.paramedics.utils.AppUtils
import com.cloud.paramedics.utils.Constants
import com.cloud.paramedics.utils.CustomProgressDialog
import com.cloud.paramedics.utils.ViewDocument
import com.cloud.paramedics.webservice.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Activity to preview and display a patient's prescription PDF for a given appointment.
 *
 * Fetches prescription URL from API and uses ViewDocument utility to render the PDF.
 */
class ViewPrescriptionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityViewPrescriptionBinding
    private var doctorName = ""
    private var appointmentId = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewPrescriptionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        uiInit()
    }

    private fun uiInit() {

        appointmentId = intent.getStringExtra(Constants.APPOINTMENT_ID)!!
        doctorName = intent.getStringExtra(Constants.DOCTOR_NAME)!!

        binding.tvDoctorName.text = doctorName

        binding.viewPrescription.setOnClickListener {
            callPrescriptionPreviewApi()
//            ViewDocument.loadPdf(this@ViewPrescriptionActivity,"")
//            ViewDocument.loadPdf(this@ViewPrescriptionActivity)
        }


    }

    private fun callPrescriptionPreviewApi() {

        CustomProgressDialog.showDialog(this)

        val call = RetrofitClient.getApiClient().callPrescriptionPreviewApi(appointmentId)
        call.enqueue(object : Callback<ViewPrescriptionResponse> {
            override fun onResponse(
                call: Call<ViewPrescriptionResponse>, response: Response<ViewPrescriptionResponse>
            ) {
                try {
                    CustomProgressDialog.dismissDialog()
                    if (response.isSuccessful) {
                        if (response.code() == 200) {
                            if (!response.body()?.upload_prescription.isNullOrEmpty()) {
                                ViewDocument.loadPdf(
                                    this@ViewPrescriptionActivity,
                                    response.body()?.upload_prescription.toString()
                                )
                            } else {
                                AppUtils.showToast(
                                    this@ViewPrescriptionActivity,
                                    "Prescription is not available now"
                                )
                            }


                        }
                    } else {
                        AppUtils.showToast(
                            this@ViewPrescriptionActivity, response.message()
                        )
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun onFailure(call: Call<ViewPrescriptionResponse>, t: Throwable) {
                Log.e("", "onFailure ${t.message}")
                CustomProgressDialog.dismissDialog()
            }
        })


    }
}