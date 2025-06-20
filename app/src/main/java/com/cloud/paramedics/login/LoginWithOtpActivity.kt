package com.cloud.paramedics.login

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.cloud.paramedics.main.MainActivity
import com.cloud.paramedics.R
import com.cloud.paramedics.databinding.ActivityLoginOtpBinding
import com.cloud.paramedics.hospital.HospitalActivity
import com.cloud.paramedics.utils.AppUtils
import com.cloud.paramedics.utils.Constants
import com.cloud.paramedics.utils.CustomProgressDialog
import com.cloud.paramedics.utils.SessionHandler
import com.cloud.paramedics.webservice.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Activity for user authentication via one-time password (OTP).
 *
 * Displays UI to enter mobile number and OTP, manages OTP requests
 * and verifies the code to complete login.
 *
 * @property binding View binding for the OTP login screen layout.
 * @property domainName Tenant domain used for API context.
 */
class LoginWithOtpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginOtpBinding
    var domainName = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)
        uiInit()
    }

    private fun uiInit() {
        domainName = intent.extras!!.getString(Constants.SESSION_DOMAIN)!!

        binding.hospitalName.text = SessionHandler.get(this@LoginWithOtpActivity, Constants.HOSPITAL_NAME)

        binding.btSentOtp.setOnClickListener {
            if (binding.mobileNumber.text.toString().isEmpty()) {
                AppUtils.showToast(
                    this@LoginWithOtpActivity,
                    getString(R.string.enter_mobile_number)
                )
            } else if (binding.mobileNumber.text!!.length < 10) {
                AppUtils.showToast(
                    this@LoginWithOtpActivity,
                    getString(R.string.enter_valid_mobile_number)
                )
            } else {
                if (AppUtils.isNetworkAvailable(this@LoginWithOtpActivity)) {
                    //callLoginOTPApi()

                    binding.otpDesc.visibility = View.GONE
                    binding.otpSentDescLayout.visibility = View.VISIBLE

                    binding.mobileNumberLayout.visibility = View.GONE
                    binding.otpNumber.visibility = View.VISIBLE

                    binding.btSentOtp.visibility = View.GONE
                    binding.btLogin.visibility = View.VISIBLE
                    binding.otpSentDesc.text = getString(R.string.otp_sent_desc) +
                            binding.mobileNumber.text.toString().substring(
                                binding.mobileNumber.text.toString().length - 3
                            )
                } else {
                    AppUtils.showToast(
                        this@LoginWithOtpActivity,
                        getString(R.string.no_internet_connection)
                    )
                }
            }
        }

        binding.btLogin.setOnClickListener {
            if (binding.otpNumber.text.toString().isEmpty()) {
                AppUtils.showToast(this@LoginWithOtpActivity, getString(R.string.enter_otp))
            } else if (binding.otpNumber.text.toString().length < 6) {
                AppUtils.showToast(this@LoginWithOtpActivity, getString(R.string.enter_valid_otp))
            } else {
                callOTPSubmitApi()
            }

        }

        binding.chooseTenant.setOnClickListener {
            startActivity(
                Intent(this@LoginWithOtpActivity, HospitalActivity::class.java)
                    .putExtra("isFrom","otp")
            )
            finish()
        }

    }

    private fun callLoginOTPApi() {
        CustomProgressDialog.showDialog(this)

        val request = HashMap<String, String>()
        request[Constants.number] =
            "+" + binding.countryPicker.selectedCountryCode + binding.mobileNumber.text.toString()

        val call = RetrofitClient.getApiClient().callLoginOTPApi(
            request
        )
        call.enqueue(object : Callback<LoginOtpGenerateResponse> {
            override fun onResponse(
                call: Call<LoginOtpGenerateResponse>,
                response: Response<LoginOtpGenerateResponse>
            ) {
                try {
                    CustomProgressDialog.dismissDialog()
                    if (response.isSuccessful) {
                        if (response.code() == 200) {
                            binding.otpDesc.visibility = View.GONE
                            binding.otpSentDescLayout.visibility = View.VISIBLE

                            binding.mobileNumberLayout.visibility = View.GONE
                            binding.otpNumber.visibility = View.VISIBLE

                            binding.btSentOtp.visibility = View.GONE
                            binding.btLogin.visibility = View.VISIBLE
                            binding.otpSentDesc.text = getString(R.string.otp_sent_desc) +
                                    binding.mobileNumber.text.toString().substring(
                                        binding.mobileNumber.text.toString().length - 3
                                    )
                            AppUtils.showToast(this@LoginWithOtpActivity, response.body()!!.message)
                        }
                    } else {
                        AppUtils.showToast(this@LoginWithOtpActivity, response.message())
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun onFailure(call: Call<LoginOtpGenerateResponse>, t: Throwable) {
                Log.e("", "onFailure")
                CustomProgressDialog.dismissDialog()
            }
        })
    }

    private fun callOTPSubmitApi() {
        CustomProgressDialog.showDialog(this)

        val request = HashMap<String, String>()
        request[Constants.number] =
            "+" + binding.countryPicker.selectedCountryCode + binding.mobileNumber.text.toString()
        request[Constants.code] = binding.otpNumber.text.toString()

        val call = RetrofitClient.getApiClient().callOTPSubmitApi(
            request
        )
        call.enqueue(object : Callback<LoginResponse> {
            override fun onResponse(
                call: Call<LoginResponse>,
                response: Response<LoginResponse>
            ) {
                try {
                    CustomProgressDialog.dismissDialog()
                    if (response.isSuccessful) {
                        if (response.code() == 200) {
                            SessionHandler.save(
                                this@LoginWithOtpActivity, Constants.SESSION_DOMAIN, domainName
                            )

                            SessionHandler.save(
                                this@LoginWithOtpActivity,
                                Constants.KIOSK_ID,
                                response.body()!!.kioskDetails.id
                            )

                            SessionHandler.save(
                                this@LoginWithOtpActivity,
                                Constants.USER_TOKEN,
                                response.body()!!.token
                            )
                            Constants.DOMAIN_NAME =
                                SessionHandler.get(
                                    this@LoginWithOtpActivity, Constants.SESSION_DOMAIN
                                )
                                    .toString()
                            Constants.TOKEN =
                                SessionHandler.get(this@LoginWithOtpActivity, Constants.USER_TOKEN)
                                    .toString()



                            startActivity(
                                Intent(
                                    this@LoginWithOtpActivity, MainActivity::class.java
                                )
                            )
                            finish()
                        }
                    } else {
                        AppUtils.showToast(this@LoginWithOtpActivity, response.message())
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                Log.e("", "onFailure")
                CustomProgressDialog.dismissDialog()
            }
        })
    }
}