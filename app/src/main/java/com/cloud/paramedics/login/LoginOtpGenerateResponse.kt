package com.cloud.paramedics.login


import com.google.gson.annotations.SerializedName

/**
 * Response model for OTP generation requests.
 *
 * @property message Informational message or error detail from the server.
 * @property status Boolean flag indicating if OTP was sent successfully.
 */
data class LoginOtpGenerateResponse(
    @SerializedName("message")
    val message: String = "",
    @SerializedName("status")
    val status: Boolean = false
)