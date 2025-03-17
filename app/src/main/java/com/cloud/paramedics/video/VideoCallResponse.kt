package com.cloud.paramedics.video


import com.google.gson.annotations.SerializedName

data class VideoCallResponse(
    @SerializedName("data")
    val data: Data?,
    @SerializedName("message")
    val message: String?
) {
    data class Data(
        @SerializedName("appointment_date")
        val appointmentDate: String?,
        @SerializedName("appointment_end")
        val appointmentEnd: String?,
        @SerializedName("appointment_format_id")
        val appointmentFormatId: String?,
        @SerializedName("appointment_start")
        val appointmentStart: String?,
        @SerializedName("appointment_status")
        val appointmentStatus: String?,
        @SerializedName("appointment_type")
        val appointmentType: String?,
        @SerializedName("cheif_complaint")
        val cheifComplaint: String?,
        @SerializedName("created_at")
        val createdAt: String?,
        @SerializedName("created_by")
        val createdBy: String?,
        @SerializedName("deleted_at")
        val deletedAt: Any?,
        @SerializedName("deleted_by")
        val deletedBy: Any?,
        @SerializedName("doctor_id")
        val doctorId: String?,
        @SerializedName("document")
        val document: String?,
        @SerializedName("front_desk_attender")
        val frontDeskAttender: String?,
        @SerializedName("_id")
        val id: String?,
        @SerializedName("is_revisiting")
        val isRevisiting: Boolean?,
        @SerializedName("kiosk_id")
        val kioskId: String?,
        @SerializedName("paramedic_attender")
        val paramedicAttender: String?,
        @SerializedName("paramedic_id")
        val paramedicId: String?,
        @SerializedName("patientDetails")
        val patientDetails: PatientDetails?,
        @SerializedName("patient_id")
        val patientId: String?,
        @SerializedName("prescription")
        val prescription: List<Any?>?,
        @SerializedName("revisiting_followup")
        val revisitingFollowup: Boolean?,
        @SerializedName("session_id")
        val sessionId: String?,
        @SerializedName("time_slot")
        val timeSlot: String?,
        @SerializedName("token")
        val token: Int?,
        @SerializedName("type")
        val type: String?,
        @SerializedName("updated_at")
        val updatedAt: String?,
        @SerializedName("updated_by")
        val updatedBy: Any?,
        @SerializedName("upload_document")
        val uploadDocument: List<UploadDocument?>?,
        @SerializedName("__v")
        val v: Int?,
        @SerializedName("vonage_api_key")
        val vonageApiKey: String?,
        @SerializedName("vonage_token")
        val vonageToken: String?,
        @SerializedName("doctor_status")
        val doctorStatus: String?
    ) {
        data class PatientDetails(
            @SerializedName("aadhaar_no")
            val aadhaarNo: String?,
            @SerializedName("addressLane1")
            val addressLane1: String?,
            @SerializedName("addressLane2")
            val addressLane2: String?,
            @SerializedName("allergies")
            val allergies: String?,
            @SerializedName("availability_status")
            val availabilityStatus: String?,
            @SerializedName("bloodgroup")
            val bloodgroup: String?,
            @SerializedName("city")
            val city: String?,
            @SerializedName("country")
            val country: String?,
            @SerializedName("createdAt")
            val createdAt: String?,
            @SerializedName("deletedAt")
            val deletedAt: Any?,
            @SerializedName("device_token")
            val deviceToken: Any?,
            @SerializedName("device_type")
            val deviceType: Any?,
            @SerializedName("dob")
            val dob: String?,
            @SerializedName("email")
            val email: String?,
            @SerializedName("firstname")
            val firstname: String?,
            @SerializedName("fullname")
            val fullname: String?,
            @SerializedName("gender")
            val gender: String?,
            @SerializedName("generalmedicine")
            val generalmedicine: String?,
            @SerializedName("_id")
            val id: String?,
            @SerializedName("is_signature")
            val isSignature: Boolean?,
            @SerializedName("lastname")
            val lastname: String?,
            @SerializedName("maritalstatus")
            val maritalstatus: String?,
            @SerializedName("mobile")
            val mobile: String?,
            @SerializedName("password")
            val password: String?,
            @SerializedName("pincode")
            val pincode: String?,
            @SerializedName("profile_image")
            val profileImage: Any?,
            @SerializedName("reg_id")
            val regId: String?,
            @SerializedName("state")
            val state: String?,
            @SerializedName("status")
            val status: String?,
            @SerializedName("title")
            val title: String?,
            @SerializedName("type")
            val type: String?,
            @SerializedName("updatedAt")
            val updatedAt: String?,
            @SerializedName("username")
            val username: String?,
            @SerializedName("__v")
            val v: Int?
        )

        data class UploadDocument(
            @SerializedName("created_at")
            val createdAt: String?,
            @SerializedName("deleted_at")
            val deletedAt: Any?,
            @SerializedName("description")
            val description: String?,
            @SerializedName("document")
            val document: String?,
            @SerializedName("_id")
            val id: String?,
            @SerializedName("title")
            val title: String?
        )
    }
}