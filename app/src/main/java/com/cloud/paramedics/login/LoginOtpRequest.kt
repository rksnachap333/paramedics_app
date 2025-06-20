package com.cloud.paramedics.login


import com.google.gson.annotations.SerializedName

/**
 * Request model for OTP-based login, containing the mobile number and OTP code.
 *
 * @property number The full mobile number (including country code) to receive or verify OTP.
 * @property code One-time password entered by the user for authentication.
 */
data class LoginOtpRequest(
    @SerializedName("number")
    val number: String = "",
    @SerializedName("code")
    val code: String = "",
)