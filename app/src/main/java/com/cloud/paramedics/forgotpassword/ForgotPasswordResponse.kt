package com.cloud.connect.forgotpassword


import com.google.gson.annotations.SerializedName

/**
 * Response model for the forgot password API, including verification status and user data.
 *
 * @property data Contains user profile details retrieved during OTP verification.
 * @property message Informational message returned by the server.
 * @property status Flag indicating success or failure of the OTP verification step.
 */
data class ForgotPasswordResponse(
    @SerializedName("data")
    val data: Data = Data(),
    @SerializedName("message")
    val message: String = "",
    @SerializedName("status")
    val status: Boolean = false
) {
    /**
     * Holds detailed user profile information used to identify the account for password reset.
     */
    data class Data(
        @SerializedName("aadhaar_no")
        val aadhaarNo: String = "",
        @SerializedName("addressLane1")
        val addressLane1: String = "",
        @SerializedName("addressLane2")
        val addressLane2: String = "",
        @SerializedName("allergies")
        val allergies: String = "",
        @SerializedName("availability_status")
        val availabilityStatus: String = "",
        @SerializedName("bloodgroup")
        val bloodgroup: String = "",
        @SerializedName("city")
        val city: String = "",
        @SerializedName("country")
        val country: String = "",
        @SerializedName("createdAt")
        val createdAt: String = "",
        @SerializedName("deletedAt")
        val deletedAt: Any = Any(),
        @SerializedName("dob")
        val dob: String = "",
        @SerializedName("email")
        val email: String = "",
        @SerializedName("firstname")
        val firstname: String = "",
        @SerializedName("fullname")
        val fullname: String = "",
        @SerializedName("gender")
        val gender: String = "",
        @SerializedName("generalmedicine")
        val generalmedicine: String = "",
        @SerializedName("_id")
        val id: String = "",
        @SerializedName("is_signature")
        val isSignature: Boolean = false,
        @SerializedName("lastname")
        val lastname: String = "",
        @SerializedName("maritalstatus")
        val maritalstatus: String = "",
        @SerializedName("mobile")
        val mobile: String = "",
        @SerializedName("password")
        val password: String = "",
        @SerializedName("pincode")
        val pincode: String = "",
        @SerializedName("reg_id")
        val regId: String = "",
        @SerializedName("state")
        val state: String = "",
        @SerializedName("status")
        val status: String = "",
        @SerializedName("title")
        val title: String = "",
        @SerializedName("type")
        val type: String = "",
        @SerializedName("updatedAt")
        val updatedAt: String = "",
        @SerializedName("username")
        val username: String = "",
        @SerializedName("__v")
        val v: Int = 0
    )
}