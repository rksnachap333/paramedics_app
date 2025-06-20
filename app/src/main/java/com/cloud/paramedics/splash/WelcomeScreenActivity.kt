package com.cloud.paramedics.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.cloud.paramedics.databinding.ActivitySplashBinding
import com.cloud.paramedics.hospital.HospitalActivity
import com.cloud.paramedics.main.MainActivity
import com.cloud.paramedics.utils.Constants
import com.cloud.paramedics.utils.SessionHandler
import com.cloud.paramedics.video.VideoCallActivity
import com.google.gson.Gson

/**
 * Splash screen Activity that checks user session and navigates to either the main dashboard
 * or hospital selection after a short delay.
 */
class WelcomeScreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        uiInit()
    }

    private fun uiInit() {
        Handler(Looper.getMainLooper()).postDelayed({
            if (SessionHandler.get(this, Constants.USER_TOKEN) != null) {
                startActivity(Intent(this@WelcomeScreenActivity, MainActivity::class.java))
                Intent(this@WelcomeScreenActivity, HospitalActivity::class.java)
                    .putExtra("isFrom", "splash")
            } else {
                startActivity(
                    Intent(this@WelcomeScreenActivity, HospitalActivity::class.java)
                        .putExtra("isFrom", "login")
                )
            }
            finish()
        }, 2000)
      /*  var endCallMap: HashMap<String, String> = HashMap()
        startActivity(
            Intent(this@WelcomeScreenActivity, VideoCallActivity::class.java)
                .putExtra(Constants.DOCTOR_NAME, "reqDocName")
                .putExtra(Constants.APPOINTMENT_ID, "675020cf18f8151b8c46ab0c")
                .putExtra("endCallMap", Gson().toJson(endCallMap))
        )*/
        //  startActivity(Intent(this@WelcomeScreenActivity, VideoCallActivity::class.java))
    }
}