package com.cloud.connect.forgotpassword


import com.google.gson.annotations.SerializedName

data class ForgotPasswordRequest(
    @SerializedName("confirmPassword")
    val confirmPassword: String = "",
    @SerializedName("id")
    val id: String = "",
    @SerializedName("password")
    val password: String = ""
)