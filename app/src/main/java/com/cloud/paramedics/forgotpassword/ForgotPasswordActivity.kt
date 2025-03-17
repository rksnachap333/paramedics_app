package com.cloud.paramedics.forgotpassword

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.cloud.connect.forgotpassword.ForgotPasswordResponse
import com.cloud.paramedics.R
import com.cloud.paramedics.databinding.ActivityForgotPasswordBinding
import com.cloud.paramedics.login.LoginActivity
import com.cloud.paramedics.login.LoginOtpGenerateResponse
import com.cloud.paramedics.utils.AppUtils
import com.cloud.paramedics.utils.Constants
import com.cloud.paramedics.utils.CustomProgressDialog
import com.cloud.paramedics.utils.SessionHandler
import com.cloud.paramedics.webservice.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding
    var domainName = ""
    var id = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        uiInit()
    }

    private fun uiInit() {
        domainName = intent.extras!!.getString(Constants.SESSION_DOMAIN)!!

        binding.btSentOtp.setOnClickListener {
            if (binding.mobileNumber.text.toString().isEmpty()) {
                AppUtils.showToast(
                    this@ForgotPasswordActivity,
                    getString(R.string.enter_mobile_number)
                )
            } else if (binding.mobileNumber.text!!.length < 10) {
                AppUtils.showToast(
                    this@ForgotPasswordActivity,
                    getString(R.string.enter_valid_mobile_number)
                )
            } else {
                if (AppUtils.isNetworkAvailable(this@ForgotPasswordActivity)) {
//                    callForgotPasswordOTPApi()
                    binding.otpDesc.visibility = View.GONE
                    binding.otpSentDescLayout.visibility = View.VISIBLE

                    binding.mobileNumberLayout.visibility = View.GONE
                    binding.otpNumber.visibility = View.VISIBLE

                    binding.btSentOtp.visibility = View.GONE
                    binding.btContinue.visibility = View.VISIBLE
                } else {
                    AppUtils.showToast(
                        this@ForgotPasswordActivity,
                        getString(R.string.no_internet_connection)
                    )
                }
            }

        }

        binding.btContinue.setOnClickListener {
            if (binding.otpNumber.text.toString().isEmpty()) {
                AppUtils.showToast(this@ForgotPasswordActivity, getString(R.string.enter_otp))
            } else if (binding.otpNumber.text.toString().length < 6) {
                AppUtils.showToast(this@ForgotPasswordActivity, getString(R.string.enter_valid_otp))
            } else {
                //callOTPSubmitApi()
                binding.mobLayout.visibility = View.GONE
                binding.passwordLayout.visibility = View.VISIBLE
            }

        }

        binding.btConfirm.setOnClickListener {
            if (binding.password.text.toString().isEmpty()) {
                AppUtils.showToast(
                    this@ForgotPasswordActivity,
                    getString(R.string.enter_new_password)
                )
            } else if (binding.password.text.toString().length < 8) {
                AppUtils.showToast(
                    this@ForgotPasswordActivity,
                    getString(R.string.password_length)
                )
            } else if (!AppUtils.isValidPassword(binding.password.text.toString())) {
                AppUtils.showToast(
                    this@ForgotPasswordActivity,
                    getString(R.string.password_regex)
                )
            } else if (binding.confirmPassword.text.toString().isEmpty()) {
                AppUtils.showToast(
                    this@ForgotPasswordActivity,
                    getString(R.string.enter_re_enter_password)
                )
            } else if (binding.password.text.toString() != binding.confirmPassword.text.toString()) {
                AppUtils.showToast(this@ForgotPasswordActivity, getString(R.string.password_match))
            } else {
                if (AppUtils.isNetworkAvailable(this@ForgotPasswordActivity)) {
                    callUpdatePasswordApi()
                } else {
                    AppUtils.showToast(
                        this@ForgotPasswordActivity,
                        getString(R.string.no_internet_connection)
                    )
                }
            }
        }
    }

    private fun callForgotPasswordOTPApi() {
        CustomProgressDialog.showDialog(this)
        val request = HashMap<String, String>()
        request[Constants.number] =
            "+" + binding.countryPicker.selectedCountryCode + binding.mobileNumber.text.toString()
        val call = RetrofitClient.getApiClient().callForgotPasswordOTPApi(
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
                            binding.btContinue.visibility = View.VISIBLE
                            binding.otpSentDesc.text = getString(R.string.otp_sent_desc) +
                                    binding.mobileNumber.text.toString().substring(
                                        binding.mobileNumber.text.toString().length - 3
                                    )
                            AppUtils.showToast(
                                this@ForgotPasswordActivity,
                                response.body()!!.message
                            )
                        }
                    } else {
                        AppUtils.showToast(this@ForgotPasswordActivity, response.message())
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

        val call = RetrofitClient.getApiClient().callForgotPasswordOTPSubmitApi(
            request
        )
        call.enqueue(object : Callback<ForgotPasswordResponse> {
            override fun onResponse(
                call: Call<ForgotPasswordResponse>,
                response: Response<ForgotPasswordResponse>
            ) {
                try {
                    CustomProgressDialog.dismissDialog()
                    if (response.isSuccessful) {
                        if (response.code() == 200) {
                            binding.mobLayout.visibility = View.GONE
                            binding.passwordLayout.visibility = View.VISIBLE
                            AppUtils.showToast(
                                this@ForgotPasswordActivity,
                                response.body()!!.message
                            )
                            id = response.body()!!.data.id
                        }
                    } else {
                        AppUtils.showToast(this@ForgotPasswordActivity, response.message())
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            override fun onFailure(call: Call<ForgotPasswordResponse>, t: Throwable) {
                Log.e("", "onFailure")
                CustomProgressDialog.dismissDialog()
            }
        })
    }

    private fun callUpdatePasswordApi() {
        CustomProgressDialog.showDialog(this)
        val request = HashMap<String, String>()
        request[Constants.forgot_password_id] = id
        request[Constants.forgot_password_new] = binding.password.text.toString()
        request[Constants.forgot_password_confirm] = binding.confirmPassword.text.toString()

        val call = RetrofitClient.getApiClient().callUpdatePasswordApi(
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
                        AppUtils.showToast(
                            this@ForgotPasswordActivity,
                            response.body()!!.message
                        )
                        SessionHandler.save(
                            this@ForgotPasswordActivity,
                            Constants.SESSION_DOMAIN,
                            domainName
                        )

                        Constants.DOMAIN_NAME =
                            SessionHandler.get(
                                this@ForgotPasswordActivity,
                                Constants.SESSION_DOMAIN
                            )
                                .toString()

                        startActivity(
                            Intent(this@ForgotPasswordActivity, LoginActivity::class.java)
                                .putExtra(Constants.SESSION_DOMAIN, domainName)
                        )
                        finish()
                    } else {
                        AppUtils.showToast(this@ForgotPasswordActivity, response.message())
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
}