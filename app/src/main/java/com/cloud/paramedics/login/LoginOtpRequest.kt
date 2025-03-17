package com.cloud.paramedics.login


import com.google.gson.annotations.SerializedName

data class LoginOtpRequest(
    @SerializedName("number")
    val number: String = "",
    @SerializedName("code")
    val code: String = "",
)