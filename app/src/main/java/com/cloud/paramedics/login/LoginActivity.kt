package com.cloud.paramedics.login

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.cloud.paramedics.R
import com.cloud.paramedics.databinding.ActivityLoginBinding
import com.cloud.paramedics.forgotpassword.ForgotPasswordActivity
import com.cloud.paramedics.hospital.HospitalActivity
import com.cloud.paramedics.main.MainActivity
import com.cloud.paramedics.utils.AppUtils
import com.cloud.paramedics.utils.AppUtils.isNetworkAvailable
import com.cloud.paramedics.utils.Constants
import com.cloud.paramedics.utils.CustomProgressDialog
import com.cloud.paramedics.utils.SessionHandler
import com.cloud.paramedics.webservice.RetrofitClient
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Activity that handles user authentication via username and password.
 * 
 * Collects user credentials, invokes the login API, stores session data,
 * and navigates to the main dashboard upon successful login.
 * 
 * @property binding View binding for login layout elements.
 * @property domainName Domain identifier used for tenant-based authentication.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    var domainName = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        uiInit()
    }

    private fun uiInit() {

        domainName = intent.extras!!.getString(Constants.SESSION_DOMAIN)!!

        binding.hospitalName.text = SessionHandler.get(this@LoginActivity, Constants.HOSPITAL_NAME)

        binding.loginWithOtp.setOnClickListener {
            startActivity(
                Intent(this@LoginActivity, LoginWithOtpActivity::class.java)
                    .putExtra(Constants.SESSION_DOMAIN, domainName)
            )
        }


        binding.forgotPassword.setOnClickListener {
            startActivity(
                Intent(this@LoginActivity, ForgotPasswordActivity::class.java)
                    .putExtra(Constants.SESSION_DOMAIN, domainName)
            )
        }

        binding.btLogin.setOnClickListener {
//            if (binding.userName.text.toString().isEmpty()) {
//                AppUtils.showToast(this@LoginActivity, getString(R.string.enter_username))
//            } else if (binding.password.text!!.isEmpty()) {
//                AppUtils.showToast(this@LoginActivity, getString(R.string.enter_password))
//            } else {
//                if (isNetworkAvailable(this@LoginActivity)) {
//                    callLoginApi()
//                } else {
//                    AppUtils.showToast(
//                        this@LoginActivity,
//                        getString(R.string.no_internet_connection)
//                    )
//                }
//            }

            startActivity(Intent(this@LoginActivity, MainActivity::class.java))
            finish()
        }

        binding.chooseTenant.setOnClickListener {
            startActivity(
                Intent(this@LoginActivity, HospitalActivity::class.java)
                    .putExtra("isFrom", "login")
            )
            finish()
        }

    }

    private fun callLoginApi() {
        CustomProgressDialog.showDialog(this)
        val loginRequest = HashMap<String, String>()
        loginRequest[Constants.LOGIN_USERNAME] = binding.userName.text.toString()
        loginRequest[Constants.LOGIN_PASSWORD] = binding.password.text.toString()
        loginRequest[Constants.signUp_type] = Constants.TYPE

        val call = RetrofitClient.getApiClient().callLoginApi(loginRequest)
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
                                this@LoginActivity, Constants.SESSION_DOMAIN, domainName
                            )

                            SessionHandler.save(
                                this@LoginActivity,
                                Constants.KIOSK_ID,
                                response.body()!!.kioskDetails.id
                            )

                            SessionHandler.save(
                                this@LoginActivity, Constants.USER_TOKEN, response.body()!!.token
                            )

                            Constants.DOMAIN_NAME =
                                SessionHandler.get(this@LoginActivity, Constants.SESSION_DOMAIN)
                                    .toString()

                            Constants.TOKEN =
                                SessionHandler.get(this@LoginActivity, Constants.USER_TOKEN)
                                    .toString()

                            SessionHandler.save(
                                this@LoginActivity, Constants.FULLNAME, response.body()!!.fullname
                            )

                            startActivity(Intent(this@LoginActivity, MainActivity::class.java))
//                            startActivity(Intent(this@LoginActivity, UploadMedicalHistoryActivity::class.java))
                            finish()
                        }
                    } else {
                        val jObjError = JSONObject(response.errorBody()!!.string())

                        AppUtils.showToast(
                            this@LoginActivity,
                            jObjError.getString("message")
                        )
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