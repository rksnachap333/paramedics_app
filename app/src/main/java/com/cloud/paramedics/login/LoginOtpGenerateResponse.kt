package com.cloud.paramedics.login


import com.google.gson.annotations.SerializedName

data class LoginOtpGenerateResponse(
    @SerializedName("message")
    val message: String = "",
    @SerializedName("status")
    val status: Boolean = false
)