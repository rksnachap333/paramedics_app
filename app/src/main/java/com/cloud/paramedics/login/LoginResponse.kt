package com.cloud.paramedics.login


import com.google.gson.annotations.SerializedName

data class LoginResponse(
    @SerializedName("dob")
    val dob: String = "",
    @SerializedName("fullname")
    val fullname: String = "",
    @SerializedName("id")
    val id: String = "",
    @SerializedName("kioskDetails")
    val kioskDetails: KioskDetails = KioskDetails(),
    @SerializedName("message")
    val message: String = "",
    @SerializedName("professional_degree_id")
    val professionalDegreeId: Any = Any(),
    @SerializedName("profile_image")
    val profileImage: Any = Any(),
    @SerializedName("tenant_id")
    val tenantId: String = "",
    @SerializedName("token")
    val token: String = "",
    @SerializedName("username")
    val username: String = ""
) {
    data class KioskDetails(
        @SerializedName("address")
        val address: String = "",
        @SerializedName("code")
        val code: String = "",
        @SerializedName("createdAt")
        val createdAt: String = "",
        @SerializedName("deletedAt")
        val deletedAt: Any = Any(),
        @SerializedName("deleted_by")
        val deletedBy: Any = Any(),
        @SerializedName("email")
        val email: String = "",
        @SerializedName("_id")
        val id: String = "",
        @SerializedName("mobile")
        val mobile: String = "",
        @SerializedName("name")
        val name: String = "",
        @SerializedName("reg_id")
        val regId: String = "",
        @SerializedName("status")
        val status: String = "",
        @SerializedName("updatedAt")
        val updatedAt: String = "",
        @SerializedName("updated_by")
        val updatedBy: Any = Any(),
        @SerializedName("__v")
        val v: Int = 0
    )
}