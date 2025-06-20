package com.cloud.paramedics.login


import com.google.gson.annotations.SerializedName

/**
 * Response model containing user account details and associated kiosk information after login.
 *
 * @property dob Date of birth of the authenticated user.
 * @property fullname Full name of the authenticated user.
 * @property id Unique identifier for the user.
 * @property kioskDetails Details of the kiosk (tenant) assigned to the user.
 * @property message Informational or error message returned by the server.
 * @property professionalDegreeId Optional professional degree identifier for the user.
 * @property profileImage URL or path to the user's profile image.
 * @property tenantId Identifier for the tenant in a multi-tenant setup.
 * @property token Authentication token issued upon successful login.
 * @property username Username of the authenticated user.
 */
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
    /**
     * Represents details of the kiosk (tenant) associated with the logged-in user.
     *
     * @property address Physical address of the kiosk location.
     * @property code Unique code identifier for the kiosk.
     * @property createdAt Timestamp when the kiosk record was created.
     * @property deletedAt Timestamp when the record was deleted, if applicable.
     * @property deletedBy Identifier of the user who deleted the record, if any.
     * @property email Contact email for the kiosk.
     * @property id Unique identifier for the kiosk.
     * @property mobile Contact phone number for the kiosk.
     * @property name Display name of the kiosk.
     * @property regId Registration identifier for the kiosk.
     * @property status Current operational status of the kiosk.
     * @property updatedAt Timestamp of the last record update.
     * @property updatedBy Identifier of the user who last updated the record.
     * @property v Internal version number of the record.
     */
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